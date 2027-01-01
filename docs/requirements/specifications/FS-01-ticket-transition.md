# FS-01 – Ticket Status Transition (form-based specification)

| | |
|---|---|
| ID | FS-01 |
| Work item | #8 (BL-08) |
| Author | Rıdvan Şevki Karslı |
| Version / status | 1.0 – Approved with Baseline v1.0 on 2026-12-23 ([REV-01](../reviews/REV-01.md), [REV-02](../reviews/REV-02.md), #11) |
| Sources | ELI-01 (interview, 9 Dec 2026): F-08 … F-12, F-14; ELI-02 findings F-09 … F-12 |

## 1. Specification

| Field | Content |
|---|---|
| Function | `changeStatus(ticketId, actor, targetStatus, data)` – move a ticket to another status |
| Description | Applies one permitted transition of the ticket lifecycle. The transition is allowed only if the ticket's current status, the actor's role and every guard in section 2 permit it. |
| Inputs | `ticketId`; `actor` (user and role: Requester, IT Technician, IT Manager); `targetStatus`; `data` (resolution note, cancellation reason, reason for reassignment) |
| Source | Requester, IT Technician or IT Manager through the web UI / API; system timer for automatic transitions |
| Outputs | Updated ticket (new status, timestamp); audit entry (actor, old status, new status, time); or an error with a reason code |
| Destination | Ticket store, audit history, manager dashboard |
| Requirements | Statuses: `Open`, `Assigned`, `In Progress`, `Waiting for Requester`, `Resolved`, `Closed`, `Cancelled`. Only transitions listed in section 2 are allowed. |
| Pre-condition | The ticket exists; its current status is the source status of the requested transition; the actor is authenticated. |
| Post-condition (success) | Status = target status; `statusChangedAt` = injected clock time; one audit entry written; SLA clock paused / resumed / stopped as in section 2. |
| Post-condition (failure) | Ticket unchanged (status, fields, audit history); no partial update; an error with one reason code is returned. |
| Side effects | `Waiting for Requester` pauses the response/resolution clock; leaving it resumes it. `Resolved` and `Closed` start the reopen window. |

## 2. Permitted transitions

| ID | From | To | Who may do it | Guard (all must hold) | Data / effect |
|---|---|---|---|---|---|
| T-01 | Open | Assigned | IT Manager (any ticket); IT Technician (self-assign, unassigned ticket only) | Ticket has no assignee, or actor is a Manager | Records assignee |
| T-02 | Assigned | In Progress | The assigned IT Technician | Actor is the assignee | – |
| T-03 | In Progress | Waiting for Requester | The assigned IT Technician | Actor is the assignee | Pauses SLA clock |
| T-04 | Waiting for Requester | In Progress | Requester (reply) or the assigned IT Technician | – | Resumes SLA clock |
| T-05 | Waiting for Requester | Closed | System (timer) | No requester reply for 3 business days *(see A-01)* | Closes ticket automatically |
| T-06 | In Progress | Resolved | The assigned IT Technician | Resolution note is not empty (not blank) | Stores note; starts reopen window |
| T-07 | Resolved | Closed | Requester (confirmation) or system (timer) | Confirmation, or 7 days since `Resolved` *(see A-02)* | Closes ticket |
| T-08 | Resolved, Closed | Assigned | Requester, IT Manager | From `Resolved` (before closure), or from `Closed` within 7 calendar days inclusive through `23:59 Europe/Istanbul` on day 7 *(A-02, A-03, A-06)*; reopen count < 2 | Reopen count + 1 |
| T-09 | Open, Assigned, In Progress, Waiting for Requester | Cancelled | Requester (own ticket) | Cancellation reason is not empty | Stores reason |

**Reassignment** (the same status with a different assignee, while the ticket is Assigned, In Progress or Waiting for Requester: SR-06 "open/active", SC-02 step 4) is not a status change; it belongs to the authorization work item (#25). It is listed so the transition table is complete.

**Clock ownership.** FS-01 only states which transitions pause, resume or stop the SLA clock (T-03, T-04, T-05, T-06, T-07). How deadlines are calculated is specified in FS-02 (#8, Turhan) and refers back to these transition IDs. After a reopen (T-08) the resolution clock continues (FS-02 R-09, confirmed in `REV-01-06`).

Every other combination of (current status, target status) is **invalid**.

## 3. Error outcomes

| Code | Situation | Result |
|---|---|---|
| E-01 | Transition not in the table | Rejected; ticket unchanged |
| E-02 | Actor's role or ownership not allowed | Rejected; ticket unchanged |
| E-03 | Resolution note or cancellation reason missing or blank | Rejected; ticket unchanged |
| E-04 | Reopen window expired | Rejected; user told to open a new ticket referencing the old ID |
| E-05 | Reopen limit (2) reached | Rejected; ticket permanently locked; new ticket needed |
| E-06 | Ticket not found | Rejected |

## 4. Boundary conditions (test seeds)

| Case | Expected |
|---|---|
| Reopen on calendar day 7 after `Closed` at `23:59 Europe/Istanbul` | Allowed *(A-02, A-03: end of day 7 inclusive)* |
| Reopen on calendar day 8 after `Closed` at `00:00 Europe/Istanbul` | Rejected, E-04 |
| Example: closed on 2027-01-04 at 14:00 (Europe/Istanbul) | Reopen allowed until 2027-01-11 23:59 (closing date + 7 days); rejected with E-04 from 2027-01-12 00:00 |
| Second reopen | Allowed |
| Third reopen | Rejected, E-05 |
| Resolve with a note of only spaces | Rejected, E-03 |
| Technician B resolves a ticket assigned to A | Rejected, E-02 |
| Requester cancels a `Resolved` ticket | Rejected, E-01 |
| Auto-close exactly at 3 business days without reply | Closed *(A-01)* |
| Same transition requested twice concurrently | First succeeds; second rejected (stale version), E-01 – version column on the ticket table ([ADR-003](../../architecture/adr/ADR-003-optimistic-locking.md), #20) |
| Reopen a ticket that T-05 closed automatically, within 7 days | Allowed *(A-06, confirmed in `REV-01-03`)* |

All time-based cases use an injectable clock; no test waits in real time.

## 5. Assumptions (confirmed by the client where stated)

| ID | Assumption | Source / open question |
|---|---|---|
| A-01 | The 3-business-day auto-close of a ticket waiting for the requester ends in `Closed` (not `Cancelled`). | Confirmed in `REV-01-03` (`ELI-01 UQ-07`) |
| A-02 | "7 days" is counted in calendar days; the reopen window starts at the `Closed` timestamp (while `Resolved`, the ticket may be reopened before closure) and runs through `23:59 Europe/Istanbul` on calendar day 7. | Confirmed in `REV-01-01`, `REV-01-02` (`ELI-01 UQ-01`, `UQ-02`) |
| A-03 | The 7-calendar-day reopen limit is inclusive through `23:59 Europe/Istanbul` on day 7 (`00:00 Europe/Istanbul` on day 8 is rejected with `E-04`). | Confirmed in `REV-01-02` |
| A-04 | A reopened ticket returns to `Assigned` with the previous assignee. | Confirmed in `REV-01-06` |
| A-05 | A ticket may be assigned before its priority is set. | Not stated; ELI-01 F-05 only says priority starts as `Unset`. Remains an assumption of this specification |
| A-06 | A ticket closed automatically by T-05 (no requester reply for 3 business days) can be reopened by T-08 within 7 days; the window starts at the `Closed` time. | Confirmed in `REV-01-03` (`ELI-01 UQ-07`) |

## 6. Traceability

| Rule | Interview finding | Candidate (ELI-01) | Tests |
|---|---|---|---|
| T-01, T-02 | F-12 | C-06 | TDD-02, `TicketAssignmentTest` (T-01); `TransitionTableTest` (T-02) |
| T-03, T-04, T-05 | F-08 | C-07, C-12 | `TransitionTableTest`; `SlaPauseTest` (pause); `TicketAutoCloseTest` (T-05) |
| T-06 | F-14 | C-08 | `TicketResolutionTest` |
| T-07 | F-09 | C-09 | `TicketResolutionTest`, `TicketAutomationIntegrationTests` |
| T-08 | F-10 | C-10 | TDD-05, `TicketReopenTest` |
| T-09 | F-11 | C-11 | `TicketResolutionTest` |
| Invalid transitions | F-09, F-10, F-11 | C-07 | TDD-03, `TicketLifecycleTest`, `TransitionTableTest` |
