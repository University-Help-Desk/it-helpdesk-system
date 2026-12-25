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
> already-implemented rule** (planned: priority-based escalation, `#32` / `DEC-009`). Never fabricate a change
> solely to populate this log.

## 2. Baseline History

| Baseline | Date | Scope / Trigger | Source PR / Tag |
|---|---|---|---|
| Baseline v1.0 | 2026-12-23 | Validated and approved requirements catalog (`UR-01`..`UR-07`, `SR-01`..`SR-16`, `NFR-01`..`NFR-05`, `ODR-01`..`ODR-04`; `SR-17` deferred to v2 per `REV-01-11`), `FS-01`, `FS-02`, `DT-01`, `SC-01`..`SC-03` | PR #85 (#7), PR #88 (#10), #11 (`REV-01`, `REV-02`) |

## 3. Change Log

| Request ID | Date | Requester | Reason | Affected requirements (old → new version) | Impact (code, tests, diagrams, docs) | Decision | Implementation status | Issue / PR |
|---|---|---|---|---|---|---|---|---|
| CHG-01 | 2026-12-25 | Efe (`STK-03`, Simulated Client) & Team | Prevent overdue active tickets from remaining stuck at low/medium priority during busy periods (planned course change challenge `DEC-009` / `#32`): auto-escalate active overdue tickets by 1 level (`Low → Medium → High → Critical`) at most once per breach with audit entry, keeping `campusWideOutage = false` on `High → Critical`, and never escalating finished or `Waiting for Requester` tickets. | `SR-14` (`1.0 → 1.1`), `DT-01` (`0.1 → 1.1`), `DEC-009` (`Open → Accepted`) | Docs: `change-log.md`, `requirements-catalog.md`, `DT-01-decision-table.md`, `decision-log.md`. Code & tests (`#32`, `#42` after `#31`): add domain escalation rule, replace Baseline v1.0 `DT-01 R6` "priority unchanged" test (`TC-DT-07`), add regression tests for 1-level step, `campusWideOutage` safeguard, paused/finished non-escalation, and at-most-once guard. | **Approved** (client approval 2026-12-25) | Spec approved; pending implementation (`#32`, `#42`) | #115, #32 |
