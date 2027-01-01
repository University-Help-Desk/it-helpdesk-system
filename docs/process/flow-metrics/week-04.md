# Flow report – week 04 (28 Dec 2026 to 1 Jan 2027)

| | |
|---|---|
| Period | 28 Dec, 00:00, to 1 Jan, 14:21 (110.4 hours); the project ends on 1 Jan |
| Sources | [Metrics](data/week-2026-12-28-metrics.md), [status history](data/status-history-week-2026-12-28.txt), eight board snapshots in [data](data/), [flow log](flow-log.md) |
| Prepared by | Turhan Gündüzoğlu |

The metrics file is generated for a full week. The percentages here use the 110.4 hours that had passed.

## Results

| Measure | Week 03 | Week 04 |
|---|---|---|
| Items done | 37 | 17 |
| Median cycle time | 0.5 d (n = 32) | 0.8 d (n = 17), longest 8.0 d (#50) |
| Time with Review over its limit | 41.8 of 168 h (25 %) | 6.5 of 110.4 h (6 %), five breaches, longest 6 h 4 min |
| Time with In Progress over its limit | 0.3 of 168 h | 13.2 of 110.4 h (12 %), two breaches, longest 13 h 5 min |
| Longest wait from the later of approval and green CI to the merge | 16.3 h | 1.3 h (33 merged PRs) |
| Merged PRs without approval of another member | 0 | 0 |
| Wait for the first review | median 0.8 h | median 0.4 h, longest 7.9 h (#152), n = 31 |

On 1 Jan at 14:21, 73 of 77 cards are done. Open are #58, #59, #60 and #66.

## Process deviations

- **Cards that skipped In Progress:** #60 (31 Dec, 11:40) and #66 (31 Dec, 18:49).
- **Cards moved late:** #59 was in In Progress for 26 seconds before its first PR. On 31 Dec, PR #172 for #59 and PR #173 for #58 were open while their cards were still in In Progress.
- **Missing snapshot:** there is none for the evening of 31 Dec. The status history covers the gap.
- **Script:** it misses one breach of In Progress (30 Dec, 19:28 to 19:34), because GitHub recorded two moves of #43 in the wrong order. The 13.2 hours include it.

## Bottleneck

Review was no longer the main bottleneck. In Progress was over its limit for longer than Review. Both breaches of In
Progress began when a card came back from Review after a partial PR (#47 and #58), at a time when the column was already full.

## Actions

| # | Result |
|---|---|
| A7 (proposed) | At most two PRs of one author waited for a first review at the same time (week 03: 5). Only Cem recorded an answer to the proposal, so this is an observation and not the effect of an agreed rule. |
| A8 (proposed) | Not reached: cards were still moved together with the first commit or the PR (#34, #41, #59). |

If the project continued, the next change would be to keep one place in In Progress free while a partial PR is in Review.
No new action is agreed, because the project ends today.
