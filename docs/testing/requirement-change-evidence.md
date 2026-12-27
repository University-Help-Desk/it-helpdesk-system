# Requirement Change Demonstrated Through Tests (`CC-35`)

| | |
|---|---|
| Work item | #42 (BL-41) · course ID CC-35 |
| Change request | `CHG-01` (#115, PR #117) · implemented in #32 (PR #128) |
| Affected requirement | `SR-14` (`1.0 → 1.1`), `DT-01` (`1.0 → 1.1`), `DEC-009` (`Open → Accepted`) |
| Client approval | [CF-01-2026-12-25.md](../requirements/client-feedback/CF-01-2026-12-25.md) (Efe, 2026-12-25) |
| Regression CI run | [GitHub Actions run #51972148286](https://github.com/University-Help-Desk/it-helpdesk-system/actions/runs/51972148286) (PR #128, 2026-12-26 — `Build and test` & `Docker image build` **SUCCESS**) |

This record demonstrates how a genuine post-baseline requirement change (`CHG-01`) modified an already-implemented rule (`SR-14` v1.0, implemented in #31 / PR #120) and was verified through revised/new tests and a full green regression run (Assignment §3 & §7).

## 1. Original Criterion (Baseline v1.0)

- **Specification:** `SR-14` v1.0 ([requirements-catalog.md](../requirements/requirements-catalog.md)), `DT-01` R6 v1.0 ([DT-01-decision-table.md](../requirements/specifications/DT-01-decision-table.md)), `ELI-01 F-13`.
- **Rule:** When an active ticket passes its response or resolution deadline (`now > deadline`), the system marks it `Overdue` and highlights it on the manager dashboard **without automatically changing ticket priority** (`Apply escalation` unused in v1.0).
- **Implemented baseline revision:** #31 (`TDD-04`), PR #120, merge commit [`b1eb142`](https://github.com/University-Help-Desk/it-helpdesk-system/commit/b1eb142ff43ac6ef0ada62960a78e610b71f65e9) (`SlaRules`, `BusinessCalendar`, `SlaState`, `ResponseDeadlineTest`, `BusinessTimeDeadlineTest`, `SlaStateTest`).

## 2. Approved Change (`CHG-01`)

- **Change request & decision:** Issue #115, PR #117, [change-log.md](../requirements/change-log.md) (`CHG-01`), [decision-log.md](../process/decision-log.md) (`DEC-009` Accepted), and client approval record [CF-01-2026-12-25.md](../requirements/client-feedback/CF-01-2026-12-25.md) (2026-12-25).
- **Revised rule (`SR-14` v1.1 / `DT-01` R6 v1.1):**
  1. Running (`Open`, `Assigned`, `In Progress`) overdue tickets automatically escalate priority by **+1 level** (`Low → Medium`, `Medium → High`, `High → Critical`; already-`Critical` tickets stay `Critical`).
  2. **Bounded cap:** At most **1 automatic escalation per ticket** (recalculated shorter deadlines under `FS-02 R-07` do not trigger a second automatic escalation; cap survives persistence restore via `Ticket.history`).
  3. **Client safeguard (`CF-01`):** Automatic `High → Critical` escalation **must keep `campusWideOutage = false`** (24/7 calendar SLA remains strictly manual by IT staff).
  4. **Non-escalation:** Paused (`Waiting for Requester`) and finished (`Resolved`, `Closed`, `Cancelled`) tickets **never** auto-escalate.
  5. **Auditability (`SR-09`):** Each automatic escalation appends an immutable `SYSTEM` (`actorId = null`) `AuditEntry` (`AuditAction.PRIORITY_CHANGED`, old/new priority, `Ticket.AUTO_ESCALATION_NOTE`).

## 3. Implementation Change (#32 / PR #128)

- **Merge commit:** [`97c437c`](https://github.com/University-Help-Desk/it-helpdesk-system/commit/97c437c31d242cf768d35aa754f4fc6851688463) (PR #128, reviewed and approved by Rıdvan Şevki Karslı).
- **Code changes (`ADR-001` / `ADR-002`):**
  - Added `src/main/java/edu/university/helpdesk/domain/EscalationRules.java` (running-status check and +1 priority step).
  - Added `Ticket.escalateIfOverdue(Instant now, BusinessCalendar calendar)`, `Ticket.isAutoEscalated()` (derived from `Ticket.history` so it survives `Ticket.restore`), and `Ticket.AUTO_ESCALATION_NOTE` in `src/main/java/edu/university/helpdesk/domain/Ticket.java`.
- **Specification & traceability updates:** `requirements-catalog.md` (`SR-14` `1.0 → 1.1`), `DT-01-decision-table.md` (`1.0 → 1.1`), `FS-02-deadline-overdue.md` (Side effects & §4), `scenarios.md` (`SC-03` steps 4–6 recalculated for `Critical` 2 h deadline `12:00` / warning `11:36`), `srs.md` (`v1.4`), `scope.md` (Capability 5 & `D-2`), `change-log.md` (`CHG-01` → Implemented), `traceability-matrix.md` (`SR-14` v1.1).

## 4. Tests Intentionally Replaced, Revised, and Kept

| Category | Test class / case | Disposition | Why |
|---|---|---|---|
| **Intentionally replaced / superseded expectation** | `DT-01 R6` (`TC-DT-07`) v1.0 specification expectation ("overdue running ticket keeps priority unchanged") | **Specification expectation replaced; 0 automated tests removed** | Only the expected result in the specification (`DT-01 R6` / `SR-14` v1.0) was replaced. At `b1eb142`, no automated test in `src/test` asserted that an overdue ticket keeps its priority (the v1.0 tests `ResponseDeadlineTest` and `SlaStateTest` only check deadline calculation and SLA states, so they were kept intact). The new v1.1 escalation behavior is covered by `TicketEscalationTest` (#32). |
| **New tests for revised behavior** | `TicketEscalationTest` (11 unit tests, PR #128) | **Added** | Verifies: `CF-01` worked example (`Low → Medium` at `09:01`, no escalation at exact deadline `09:00:00`, no cascade after `FS-02 R-07` recalculation); `Ticket.restore` round-trip cap preservation; `Medium → High` on resolution overdue while `In Progress`; `High → Critical` keeping `campusWideOutage = false`; `Critical` & `Unset` unchanged; `Waiting for Requester` and `Resolved`/`Closed`/`Cancelled` non-escalation; `SYSTEM` audit entry; null & `E-10` guards. |
| **Kept unchanged (regression baseline)** | `ResponseDeadlineTest` (3 tests), `BusinessTimeDeadlineTest` (10 tests), `SlaStateTest` (22 tests) | **Kept** | Pure SLA deadline calculation (`SR-13`) and `On track` / `Warning` / `Overdue` / `Met` / `Breached` classification (`FS-02 §4`) remain unchanged and must continue passing without regression. |

## 5. Full Regression Verification

- **Local verification (PR #128):** `.\mvnw.cmd -B test -Dtest="*Test,AssertionPresenceTests"` → `Tests run: 357, Failures: 0, Errors: 0, Skipped: 0` (`BUILD SUCCESS`; `TicketEscalationTest`: 11/11, `AssertionPresenceTests`: 4/4).
- **CI regression run (PR #128):** [GitHub Actions run #51972148286](https://github.com/University-Help-Desk/it-helpdesk-system/actions/runs/51972148286) (`2026-12-26`, commit `1467759`) — `Build and test` (`./mvnw verify` incl. PostgreSQL Testcontainers + JaCoCo ≥80% core coverage + `AssertionPresenceTests`) and `Docker image build` both **SUCCESS**.
