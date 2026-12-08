# Kanban Policy

| | |
|---|---|
| Version | 1.0 – **proposed**, to be agreed by all four members (record agreement below) |
| Board | [IT Help Desk - Development Board](https://github.com/orgs/University-Help-Desk/projects/1) |
| Method | Kanban (no Sprints, no velocity) |

## 1. Workflow boundaries and work items

- **Workflow starts** when a work item enters **Ready** (committed to be worked on).
  Backlog is an unordered-to-ordered option pool, not committed work.
- **Workflow ends** when the item enters **Done** (Definition of Done met, merged, issue closed).
- **A work item** is one GitHub issue delivering a reviewable, verifiable outcome (a rule, a document
  section, a pipeline step) that 1–2 people can finish in **≤ 3 working days** (Size S or M).
  Size L must be split before Ready; the parent keeps the original goal.
- Recurring activities (weekly flow report, improvement discussion, client session) get **one issue per
  occurrence** so cycle time stays meaningful.

## 2. Columns, entry and exit criteria

| Column | Entry criteria | Exit criteria |
|---|---|---|
| **Backlog** | Captured with title, short description and area label | Prioritized, understood, meets the Definition of Ready |
| **Ready** | Definition of Ready met | A member pulls it **and** In Progress < 3 |
| **In Progress** | Assignee set; **Started** date set; branch created | Implementation and tests done; PR opened with template filled |
| **Review** | PR open and linked, CI running, reviewer (≠ author) requested; Review < 2 | Comments resolved, approval by another member, CI green → merged |
| **Done** | Definition of Done met; **Completed** date set; issue closed | Terminal. Not reopened silently – create a defect or change request instead |

Board automation: new items → Backlog; PR linked to issue → Review; PR merged / item closed → Done;
item set to Done → issue closed; reopened → Backlog.

## 3. Definition of Ready

- Linked requirement or course ID.
- Acceptance criteria written (expected outcome and state changes).
- Priority and Size (S or M) set.
- Dependencies done or explicitly accepted.
- Intended owner known.
- For business rules: open questions answered by the client or logged as assumptions.

## 4. WIP limits

| Column | Limit | Policy |
|---|---|---|
| In Progress | **3** | Finish or unblock before starting new work |
| Review | **2** | Reviewing is everyone's job; do not let PRs queue |
| Backlog / Ready / Done | none | Keep Ready small and prioritized |

GitHub Projects column limits are **visual only**: the column shows `count / limit` and highlights a
breach but does not block moves. A breach therefore requires a comment on the item (reason and plan)
and is reviewed at the next weekly flow discussion.
**Expedite exception:** a defect that breaks `main` or blocks a checkpoint demo may exceed a limit by one,
labelled `expedite`.

## 5. Blocked work

1. Add the `blocked` label. The item stays in its column; its age keeps running.
2. Comment: reason, blocker owner, next action, date.
3. Discuss at every coordination check; escalate external blockers (client, instructor) within one working day.
4. When unblocked: comment with the date and remove the label.

## 6. Pull request and review policy

See [CONTRIBUTING.md](../../CONTRIBUTING.md) §5–6. Every normal feature or bug-fix PR is reviewed by
another member before merge; review comments address behavior, requirements, tests and maintainability.

## 7. Flow measures

| Measure | Definition | Source |
|---|---|---|
| WIP | Items in In Progress + Review at snapshot time; blocked items shown separately | Board |
| Throughput | Items reaching Done per calendar week | Completed field |
| Cycle time | **Completed − Started**: from first entry into In Progress until entry into Done, in calendar days | Started / Completed fields |
| Work item age | Today − Started for unfinished items; flag items older than the 85th-percentile cycle time | Started field |
| Bottleneck | A column or policy where items repeatedly wait or accumulate, with evidence and the action taken | Weekly report |

Weekly reports are stored in [flow-metrics/](flow-metrics/).

## 8. Cadence

- **Coordination check** on each working day when schedules permit (15 min): blockers, WIP, ageing items.
- **Weekly flow and improvement discussion**: WIP, throughput, cycle time, ageing items, one bottleneck,
  improvement actions. Notes in [meetings/](meetings/).
- **Course checkpoints** are milestones CP1–CP6 – evidence checkpoints, not Sprints.

## 9. Responsibilities

Primary ownership areas and review rotation are assigned once member identities are confirmed
(decision D11). Ownership is not a silo: every member contributes requirements, automated tests,
implementation and reviews, and owns at least one documented TDD cycle.

| Role | Member | Primary ownership |
|---|---|---|
| Member A | _TBD_ | Client contact, elicitation, user requirements, acceptance criteria, change log |
| Member B | _TBD_ | Repository, CI, Docker, build/run documentation, integration |
| Member C | _TBD_ | SRS, UML, domain model, architecture decisions |
| Member D | _TBD_ | Board, flow metrics, defect log, process improvements |

## 10. Agreement and change history

| Version | Date | Change | Agreed by |
|---|---|---|---|
| 1.0 | _pending_ | Initial policy | _all four members to confirm_ |
