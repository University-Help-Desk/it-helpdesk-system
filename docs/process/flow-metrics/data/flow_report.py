#!/usr/bin/env python3
"""Weekly flow metrics for the IT Help Desk board (issue cards only).

Reads the board snapshots (board-*.json) in the same folder and the
status history that GitHub records for every issue. Prints a Markdown
report and saves it as week-<start>-metrics.md next to the snapshots.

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


def ts(text):
    return datetime.fromisoformat(text.replace("Z", "+00:00")).astimezone(TZ)


def show(dt):
    return dt.strftime("%d %b %H:%M") if dt else "–"


def days(delta):
    return round(delta.total_seconds() / 86400, 1)


def bl(title):
    return title[1:title.index("]")] if title.startswith("[") and "]" in title else title[:20]


# 1. Snapshots: WIP over time (issues only)
snapshots = sorted(glob.glob(os.path.join(HERE, "board-*.json")))
if not snapshots:
    sys.exit("No board-*.json snapshots found in " + HERE)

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
        history[node["number"]] = sorted((ts(e["createdAt"]), e["status"]) for e in events)
    if not issues["pageInfo"]["hasNextPage"]:
        break
    cursor = issues["pageInfo"]["endCursor"]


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
        if in_progress and done_at:
            cycle = days(done_at - in_progress)
            cycle_times.append(cycle)
            cycle_text = str(cycle)
        elif review and done_at:
            cycle_text = "n/a (skipped In Progress; Review->Done %s d)" % days(done_at - review)
        else:
            cycle_text = "n/a"
        if done_at and WEEK_START <= done_at.date() <= WEEK_END:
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
                         (str(days(NOW - start)) + note) if start else "n/a"))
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
out.append("## Work item age (unfinished items)")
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
