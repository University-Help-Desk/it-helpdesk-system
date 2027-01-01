# Flow metrics – week 2026-12-28 to 2027-01-03

Generated 01 Jan 2027 14:21 (Europe/Istanbul) by flow_report.py. Issue cards only; pull requests are not counted.
Cycle time = first entry into In Progress -> last entry into Done (GitHub status history), in days.

## WIP per snapshot

| Snapshot | Ready | In Progress (limit 3) | Review (limit 2) | WIP | Done | Breach |
|---|---|---|---|---|---|---|
| 2026-12-28T1941 | 2 | 2 | 1 | 3 | 60 | – |
| 2026-12-29T0215 | 1 | 2 | 2 | 4 | 61 | – |
| 2026-12-30T0029 | 0 | 3 | 1 | 4 | 65 | – |
| 2026-12-30T1344 | 0 | 2 | 2 | 4 | 65 | – |
| 2026-12-30T1746 | 0 | 1 | 2 | 3 | 67 | – |
| 2026-12-30T2233 | 1 | 3 | 1 | 4 | 71 | – |
| 2026-12-31T1244 | 2 | 3 | 1 | 4 | 71 | – |
| 2027-01-01T1421 | 0 | 3 | 1 | 4 | 73 | – |

## Time over the WIP limits (status history)

| Column | From | To | Duration | Peak |
|---|---|---|---|---|
| In Progress | 30 Dec 22:35 | 31 Dec 11:40 | 13 h 04 min 55 s | 4 / 3 |
| Review | 28 Dec 20:11 | 29 Dec 02:15 | 6 h 03 min 32 s | 3 / 2 |
| Review | 29 Dec 19:12 | 29 Dec 19:30 | 0 h 17 min 53 s | 3 / 2 |
| Review | 30 Dec 19:58 | 30 Dec 20:01 | 0 h 02 min 44 s | 3 / 2 |
| Review | 30 Dec 21:12 | 30 Dec 21:16 | 0 h 03 min 29 s | 3 / 2 |
| Review | 30 Dec 22:00 | 30 Dec 22:00 | 0 h 00 min 23 s | 3 / 2 |

In Progress over its limit: 13.1 of 168 h.
Review over its limit: 6.5 of 168 h.

## Throughput

Items that entered Done between 2026-12-28 and 2027-01-03: **17**

## Completed items and cycle time

| Item | Issue | Entered In Progress | Entered Done | Cycle time (d) | Started field | Completed field |
|---|---|---|---|---|---|---|
| BL-34 | #34 | 28 Dec 19:45 | 29 Dec 18:42 | 1.0 | 2026-12-28 | 2026-12-29 |
| BL-36 | #37 | 27 Dec 17:03 | 28 Dec 14:35 | 0.9 | 2026-12-27 | 2026-12-28 |
| BL-38 | #39 | 27 Dec 14:39 | 28 Dec 18:16 | 1.2 | 2026-12-27 | 2026-12-28 |
| BL-40 | #41 | 29 Dec 19:11 | 29 Dec 23:57 | 0.2 | 2026-12-29 | 2026-12-29 |
| BL-43 | #43 | 30 Dec 19:04 | 30 Dec 22:14 | 0.1 | 2026-12-30 | 2026-12-30 |
| BL-48 | #47 | 27 Dec 23:16 | 30 Dec 19:52 | 2.9 | 2026-12-27 | 2026-12-30 |
| BL-49 | #50 | 23 Dec 16:38 | 31 Dec 17:18 | 8.0 | 2026-12-22 | 2026-12-31 |
| BL-52 | #52 | 30 Dec 00:06 | 30 Dec 15:28 | 0.6 | 2026-12-30 | 2026-12-30 |
| BL-53 | #53 | 30 Dec 18:48 | 30 Dec 21:56 | 0.1 | 2026-12-30 | 2026-12-30 |
| BL-54 | #54 | 28 Dec 19:54 | 29 Dec 23:53 | 1.2 | 2026-12-28 | 2026-12-29 |
| BL-63 | #56 | 28 Dec 16:15 | 29 Dec 02:15 | 0.4 | 2026-12-28 | 2026-12-29 |
| BL-60 | #64 | 28 Dec 15:16 | 31 Dec 13:03 | 2.9 | 2026-12-28 | 2026-12-31 |
| BL-56 | #62 | 27 Dec 14:01 | 28 Dec 14:16 | 1.0 | 2026-12-27 | 2026-12-28 |
| Follow-up #11 | #112 | 30 Dec 13:47 | 30 Dec 20:14 | 0.3 | 2026-12-30 | 2026-12-30 |
| Flow report – week 0 | #141 | 28 Dec 14:36 | 28 Dec 17:14 | 0.1 | 2026-12-28 | 2026-12-28 |
| Scheduled ticket aut | #144 | 29 Dec 04:48 | 29 Dec 19:30 | 0.6 | 2026-12-29 | 2026-12-29 |
| CHG-02: Allow HTTP 4 | #150 | 29 Dec 19:31 | 30 Dec 13:52 | 0.8 | 2026-12-29 | 2026-12-30 |

Measured cycle times: 17 item(s), median **0.8 d**, min 2 h 37 min 48 s, max 8.0 d, 85th percentile 2.9 d (nearest rank).

## Merged pull requests: approval -> merge

A = hours from the last approval to the merge. B = policy v1.1 section 7: hours from the later of the last approval
and the green CI run of the merged commit. A commit pushed after the approval restarts CI, so B can be much shorter than A.

| PR | Author | Opened | First review | Approved | Approved by | CI green | Merged | A (h) | B (h) |
|---|---|---|---|---|---|---|---|---|---|
| #138 | GunduzogluTurhan | 27 Dec 21:23 | 27 Dec 23:16 | 27 Dec 23:16 | CemAyyildiz | 28 Dec 14:13 | 28 Dec 14:16 | 15.0 | 0.1 |
| #140 | GunduzogluTurhan | 28 Dec 14:26 | 28 Dec 14:30 | 28 Dec 14:30 | CemAyyildiz | 28 Dec 14:29 | 28 Dec 14:34 | 0.1 | 0.1 |
| #142 | GunduzogluTurhan | 28 Dec 15:08 | 28 Dec 17:09 | 28 Dec 17:09 | CemAyyildiz | 28 Dec 16:15 | 28 Dec 17:14 | 0.1 | 0.1 |
| #143 | GunduzogluTurhan | 28 Dec 17:22 | 28 Dec 17:26 | 28 Dec 17:26 | CemAyyildiz | 28 Dec 17:26 | 28 Dec 17:28 | 0.0 | 0.0 |
| #139 | AhmetMAkarsu | 27 Dec 22:26 | 28 Dec 18:03 | 28 Dec 18:15 | ridvanKarsli | 28 Dec 18:14 | 28 Dec 18:15 | 0.0 | 0.0 |
| #145 | GunduzogluTurhan | 28 Dec 19:34 | 28 Dec 21:43 | 28 Dec 21:43 | CemAyyildiz | 29 Dec 02:14 | 29 Dec 02:14 | 4.5 | 0.0 |
| #146 | ridvanKarsli | 28 Dec 19:49 | 28 Dec 20:38 | 28 Dec 20:38 | GunduzogluTurhan | 29 Dec 18:42 | 29 Dec 18:42 | 22.1 | 0.0 |
| #148 | AhmetMAkarsu | 29 Dec 19:08 | 29 Dec 19:17 | 29 Dec 19:28 | ridvanKarsli | 29 Dec 19:24 | 29 Dec 19:30 | 0.0 | 0.0 |
| #147 | ridvanKarsli | 28 Dec 20:11 | 28 Dec 20:41 | 29 Dec 20:26 | GunduzogluTurhan | 29 Dec 23:53 | 29 Dec 23:53 | 3.5 | 0.0 |
| #149 | ridvanKarsli | 29 Dec 19:12 | 29 Dec 20:29 | 29 Dec 20:29 | GunduzogluTurhan | 29 Dec 23:57 | 29 Dec 23:57 | 3.5 | 0.0 |
| #151 | AhmetMAkarsu | 30 Dec 00:05 | 30 Dec 00:28 | 30 Dec 13:42 | GunduzogluTurhan | 30 Dec 13:25 | 30 Dec 13:52 | 0.2 | 0.2 |
| #153 | AhmetMAkarsu | 30 Dec 14:19 | 30 Dec 14:49 | 30 Dec 15:27 | GunduzogluTurhan | 30 Dec 15:07 | 30 Dec 15:28 | 0.0 | 0.0 |
| #152 | CemAyyildiz | 30 Dec 11:22 | 30 Dec 19:19 | 30 Dec 19:19 | ridvanKarsli | 30 Dec 19:27 | 30 Dec 19:27 | 0.1 | 0.0 |
| #155 | CemAyyildiz | 30 Dec 19:34 | 30 Dec 19:48 | 30 Dec 19:54 | ridvanKarsli | 30 Dec 20:00 | 30 Dec 20:00 | 0.1 | 0.0 |
| #154 | GunduzogluTurhan | 30 Dec 17:45 | 30 Dec 18:05 | 30 Dec 18:05 | AhmetMAkarsu | 30 Dec 20:13 | 30 Dec 20:14 | 2.1 | 0.0 |
| #156 | ridvanKarsli | 30 Dec 19:58 | 30 Dec 20:23 | 30 Dec 20:23 | CemAyyildiz | 30 Dec 20:19 | 30 Dec 21:11 | 0.8 | 0.8 |
| #158 | ridvanKarsli | 30 Dec 21:12 | 30 Dec 21:43 | 30 Dec 21:43 | CemAyyildiz | 30 Dec 21:15 | 30 Dec 21:50 | 0.1 | 0.1 |
| #157 | CemAyyildiz | 30 Dec 20:26 | 30 Dec 21:51 | 30 Dec 21:51 | ridvanKarsli | 30 Dec 21:51 | 30 Dec 21:56 | 0.1 | 0.1 |
| #160 | ridvanKarsli | 30 Dec 22:00 | 30 Dec 22:08 | 30 Dec 22:08 | CemAyyildiz | 30 Dec 22:03 | 30 Dec 22:14 | 0.1 | 0.1 |
| #159 | AhmetMAkarsu | 30 Dec 21:53 | 30 Dec 22:31 | 30 Dec 22:31 | GunduzogluTurhan | 30 Dec 22:24 | 30 Dec 22:33 | 0.0 | 0.0 |
| #162 | CemAyyildiz | 31 Dec 11:39 | 31 Dec 11:54 | 31 Dec 11:54 | ridvanKarsli | 31 Dec 11:42 | 31 Dec 11:55 | 0.0 | 0.0 |
| #163 | ridvanKarsli | 31 Dec 12:15 | 31 Dec 12:18 | 31 Dec 12:18 | CemAyyildiz | 31 Dec 12:18 | 31 Dec 12:54 | 0.6 | 0.6 |
| #164 | GunduzogluTurhan | 31 Dec 12:56 | 31 Dec 13:00 | 31 Dec 13:00 | AhmetMAkarsu | 31 Dec 13:00 | 31 Dec 13:03 | 0.0 | 0.0 |
| #161 | AhmetMAkarsu | 30 Dec 22:55 | 30 Dec 23:12 | 31 Dec 13:05 | GunduzogluTurhan | 31 Dec 13:04 | 31 Dec 13:07 | 0.0 | 0.0 |
| #166 | AhmetMAkarsu | 31 Dec 14:18 | 31 Dec 14:44 | 31 Dec 14:57 | GunduzogluTurhan | 31 Dec 14:55 | 31 Dec 14:59 | 0.0 | 0.0 |
| #165 | CemAyyildiz | 31 Dec 13:05 | 31 Dec 15:43 | 31 Dec 15:43 | ridvanKarsli | 31 Dec 13:08 | 31 Dec 16:23 | 0.7 | 0.7 |
| #167 | ridvanKarsli | 31 Dec 17:05 | 31 Dec 17:11 | 31 Dec 17:11 | CemAyyildiz | 31 Dec 17:08 | 31 Dec 17:16 | 0.1 | 0.1 |
| #168 | AhmetMAkarsu | 31 Dec 17:15 | 31 Dec 17:26 | 31 Dec 17:53 | GunduzogluTurhan | 31 Dec 17:39 | 31 Dec 17:54 | 0.0 | 0.0 |
| #169 | CemAyyildiz | 31 Dec 17:18 | 31 Dec 17:56 | 31 Dec 17:56 | ridvanKarsli | 31 Dec 17:21 | 31 Dec 18:26 | 0.5 | 0.5 |
| #170 | ridvanKarsli | 31 Dec 17:57 | 31 Dec 18:33 | 31 Dec 18:33 | CemAyyildiz | 31 Dec 18:01 | 31 Dec 18:54 | 0.4 | 0.4 |
| #171 | CemAyyildiz | 31 Dec 18:49 | 31 Dec 18:55 | 31 Dec 18:55 | ridvanKarsli | 31 Dec 21:15 | 31 Dec 21:15 | 2.3 | 0.0 |
| #173 | AhmetMAkarsu | 31 Dec 19:26 | 31 Dec 21:06 | 31 Dec 21:06 | GunduzogluTurhan | 31 Dec 19:29 | 31 Dec 22:24 | 1.3 | 1.3 |
| #172 | ridvanKarsli | 31 Dec 18:55 | 31 Dec 21:13 | 31 Dec 21:13 | CemAyyildiz | 31 Dec 22:29 | 31 Dec 22:30 | 1.3 | 0.0 |

n = 33. A: median **0.1 h**, max 22.1 h. B: median **0.0 h**, max 1.3 h.
Merged without another member's approval: none.

## First review

PR opened -> first submitted review, for PRs opened and merged in this week.

n = 31, median **0.4 h**, max 7.9 h. More than 24 h: none.
Merged this week but opened earlier: #138 (27 Dec 21:23), #139 (27 Dec 22:26).
Most PRs of AhmetMAkarsu waiting for a first review at the same time: 1.
Most PRs of CemAyyildiz waiting for a first review at the same time: 1.
Most PRs of GunduzogluTurhan waiting for a first review at the same time: 1.
Most PRs of ridvanKarsli waiting for a first review at the same time: 2.

## Work item age (unfinished items, at the last snapshot of the week)

| Item | Issue | Column | Start | Age (d) |
|---|---|---|---|---|
| BL-65 | #58 | In Progress | 30 Dec 19:55 | 1.8 |
| BL-66 | #59 | In Progress | 30 Dec 21:12 | 1.7 |
| BL-67 | #60 | In Progress | 31 Dec 13:05 | 1.1 |
| BL-68 | #66 | Review | 31 Dec 18:49 | 0.8 (skipped In Progress, age from Review) |

## Data quality

- No problems found.
