# Flow metrics – week 2026-12-14 to 2026-12-20

Generated 23 Dec 2026 21:55 (Europe/Istanbul) by flow_report.py. Issue cards only; pull requests are not counted.
Cycle time = first entry into In Progress -> last entry into Done (GitHub status history), in days.

## WIP per snapshot

| Snapshot | Ready | In Progress (limit 3) | Review (limit 2) | WIP | Done | Breach |
|---|---|---|---|---|---|---|
| 2026-12-14T2106 | 12 | 2 | 4 | 6 | 7 | Review |
| 2026-12-15T1910 | 11 | 1 | 3 | 4 | 11 | Review |
| 2026-12-16T2109 | 10 | 1 | 2 | 3 | 16 | – |
| 2026-12-16T2111 | 10 | 1 | 2 | 3 | 16 | – |
| 2026-12-17T1856 | 10 | 1 | 2 | 3 | 16 | – |
| 2026-12-18T2333 | 9 | 1 | 4 | 5 | 16 | Review |
| 2026-12-19T1259 | 8 | 2 | 2 | 4 | 18 | – |
| 2026-12-19T1911 | 9 | 2 | 2 | 4 | 19 | – |
| 2026-12-20T1337 | 8 | 3 | 2 | 5 | 19 | – |

## Throughput

Items that entered Done between 2026-12-14 and 2026-12-20: **12**

## Completed items and cycle time

| Item | Issue | Entered In Progress | Entered Done | Cycle time (d) | Started field | Completed field |
|---|---|---|---|---|---|---|
| BL-07 | #7 | 12 Dec 13:37 | 16 Dec 20:07 | 4.3 | 2026-12-12 | 2026-12-16 |
| BL-08 | #8 | 15 Dec 19:12 | 16 Dec 19:41 | 1.0 | 2026-12-15 | 2026-12-16 |
| BL-10 | #10 | 16 Dec 05:49 | 16 Dec 21:08 | 0.6 | 2026-12-16 | 2026-12-16 |
| BL-12 | #12 | 16 Dec 20:03 | 19 Dec 12:11 | 2.7 | 2026-12-16 | 2026-12-19 |
| BL-15 | #15 | – | 16 Dec 19:50 | n/a (skipped In Progress; Review->Done 1.1 d) | – | 2026-12-16 |
| BL-16 | #16 | – | 16 Dec 19:52 | n/a (skipped In Progress; Review->Done 1.1 d) | – | 2026-12-16 |
| BL-18 | #18 | – | 15 Dec 17:58 | n/a (skipped In Progress; Review->Done 3.2 d) | – | – |
| BL-09 | #9 | 19 Dec 13:06 | 19 Dec 19:05 | 0.2 | 2026-12-19 | 2026-12-19 |
| BL-44 | #49 | 11 Dec 14:00 | 15 Dec 18:31 | 4.2 | 2026-12-11 | 2026-12-15 |
| BL-02 | #2 | 11 Dec 20:35 | 15 Dec 15:18 | 3.8 | 2026-12-11 | – |
| Flow report – week 0 | #79 | 13 Dec 19:21 | 15 Dec 15:31 | 1.8 | 2026-12-13 | 2026-12-15 |
| Kanban policy v1.1 – | #89 | 17 Dec 19:00 | 19 Dec 12:20 | 1.7 | 2026-12-17 | 2026-12-19 |

Measured cycle times: 9 item(s), median **1.8 d**, min 0.2 d, max 4.3 d.

## Merged pull requests: approval -> merge

A = hours from the last approval to the merge. B = policy v1.1 section 7: hours from the later of the last approval
and the green CI run of the merged commit. A commit pushed after the approval restarts CI, so B can be much shorter than A.

| PR | Author | Opened | First review | Approved | Approved by | CI green | Merged | A (h) | B (h) |
|---|---|---|---|---|---|---|---|---|---|
| #78 | AhmetMAkarsu | 12 Dec 13:30 | 14 Dec 17:56 | 14 Dec 17:56 | ridvanKarsli | 12 Dec 16:22 | 15 Dec 15:18 | 21.4 | 21.4 |
| #80 | GunduzogluTurhan | 13 Dec 20:14 | 14 Dec 09:14 | 15 Dec 15:10 | CemAyyildiz | 15 Dec 15:29 | 15 Dec 15:31 | 0.3 | 0.0 |
| #76 | ridvanKarsli | 12 Dec 12:40 | 12 Dec 14:09 | 14 Dec 20:52 | GunduzogluTurhan | 14 Dec 17:52 | 15 Dec 17:54 | 21.0 | 21.0 |
| #77 | ridvanKarsli | 12 Dec 12:43 | 12 Dec 14:24 | 14 Dec 20:55 | GunduzogluTurhan | 15 Dec 17:58 | 15 Dec 17:58 | 21.1 | 0.0 |
| #81 | CemAyyildiz | 15 Dec 15:34 | 15 Dec 17:56 | 15 Dec 17:56 | ridvanKarsli | 15 Dec 15:35 | 15 Dec 18:31 | 0.6 | 0.6 |
| #84 | GunduzogluTurhan | 15 Dec 19:34 | 16 Dec 05:23 | 16 Dec 05:23 | AhmetMAkarsu | 15 Dec 19:34 | 16 Dec 19:41 | 14.3 | 14.3 |
| #82 | ridvanKarsli | 15 Dec 17:59 | 15 Dec 18:23 | 16 Dec 19:47 | CemAyyildiz | 16 Dec 19:48 | 16 Dec 19:50 | 0.0 | 0.0 |
| #83 | ridvanKarsli | 15 Dec 17:59 | 15 Dec 18:23 | 16 Dec 19:47 | CemAyyildiz | 16 Dec 19:52 | 16 Dec 19:52 | 0.1 | 0.0 |
| #85 | AhmetMAkarsu | 16 Dec 05:24 | 16 Dec 19:52 | 16 Dec 20:04 | GunduzogluTurhan | 16 Dec 19:58 | 16 Dec 20:07 | 0.0 | 0.0 |
| #88 | AhmetMAkarsu | 16 Dec 20:04 | 16 Dec 20:38 | 16 Dec 21:06 | GunduzogluTurhan | 16 Dec 20:45 | 16 Dec 21:08 | 0.0 | 0.0 |
| #86 | ridvanKarsli | 16 Dec 19:47 | 18 Dec 00:06 | 18 Dec 00:06 | CemAyyildiz | 19 Dec 10:32 | 19 Dec 10:32 | 34.4 | 0.0 |
| #91 | AhmetMAkarsu | 18 Dec 19:40 | 18 Dec 23:38 | 18 Dec 23:38 | GunduzogluTurhan | 18 Dec 19:41 | 19 Dec 12:11 | 12.6 | 12.6 |
| #90 | GunduzogluTurhan | 17 Dec 19:27 | 18 Dec 19:39 | 18 Dec 19:39 | AhmetMAkarsu | 19 Dec 12:16 | 19 Dec 12:20 | 16.7 | 0.1 |
| #93 | AhmetMAkarsu | 19 Dec 12:17 | 19 Dec 18:46 | 19 Dec 18:53 | GunduzogluTurhan | 19 Dec 18:49 | 19 Dec 18:54 | 0.0 | 0.0 |
| #95 | GunduzogluTurhan | 19 Dec 13:22 | 19 Dec 18:42 | 19 Dec 18:42 | AhmetMAkarsu | 19 Dec 19:04 | 19 Dec 19:05 | 0.4 | 0.0 |

n = 15. A: median **0.6 h**, max 34.4 h. B: median **0.0 h**, max 21.4 h.
Merged without another member's approval: none.

## Work item age (unfinished items, at the last snapshot of the week)

| Item | Issue | Column | Start | Age (d) |
|---|---|---|---|---|
| BL-13 | #13 | Review | 17 Dec 19:02 | 2.8 |
| BL-17 | #17 | Review | 15 Dec 19:42 | 4.7 |
| BL-23 | #23 | In Progress | 19 Dec 12:28 | 1.0 |
| BL-27 | #27 | In Progress | 15 Dec 19:42 | 4.7 |
| BL-20 | #20 | In Progress | 19 Dec 19:12 | 0.8 |

## Data quality

- BL-15 (#15): Done but Started field is empty
- BL-16 (#16): Done but Started field is empty
- BL-18 (#18): Done but Started field is empty
- BL-18 (#18): Done but Completed field is empty
- BL-02 (#2): Done but Completed field is empty
