# Kanban Policy

| | |
|---|---|
| Version | 1.1 – agreed by all four members in PR #90; effective from its merge on 2026-12-19 (see section 10) |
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
| **Ready** | Definition of Ready met | A member pulls it **and** In Progress < 3 **and** Review is not over its limit (section 4) |
| **In Progress** | Assignee set; **Started** date set; branch created | Implementation and tests done; PR opened with template filled |
| **Review** | PR open and linked, CI running, reviewer (≠ author) requested. If Review is already at its limit, the PR may still be opened for work in progress, with the breach comment of section 4 | Comments resolved, approval by another member, CI green → merged |
| **Done** | Definition of Done met; **Completed** date set; issue closed | Terminal. Not reopened silently – create a defect or change request instead |

Board automation: new items → Backlog; PR linked to issue → Review; PR merged / item closed → Done;
item set to Done → issue closed; reopened → Backlog.

**Card discipline (v1.1).**
- Move the card to **In Progress and set Started before creating the branch** or the first commit.
  A card that reaches Review without ever being in In Progress has no measurable cycle time and is
  recorded as a process deviation in the weekly flow report.
- Set **Completed only when the card is in Done**, with the date it reached Done.
- A PR that delivers only part of an item says `Refs #N` instead of `Closes #N`. After that PR is merged,
  the author moves the card from Review back to **In Progress** (the remaining part is still in work).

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

**Review comes first (v1.1).**
- When Review is **at** its limit (2/2), members look at the waiting reviews before starting anything new.
- Opening a PR for work that is already in progress is still allowed. If this takes Review **over** its
  limit (e.g. 3/2), the breach comment above (reason and plan) is written on the item.
- While Review is **over** its limit, no new item is pulled from Ready into In Progress. Members review,
  merge or help unblock instead, until Review is back at or below its limit.

## 5. Blocked work

1. Add the `blocked` label. The item stays in its column; its age keeps running.
2. Comment: reason, blocker owner, next action, date.
3. Discuss at every coordination check; escalate external blockers (client, instructor) within one working day.
4. When unblocked: comment with the date and remove the label.

## 6. Pull request and review policy

See [CONTRIBUTING.md](../../CONTRIBUTING.md) §5–6. Every normal feature or bug-fix PR is reviewed by
another member before merge; review comments address behavior, requirements, tests and maintainability.

**Merge after approval (v1.1).** Once a PR is approved and CI is green, the author merges it within
**24 hours**, counted from the later of the two events (approval or green CI). If the author has not merged by then, the reviewer may merge it (merge commit, DEC-004)
and writes the reason in the PR.

## 7. Flow measures

| Measure | Definition | Source |
|---|---|---|
| WIP | Items in In Progress + Review at snapshot time; blocked items shown separately | Board |
| Throughput | Items reaching Done per calendar week | Completed field |
| Cycle time | **Completed − Started**: from first entry into In Progress until entry into Done, in calendar days | Started / Completed fields |
| Work item age | Today − Started for unfinished items; flag items older than the 85th-percentile cycle time | Started field |
| Approval → merge time | Time from the later of the approving review and the green CI run to the merge of a PR, in hours | PR timeline |
| Bottleneck | A column or policy where items repeatedly wait or accumulate, with evidence and the action taken | Weekly report |

Weekly reports are stored in [flow-metrics/](flow-metrics/).

## 8. Cadence

- **Coordination check** on each working day when schedules permit (15 min): blockers, WIP, ageing items.
- **Weekly flow and improvement discussion**: WIP, throughput, cycle time, ageing items, one bottleneck,
  improvement actions. Notes in [meetings/](meetings/).
- **Course checkpoints** are milestones CP1–CP6 – evidence checkpoints, not Sprints.

## 9. Responsibilities

Ownership is not a silo: every member contributes requirements, automated tests, implementation and
reviews, and owns at least one documented TDD cycle.

| Role | Member | GitHub | Primary ownership | TDD cycle |
|---|---|---|---|---|
| Member A | Ahmet Murat Akarsu | `AhmetMAkarsu` | Client contact, elicitation, user requirements, acceptance criteria, change log | TDD-01 |
| Member B | Cem Ayyıldız | `CemAyyildiz` | Repository, CI, Docker, build/run documentation, integration | TDD-02 |
| Member C | Rıdvan Şevki Karslı | `ridvanKarsli` | SRS, UML, domain model, architecture decisions | TDD-03 |
| Member D | Turhan Gündüzoğlu | `GunduzogluTurhan` | Board, flow metrics, defect log, process improvements | TDD-04 |

TDD-05 is done in a pair and both contributions are recorded.

### 9.1 Review rotation

The PR author requests the reviewer given by the table for the period in which the PR is opened.
Over periods 1–3 every member reviews every other member once, so knowledge spreads and no one
becomes a permanent review bottleneck.

| Period | Ahmet's PRs → | Cem's PRs → | Rıdvan's PRs → | Turhan's PRs → |
|---|---|---|---|---|
| P1 · 9–13 Dec (CP1–CP2) | Rıdvan | Ahmet | Turhan | Cem |
| P2 · 14–19 Dec (CP3) | Turhan | Rıdvan | Cem | Ahmet |
| P3 · 20–25 Dec (CP4) | Cem | Turhan | Ahmet | Rıdvan |
| P4 · 26–29 Dec (CP5) | Rıdvan | Ahmet | Turhan | Cem |
| P5 · 30 Dec–1 Jan (CP6) | Turhan | Rıdvan | Cem | Ahmet |

Rules:
- **Response time:** the reviewer starts the review within 24 hours. If they cannot, they say so in the
  PR and any other member who is not the author takes it over.
- **Paired work:** the member who did not take part in the pair reviews it (a third person).
- **Changes requested:** the author fixes and re-requests review from the same reviewer.
- **Review WIP limit 2** (section 4) applies: before starting new work, review what is waiting for you.
- PRs opened before this rotation was agreed (#67, #68, #69) keep their reviewers.

## 10. Agreement and change history

| Version | Date | Change | Agreed by |
|---|---|---|---|
| 1.0 | 2026-12-09 | Initial policy | Cem Ayyıldız (author), Ahmet Murat Akarsu (PR #67 comment, 2026-12-09), Rıdvan Şevki Karslı (PR #67 review, 2026-12-09); Turhan Gündüzoğlu (PR #90, 2026-12-17) |
| 1.1 | 2026-12-17 (proposed); effective from the merge of PR #90 on 2026-12-19 | PI-01 action, based on the week 01 flow report: stop starting while Review is over its limit (§2, §4); author merges within 24 h of approval, otherwise the reviewer (§6); card discipline for Started, Completed and partial PRs (§2); approval → merge time added to flow measures (§7). Review limit stays 2 (see PI-01). | Turhan Gündüzoğlu (author, PR #90, 2026-12-17), Cem Ayyıldız (PR #90 comment, 2026-12-18), Ahmet Murat Akarsu (PR #90 review, 2026-12-18), Rıdvan Şevki Karslı (PR #90 comment, 2026-12-19) |
