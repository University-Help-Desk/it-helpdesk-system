# REV-02 – Independent Requirements Validation Review

| | |
|---|---|
| ID | REV-02 |
| Work item | #11 (BL-11) · course ID CC-18 |
| Reviewer | **Ömer** (`STK-06`, Independent Reviewer – external peer outside the team, not the client) |
| Facilitator | Ahmet Murat Akarsu |
| Date | 2026-12-23 |
| Artifacts reviewed | Summary of [Requirements Catalog](../requirements-catalog.md) (#7), [FS-01](../specifications/FS-01-ticket-transition.md) (#8), [FS-02](../specifications/FS-02-deadline-overdue.md) (#8), [DT-01](../specifications/DT-01-decision-table.md) (#9), and [Scenarios](../scenarios.md) (#10) |

## 1. Properties Checked

| Property | Assessment |
|---|---|
| **Validity** | Overall workflow is realistic and well-suited to a university IT help desk. |
| **Consistency** | Flagged 2 potential contradictions: after-hours `Unset` priority vs 24/7 Critical outage SLA (`REV-02-01`), and 7-day auto-close vs 7-day reopen window (`REV-02-02`). |
| **Completeness** | Flagged missing explicit actor for `Cancelled` in the summary (`REV-02-03`) and reopenability of 3-day no-reply auto-closed tickets (`REV-02-02`). |
| **Realism** | Questioned whether a full dynamic public-holiday calendar is realistic inside a 6-week course project (`REV-02-04`). |
| **Verifiability** | Flagged ambiguous wording in `NFR-04` usability requirement ("3 users submit and resolve in ≤3 min") (`REV-02-05`). |
| **Comprehensibility** | Domain summary was clear and easy to follow for an external non-team reviewer. |
| **Traceability** | Rules mapped cleanly to roles, lifecycle transitions, and measurable NFR targets once the 5 findings below were clarified. |

## 2. Findings and Decisions

| ID | Property | Issue / Question Raised by Independent Reviewer | Decision | Action Taken |
|---|---|---|---|---|
| REV-02-01 | Consistency & Completeness | **After-hours `Unset` vs 24/7 Critical outage:** New tickets start `Unset` and only IT staff set `Critical`. If a campus network fails at 02:00, who sets `Critical` so the 15-min 24/7 SLA starts? Also, is every `Critical` ticket 24/7 or only campus-wide outages? | **Changed / Clarified** | Clarified `SR-13`: only `Critical` tickets explicitly flagged `campusWideOutage = true` by IT staff use 24/7 calendar time; regular `Critical` tickets (e.g. single classroom) follow business hours (`Mon–Fri 08:30–17:30`), matching `FS-02 R-02`/`R-08` and `DT-01 R11`. **Known limitation:** outside business hours, the priority and `campusWideOutage` flag are set when IT staff triage the ticket (no separate on-call role or automated outage trigger in MVP). |
| REV-02-02 | Consistency & Completeness | **7-day reopen window start & 3-day auto-close:** If a `Resolved` ticket auto-closes after 7 days, does a 7-day reopen window already expire at closure or restart from `Closed`? Also, can a ticket auto-closed after 3 business days without reply be reopened? | **Changed** | Confirmed with client (`REV-01-02`, `REV-01-03`) and updated `SR-08`, `SR-11`, `FS-01`, and `state-ticket-lifecycle.md`: the 7-calendar-day reopen window starts at **`Closed`** (inclusive through `23:59 Europe/Istanbul` on day 7), and tickets auto-closed after 3 business days enter `Closed` and remain reopenable within that 7-day window. |
| REV-02-03 | Completeness | **Cancellation actor (`Cancelled`):** Summary stated tickets can be cancelled before `Resolved` with a reason, without specifying whether only the requester or also IT staff/managers may cancel. | **Confirmed / Clarified** | Verified `SR-12` and `FS-01 T-09` explicitly restrict cancellation to the ticket's **`Requester`** (for their own ticket prior to `Resolved`/`Closed`) with a reason from the fixed list (`REV-01-08`). |
| REV-02-04 | Realism | **Public holiday calendar in a 6-week MVP:** Tracking dynamic national/religious holidays alongside business hours and SLA pauses may overcomplicate a 6-week course project. | **Changed (Simplified)** | Updated `SR-13` to explicitly specify a **small static configured list of holiday dates** (per `FS-02 A-13`, e.g. `2027-01-01` in config — no external holiday API or dynamic religious-holiday calendar), preserving deterministic testability with minimal implementation effort. |
| REV-02-05 | Verifiability & Comprehensibility | **Ambiguous `NFR-04` usability target:** "3 users submit and resolve in ≤3 min" mixes two roles (`Requester` and `IT Technician`) and could be misread as fixing a real hardware fault in 3 minutes rather than completing the UI workflow steps. | **Changed** | Rewrote `NFR-04` in `requirements-catalog.md` to specify that each of ≥3 evaluators executes the end-to-end UI workflow (submit as Requester, assign as Manager, enter resolution note and resolve as Technician, confirm close as Requester using seeded accounts) in ≤3 minutes with ≤1 recoverable validation error. |

## 3. Outcome

All 5 independent review findings received explicit decisions and were applied to `requirements-catalog.md` prior to locking Baseline v1.0 (`Approved`, `2026-12-23`).
