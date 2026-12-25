#!/usr/bin/env python3
"""Weekly flow metrics for the IT Help Desk board (issue cards only).

Reads the board snapshots (board-*.json) of the chosen week in the same folder,
the status history that GitHub records for every issue and the merged pull
requests. Prints a Markdown report and saves it as week-<start>-metrics.md next
to the snapshots; the status changes of the week go to status-history-week-<start>.txt.
Snapshots and events outside the week are ignored (since week 02, #94).

Usage:  python3 flow_report.py [week-start, default 2026-12-07]
"""
import glob
import json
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
pr_rows, waits, raw_waits, unapproved = [], [], [], []
for pr in sorted(json.loads(result.stdout), key=lambda p: p["mergedAt"]):
    merged = ts(pr["mergedAt"])
    if not WEEK_FROM <= merged < WEEK_TO:
        continue
    author = pr["author"]["login"]
    reviews = sorted((ts(r["submittedAt"]), r["state"], r["author"]["login"]) for r in pr["reviews"]
                     if r["author"] and r["author"]["login"] != author and r["submittedAt"]
                     and ts(r["submittedAt"]) <= merged)
    approvals = [r for r in reviews if r[1] == "APPROVED"]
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

    if status == "Done":
        done_at = last(hist, "Done")
        if not done_at or done_at < WEEK_FROM:
            continue  # finished in an earlier week
        if in_progress and done_at:
            cycle = days(done_at - in_progress)
            cycle_times.append(cycle)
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
        if not completed:
            quality.append("%s (#%d): Done but Completed field is empty" % (code, number))
        elif done_at and completed != done_at.date().isoformat():
            quality.append("%s (#%d): Completed field %s, GitHub Done %s"
                           % (code, number, completed, done_at.date().isoformat()))
    elif status in ("In Progress", "Review"):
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
    out.append("Measured cycle times: %d item(s), median **%s d**, min %s d, max %s d."
               % (len(cycle_times), statistics.median(cycle_times), min(cycle_times), max(cycle_times)))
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
