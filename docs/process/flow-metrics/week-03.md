# Flow report – week 03 (2026-12-21 to 2026-12-27)

| | |
|---|---|
| Work item | #141 |
| Prepared by | Turhan Gündüzoğlu (board and flow metrics owner) |
| Data | 13 board snapshots (21–27 Dec), GitHub status history of every issue, merged-PR list; see `data/` |
| Method | Issue cards only (pull requests are not counted). Numbers produced by `data/flow_report.py`, except the first-commit times (from Git); the generated output is `data/week-2026-12-21-metrics.md`, the status changes are in `data/status-history-week-2026-12-21.txt`. Durations are calculated from timestamps that include seconds. The tables show times to the minute, so subtracting the displayed times may give a result that differs by one minute. |
| Data cut | Finished items are counted from the status history from 21 Dec 00:00 to 28 Dec 00:00 (Europe/Istanbul). BL-42 (#36) reached Done at 22:25 on 27 Dec, after the last snapshot (21:27). It is therefore in the list of finished items and also in the snapshot of unfinished items (section 3). `flow_report.py` was corrected for this in #141; before, it counted only the last snapshot (36 items, 31 cycle times). |

This is the first full week under Kanban policy v1.1.

## Summary

- **WIP at snapshot (27 Dec 21:27):** In Progress 2 / 3, Review 2 / 2, blocked 0
- **Throughput:** 37 items reached Done (week 02: 12). Several of them were already finished work that waited for review, so this is not the speed of new work (section 2).
- **Cycle time (In Progress → Done):** measurable for 32 of 37 items (week 02: 9 of 12), median 0.5 d, min 7 min, max 12.1 d
- **Approval → merge time:** 39 merged PRs, median 0.2 h, longest 16.6 h (PR #130)
- **Ageing items:** none. The oldest unfinished item at the last snapshot was BL-42 (1.1 d); the 85th percentile of the measured cycle times is 5.9 d.
- **WIP limit breaches and reasons:** Review 41.8 of 168 hours, peak 8 / 2, of which 39 h 56 min in one breach on 22–23 Dec. In Progress once 4 / 3 for 16 minutes.
- **PRs merged without another member's approval (DEC-003):** none. All 39 merged PRs were approved before merge.
- **Process deviations:** nine cards entered Review without coming from In Progress, three cards skipped Ready, breach comments missing or late, one review outside the rotation.
- **Bottleneck observed:** Review on 22–23 Dec, caused by a batch of pull requests for one reviewer.
- **Action proposed:** at most two PRs of one author wait for a first review, and pull the card before the work starts (section 8).

## 1. WIP per snapshot

| Snapshot (Europe/Istanbul) | Ready | In Progress (limit 3) | Review (limit 2) | WIP | Done | Breach |
|---|---|---|---|---|---|---|
| 21 Dec 20:08 | 8 | 3 | 0 | 3 | 21 | – |
| 21 Dec 21:01 | 8 | 2 | 1 | 3 | 21 | – |
| 22 Dec 00:40 | 8 | 2 | 2 | 4 | 21 | – |
| 23 Dec 16:44 | 5 | 2 | 2 | 4 | 29 | – |
| 23 Dec 21:50 | 4 | 3 | 1 | 4 | 30 | – |
| 24 Dec 13:48 | 3 | 3 | 2 | 5 | 30 | – |
| 24 Dec 21:34 | 6 | 3 | 1 | 4 | 31 | – |
| 25 Dec 12:01 | 6 | 1 | 1 | 2 | 34 | – |
| 25 Dec 23:21 | 5 | 1 | 1 | 2 | 38 | – |
| 26 Dec 13:21 | 4 | 1 | 1 | 2 | 40 | – |
| 26 Dec 15:18 | 5 | 1 | 1 | 2 | 40 | – |
| 27 Dec 17:12 | 1 | 3 | 2 | 5 | 54 | – |
| 27 Dec 21:27 | 1 | 2 | 2 | 4 | 55 | – |

**The snapshots hide the largest breach.** No snapshot shows a breach, because none was taken between 22 Dec 00:40 and 23 Dec 16:44. The status history shows five:

| Review over its limit | Duration | Peak | Breach comment |
|---|---|---|---|
| 22 Dec 00:41 – 23 Dec 16:38 | 39 h 56 min | 8 / 2 | on #27, #25, #46, #40 and #1; the first one 17 h after the start; none on #26 |
| 25 Dec 12:40 – 13:04 | 23 min 9 s | 3 / 2 | none on #35 |
| 26 Dec 10:48 – 12:00 | 1 h 12 min | 3 / 2 | on #28 |
| 26 Dec 18:10 – 18:23 | 13 min | 3 / 2 | on #126 |
| 27 Dec 13:23 – 13:29 | 5 min 30 s | 3 / 2 | on #29 |

In Progress was at 4 / 3 on 23 Dec from 18:32 to 18:48: the card of BL-27 came back from Review after its first PR (`Refs`). Rıdvan recorded the breach on #27.

## 2. Completed items and cycle time

| Item | Issue | Entered In Progress | Entered Done | Cycle time (d) | Note |
|---|---|---|---|---|---|
| BL-17 | #17 | 15 Dec 19:42 | 21 Dec 19:32 | 6.0 | |
| BL-13 | #13 | 17 Dec 19:02 | 21 Dec 20:01 | 4.0 | |
| BL-20 | #20 | 19 Dec 19:12 | 22 Dec 00:45 | 2.2 | |
| BL-19 | #19 | – | 22 Dec 20:09 | n/a | Review → Done 0.8 d |
| BL-39 | #40 | – | 22 Dec 20:28 | n/a | Review → Done 0.8 d |
| BL-26 | #26 | – | 23 Dec 13:19 | n/a | Review → Done 1.5 d |
| BL-62 | #65 | – | 23 Dec 15:11 | n/a | Review → Done 1.0 d |
| BL-01 | #1 | 11 Dec 14:00 | 23 Dec 15:13 | 12.1 | includes time back in Ready |
| BL-47 | #46 | – | 23 Dec 15:49 | n/a | Review → Done 0.8 d |
| BL-06 | #6 | 11 Dec 14:00 | 23 Dec 16:34 | 12.1 | includes time back in Ready |
| BL-27 | #27 | 15 Dec 19:42 | 23 Dec 20:12 | 8.0 | delivered in three PRs |
| Flow report week 02 | #94 | 23 Dec 16:45 | 24 Dec 19:03 | 1.1 | |
| BL-25 | #25 | 23 Dec 15:51 | 25 Dec 01:01 | 1.4 | only the time after its first PR |
| BL-23 | #23 | 19 Dec 12:28 | 25 Dec 10:31 | 5.9 | blocked by BL-20 until 22 Dec 00:45 |
| BL-11 | #11 | 23 Dec 22:32 | 25 Dec 11:03 | 1.5 | |
| BL-50 | #48 | 25 Dec 12:17 | 25 Dec 12:23 | 0.0 | 6 min 44 s |
| BL-24 | #24 | 25 Dec 08:40 | 25 Dec 12:34 | 0.2 | |
| BL-35 | #35 | 25 Dec 11:10 | 25 Dec 13:04 | 0.1 | |
| CHG-01 | #115 | 25 Dec 12:25 | 25 Dec 13:10 | 0.0 | 45 min |
| BL-28 | #28 | 26 Dec 10:47 | 26 Dec 12:51 | 0.1 | |
| BL-30 | #30 | 26 Dec 12:56 | 26 Dec 13:17 | 0.0 | 21 min |
| BL-64 | #57 | 25 Dec 12:02 | 26 Dec 15:22 | 1.1 | |
| BL-31 | #31 | 25 Dec 13:32 | 26 Dec 16:50 | 1.1 | |
| BL-55 | #61 | 26 Dec 15:52 | 26 Dec 17:53 | 0.1 | |
| BL-59 | #63 | 26 Dec 15:23 | 26 Dec 18:23 | 0.1 | |
| Ticket service | #126 | 26 Dec 18:05 | 26 Dec 18:31 | 0.0 | 26 min |
| BL-21 | #21 | 26 Dec 16:41 | 26 Dec 18:56 | 0.1 | |
| BL-32 | #32 | 26 Dec 16:59 | 26 Dec 19:09 | 0.1 | |
| BL-33 | #33 | 26 Dec 16:59 | 26 Dec 19:19 | 0.1 | |
| BL-51 | #51 | 26 Dec 18:51 | 27 Dec 11:57 | 0.7 | |
| BL-25b | #108 | 27 Dec 11:58 | 27 Dec 12:58 | 0.0 | 1 h |
| BL-41 | #42 | 26 Dec 19:42 | 27 Dec 13:29 | 0.7 | |
| BL-37 | #38 | 27 Dec 13:04 | 27 Dec 13:33 | 0.0 | 29 min |
| BL-29 | #29 | 26 Dec 18:32 | 27 Dec 14:04 | 0.8 | |
| BL-46 | #45 | 27 Dec 13:43 | 27 Dec 14:51 | 0.0 | 1 h 8 min |
| Follow-up of #31 | #122 | 27 Dec 15:06 | 27 Dec 21:18 | 0.3 | |
| BL-42 | #36 | 26 Dec 19:56 | 27 Dec 22:25 | 1.1 | |

Cycle time is taken from GitHub's status history, as in weeks 01 and 02.

**How to read the numbers.**

- The median mixes two groups. The 22 items that were pulled from 25 Dec on have a median of 2.2 hours. The other ten measured items were pulled earlier and took between 1.1 and 12.1 days.
- **Very short times may not show the working time.** In four items the first commit is dated at most 75 seconds after the card was pulled: #48 (1 s), #30 (8 s), #28 (12 s) and #42 (75 s). These short intervals suggest that some work may have started before the cards moved. Commit timestamps alone cannot establish when work began.
- Throughput was high at the end of the week (25 Dec: 7, 26 Dec: 10, 27 Dec: 8). It also includes the PRs of 22 Dec that were opened together. A forecast from 37 items per week would be too optimistic.

## 3. Unfinished items (age on 27 Dec 21:27)

| Item | Issue | Column | Since | Age (d) | Waiting for |
|---|---|---|---|---|---|
| BL-42 | #36 | Review | In Progress 26 Dec 19:56 | 1.1 | author (approved 20:38; Done at 22:25) |
| BL-56 | #62 | Review | In Progress 27 Dec 14:01 | 0.3 | first review of PR #138; was blocked from 15:04 to 20:37 |
| BL-38 | #39 | In Progress | 27 Dec 14:39 | 0.3 | author (Ahmet) |
| BL-36 | #37 | In Progress | 27 Dec 17:03 | 0.2 | a free place in Review |

No item is older than the 85th percentile (5.9 d, nearest rank, n = 32).

## 4. Review and merge times

Of the 39 PRs merged this week, 37 were also opened this week. The other two, #87 (opened 16 Dec) and #92 (opened 19 Dec), are excluded from the first-review analysis.

**PR opened → first submitted review**, n = 37: median 0.8 h. Two waited more than 24 h (week 02: 4 of 13):

| PR | Item | PR opened | First submitted review | Wait (h) |
|---|---|---|---|---|
| #104 | BL-06 | 22 Dec 15:02 | 23 Dec 15:26 | 24.4 |
| #103 | BL-49 | 22 Dec 15:02 | 23 Dec 15:20 | 24.3 |

I was the reviewer of both. I had a course presentation on 23 Dec and started about 20 minutes too late.

| PRs opened | Number | Median wait (h) | Longest wait (h) |
|---|---|---|---|
| 21–23 Dec | 14 | 8.4 | 24.4 |
| 25–27 Dec | 23 | 0.3 | 17.3 (PR #131, opened 26 Dec 19:43) |

**Approval → merge**, 39 merged PRs:

| Measure | Median (h) | Longest (h) |
|---|---|---|
| Last approval → merge | 0.2 | 16.6 (PR #130) |
| Policy v1.1 §7: later of approval and green CI → merge | 0.0 | 16.3 (PR #99) |

All 39 PRs met the 24-hour merge requirement of policy v1.1 §7. The approvals are not spread evenly: Turhan 16, Cem 12, Ahmet 6, Rıdvan 5.

## 5. Process deviations

- **Review without coming from In Progress (nine cards):** #19, #40, #26, #65, #46 and #50 came from Backlog, #6, #25 and #1 from Ready. All of them on 22–23 Dec. #1 and #6 had been in In Progress earlier.
- **Skipped Ready:** #24, #35 and #48 went from Backlog to In Progress on 25 Dec.
- **Moved late:** PRs #100 and #101 (`Refs`) were opened on 22 Dec 00:44 and 00:45; their cards #25 and #46 moved to Review at 19:32, almost 19 hours later.
- **Breach comments:** none on #26 and #35; the comment on #40 was written 19 hours after the card moved.
- **Review rotation:** PR #96 was reviewed by Cem instead of Rıdvan (P3). I requested the wrong reviewer and documented it on the PR.
- **Dates:** seven missing Completed dates were added on 26 Dec during #61. In the last snapshot Started was empty on #39 and #62.

## 6. PI-01: weeks 01 to 03

| Measure | Week 01 | Week 02 before v1.1 | Week 02 after v1.1 | Week 03 |
|---|---|---|---|---|
| Snapshots with Review over its limit | 7 of 8 | 3 of 6 | 0 of 3 | 0 of 13 (misleading, see section 1) |
| Time with Review over its limit | not calculated | 109.5 of 132.3 h (83 %) | 5.7 of 35.7 h (16 %) | 41.8 of 168 h (25 %) |
| Items pulled into In Progress from Ready or Backlog while Review was over its limit | 3 | 4 of 6 | 0 of 3 | 0 of 28 |
| Longest last approval → merge | 41 h (#71) | 34.4 h (#86) | 0.4 h (#95), n = 2 | 16.6 h (#130), n = 39 |
| Done items with a measurable cycle time | 2 of 7 | 9 of 12 (whole week) | | 32 of 37 |

**What improved.** All 39 PRs merged in week 03 met the 24-hour merge requirement under policy v1.1 §7. The longest wait from the later of final approval and successful CI to merge was 16.3 hours (PR #99). No card was pulled into In Progress while Review was over its limit. Since 23 Dec 16:38, Review was over its limit for only 1.9 hours, always at 3 / 2.

**What did not work.** On 22–23 Dec, seven cards went from Backlog or Ready directly to Review while it was already over its limit. This is not counted as a pull, but it means that new work was finished outside the board and added to a full column. The zero in the third row therefore looks better than the reality of these two days. From 24 Dec on, every card entered Review from In Progress.

PI-01 is evaluated completely in #64.

## 7. Bottleneck: Review on 22–23 December

| Evidence | Value |
|---|---|
| Time over the limit in one breach | 39 h 56 min, peak 8 / 2 |
| PRs opened by one author within six minutes | 5 (#97–#101, 22 Dec 00:40–00:45), three more at 15:02 |
| PRs opened on 22 Dec for the same reviewer | 9 (#97–#104 and #106: Cem → Turhan by the P3 rotation) |
| PRs of this author waiting for a first review at the same time | at most 5 |
| First review of these nine PRs | median 7.1 h, longest 24.4 h |

The rotation gives all PRs of one member to one reviewer. If that member opens many PRs at once, one person has to review everything and the column fills up. By the same rotation, Ahmet had one PR to review in this time (#105) and Rıdvan had none. The breach ended when the PRs were reviewed one after the other on 23 Dec, not because the policy prevented it.

After that, no author had more than two PRs waiting for a first review at the same time. The next breaches lasted between 5 and 72 minutes.

## 8. Actions

### Result of the actions from week 02 (agreed on 24 Dec in PR #110)

| # | Action | Result |
|---|---|---|
| A5 | Check on each working day which PRs wait for a first review; remind after 20 h | I checked the board every day; the snapshots of 24, 25, 26 and 27 Dec and the flow log show this. None of the 23 PRs opened since then waited 20 h (longest 17.3 h), so no reminder was due. The improvement cannot be attributed to A5 alone, because fewer PRs also waited at the same time. |
| A6 | The author of a `Refs` PR moves the card by hand when opening the PR | PR #118 (`Refs #57`): card moved in the same minute. Before the action: #100 and #101, almost 19 hours. One case is not enough to judge it. |

### Proposed (to be agreed in the review of this report)

| # | Change | Measured by |
|---|---|---|
| A7 | Each author may have at most two PRs awaiting a first review. The team-wide Review limit remains two issue cards. At the author limit, pause new work and help clear pending reviews in line with the review rotation. A finished card that waits for a Review slot stays in In Progress and gets a comment that says so. | Highest number of PRs from a single author waiting for a first review at the same time (this week: 5), and number of finished cards waiting for a Review slot |
| A8 | The card is pulled before the work starts, not together with the first commit. | Items whose first commit occurs within two minutes after the card enters In Progress. These items are flagged for review before they are classified as late moves. Four items met this threshold in week 03. |
| A4 | Close A4 of week 01 without implementing automated snapshots. GitHub's status history provides the timestamps needed to measure WIP breaches between snapshots. | – |

The project ends on 1 Jan 2027, so the next period has only five days (28 Dec – 1 Jan). The result of A7 and A8 goes into the final report.
