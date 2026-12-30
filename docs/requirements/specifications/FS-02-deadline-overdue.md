# FS-02 – Response/Resolution Deadline and Overdue Detection (form-based specification)

| | |
|---|---|
| ID | FS-02 |
| Work item | #8 (BL-08) |
| Author | Turhan Gündüzoğlu |
| Version / status | 1.0 – Approved with Baseline v1.0 on 2026-12-23 ([REV-01](../reviews/REV-01.md), [REV-02](../reviews/REV-02.md), #11); the effects of `Overdue` updated by `CHG-01` (#115 / #32) |
| Sources | ELI-01 (interview, 9 Dec 2026): Q-04, Q-05, Q-10, F-06, F-07, F-08, F-13, UQ-06; FS-01 (transition IDs T-01 … T-09) |
| Related IDs (from #8) | CC-14; SR-05, SR-08, SR-09, SR-11, SR-13 (candidates until baseline v1.0) |

FS-01 says which transitions pause, resume or stop the SLA clock. FS-02 says how the deadlines are calculated from that and what "overdue" means. Assumptions continue the numbering of FS-01 (A-07 onwards) so that every assumption ID is unique across both specifications.

## 1. Specification

| Field | Content |
|---|---|
| Function | `evaluateSla(ticket, now)` – calculate the response and resolution deadlines of a ticket and its SLA state at time `now` |
| Description | For a ticket with a priority, calculates the response deadline and the resolution deadline from the clock start, counting only business time (or calendar time for a Critical campus-wide outage) and leaving out the time spent in `Waiting for Requester`. Compares each deadline with `now` and returns its SLA state. |
| Inputs | Ticket: `submittedAt`, `priority`, `campusWideOutage` flag, status history (time of every transition T-01 … T-09); `now` from the injected clock; business calendar (working hours, public holidays) |
| Source | Ticket store and audit history (FS-01); clock and business calendar are injected (AS-04) |
| Outputs | `responseDeadline`, `resolutionDeadline`; for each deadline one state: `Not started` (priority unset), `On track`, `Warning`, `Overdue`, `Met`, `Breached`; or an error with a reason code (section 5) |
| Destination | Ticket views, manager dashboard (overdue count and red highlight, F-13, F-15), in-app warning to the assignee |
| Action | Rules R-01 … R-10 in section 3, in that order |
| Requires | SLA targets (section 2); working hours Mon–Fri 08:30–17:30, time zone Europe/Istanbul; list of public holidays; transition times from FS-01 |
| Pre-condition | The ticket exists. For deadlines to be calculated, its priority is not `Unset`. |
| Post-condition (success) | Deadlines and states are returned; the ticket's status and priority are not changed. When a state changes (e.g. `On track` → `Warning` → `Overdue`), one audit entry is written. |
| Post-condition (failure) | Nothing is changed; an error with one reason code is returned. |
| Side effects | `Warning`: in-app warning to the assignee. `Overdue`: ticket highlighted in red on the manager dashboard, counted as overdue, in-app alert to the IT Manager; from `SR-14` v1.1 (`CHG-01`, #115 / #32), running overdue tickets also auto-escalate priority by +1 level at most once per ticket (`High → Critical` keeps `campusWideOutage = false`, `SYSTEM` audit entry). Assignee is never changed automatically (F-13). |

## 2. SLA targets

| Priority | Response target | Resolution target | Counted in |
|---|---|---|---|
| Critical | 15 min | 2 h | business time; calendar time (24/7) if `campusWideOutage` is set |
| High | 1 h | 4 h | business time |
| Medium | 4 h | 2 business days = 18 business hours *(A-07)* | business time |
| Low | 1 business day = 9 business hours *(A-07)* | 5 business days = 45 business hours *(A-07)* | business time |
| Unset | – | – | no deadline (R-06) |

Source: ELI-01 Q-04 / F-06.

## 3. Calculation rules

| ID | Rule | Source |
|---|---|---|
| R-01 | **Business time** is Monday–Friday 08:30–17:30 (Europe/Istanbul), except public holidays. 08:30 belongs to business time, 17:30 does not *(A-08)*. | F-06, A-08, A-13 |
| R-02 | **Clock start** is `submittedAt` if it falls in business time; otherwise the start of the next business period. For a Critical ticket with `campusWideOutage`, the clock start is always `submittedAt`. | F-07 |
| R-03 | **Deadline** = clock start + target, counting only business time (or calendar time for a Critical campus-wide outage). | F-06 |
| R-04 | **Pause.** Time between T-03 (→ `Waiting for Requester`) and T-04 (→ `In Progress`) is not counted; every deadline that is not yet met moves forward by the paused business time. While paused, the state does not change. | F-08, FS-01 T-03/T-04 |
| R-05 | **Response is met** at the first T-02 (the assigned IT Technician starts work, `Assigned` → `In Progress`) *(A-09)*; assigning the ticket alone (T-01) does not meet the response target. **Resolution is met** at T-06 (→ `Resolved`). A deadline that is met keeps state `Met` (on time) or `Breached` (late) and is no longer evaluated. T-05 and T-09 stop both clocks; an unmet deadline is then recorded as `Met`/`Breached` by the same rule using the stop time. | FS-01 T-02, T-05, T-06, T-09 |
| R-06 | **Priority `Unset`.** No deadline is calculated; the state is `Not started` and the ticket is shown as untriaged. When the priority is first set, both deadlines are calculated **from the original clock start**, so triage time counts *(A-10)*. | F-05, F-07 |
| R-07 | **Priority change.** Both deadlines that are not yet met are recalculated from the original clock start with the new targets. The state follows the new deadline, so lowering the priority can turn `Overdue` back to `On track` *(A-11)*. | Q-03 |
| R-08 | **Campus-wide outage.** Only IT staff may set `campusWideOutage`, and only on a Critical ticket *(A-12)*. Setting or clearing it recalculates the deadlines as in R-07. | F-06, UQ-06 |
| R-09 | **Reopen (T-08).** Response stays `Met`. The resolution clock **continues** from the business time already used before `Resolved`; time between `Resolved` and the reopen is not counted *(A-14)*. | FS-01 T-08 |
| R-10 | All times come from the injected clock; no rule reads the system time directly. | AS-04 |

## 4. Warning and overdue

| State | Exact condition (for a deadline that is not met and not paused) | Effect |
|---|---|---|
| `On track` | used business time < 80 % of the target | – |
| `Warning` | used business time ≥ 80 % of the target and `now` ≤ deadline | In-app warning to the assignee; if the ticket has no assignee, to the IT Manager *(A-15)* |
| `Overdue` | `now` > deadline (strictly after; at the deadline itself the ticket is **not** overdue) *(A-16)* | Red highlight and overdue count on the manager dashboard; in-app alert to the IT Manager (AS-03); from `SR-14` v1.1 (`CHG-01` #115 / #32), running tickets auto-escalate priority +1 level at most once per ticket (`campusWideOutage` stays `false` on `High → Critical`, `SYSTEM` audit entry); assignee and status unchanged |

The 80 % warning applies to both the response and the resolution deadline *(A-15)*. A ticket is "overdue" on the dashboard if at least one of its two deadlines is `Overdue`.

## 5. Error outcomes

| Code | Situation | Result | Test idea |
|---|---|---|---|
| E-06 | Ticket not found (same code as FS-01) | Rejected | Evaluate a non-existent ticket ID → E-06 |
| E-07 | `campusWideOutage` set on a ticket whose priority is not Critical | Rejected; ticket unchanged | Set the flag on a High ticket → E-07, deadlines unchanged |
| E-08 | `campusWideOutage` set or cleared by a Requester | Rejected; ticket unchanged | Requester sets the flag → E-08 |
| E-09 | Priority value outside Low / Medium / High / Critical | Rejected; ticket unchanged | Set priority "Urgent" → E-09 |
| E-10 | `now` is earlier than `submittedAt` (clock or data error) | Rejected; no state calculated | Clock fixed before submission → E-10 |

Setting the priority by a Requester is rejected by the authorization rules (C-05, #25), not by FS-02.

## 6. Boundary conditions (test seeds for TDD-04, #31)

Dates are in January 2027; 1 Jan 2027 (Friday) is a public holiday. All cases use a fixed clock.

| Case | Expected |
|---|---|
| High, submitted Mon 4 Jan 10:00 | Response deadline Mon 11:00; resolution deadline Mon 14:00 |
| Medium, submitted Mon 4 Jan 16:00 | Response deadline Tue 5 Jan 11:00 (1.5 h Mon + 2.5 h Tue) |
| Medium, submitted Mon 4 Jan 10:00 | Resolution deadline Wed 6 Jan 10:00 (18 business hours) |
| Low, submitted Sat 9 Jan 10:00 | Clock starts Mon 11 Jan 08:30; response deadline Mon 11 Jan 17:30 |
| High, submitted Fri 8 Jan 17:00 | Response deadline Mon 11 Jan 09:00 (weekend skipped) |
| High, submitted Mon 4 Jan 17:30 exactly | Clock starts Tue 08:30; response deadline Tue 09:30 *(A-08)* |
| Medium, submitted Thu 31 Dec 2026 16:00 | Response deadline Mon 4 Jan 11:00 (holiday and weekend skipped) |
| Critical **with** outage flag, submitted Sat 9 Jan 03:00 | Response deadline Sat 03:15; resolution deadline Sat 05:00 |
| Critical **without** outage flag, submitted Sat 9 Jan 03:00 | Response deadline Mon 11 Jan 08:45 |
| High, response deadline 11:00; `now` = 11:00:00, work not started | `Warning`, not `Overdue` *(A-16)* |
| Same; `now` = 11:00:01 | `Overdue` |
| High, submitted 10:00; `now` = 10:47:59 / 10:48:00 | `On track` / `Warning` (80 % of 60 min = 48 min) |
| High, submitted Mon 10:00, assigned 10:10, work started (T-02) 10:15, T-03 at 10:30, T-04 at 13:00 | Resolution deadline moves from 14:00 to 16:30 |
| Ticket in `Waiting for Requester` past its original deadline | Not `Overdue` while paused |
| Priority `Unset`, submitted Mon 10:00 | `Not started`; no deadlines |
| Priority set to High at Mon 10:30 for that ticket | Response deadline Mon 11:00 (from submission, *A-10*) |
| High, submitted Mon 10:00, work not started at 11:05 (`Overdue`); priority changed to Low | Response deadline Tue 5 Jan 10:00; state `On track` *(A-11)* |
| High, assigned 10:30, work started (T-02) at 11:20 (after the 11:00 deadline) | Response `Breached`; no longer `Overdue` |
| High, assigned 10:30, work not started at 11:00:01 | Response `Overdue` (assignment alone does not meet the response, *A-09*) |
| High, submitted Mon 10:00, no pause, resolved 13:00, reopened (T-08) Tue 09:00 | Resolution clock continues with 1 h left of the 4 h target; new resolution deadline Tue 10:00 *(A-14)* |
| Outage flag set on a High ticket | Rejected, E-07 |

## 7. Assumptions

A-09, A-12, A-13 and A-14 are confirmed. The others were not decided in the validation reviews and remain assumptions of
this specification.

| ID | Assumption | Source / open question |
|---|---|---|
| A-07 | One business day = 9 business hours (08:30–17:30); "2 business days" = 18 h, "5 business days" = 45 h. | ELI-01 Q-04 gives days, not hours |
| A-08 | Business time is 08:30 (included) to 17:30 (not included); a ticket submitted at exactly 17:30 starts the next business day. | Boundary choice; not stated |
| A-09 | "Response" means the assigned technician starts work (first T-02). Assignment alone (T-01) is not a response. | Confirmed in `REV-01-04` |
| A-10 | While the priority is `Unset` no deadline exists; once set, deadlines count from the original clock start. | F-05 and F-07 together; not stated explicitly |
| A-11 | A priority change recalculates deadlines that are not yet met from the original clock start. | Not stated |
| A-12 | `campusWideOutage` is a flag set by IT staff during triage, allowed only on Critical tickets. | Confirmed in `REV-01-05` (`ELI-01 UQ-06`) |
| A-13 | Public holidays come from a configured list; Europe/Istanbul time zone. | Confirmed in `REV-02-04` (small static list, no external holiday service) |
| A-14 | After a reopen (T-08) the resolution clock continues from where it stopped; response stays met. | Confirmed in `REV-01-06` (not reset) |
| A-15 | The 80 % warning applies to both deadlines; with no assignee it goes to the IT Manager. | Q-10 mentions "the assigned technician" only |
| A-16 | A ticket is overdue only strictly after the deadline; at the deadline itself it is not overdue. | #8 asks for this explicitly; boundary choice |

## 8. Traceability

| Rule | Interview finding | Candidate (ELI-01) | Planned tests |
|---|---|---|---|
| Section 2, R-01 … R-03 | F-06, F-07 | C-12 | TDD-04 (#31) |
| R-04 | F-08 | C-12 | `SlaPauseTest`, `DashboardCountsTest`, `DashboardServiceIT04Tests` (#122) |
| R-05 | F-08, F-10 | C-12 | `SlaStateTest` (#31) for met and breached |
| R-09 | F-08, F-10 | C-12 | `SlaPauseTest`, `DashboardCountsTest`, `DashboardServiceIT04Tests` (#122) |
| R-06, R-07 | F-05 | C-04, C-05 | `BusinessTimeDeadlineTest`, `SlaStateTest` (#31); priority change while paused: `SlaPauseTest` (#122) |
| R-08 | F-06 (UQ-06) | C-12 | TDD-04 (#31) |
| Section 4 | F-13 | C-13 | TDD-04 (#31); decision table DT-01 (#9) |
| Section 5 | – | C-05, C-12 | TDD-04 (#31) |

Related decisions: the injected clock is described in [ADR-002](../../architecture/adr/ADR-002-injectable-clock.md); DT-01 (#9) combines priority, deadline state, ticket state and actor using the states of section 4.
