# Requirements Change Process and Change Log

| | |
|---|---|
| Work item | #12 (BL-12) · course ID CC-19 |
| Owner | Ahmet Murat Akarsu |
| Change request template | [`.github/ISSUE_TEMPLATE/change-request.yml`](../../.github/ISSUE_TEMPLATE/change-request.yml) (`type:change-request` label) |
| Catalog | [docs/requirements/requirements-catalog.md](requirements-catalog.md) |
| Status | Process active from Baseline v1.0 |

## 1. Change Management Process

Any proposed change to an **approved** requirement after Baseline v1.0 follows these steps:

1. **Submit Change Request:** Open a GitHub issue using the **Requirement change request** template (`Issues → New issue → Requirement change request`). Fill in **Requester**, **Reason**, **Affected requirements (with current versions)**, **Impact analysis**, and initial **Decision** (`Pending`).
2. **Assign ID & Record:** Assign the next sequential ID (`CHG-01`, `CHG-02`, …) and add a row to the **Change Log** table below.
3. **Impact Analysis:** Before implementation, identify every affected artifact:
   - Requirements catalog (`requirements-catalog.md`) and specifications (`FS-01`, `FS-02`, `DT-01`, `scenarios.md`)
   - UML models and architecture decisions (`docs/architecture/`)
   - Application code and **automated tests** (explicitly list existing tests that become obsolete and must be **replaced** rather than left asserting old behavior, per Assignment §7)
   - Schedule / MVP scope impact
4. **Decision:** Review with the client (`STK-03`, Efe) and/or instructor (`STK-05`) and record `Approved`, `Rejected`, or `Deferred` with rationale.
5. **Version & Implement:** For every approved change:
   - Bump the affected requirement version in `docs/requirements/requirements-catalog.md` (e.g. `1.0 → 1.1`).
   - Update affected specs, scenarios, diagrams, and `docs/requirements/traceability-matrix.md`.
   - Replace obsolete tests, add tests for the new behavior, and run full regression tests (`./mvnw verify`).
   - Update **Implementation status** and link the implementing **Issue / PR** in the table below.

> **Course evidence rule (Assignment §3 & §7):** Only **genuine** requirement changes are logged.
> The project must demonstrate at least **2 meaningful changes**, including at least **1 change affecting an
> already-implemented rule** (met by `CHG-01`: priority-based escalation, `#32` / `DEC-009`). Never fabricate a change
> solely to populate this log.

## 2. Baseline History

| Baseline | Date | Scope / Trigger | Source PR / Tag |
|---|---|---|---|
| Baseline v1.0 | 2026-12-23 | Validated and approved requirements catalog (`UR-01`..`UR-07`, `SR-01`..`SR-16`, `NFR-01`..`NFR-05`, `ODR-01`..`ODR-04`; `SR-17` deferred to v2 per `REV-01-11`), `FS-01`, `FS-02`, `DT-01`, `SC-01`..`SC-03` | PR #85 (#7), PR #88 (#10), #11 (`REV-01`, `REV-02`) |

## 3. Change Log

| Request ID | Date | Requester | Reason | Affected requirements (old → new version) | Impact (code, tests, diagrams, docs) | Decision | Implementation status | Issue / PR |
|---|---|---|---|---|---|---|---|---|
| CHG-01 | 2026-12-25 | Efe (`STK-03`, Simulated Client) & Team ([CF-01](client-feedback/CF-01-2026-12-25.md)) | Prevent overdue active tickets from remaining stuck at low/medium priority during busy periods (resolves `DEC-009` / `#32`): auto-escalate running overdue tickets by 1 level (`Low → Medium → High → Critical`) **at most once per ticket** (recalculated deadlines under `FS-02 R-07` do not trigger a second auto-escalation), recording an audit entry under actor `SYSTEM`, keeping `campusWideOutage = false` on `High → Critical` (client safeguard), and never escalating finished or `Waiting for Requester` tickets. | `SR-14` (`1.0 → 1.1`), `DT-01` (`1.0 → 1.1`), `DEC-009` (`Open → Accepted`) | Docs updated in `#32`: `requirements-catalog.md` (`SR-14` v1.1), `DT-01-decision-table.md` (`1.0 → 1.1`), `FS-02-deadline-overdue.md` (side effects & §4), `scenarios.md` (`SC-03` step 4 & Final State), `srs.md` (§2.3, glossary, `AS-05`), `scope.md` (row 5 & `D-2`), `traceability-matrix.md`. Code & tests (`#32`): added `EscalationRules` and `Ticket.escalateIfOverdue`, replaced Baseline v1.0 `DT-01 R6` "priority unchanged" expectation (`TC-DT-07`) with `TicketEscalationTest` (+1 step, 1-per-ticket cap, `campusWideOutage` safeguard, `SYSTEM` audit entry, paused/finished non-escalation). | **Approved** (2026-12-25, [CF-01](client-feedback/CF-01-2026-12-25.md)) | **Implemented & verified** (#32, #42; [test evidence](../testing/requirement-change-evidence.md)) | #115, #32, #42 |
| CHG-02 | 2026-12-29 | Team & Efe (`STK-03`, Simulated Client) ([CF-02](client-feedback/CF-02-2026-12-29.md)) | Prevent ticket-ID existence disclosure on single-ticket endpoints (`/tickets/{id}` and its requester actions, `#34` / PR `#146`): return HTTP `404` (`E-06`) instead of `403` when a requester accesses another requester's ticket so it is indistinguishable from a missing ticket, while keeping `401`/`403` (or login redirect) for unauthenticated and role-restricted endpoints. *(Process note: the conflict with `NFR-03` v1.0 was flagged in PR `#146`; `#146` merged on 2026-12-29 at 18:42, and `#150` + `CF-02` approval were recorded afterwards at 19:27.)* | `NFR-03` (`1.0 → 1.1`) | Docs (`#150`): added `CF-02-2026-12-29.md`, bumped `NFR-03` (`1.0 → 1.1`) in `requirements-catalog.md`, updated `scenarios.md` (`SC-02` step 6: web page returns `E-06` / HTTP `404` while domain returns `E-02`), `change-log.md`, and `srs.md` (header & §10 v1.5). Code & tests (already implemented in `#34` / PR `#146`): `TicketDetailController` and `TicketDetailIntegrationTests` verify HTTP `404` for viewing and acting on another requester's ticket; `AuthorizationIT03Tests` continues verifying `403` on role-restricted endpoints (0 obsolete tests). | **Approved** (2026-12-29, [CF-02](client-feedback/CF-02-2026-12-29.md)) | **Implemented & verified** (#34 / PR #146, #150) | #150, #34 (PR #146) |
