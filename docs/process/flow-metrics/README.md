# Flow Metrics

One file per week: `week-NN.md`. Weeks 01 and 02 use the board's Started/Completed fields; since week 03 the finished
items and the cycle times come from the status history of GitHub.
Only issues are board cards; pull requests are not added, so throughput counts each item once.

Template:

```
# Flow report – week NN (YYYY-MM-DD to YYYY-MM-DD)
- WIP at snapshot: In Progress n / 3, Review n / 2, blocked n
- Throughput: n items reached Done
- Cycle time (Started → Completed): per item, median
- Approval → merge time: median, longest (Kanban policy v1.1 §7)
- Ageing items (older than 85th percentile): …
- WIP limit breaches and reasons: …
- PRs merged without another member's approval (team policy check, DEC-003): …
- Process deviations (cards that skipped a column, dates entered afterwards from commit/merge records): …
- Bottleneck observed + evidence: …
- Action decided (link to improvement issue): …
```
