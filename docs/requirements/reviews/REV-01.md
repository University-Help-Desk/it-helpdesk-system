# REV-01 – Client Requirements Validation Review

| | |
|---|---|
| ID | REV-01 |
| Work item | #11 (BL-11) · course ID CC-18 |
| Reviewer | **Efe** (`STK-03`, Simulated – role-played University IT Manager, external to team) |
| Facilitator | Ahmet Murat Akarsu |
| Date | 2026-12-23 |
| Artifacts reviewed | [Requirements Catalog](../requirements-catalog.md) (#7), [FS-01](../specifications/FS-01-ticket-transition.md) (#8), [FS-02](../specifications/FS-02-deadline-overdue.md) (#8), [DT-01](../specifications/DT-01-decision-table.md) (#9), [Scenarios](../scenarios.md) (#10), [Scope O-7](../scope.md) (#6) |

## 1. Properties Checked

| Property | Assessment |
|---|---|
| **Validity** | Confirmed core intake, priority, lifecycle, SLA, reopening, and dashboard rules match the university IT unit's operational needs; confirmed secondary analytics (`SR-17`) are not needed for MVP (`O-7`). |
| **Consistency** | Resolved open tensions between `Unset` priority vs submission clock start, and between manual resolution notes vs 3-business-day automatic closure. |
| **Completeness** | Confirmed `UQ-01`, `UQ-02`, `UQ-04`–`UQ-07`, `FS-01 A-01`–`A-04`/`A-06`, `FS-02 A-09`/`A-12`/`A-14`, and `DT-01 A-17`–`A-19`, and surfaced 2 previously unstated edge cases (`REV-01-09`, `REV-01-10`). `UQ-03` remains deferred (`scope.md O-3`/`D-3`); `A-05`, `A-07`, `A-08`, `A-10`, `A-11`, `A-15`, and `A-16` remain specification assumptions. |
| **Realism** | Scoped MVP dashboard to core counts (`UR-07`/`SR-15`), deferring per-technician workload and average resolution time to v2 (`SR-17`, `scope.md D-1`). |
| **Verifiability** | Every confirmed rule now has exact day/calendar semantics, actor boundaries, and closure/reopen conditions. |
| **Comprehensibility** | Client reviewed plain-language summaries of all catalog rules and open assumptions without technical jargon. |
| **Traceability** | Every finding and decision below traces to its originating `UQ-xx`, `A-xx`, `O-7`, or `UR`/`SR` ID. |

## 2. Findings and Decisions

| ID | Topic / Artifact | Client Feedback / Issue Found | Decision | Action Taken |
|---|---|---|---|---|
| REV-01-01 | 7-day windows (`UQ-02`, `FS-01 A-02`, `SR-10`, `SR-11`) | Confirmed **7 calendar days** (weekends included) for both Resolved→Closed auto-close and the reopen window — simpler and clearer for requesters. | **Confirmed / Changed** | Explicitly stated **7 calendar days** in `SR-10` and `SR-11`. |
| REV-01-02 | Reopen window start (`UQ-01`, `FS-01 A-02`/`A-03`, `SR-11`) | Reopen window starts from the **`Closed`** timestamp (while `Resolved`, requester can reject/reopen before closure), inclusive of the end of day 7 (`23:59 Europe/Istanbul`). | **Changed** | Updated `SR-11`, `FS-01` (`T-08`, `A-02`, `A-03`, boundary table), and `state-ticket-lifecycle.md` to specify 7 calendar days from `Closed` through `23:59 Europe/Istanbul` on day 7. |
| REV-01-03 | 3-business-day no-reply auto-close (`UQ-07`, `FS-01 A-01`/`A-06`, `SR-08`) | Target status must be **`Closed`** (not `Cancelled`, to avoid mixing with user cancellations) and must remain **reopenable** within the standard 7-day window so busy students are not penalized. | **Confirmed / Changed** | Clarified `SR-08` (auto-closes to `Closed`, reopenable per `SR-11`). |
| REV-01-04 | Definition of "Response" (`FS-02 A-09`, `SR-13`) | Assignment alone is not a response; response is met when the technician moves the ticket to **`In Progress`** (`T-02`) and engages with the requester. | **Confirmed** | Matches `FS-02 R-05` / `A-09` and `SR-13`; no change needed. |
| REV-01-05 | 24/7 Critical outage flag (`UQ-06`, `FS-02 A-12`, `DT-01 A-17`) | Confirmed `campusWideOutage` is set by IT staff during triage; lowering priority below `Critical` must **automatically clear** the flag and return to business-hours SLA. | **Confirmed** | Matches `DT-01 R10` / `A-17` and `FS-02 R-08`; no change needed. |
| REV-01-06 | Reopened ticket state & SLA clock (`FS-01 A-04`, `FS-02 A-14`) | Reopened ticket returns to **`Assigned`** with the previous technician; resolution SLA clock **continues** from where it stopped (not reset) to measure real delay. | **Confirmed** | Matches `FS-01 T-08`/`A-04` and `FS-02 R-09`/`A-14`; no change needed. |
| REV-01-07 | Priority edits on finished/paused tickets (`DT-01 A-18`/`A-19`) | Priority is **locked** on finished tickets (`Resolved`/`Closed`/`Cancelled`), but **editable** while `Waiting for Requester` if new info changes urgency. | **Confirmed** | Matches `DT-01 R7`, `R9`, `A-18`, `A-19`; no change needed. |
| REV-01-08 | Cancellation reason format (`UQ-04`, `SR-12`) | Cancellation reason should use a fixed list (`"Solved it myself"`, `"Opened by mistake"`, `"No longer needed"`, `"Other"`), requiring free text only when `"Other"` is selected. | **Changed** | Updated `SR-12` to specify the fixed cancellation reason options with mandatory free text for `"Other"`. |
| REV-01-09 | Untriaged `Unset` ticket SLA gap *(new client finding)* | Client noted that because new tickets start with priority `Unset`, no `80 %` warning applies until triage; suggested a fixed initial triage target (e.g. 2 business hours). | **Deferred (v2)** | Kept `FS-02 R-06` (`Not started` while `Unset`, clock starts from submission once prioritized) for MVP; untriaged tickets are surfaced immediately via the `Unassigned` count on the dashboard (`SR-15`). Dedicated triage-SLA timer deferred to v2 so MVP scope remains bounded. |
| REV-01-10 | Auto-close vs mandatory resolution note *(new client finding)* | Client spotted a conflict: manual resolution requires a technician note (`SR-07`), whereas 3-business-day no-reply auto-close (`SR-08`) has no technician action and should instead record a system closure note (`"Closed automatically after 3 business days without requester reply"`). | **Changed** | Updated `SR-07` and `SR-08` to explicitly exempt system auto-close from manual resolution notes and require the automatic system closure note. |
| REV-01-11 | Manager dashboard scope (`scope.md O-7`, `UR-07`, `SR-15`, `SR-17`) | Client confirmed core counts (`Open`, `Unassigned`, `Overdue`, daily/weekly `Resolved`) are **sufficient for MVP**; per-technician workload and average resolution time can be deferred to v2. | **Changed** | Removed `"and team workload"` from `UR-07` (aligning `UR-07` with `SR-15` Must) and marked `SR-17` as **`Deferred (v2)`** (matching `scope.md D-1`); closes `scope.md O-7`. |

## 3. Outcome

All client-facing rules (`UR-01`–`UR-07`, `SR-01`–`SR-16`, `NFR-01`–`NFR-05`) are validated and promoted from `Proposed` to **`Approved`** (Baseline v1.0), with `SR-17` explicitly **`Deferred (v2)`**.
