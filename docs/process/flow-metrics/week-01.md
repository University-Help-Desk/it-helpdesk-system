# Flow report – week 01 (2026-12-07 to 2026-12-13)

| | |
|---|---|
| Work item | #79 |
| Prepared by | Turhan Gündüzoğlu (board and flow metrics owner) |
| Data | 8 board snapshots (9–13 Dec), GitHub status history of every issue, merged-PR list; see `data/` |
| Method | Issue cards only (pull requests are not counted). Numbers produced by `data/flow_report.py`; the generated output is `data/week-2026-12-07-metrics.md`. |
| Note | The project started on 8 Dec; snapshots start on 9 Dec 16:11. |

## Summary (template)

- **WIP at snapshot (13 Dec 19:17):** In Progress 2 / 3, Review 3 / 2, blocked 0
- **Throughput:** 7 items reached Done (BL-61, BL-22, BL-45, BL-03, BL-04, BL-05, BL-14)
- **Cycle time (In Progress → Done):** measurable for 2 of 7 items: BL-03 1.5 d, BL-04 2.7 d, median 2.1 d. The other 5 items never entered In Progress (see process deviations).
- **Ageing items:** an 85th-percentile threshold is not meaningful with two measured cycle times. Oldest unfinished item: BL-44, 2.2 d in In Progress.
- **WIP limit breaches and reasons:** Review was over its limit in 7 of 8 snapshots (from 9 Dec 16:16 onward, peak 4 / 2). In Progress was never over its limit. Reasons below.
- **PRs merged without another member's approval (DEC-003):** none. All 8 merged PRs (#67–#74) were approved before merge.
- **Process deviations:** 7 cards skipped In Progress; Started/Completed fields missing or entered a day early; one automation bounce; one merge out of the agreed order; new work pulled while Review was over its limit; gaps between manual snapshots.
- **Bottleneck observed:** Review – first waiting for review, then waiting for merge after approval (37–41 h).
- **Action decided:** three policy changes and automated snapshots, proposed in Kanban policy v1.1 (see "Actions").

## 1. WIP per snapshot

| Snapshot (Europe/Istanbul) | Ready | In Progress (limit 3) | Review (limit 2) | WIP | Done | Breach |
|---|---|---|---|---|---|---|
| 09 Dec 16:11 | 0 | 0 | 1 | 1 | 0 | – |
| 09 Dec 18:11 | 14 | 0 | 3 | 3 | 0 | Review |
| 10 Dec 13:12 | 10 | 2 | 4 | 6 | 1 | Review |
| 10 Dec 13:19 | 15 | 2 | 3 | 5 | 2 | Review |
| 10 Dec 23:33 | 15 | 0 | 4 | 4 | 3 | Review |
| 11 Dec 22:55 | 14 | 2 | 3 | 5 | 4 | Review |
| 12 Dec 13:34 | 13 | 1 | 3 | 4 | 7 | Review |
| 13 Dec 19:17 | 12 | 2 | 3 | 5 | 7 | Review |

Ready was empty on 9 Dec 16:11 because the board had just been set up; this week's items were moved to Ready at 16:48.

## 2. Completed items and cycle time

| Item | Issue | Entered In Progress | Entered Done | Cycle time (d) | Note |
|---|---|---|---|---|---|
| BL-03 | #3 | 09 Dec 20:53 | 11 Dec 08:05 | 1.5 | |
| BL-04 | #4 | 09 Dec 20:53 | 12 Dec 13:30 | 2.7 | |
| BL-05 | #5 | – | 12 Dec 12:34 | n/a | Review → Done 2.1 d |
| BL-14 | #14 | – | 12 Dec 12:31 | n/a | Review → Done 2.1 d |
| BL-61 | #55 | – | 10 Dec 11:00 | n/a | Review → Done 1.8 d |
| BL-22 | #22 | – | 10 Dec 13:16 | n/a | Review → Done 0.9 d; automation bounce, see 4.3 |
| BL-45 | #44 | – | 10 Dec 14:20 | n/a | Review → Done 0.9 d |

Cycle time is taken from GitHub's status history, not from the Started / Completed fields, because the fields were missing or did not match the history (section 4.2).

## 3. Unfinished items (age on 13 Dec 19:17)

| Item | Issue | Column | Since | Age (d) | Waiting for |
|---|---|---|---|---|---|
| BL-44 | #49 | In Progress | 11 Dec 14:00 | 2.2 | author (Cem) |
| BL-02 | #2 | Review | In Progress 11 Dec 20:35, PR #78 12 Dec 13:30 | 1.9 | review (Rıdvan) |
| BL-08 | #8 | Review | 12 Dec 12:40 | 1.3 | author fixes after changes requested (PR #76) |
| BL-18 | #18 | Review | 12 Dec 12:43 | 1.3 | author fixes after changes requested (PR #77); merge after #76 |
| BL-07 | #7 | In Progress | 12 Dec 13:37 | 1.2 | author (Ahmet) |

## 4. Process deviations

### 4.1 Cards that skipped In Progress
7 cards went to Review without ever entering In Progress:

| Item | Path | Cause |
|---|---|---|
| BL-61 | Backlog → Review | Card not pulled when work started; moved to Review by automation on 8 Dec when PR #67 was opened |
| BL-22, BL-45 | Backlog → Review | Card not pulled when work started on 9 Dec (first commits of PRs #68, #69); moved to Review by hand on 9 Dec |
| BL-05, BL-14 | Ready → Review | Card not pulled when work started; moved by automation when the PR was linked |
| BL-08, BL-18 | → Review | Same as above (PRs #76, #77 opened 12 Dec) |

Effect: their cycle time cannot be measured with our definition. The policy already says a card enters In Progress with Started set and a branch created; the rule was known but not applied.

### 4.2 Started / Completed fields
- Missing: BL-05, BL-14 (Started and Completed), BL-08, BL-18 (Started).
- Entered one day early: BL-03 Completed 10 Dec (Done 11 Dec), BL-04 Completed 11 Dec (Done 12 Dec).

### 4.3 Automation bounce (defect candidate)
On 10 Dec 11:00:42 the merge of PR #68 moved BL-22 to Done; 6 s later the project automation moved it back to Review. Cause not confirmed; likely the "PR linked" workflow firing after the merge. Fixed by hand at 13:16. To be recorded in the defect log (#63).

### 4.4 Merge order
PR #70 (BL-05) was merged at 12 Dec 12:33, 57 min before PR #74 (BL-04), although its section 8 refers to ELI-01 IDs added by #74. No lasting effect.

### 4.5 New work pulled while Review was over its limit
BL-44 (11 Dec 14:00), BL-02 (11 Dec 20:35) and BL-07 (12 Dec 13:37) entered In Progress while Review was at 3 / 2 or 4 / 2. This follows the written policy (the Ready exit criterion only checks In Progress < 3), so it is a **policy gap**, not a rule break. The policy also asks for a comment on the item when a limit is breached; this was recorded in the flow log, not on the items.

### 4.6 Snapshot gaps
Snapshots are taken by hand. Gaps: 10 Dec 23:33 → 11 Dec 22:55 and 11 Dec 22:55 → 12 Dec 13:34. Changes inside the gaps were recovered from GitHub's status history, not from memory.

## 5. Bottleneck: Review

| Evidence | Value |
|---|---|
| Snapshots with Review over its limit | 7 of 8 |
| Approval → merge, PR #71 | 10 Dec 19:28 → 12 Dec 12:31 (~41 h) |
| Approval → merge, PR #70 | 10 Dec 23:33 → 12 Dec 12:33 (~37 h) |
| Review requested → first review, PR #74 | 10 Dec 15:25 → no review within 24 h; merged 12 Dec 13:30 |
| 11 Dec 22:55 | all three Review items waited for the same member (RISK-08) |

The Review column hides two different waits: **waiting for review** and **waiting for merge after approval**. Most of this week's Review time was the second kind.

## 6. Actions

### Done this week
| Change | Trigger | Evidence |
|---|---|---|
| CI keeps every run and runs on every branch push | Review of PR #69: RED runs could be cancelled or never run | PR #69, commit `bcc1be6` |
| Pull requests no longer added as board cards; "process deviations" line added to this template | Observation on 10 Dec: PR cards inflated Backlog/Done counts, cards skipped In Progress | Board auto-add workflow filter changed from `is:issue,pr` to `is:issue` on 10 Dec (board settings); template lines in PR #72 |

### Proposed for Kanban policy v1.1 (to be agreed by all members)
| # | Change | Measured next week by |
|---|---|---|
| A1 | When Review is at or over its limit, do not pull new work; review or merge first | Number of pulls while Review is over the limit |
| A2 | The author merges within 24 h of approval and green CI; otherwise the reviewer merges and writes the reason in the PR | Approval → merge time |
| A3 | Reminder of the existing rule: move the card to In Progress and set Started before creating the branch | Share of Done items with a measurable cycle time |
| A4 | Automate board snapshots (scheduled GitHub Actions job). The default GITHUB_TOKEN cannot read an org Project, so a separate token is stored as a repo secret; to be done together with #49 | Snapshot gaps |

A1–A3 will be proposed in a PR updating `docs/process/kanban-policy.md` and tracked under process improvements (#64).
