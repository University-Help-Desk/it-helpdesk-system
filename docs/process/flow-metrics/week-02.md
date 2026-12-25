# Flow report – week 02 (2026-12-14 to 2026-12-20)

| | |
|---|---|
| Work item | #94 |
| Prepared by | Turhan Gündüzoğlu (board and flow metrics owner) |
| Data | 9 board snapshots (14–20 Dec), GitHub status history of every issue, merged-PR list; see `data/` |
| Method | Issue cards only (pull requests are not counted). Numbers produced by `data/flow_report.py`; the generated output is `data/week-2026-12-14-metrics.md`, the status changes are in `data/status-history-week-2026-12-14.txt`. |
| Note | Kanban policy v1.1 took effect on 19 Dec 12:20 (merge of PR #90). Data before that time is "before" data for PI-01, data after it is "after" data. |

## Summary (template)

- **WIP at snapshot (20 Dec 13:37):** In Progress 3 / 3, Review 2 / 2, blocked 1 (BL-23)
- **Throughput:** 12 items reached Done (week 01: 7)
- **Cycle time (In Progress → Done):** measurable for 9 of 12 items (week 01: 2 of 7), median 1.8 d, min 0.2 d, max 4.3 d
- **Approval → merge time:** 15 merged PRs, median 0.6 h, longest 34.4 h (PR #86). See section 4 for the policy definition.
- **Ageing items:** BL-17 and BL-27 (4.7 d each) are older than the 85th percentile of the measured cycle times (4.2 d)
- **WIP limit breaches and reasons:** Review was over its limit in 3 of 9 snapshots (week 01: 7 of 8). The status history shows more: 115 of 168 hours, peak 5 / 2 on 19 Dec 10:22. In Progress was never over its limit.
- **PRs merged without another member's approval (DEC-003):** none. All 15 merged PRs were approved before merge.
- **Process deviations:** two cards skipped In Progress; two cards pulled after the work had started; missing Started/Completed dates; breach comments missing on some items; cards of `Refs` PRs not moved by the automation.
- **Bottleneck observed:** Review, this week mainly the wait for the first submitted review: 4 of 13 PRs waited longer than 24 h.
- **Action proposed:** a check on each working day of PRs that wait for a first review, with a reminder after 20 h (see "Actions").

## 1. WIP per snapshot

| Snapshot (Europe/Istanbul) | Ready | In Progress (limit 3) | Review (limit 2) | WIP | Done | Breach | Policy |
|---|---|---|---|---|---|---|---|
| 14 Dec 21:06 | 12 | 2 | 4 | 6 | 7 | Review | v1.0 |
| 15 Dec 19:10 | 11 | 1 | 3 | 4 | 11 | Review | v1.0 |
| 16 Dec 21:09 | 10 | 1 | 2 | 3 | 16 | – | v1.0 |
| 16 Dec 21:11 | 10 | 1 | 2 | 3 | 16 | – | v1.0 |
| 17 Dec 18:56 | 10 | 1 | 2 | 3 | 16 | – | v1.0 |
| 18 Dec 23:33 | 9 | 1 | 4 | 5 | 16 | Review | v1.0 |
| 19 Dec 12:59 | 8 | 2 | 2 | 4 | 18 | – | v1.1 |
| 19 Dec 19:11 | 9 | 2 | 2 | 4 | 19 | – | v1.1 |
| 20 Dec 13:37 | 8 | 3 | 2 | 5 | 19 | – | v1.1 |

The two snapshots of 16 Dec are two minutes apart and show the same board.

**Snapshots miss short breaches.** After v1.1 no snapshot is over the limit, but the status history shows Review at 3 / 2 and 4 / 2 on 19 Dec between 13:22 and 19:05. The time over the limit in section 6 is therefore calculated from the status history.

## 2. Completed items and cycle time

| Item | Issue | Entered In Progress | Entered Done | Cycle time (d) | Note |
|---|---|---|---|---|---|
| BL-02 | #2 | 11 Dec 20:35 | 15 Dec 15:18 | 3.8 | Completed field empty |
| Flow report week 01 | #79 | 13 Dec 19:21 | 15 Dec 15:31 | 1.8 | |
| BL-18 | #18 | – | 15 Dec 17:58 | n/a | Review → Done 3.2 d; skipped In Progress in week 01 |
| BL-44 | #49 | 11 Dec 14:00 | 15 Dec 18:31 | 4.2 | |
| BL-08 | #8 | 15 Dec 19:12 | 16 Dec 19:41 | 1.0 | Second part (FS-02) only, see below |
| BL-15 | #15 | – | 16 Dec 19:50 | n/a | Review → Done 1.1 d |
| BL-16 | #16 | – | 16 Dec 19:52 | n/a | Review → Done 1.1 d |
| BL-07 | #7 | 12 Dec 13:37 | 16 Dec 20:07 | 4.3 | |
| BL-10 | #10 | 16 Dec 05:49 | 16 Dec 21:08 | 0.6 | |
| BL-12 | #12 | 16 Dec 20:03 | 19 Dec 12:11 | 2.7 | |
| Kanban policy v1.1 | #89 | 17 Dec 19:00 | 19 Dec 12:20 | 1.7 | |
| BL-09 | #9 | 19 Dec 13:06 | 19 Dec 19:05 | 0.2 | |

Cycle time is taken from GitHub's status history, as in week 01.

BL-08 was delivered in two PRs. The first part (FS-01, PR #76) went to Review on 12 Dec without entering In Progress, so 1.0 d covers only the second part. Without BL-08 the median of the other eight items is 2.3 d.

## 3. Unfinished items (age on 20 Dec 13:37)

| Item | Issue | Column | Since | Age (d) | Waiting for |
|---|---|---|---|---|---|
| BL-17 | #17 | Review | In Progress 15 Dec 19:42 | 4.7 | re-review of PR #87 (requested 19 Dec 10:29) |
| BL-27 | #27 | In Progress | 15 Dec 19:42 | 4.7 | author (second part after PR #86) |
| BL-13 | #13 | Review | In Progress 17 Dec 19:02 | 2.8 | first review of PR #92 (requested 19 Dec 10:22) |
| BL-23 | #23 | In Progress | 19 Dec 12:28 | 1.0 | blocked by BL-20 since 19 Dec 18:59 |
| BL-20 | #20 | In Progress | 19 Dec 19:12 | 0.8 | author (Turhan) |

The 85th percentile of the nine measured cycle times is 4.2 d (nearest rank). With nine values this is only a rough threshold.

## 4. Review and merge times

**Request → first submitted review**, 13 PRs opened this week: median 6.5 h. Policy §9.1 asks the reviewer to *start* within 24 h. GitHub records only when a review is submitted, so these times show the submission and not the start. For four PRs the first review was submitted more than 24 h after the request:

| PR | Item | Review requested | First submitted review | Wait (h) |
|---|---|---|---|---|
| #92 | BL-13 | 19 Dec 10:22 | 20 Dec 23:34 | 37.2 |
| #86 | BL-27 | 16 Dec 19:48 | 18 Dec 00:06 | 28.3 |
| #87 | BL-17 | 16 Dec 19:53 | 18 Dec 00:06 | 28.2 |
| #90 | Policy v1.1 | 17 Dec 19:27 | 18 Dec 19:39 | 24.2 |

**Approval → merge**, 15 merged PRs:

| Measure | Median (h) | Longest (h) |
|---|---|---|
| Last approval → merge | 0.6 | 34.4 (PR #86) |
| Policy v1.1 §7: later of approval and green CI → merge | 0.0 | 21.4 (PR #78) |

The policy measure hides part of the wait. PR #86 was approved on 18 Dec 00:06 with two required AI-log fixes; the fixes were pushed on 19 Dec 10:28 and the PR was merged at 10:32. The new CI run restarted the clock, so the policy measure is 0.0 h although the PR stood approved for 34.4 h. Both values are reported from now on.

## 5. Process deviations

- **Skipped In Progress:** BL-15 (from Backlog) and BL-16 (from Ready) went to Review when PRs #82 and #83 were linked on 15 Dec.
- **Pulled after the work had started:** BL-23 entered In Progress on 19 Dec 12:28, 11 minutes after PR #93 was opened. BL-27 entered on 15 Dec 19:42, but the first commits of PR #86 are from 14 Dec.
- **Started / Completed fields** (snapshot of 20 Dec): Started missing on BL-15, BL-16 and BL-18; Completed missing on BL-18 and BL-02. Completed of BL-07 was set while the card was still in Review.
- **Breach comments:** written on BL-08, #89 and BL-09. My flow log notes them as missing on BL-44, BL-17 and BL-27; the PR descriptions of #86 and #87 mention the breach.
- **`Refs` PRs:** the automation moves a card to Review only for closing keywords. The card of BL-23 (PR #93, `Refs #23`) was moved by hand on 19 Dec 18:40, more than six hours after the PR was opened.
- **Review rotation:** on 20 Dec I took over the review of #87. The reason I gave in the PR was based on a misread P3 rotation: in P3 I review Cem's PRs and Rıdvan reviews mine. The take-over itself is allowed after 24 h, because the re-review had been requested on 19 Dec 10:29.
- **Week 02 report timing.** I moved #94 to Ready on 19 Dec, with the plan to start writing after the end of the week (20 Dec). On 21 Dec I worked on BL-20: PR #96 was approved on 21 Dec 23:34 and merged on 22 Dec 00:45. Review was over its limit from 22 Dec 00:41 to 23 Dec 16:38, so no new item could be pulled under v1.1. I moved #94 to In Progress on 23 Dec 16:45. The policy sets no due date for the weekly report.

## 6. PI-01: before and after policy v1.1

| Measure | Week 01 | Week 02 before v1.1 (to 19 Dec 12:20) | Week 02 after v1.1 |
|---|---|---|---|
| Snapshots with Review over its limit | 7 of 8 | 3 of 6 | 0 of 3 |
| Time with Review over its limit (status history) | not calculated | 109.5 of 132.3 h (83 %) | 5.7 of 35.7 h (16 %) |
| Items pulled from Ready while Review was over its limit | 3 | 4 of 6 | 0 of 3 |
| Longest last approval → merge | 41 h (#71) | 34.4 h (#86) | 0.4 h (#95), n = 2 |

**First reading, not a result.** The "after" period is only 36 hours, all of it on a weekend, with two merged PRs. Week 03 will give the first full week. It already contains a long breach (22–23 Dec), which has to be reported there.

## 7. Bottleneck: Review

| Evidence | Value |
|---|---|
| Time with Review over its limit | 115 of 168 h (69 %), peak 5 / 2 |
| PRs waiting longer than 24 h for the first submitted review | 4 of 13 |
| Of these, waiting for the same reviewer | 3 (#86, #87, #92), RISK-08 |
| Oldest item in Review at the last snapshot (20 Dec 13:37) | BL-17, 4.7 d |

In week 01 most of the Review time was the wait for the merge after approval. This week the wait for the first submitted review was the larger problem. The take-over rule in §9.1 exists, but nobody took over #86 or #87 before their first review: I missed the check I had planned for 17 Dec 21:00. My take-over of #87 on 20 Dec was for the re-review.

## 8. Actions

### Done this week
| Change | Trigger | Evidence |
|---|---|---|
| Kanban policy v1.1 (PI-01): no pull while Review is over its limit, merge within 24 hours of the later of the last approval and a passing CI run, card discipline | Week 01 report, actions A1–A3 | PR #90, agreed by all four members |
| `flow_report.py` calculates one chosen week and lists review and merge times per PR | The week 01 version mixed all snapshots and had no PR data | `data/flow_report.py` in the PR of this report |

### Proposed (to be agreed in the review of this report)
| # | Change | Measured next week by |
|---|---|---|
| A5 | Each working day the board owner (Turhan) checks which PRs have waited more than 20 h for a first review and reminds the reviewer. If the review has not started within 24 h, another member can take it over under §9.1. | PRs whose first review was submitted more than 24 h after the request (this week: 4 of 13) |
| A6 | The author of a `Refs` PR moves the card to Review by hand when opening the PR. Example: PR #93 was opened on 19 Dec 12:17, but the card of BL-23 was moved at 18:40, 6 h 23 min later. | Time between opening the PR and moving the card |

A4 of week 01 (automated snapshots) is still open. The after-measure of PI-01 is tracked in #64.
