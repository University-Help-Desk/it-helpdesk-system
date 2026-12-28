#!/usr/bin/env python3
"""Weekly flow metrics for the IT Help Desk board (issue cards only).

Reads the board snapshots (board-*.json) of the chosen week in the same folder,
the status history that GitHub records for every issue and the merged pull
requests. Prints a Markdown report and saves it as week-<start>-metrics.md next
to the snapshots; the status changes of the week go to status-history-week-<start>.txt.
Snapshots and events outside the week are ignored (since week 02, #94).
Since week 03 (#141) the finished items come from the status history of the whole week and no
longer from the last snapshot. The report also lists the time over the WIP limits, the 85th
percentile and the PRs that waited for a first review at the same time.

Usage:  python3 flow_report.py [week-start, default 2026-12-07]
"""
import glob
import json
import math
import os
import statistics
import subprocess
import sys
from datetime import date, datetime, timedelta, timezone

TZ = timezone(timedelta(hours=3))  # Europe/Istanbul
OWNER, REPO = "University-Help-Desk", "it-helpdesk-system"
HERE = os.path.dirname(os.path.abspath(__file__))
WEEK_START = date.fromisoformat(sys.argv[1]) if len(sys.argv) > 1 else date(2026, 12, 7)
WEEK_END = WEEK_START + timedelta(days=6)
NOW = datetime.now(TZ)
WEEK_FROM = datetime(WEEK_START.year, WEEK_START.month, WEEK_START.day, tzinfo=TZ)
WEEK_TO = WEEK_FROM + timedelta(days=7)  # exclusive


def ts(text):
    return datetime.fromisoformat(text.replace("Z", "+00:00")).astimezone(TZ)


def show(dt):
    return dt.strftime("%d %b %H:%M") if dt else "–"


def days(delta):
    return round(delta.total_seconds() / 86400, 1)


def duration(delta):
    minutes, seconds = divmod(int(delta.total_seconds()), 60)
    return "%d h %02d min %02d s" % (minutes // 60, minutes % 60, seconds)


def bl(title):
    return title[1:title.index("]")] if title.startswith("[") and "]" in title else title[:20]


# 1. Snapshots: WIP over time (issues only)
def snapshot_time(path):
    return datetime.strptime(os.path.basename(path)[6:-5], "%Y-%m-%dT%H%M").replace(tzinfo=TZ)


snapshots = sorted(p for p in glob.glob(os.path.join(HERE, "board-*.json"))
                   if WEEK_FROM <= snapshot_time(p) < WEEK_TO)
if not snapshots:
    sys.exit("No board-*.json snapshots of the week starting %s found in %s" % (WEEK_START, HERE))
LAST_SNAPSHOT = snapshot_time(snapshots[-1])

wip_rows = []
items = []
for path in snapshots:
    with open(path, encoding="utf-8") as f:
        items = [i for i in json.load(f)["items"]
                 if (i.get("content") or {}).get("type") == "Issue"]
    count = {s: sum(1 for i in items if i.get("status") == s)
             for s in ("Ready", "In Progress", "Review", "Done")}
    wip_rows.append((os.path.basename(path)[6:-5], count))

# 2. Status history recorded by GitHub (one GraphQL call per 100 issues)
QUERY = ("query($owner:String!,$repo:String!,$cursor:String){repository(owner:$owner,name:$repo)"
         "{issues(first:100,after:$cursor){pageInfo{hasNextPage endCursor}nodes{number "
         "timelineItems(first:100,itemTypes:[PROJECT_V2_ITEM_STATUS_CHANGED_EVENT]){nodes{"
         "... on ProjectV2ItemStatusChangedEvent{createdAt status}}}}}}}")
history, cursor = {}, None
while True:
    cmd = ["gh", "api", "graphql", "-f", "query=" + QUERY, "-f", "owner=" + OWNER, "-f", "repo=" + REPO]
    if cursor:
        cmd += ["-f", "cursor=" + cursor]
    result = subprocess.run(cmd, capture_output=True, text=True)
    if result.returncode != 0:
        sys.exit("gh api failed:\n" + result.stderr)
    issues = json.loads(result.stdout)["data"]["repository"]["issues"]
    for node in issues["nodes"]:
        events = [e for e in node["timelineItems"]["nodes"] if e]
        history[node["number"]] = sorted((ts(e["createdAt"]), e["status"]) for e in events
                                         if ts(e["createdAt"]) < WEEK_TO)
    if not issues["pageInfo"]["hasNextPage"]:
        break
    cursor = issues["pageInfo"]["endCursor"]


# Merged pull requests of the week (approval -> merge time, Kanban policy v1.1 section 7)
result = subprocess.run(["gh", "pr", "list", "--repo", OWNER + "/" + REPO, "--state", "merged", "--limit", "200",
                         "--json", "number,author,createdAt,mergedAt,reviews,statusCheckRollup"],
                        capture_output=True, text=True)
if result.returncode != 0:
    sys.exit("gh pr list failed:\n" + result.stderr)
pr_rows, waits, raw_waits, unapproved, first_waits = [], [], [], [], []
for pr in sorted(json.loads(result.stdout), key=lambda p: p["mergedAt"]):
    merged = ts(pr["mergedAt"])
    if not WEEK_FROM <= merged < WEEK_TO:
        continue
    author, opened = pr["author"]["login"], ts(pr["createdAt"])
    reviews = sorted((ts(r["submittedAt"]), r["state"], r["author"]["login"]) for r in pr["reviews"]
                     if r["author"] and r["author"]["login"] != author and r["submittedAt"]
                     and ts(r["submittedAt"]) <= merged)
    approvals = [r for r in reviews if r[1] == "APPROVED"]
    if reviews:
        first_waits.append((pr["number"], author, opened, reviews[0][0]))
    checks = [ts(c["completedAt"]) for c in pr["statusCheckRollup"] or [] if c.get("completedAt")]
    green = max([c for c in checks if c <= merged], default=None)
    approved = approvals[-1][0] if approvals else None
    if approved:
        wait = (merged - max(t for t in (approved, green) if t)).total_seconds() / 3600
        waits.append(wait)
        raw = (merged - approved).total_seconds() / 3600
        raw_waits.append(raw)
        wait_text, raw_text = "%.1f" % wait, "%.1f" % raw
    else:
        unapproved.append(pr["number"])
        wait_text = raw_text = "n/a"
    pr_rows.append((pr["number"], author, show(ts(pr["createdAt"])), show(reviews[0][0]) if reviews else "–",
                    show(approved), approvals[-1][2] if approvals else "–", show(green), show(merged),
                    raw_text, wait_text))


def first(hist, status):
    return next((t for t, s in hist if s == status), None)


def last(hist, status):
    found = [t for t, s in hist if s == status]
    return found[-1] if found else None


# Time over the WIP limits, from every status change (snapshots miss short breaches)
def over_limit(column, limit):
    changes = sorted((t, n, s) for n, h in history.items() for t, s in h)
    state, since, peak, found = {}, None, 0, []
    for when, number, status in changes + [(WEEK_TO, None, None)]:
        if number is not None:
            state[number] = status
        count = sum(1 for s in state.values() if s == column) if number is not None else 0
        if count > limit:
            since, peak = since or when, max(peak, count)
        elif since:
            start = max(since, WEEK_FROM)
            if when > start:
                found.append((column, limit, start, when, peak))
            since, peak = None, 0
    return found


breaches = over_limit("In Progress", 3) + over_limit("Review", 2)

# 3. Per item
done_rows, age_rows, quality = [], [], []
cycle_times = []
throughput = 0
for item in items:
    number = item["content"]["number"]
    code = bl(item.get("title", ""))
    status = item.get("status")
    started, completed = item.get("started"), item.get("completed")
    hist = history.get(number, [])
    in_progress = first(hist, "In Progress")
    review = first(hist, "Review")

    done_at = last(hist, "Done") if hist and hist[-1][1] == "Done" else None  # hist ends with the week
    if done_at and done_at >= WEEK_FROM:
        if in_progress and done_at:
            cycle = days(done_at - in_progress)
            cycle_times.append((done_at - in_progress).total_seconds() / 86400)
            cycle_text = str(cycle)
        elif review and done_at:
            cycle_text = "n/a (skipped In Progress; Review->Done %s d)" % days(done_at - review)
        else:
            cycle_text = "n/a"
        throughput += 1
        done_rows.append((code, number, show(in_progress), show(done_at), cycle_text,
                          started or "–", completed or "–"))
        if not started:
            quality.append("%s (#%d): Done but Started field is empty" % (code, number))
        if status != "Done":
            quality.append("%s (#%d): Done after the last snapshot, so its Completed field is not checked"
                           % (code, number))
        elif not completed:
            quality.append("%s (#%d): Done but Completed field is empty" % (code, number))
        elif done_at and completed != done_at.date().isoformat():
            quality.append("%s (#%d): Completed field %s, GitHub Done %s"
                           % (code, number, completed, done_at.date().isoformat()))
    if status in ("In Progress", "Review"):
        start = in_progress or review
        note = "" if in_progress else " (skipped In Progress, age from Review)"
        age_rows.append((code, number, status, show(start),
                         (str(days(LAST_SNAPSHOT - start)) + note) if start else "n/a"))
        if not started:
            quality.append("%s (#%d): %s but Started field is empty" % (code, number, status))

# 4. Report
out = []
out.append("# Flow metrics – week %s to %s" % (WEEK_START, WEEK_END))
out.append("")
out.append("Generated %s (Europe/Istanbul) by flow_report.py. Issue cards only; pull requests are not counted."
           % NOW.strftime("%d %b %Y %H:%M"))
out.append("Cycle time = first entry into In Progress -> last entry into Done (GitHub status history), in days.")
out.append("")
out.append("## WIP per snapshot")
out.append("")
out.append("| Snapshot | Ready | In Progress (limit 3) | Review (limit 2) | WIP | Done | Breach |")
out.append("|---|---|---|---|---|---|---|")
for name, c in wip_rows:
    breach = []
    if c["In Progress"] > 3:
        breach.append("In Progress")
    if c["Review"] > 2:
        breach.append("Review")
    out.append("| %s | %d | %d | %d | %d | %d | %s |" % (name, c["Ready"], c["In Progress"], c["Review"],
               c["In Progress"] + c["Review"], c["Done"], ", ".join(breach) or "–"))
out.append("")
out.append("## Time over the WIP limits (status history)")
out.append("")
out.append("| Column | From | To | Duration | Peak |")
out.append("|---|---|---|---|---|")
for column, limit, start, end, peak in breaches:
    out.append("| %s | %s | %s | %s | %d / %d |" % (column, show(start), show(end), duration(end - start), peak, limit))
out.append("")
for column in ("In Progress", "Review"):
    total = sum((end - start for name, _, start, end, _ in breaches if name == column), timedelta())
    out.append("%s over its limit: %.1f of 168 h." % (column, total.total_seconds() / 3600))
out.append("")
out.append("## Throughput")
out.append("")
out.append("Items that entered Done between %s and %s: **%d**" % (WEEK_START, WEEK_END, throughput))
out.append("")
out.append("## Completed items and cycle time")
out.append("")
out.append("| Item | Issue | Entered In Progress | Entered Done | Cycle time (d) | Started field | Completed field |")
out.append("|---|---|---|---|---|---|---|")
for row in done_rows:
    out.append("| %s | #%d | %s | %s | %s | %s | %s |" % row)
out.append("")
if cycle_times:
    ordered = sorted(cycle_times)
    out.append("Measured cycle times: %d item(s), median **%.1f d**, min %s, max %.1f d, 85th percentile %.1f d (nearest rank)."
               % (len(ordered), statistics.median(ordered), duration(timedelta(days=ordered[0])), ordered[-1],
                  ordered[math.ceil(0.85 * len(ordered)) - 1]))
else:
    out.append("No item went through In Progress before Done, so no cycle time could be measured.")
out.append("")
out.append("## Merged pull requests: approval -> merge")
out.append("")
out.append("A = hours from the last approval to the merge. B = policy v1.1 section 7: hours from the later of the last approval")
out.append("and the green CI run of the merged commit. A commit pushed after the approval restarts CI, so B can be much shorter than A.")
out.append("")
out.append("| PR | Author | Opened | First review | Approved | Approved by | CI green | Merged | A (h) | B (h) |")
out.append("|---|---|---|---|---|---|---|---|---|---|")
for row in pr_rows:
    out.append("| #%d | %s | %s | %s | %s | %s | %s | %s | %s | %s |" % row)
out.append("")
if waits:
    out.append("n = %d. A: median **%.1f h**, max %.1f h. B: median **%.1f h**, max %.1f h."
               % (len(waits), statistics.median(raw_waits), max(raw_waits), statistics.median(waits), max(waits)))
out.append("Merged without another member's approval: %s."
           % (", ".join("#%d" % n for n in unapproved) or "none"))
out.append("")
in_week = [w for w in first_waits if w[2] >= WEEK_FROM]
if in_week:
    hours = [(done - opened).total_seconds() / 3600 for _, _, opened, done in in_week]
    out.append("## First review")
    out.append("")
    out.append("PR opened -> first submitted review, for PRs opened and merged in this week.")
    out.append("")
    out.append("n = %d, median **%.1f h**, max %.1f h. More than 24 h: %s."
               % (len(in_week), statistics.median(hours), max(hours),
                  ", ".join("#%d" % w[0] for w, h in zip(in_week, hours) if h > 24) or "none"))
    out.append("Merged this week but opened earlier: %s."
               % (", ".join("#%d (%s)" % (w[0], show(w[2])) for w in first_waits if w[2] < WEEK_FROM) or "none"))
    for name in sorted({w[1] for w in first_waits}):
        own = [w for w in first_waits if w[1] == name]
        most = max(sum(1 for o in own if o[2] <= w[2] < o[3]) for w in own)
        out.append("Most PRs of %s waiting for a first review at the same time: %d." % (name, most))
    out.append("")
out.append("## Work item age (unfinished items, at the last snapshot of the week)")
out.append("")
out.append("| Item | Issue | Column | Start | Age (d) |")
out.append("|---|---|---|---|---|")
for row in age_rows:
    out.append("| %s | #%d | %s | %s | %s |" % row)
out.append("")
out.append("## Data quality")
out.append("")
out.extend("- " + q for q in quality) if quality else out.append("- No problems found.")
report = "\n".join(out) + "\n"

print(report)
target = os.path.join(HERE, "week-%s-metrics.md" % WEEK_START)
with open(target, "w", encoding="utf-8") as f:
    f.write(report)
print("Saved to " + target)
target = os.path.join(HERE, "status-history-week-%s.txt" % WEEK_START)
with open(target, "w", encoding="utf-8") as f:
    f.write("Status changes %s to %s (Europe/Istanbul), from the GitHub issue timeline\n" % (WEEK_START, WEEK_END))
    for when, number, status in sorted((t, n, st) for n, h in history.items() for t, st in h if t >= WEEK_FROM):
        f.write("%s  #%d  %s\n" % (when.strftime("%Y-%m-%d %H:%M:%S"), number, status))
print("Saved to " + target)
