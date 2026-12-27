# DT-01 – SLA Decision Table (priority × deadline state × ticket state × actor → action)

| | |
|---|---|
| ID | DT-01 |
| Work item | #9 (BL-09) · course ID CC-15 |
| Author | Turhan Gündüzoğlu |
| Version / status | 1.1 – Approved (`CHG-01` #115 / #32 updates `R6` and `Apply escalation` from Baseline v1.0) |
| Sources | FS-02 (deadline and overdue, #8), FS-01 (transitions T-01 … T-09, #8), ELI-01 F-04, F-05, F-06, F-13; requirements catalog SR-04, SR-13, SR-14 (#7) |

FS-02 defines how deadlines are calculated. DT-01 defines **what happens** for every combination of priority,
deadline state, ticket state and actor. Part A covers the system's evaluation of a deadline; part B covers
manual actions by a person. Every combination is covered by exactly one rule; `any` merges rows.
Assumptions continue the numbering of FS-01 and FS-02 (A-17 onwards).

## 1. Conditions and actions

| Condition | Values |
|---|---|
| C1 Priority | `Unset`; `Low` / `Medium` / `High`; `Critical` (with or without `campusWideOutage`) |
| C2 Deadline state (of one deadline that is not met) | before 80 % of the target; from 80 % up to and including the deadline; after the deadline (FS-02 §4, A-16) |
| C3 Ticket status | **running**: `Open`, `Assigned`, `In Progress`; **paused**: `Waiting for Requester`; **finished**: `Resolved`, `Closed`, `Cancelled` |
| C4 Actor | system (SLA evaluation); IT Technician or IT Manager (**authorised**); Requester (**not authorised**) |

| Action | Meaning |
|---|---|
| No action | Nothing changes; the state is shown as it is |
| Show warning | SLA state `Warning`; in-app warning to the assignee, or to the IT Manager if there is no assignee (FS-02 A-15) |
| Mark overdue | SLA state `Overdue`; red on the manager dashboard, counted as overdue, in-app alert to the IT Manager; assignee and status unchanged (F-13) |
| Accept and recalculate | The change is saved; each unmet deadline is recalculated from its original clock start. A deadline that is already met keeps its recorded result (FS-02 R-05, R-07, R-08) |
| Reject | Nothing is saved; an error with one reason code is returned |
| Apply escalation | **Active from v1.1 (`CHG-01`, #115 / #32, `CF-01`):** on SLA breach of a running ticket (`Open`, `Assigned`, `In Progress`), raise priority by 1 level (`Low → Medium`, `Medium → High`, `High → Critical`; `Critical` stays `Critical`) at most once per ticket (recalculated deadlines under `FS-02 R-07` do not trigger a second auto-escalation) and record a `SYSTEM` audit entry (`SR-09`). `High → Critical` keeps `campusWideOutage = false`. Finished (`R1`) and paused (`R2`) tickets never escalate |

## 2. Part A – system evaluation of a deadline (C4 = system)

Rules are listed so that each combination matches exactly one rule.

| Rule | C1 Priority | C2 Deadline state | C3 Ticket status | Action | Source | Planned test |
|---|---|---|---|---|---|---|
| R1 | any | any | finished | No action; the deadline keeps `Met` or `Breached` from the stop time. Finished work is never overdue | FS-02 R-05 | TC-DT-01: `SlaStateTest` (#31) |
| R2 | any | any | paused | No action; state frozen while waiting for the requester. Only a manual change in part B (R7, R10, R11) can change the state during the pause | FS-02 R-04, F-08 | TC-DT-02: `SlaPauseTest`, `DashboardCountsTest` (#122) |
| R3 | `Unset` | – (no deadline yet) | running | No action; state `Not started`, shown as untriaged | FS-02 R-06, F-05 | TC-DT-03: `SlaStateTest` (#31) |
| R4 | `Low` / `Medium` / `High` / `Critical` | before 80 % | running | No action; state `On track` | FS-02 §4 | TC-DT-04: `SlaStateTest` (#31) |
| R5 | `Low` / `Medium` / `High` / `Critical` | from 80 % up to and including the deadline | running | Show warning | FS-02 §4, A-15, A-16 | TC-DT-05, TC-DT-06: `SlaStateTest` (#31) |
| R6 | `Low` / `Medium` / `High` / `Critical` | after the deadline | running | Mark overdue + Apply escalation (`CHG-01` #115 / #32: +1 priority level at most once per ticket, `SYSTEM` audit entry, `campusWideOutage` stays `false` on `High → Critical`; `Critical` unchanged) | FS-02 §4, F-13; CHG-01 (#115, CF-01) | TC-DT-07: `ResponseDeadlineTest`, `SlaStateTest` (#31 v1.0), `TicketEscalationTest` (#32 v1.1); AT-03 (#39) |

In Part A, priority determines the target/deadline (FS-02 §2) and, under `R6` v1.1 (`CHG-01`), whether `Apply escalation` can step up one level (`Low`/`Medium`/`High` step up once; `Critical` stays `Critical`).
A `Critical` ticket with `campusWideOutage` follows the same rules, with the deadline counted in calendar time.

Coverage: a finished ticket is covered by R1, a paused ticket by R2, and a running ticket with priority
`Unset` by R3 (it has no deadline yet, so C2 does not apply). For a running ticket with a set priority, R4, R5
or R6 applies depending on the deadline state. Each combination therefore matches exactly one rule.

## 3. Part B – manual actions (C4 = a person)

| Rule | Action requested | C1 Priority (before the change) | C3 Ticket status | C4 Actor | Action | Source | Planned test |
|---|---|---|---|---|---|---|---|
| R7 | Set or change priority (except the case in R10) | any | running or paused | authorised | Accept and recalculate; the SLA state follows the new deadline (can go from `Overdue` back to `On track`). While paused, the new target is evaluated using only the active time accrued before the pause, and the ticket stays paused *(A-19)* | FS-02 R-04, R-06, R-07; SR-04 | `TicketPriorityAndClassificationTest` (#24); TC-DT-17: `SlaStateTest` (#31) for SLA recalculation of a running ticket; `SlaPauseTest` (#122) for a paused ticket |
| R8 | Set or change priority | any | any | not authorised | Reject (`E-02` in domain / HTTP 403 in web); ticket unchanged | SR-04, C-05 | `TicketPriorityAndClassificationTest` (#24); web auth (#25) |
| R9 | Set or change priority | any | finished | authorised | Reject (`E-01`); ticket unchanged *(A-18)* | A-18 | `TicketPriorityAndClassificationTest` (#24) |
| R10 | Lower priority from `Critical` to another value | `Critical` with `campusWideOutage` | running or paused | authorised | Accept; `campusWideOutage` is cleared automatically, then recalculate *(A-17)* | A-17; PR #84 review note | `TicketPriorityAndClassificationTest` (#24); TC-DT-12: `SlaStateTest` (#31) for SLA recalculation |
| R11 | Set or clear `campusWideOutage` | `Critical` | running or paused | authorised | Accept and recalculate | FS-02 R-08 | `TicketPriorityAndClassificationTest` (#24); TC-DT-13: `SlaStateTest` (#31) for SLA recalculation |
| R12 | Set `campusWideOutage` | not `Critical` | running or paused | authorised | Reject, E-07 | FS-02 E-07 | `TicketPriorityAndClassificationTest` (#24) |
| R13 | Clear `campusWideOutage` | not `Critical` (the flag is already off, see A-17) | running or paused | authorised | Accept; nothing changes (no recalculation, no audit entry) | A-17 | `TicketPriorityAndClassificationTest` (#24) |
| R14 | Set or clear `campusWideOutage` | any | finished | authorised | Reject (`E-01`); ticket unchanged *(A-18)* | A-18 | `TicketPriorityAndClassificationTest` (#24) |
| R15 | Set or clear `campusWideOutage` | any | any | not authorised | Reject, E-08 | FS-02 E-08 | `TicketPriorityAndClassificationTest` (#24) |

A priority value outside `Low` / `Medium` / `High` / `Critical` (including setting it back to `Unset`) is rejected
with E-09 before any rule in part B is applied (FS-02 E-09). Manual escalation by an IT Manager after a ticket is overdue
is a normal priority change or reassignment (R7, #25); automatic +1 priority escalation on SLA breach is governed by Part A `R6` v1.1 (`CHG-01`, #32).

## 4. Assumptions and open points (to confirm with the client)

| ID | Assumption | Source / open question |
|---|---|---|
| A-17 | When a `Critical` ticket with `campusWideOutage` is lowered to another priority, the flag is cleared automatically, because 24/7 counting applies only to Critical tickets. | Ahmet's review note on PR #84; not stated in ELI-01. Question for the client (validation review #11) |
| A-18 | Priority and `campusWideOutage` cannot be changed on a finished ticket (`Resolved`, `Closed`, `Cancelled`); a reopened ticket (T-08) can be changed again. | Not stated in ELI-01; keeps `Met`/`Breached` results stable |
| A-19 | An authorised actor may change the priority while the ticket is `Waiting for Requester`. The ticket stays paused; the new target is evaluated with the active time accrued before the pause, and the paused time is still not counted. | Not stated; follows FS-02 R-04 and R-07 |
| A-20 | Reclassifying a ticket's `category` or `requestType` (`UR-02`) follows the same actor and status rules as priority changes: only active `IT Technician` and `IT Manager` actors may reclassify (`E-02` otherwise), and finished tickets (`Resolved`, `Closed`, `Cancelled`) are locked (`E-01`). | Not stated in ELI-01; mirrors SR-04 / A-18. Open assumption to confirm with the client |

## 5. Traceability

| Rules | Requirement | Specification | Planned tests |
|---|---|---|---|
| R1–R6 | SR-13, SR-14 | FS-02 §3–§4 | TDD-04 (#31); AT-03 (#39) for R6 |
| R7, R9 | SR-04 | FS-02 R-06, R-07 | classification and priority rule (#24) |
| R8 | SR-04, SR-16 | – | authorization (#25) |
| R10–R15 | SR-13 | FS-02 R-08, E-07, E-08 | TDD-04 (#31) |

Test IDs `TC-DT-01` … `TC-DT-18` are planned names; the "Planned test" column is updated with the real test
class and method when the tests are written.
