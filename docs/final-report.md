# Final Project Report – University IT Help Desk System

| | |
|---|---|
| Work item | #58 (BL-65) · course IDs CC-45, CC-47 |
| Delivery date | 2027-01-01 |
| Repository | https://github.com/University-Help-Desk/it-helpdesk-system |
| Board | https://github.com/orgs/University-Help-Desk/projects/1 |
| Team | Ahmet Murat Akarsu (Member A), Cem Ayyıldız (Member B), Rıdvan Şevki Karslı (Member C), Turhan Gündüzoğlu (Member D) |
| Companion artifacts | [Demo Script & Defense Prep](demo-script.md), [Evidence Index](evidence-index.md), [Progress Report (Week 3)](progress-report.md) |

---

## 1. Executive Summary and Delivered Scope

The team designed, implemented, verified, and packaged a server-rendered web application (**University IT Help Desk System**) that manages campus IT incidents and service requests across three roles (`Requester`, `IT Technician`, `IT Manager`) from submission through triage, assignment, SLA tracking, resolution, confirmation/reopening, and closure.

### Delivered MVP Scope
- **Requirements & Specifications:** Approved Baseline v1.0 (`UR-01`–`UR-07`, `SR-01`–`SR-16`, `NFR-01`–`NFR-05`, `ODR-01`–`ODR-04`) validated with simulated client Efe (`STK-03`, [REV-01](requirements/reviews/REV-01.md)) and independent reviewer Ömer ([REV-02](requirements/reviews/REV-02.md)), formalized in [SRS v1.6](requirements/srs.md), [FS-01](requirements/specifications/FS-01-ticket-transition.md), [FS-02](requirements/specifications/FS-02-deadline-overdue.md), [DT-01](requirements/specifications/DT-01-decision-table.md), [SC-01..SC-03](requirements/scenarios.md), and UML models ([architecture/uml/](architecture/uml/)).
- **Working Application (`Java 21`, `Spring Boot 4.2.0`, `Thymeleaf`, `PostgreSQL 17`, `Flyway`):**
  - Ticket submission with validation and `"Remote / Online"` default for `Account/Password` (`SR-01`–`SR-03`, `#23`).
  - Manual priority (`Unset`, `Low`, `Medium`, `High`, `Critical`) and classification rules (`SR-04`, `#24`), technician assignment/self-assignment/justified reassignment (`SR-06`, `#26`), full lifecycle state machine with role/ownership guards (`SR-05`, `#27`), mandatory resolution notes and cancellation reasons (`SR-07`, `SR-10`, `SR-12`, `#28`), bounded reopening (max 2 times, inclusive day 7 `23:59 Europe/Istanbul`, `SR-11`, `#29`), and immutable audit trail (`SR-09`, `#30`).
  - Business-hours SLA engine (`Mon–Fri 08:30–17:30`, static 2027 Turkish public holiday list, 24/7 campus-wide outage, pause/resume in `Waiting for Requester`, reopen continuation, `SR-08`, `SR-13`, `SR-14`, `#31`, `#122`) and `CHG-01` bounded automatic priority escalation (`#32`).
  - Scheduled background automation (`TicketAutomationService` + `TicketAutomationScheduler`, `#144`) executing `SR-08` (3-business-day auto-close), `SR-10` (7-calendar-day auto-close), and `SR-14` v1.1 (overdue escalation).
  - Role-based web UI: form login backed by BCrypt-hashed `users` table (`SR-16`, `#25`, `#108`), `My tickets` (`/tickets`, `#35`), ticket detail with history & requester actions (`/tickets/{id}`, `#34`), technician/manager queue and manager dashboard counts (`/staff/queue`, `/manager/dashboard`, `SR-15`, `#33`, `#36`).
- **Operations & Packaging:** Multi-stage non-root Docker image + Docker Compose (`#46`), health check, request-ID safe logging, and `scripts/smoke-test.sh` (`#51`), synthetic 12-ticket demo dataset + `scripts/reset-demo-data.sh` (`#21`), CI pipeline v2 (`#44`, `#38`, `#45`), tag-driven release workflow (`#47`), setup/user guides (`#54`), and independent Windows setup verification (`#52`).

### Explicitly Deferred / Out of Scope
- `SR-17` secondary dashboard analytics (per-technician workload, average resolution time, top categories) — **Deferred to v2** with client confirmation (`REV-01-11`, [scope.md D-1](requirements/scope.md)).
- `UQ-03` technician specialization check on self-assignment — **Deferred** ([scope.md D-3](requirements/scope.md)).
- External university SSO/LDAP, e-mail/SMS notifications, and file attachments — out of MVP scope ([SRS §2.3](requirements/srs.md)).

---

## 2. Key Architecture and Process Decisions

### Architecture Decisions (`docs/architecture/adr/`)
- **[ADR-001](architecture/adr/ADR-001-business-rules-in-domain-layer.md) (Framework-free domain layer):** All ticket lifecycle, assignment, priority, reopen, SLA, and escalation rules live in plain Java classes under `edu.university.helpdesk.domain` with zero Spring/JPA annotations, keeping unit tests fast (< 1 s) and decoupled from persistence/web glue.
- **[ADR-002](architecture/adr/ADR-002-injectable-clock.md) (Injectable `java.time.Clock`):** All time-dependent rules receive `Instant`/`Clock` instead of calling `Instant.now()`, enabling deterministic boundary tests to the second (`11:00:00` vs. `11:00:01`, day 7 `23:59` vs. day 8 `00:00`, holiday rollovers).
- **[ADR-003](architecture/adr/ADR-003-optimistic-locking.md) (Optimistic locking with `@Version`):** Concurrent transitions on the same ticket are rejected with `E-01` instead of silently overwriting state; verified under real two-thread PostgreSQL contention in `AT-03`.

### Key Project & Process Decisions ([decision-log.md](process/decision-log.md))
| Decision | Summary | Impact |
|---|---|---|
| `DEC-001` | Compressed active window `8 Dec 2026 – 1 Jan 2027` (instructor accepted for Kanban teams, 9 Dec) | Kept MVP tightly scoped (`CP1`–`CP6`) and drove early deferral of `SR-17` |
| `DEC-003` / `DEC-016` | Kept private during development on GitHub Free with branch protection replaced by explicit team review & CI policy (confirmed by all 4 members on `#62`); repository and board made public on 31 Dec 2026 for delivery (`DEC-016`, `#66`), with branch protection left unconfigured and the team review & CI policy still in force | 100% of PRs merged after peer approval and green CI; instructor access without invitation |
| `DEC-004` | Merge commits only (squash/rebase disabled), head branches deleted after merge | Preserved `tdd/TDD-NN-red/green/refactor` commits intact on `main` |
| `DEC-006` / `DEC-007` | Java 21, Spring Boot 4.2.0, Maven, JUnit 5, PostgreSQL 17, Thymeleaf, Docker Compose | Single build, single container image, real DB parity between CI and local Compose |
| `DEC-008` / `#108` | Spring Security form login backed by BCrypt hashes in PostgreSQL `users` table | Enforced `SR-16` ownership by `users.id` without external SSO |
| `DEC-012` | Compensating secret-hygiene controls (`.gitignore`, `.env.example`, `ConfigurationHygieneTests`, history scan) | Replaced GitHub secret scanning (unavailable while private on GitHub Free; still disabled after the public switch, compensating controls stay in force) |
| `DEC-013` / `DEC-014` | Manual IT priority starting at `Unset`; concrete numeric SLA and reopen thresholds | Eliminated elicitation ambiguity and enabled exact boundary tests |

---

## 3. Post-Baseline Requirement Changes ([change-log.md](requirements/change-log.md))

Two genuine post-baseline requirement changes were processed, approved by the simulated client (`STK-03`, Efe), versioned, and verified through automated tests:

1. **`CHG-01` (`SR-14` `1.0 → 1.1`, `DT-01` `1.0 → 1.1`, `#115`, `#32`, `#42`, `#144`):**
   - **Trigger:** Prevent overdue active tickets from remaining stuck at low/medium priority during busy periods (`DEC-009`).
   - **Decision:** Approved by Efe on 2026-12-25 ([CF-01](requirements/client-feedback/CF-01-2026-12-25.md)) with an explicit safeguard: `High → Critical` auto-escalation must keep `campusWideOutage = false`.
   - **Verification:** Replaced Baseline v1.0 `DT-01 R6` "priority unchanged" expectation (`TC-DT-07`) with `EscalationRules`, `Ticket.escalateIfOverdue`, `TicketEscalationTest` (11 tests), `AcceptanceScenariosIntegrationTests` (`AT-03`), and `TicketAutomationIntegrationTests` (`#144`). Full evidence in [requirement-change-evidence.md](testing/requirement-change-evidence.md).
2. **`CHG-02` (`NFR-03` `1.0 → 1.1`, `#150`, PR `#151`, implemented in `#34` / PR `#146`):**
   - **Trigger:** Returning HTTP `403` on `/tickets/{id}` when a requester accesses another requester's ticket would disclose that the ticket ID exists, conflicting with `#34`'s acceptance criterion (*"looks like a missing one"*).
   - **Decision:** Approved by Efe on 2026-12-29 ([CF-02](requirements/client-feedback/CF-02-2026-12-29.md)).
   - **Verification:** `TicketDetailIntegrationTests` verifies HTTP `404` (`E-06`) for viewing and acting on another requester's ticket, while `AuthorizationIT03Tests` continues verifying `403` on role-restricted endpoints.

---

## 4. Deviations from Plan

- **Compressed calendar (`DEC-001`):** Executed in ~3.5 weeks (8 Dec – 1 Jan) instead of 6 weeks, accepted by the instructor for Kanban teams.
- **GitHub Free plan constraints (`DEC-003`, `DEC-012`, `DEC-016`):** Automated branch protection and secret scanning were unavailable while the repository was private on GitHub Free, and were not enabled after the repository and board were made public on 31 Dec 2026 (`DEC-016`, `#66`); compensated throughout with documented team review/CI rules, `ConfigurationHygieneTests`, history scans, and weekly compliance audits (0 unapproved merges).
- **Change-process order on `CHG-02`:** The conflict with `NFR-03` v1.0 was flagged during PR `#146` review; `#146` merged at `18:42` on 29 Dec, and Change Request `#150` + client approval (`CF-02`) were formally logged shortly afterwards at `19:27`. Recorded openly in `CF-02` and `change-log.md`.
- **Kanban WIP and card-discipline deviations:** Week 03 experienced one major Review WIP breach (22–23 Dec, 39 h 56 min, peak 8/2) and several cards skipped `Ready` or `In Progress`. All deviations were captured from GitHub status history and addressed in [week-03.md](process/flow-metrics/week-03.md) and `PI-01`.

---

## 5. Testing, Quality, and Operational Outcomes

- **TDD Evidence ([tdd-evidence/README.md](testing/tdd-evidence/README.md)):** Five documented Red–Green–Refactor cycles (`TDD-01` Ahmet, `TDD-02`/`TDD-02b` Cem, `TDD-03` Rıdvan, `TDD-04`/`04b`/`04c`/`04d` Turhan, and paired `TDD-05` Ahmet + Rıdvan) preserved via `tdd/TDD-NN-red|green|refactor` tags and real failure logs.
- **Automated Test Suite & Coverage (`./mvnw verify`):**
  - **Surefire (unit tests + `AssertionPresenceTests`):** domain & application unit tests plus static guard rejecting assertion-free tests (`#40`).
  - **Failsafe (PostgreSQL 17 Testcontainers integration & acceptance tests, `#38`):** repository/audit/Flyway persistence, security (`AuthorizationIT03Tests`), dashboard (`DashboardServiceIT04Tests`), web controllers (`TicketCreationIntegrationTests`, `RequesterPagesIntegrationTests`, `StaffQueueAndDashboardIntegrationTests`, `TicketDetailIntegrationTests`), scheduled automation (`TicketAutomationIntegrationTests`), and end-to-end acceptance scenarios (`AcceptanceScenariosIntegrationTests` `AT-01`..`AT-03`, `#39`).
  - **Coverage:** JaCoCo enforces `≥ 80%` line coverage on `edu.university.helpdesk.domain` and `application` in every CI run; CI pipeline v2 (`#45`) uploads JUnit XML and JaCoCo HTML reports even when tests fail.
- **Controlled Fault Injection ([fault-injection.md](testing/fault-injection.md), `#41`):** Mutating `at.isAfter(deadline)` to `!at.isBefore(deadline)` in `SlaRules.state` on an isolated clone caused **17 of 366** domain tests to fail immediately, confirming boundary test effectiveness.
- **Defect Learning ([defect-log.md](process/defect-log.md), `#63`):** Four genuine major defects (`DEF-01` Spring wiring bean scope, `DEF-02` `requesterId` parameter spoofing, `DEF-03` duplicate `users` row race, `DEF-04` inactive manager assignment) were all caught **before merge** by CI or code review, and fixed with regression tests; `DEF-01` led to `PI-02`.
- **Independent Clean-Clone Setup ([independent-setup-log.md](operations/independent-setup-log.md), `#52`):** Executed by Ahmet (non-author of `setup-guide.md`) on Microsoft Windows 11 Pro (`10.0.26300`) with Docker Desktop `4.103.0` + Git Bash: clone → `.env` → `docker compose up --build -d --wait` → `scripts/smoke-test.sh` → `scripts/reset-demo-data.sh` completed in **2 min 11 s (`130.7 s`)**; three real Windows Docker/WSL setup issues and Compose automation override steps were added back into `setup-guide.md` and `user-guide.md`.
- **Non-Functional Requirement Checks (`#43`, PR `#156`, `docs/testing/nfr-checks.md`, 2026-12-30 on `main` `16e40f4`, Apple M4, Docker Compose):**
  - **`NFR-01` (Performance):** **Met** — 95% of requests within **196 ms** (threshold: 500 ms) with 20 concurrent virtual users, 1,000 synthetic tickets, 0 errors.
  - **`NFR-02` (Reliability / Concurrency):** **Met** — **40 of 40** rounds committed exactly 1 valid update under 10 parallel conflicting requests (`@Version` optimistic locking).
  - **`NFR-03` (Security / Privacy):** **Met** — **22** automated security tests passed, `/actuator/env` returns `404`, 0 secrets/personal data.
  - **`NFR-04` (Usability):** **Not met** — 2 of 3 evaluators attempted the walkthrough, 1 completed all steps (both team members rather than external evaluators): Ahmet on 2026-12-30 (`2 min 17 s` submit→close; `3 min 20 s` from the initial sign-in slip under `tech1`, `0` validation errors, all steps completed) and Turhan on 2026-12-30 (`#43`, PR `#160`: `3 min 57 s`, `1` wrong input, final confirm-and-close step not completed); target `≥ 3` external/peer evaluators completing all steps in `≤ 3 min` without external help (`#43`, `docs/testing/nfr-checks.md`).
  - **`NFR-05` (Maintainability / Testability):** **Met** — **99.5%** line coverage on `domain` + `application` (threshold: 80%), 0 direct `now()` calls in `domain`.
- **Rollback, Release Packaging & Evidence Index:**
  - **Rollback procedure and rehearsal (`#53`, PR `#155` merged 2026-12-30, follow-up PR `#157`):** documented and rehearsed ([docs/operations/rollback.md](operations/rollback.md)).
  - **Evidence index & license inventory (`#59`, PR `#158`, merged 2026-12-30):** completed in [docs/evidence-index.md](evidence-index.md) and [docs/operations/licenses.md](operations/licenses.md).
  - **Versioned releases (`#50`):** release workflow verified with `v1.0.0-rc.1` / `v1.0.0-rc.2`, **`v1.0.0`** tagged on 2026-12-30 (`7f84992`), **`v1.0.1`** published on 2026-12-31 (`ccb1e22`), and final release **`v1.0.2`** published on 2027-01-01 (`f30afa4`).
- **Final Client Acceptance ([CF-03](requirements/client-feedback/CF-03-2027-01-01.md)):** On 2027-01-01, after an un-timed final review of the running `v1.0.2` Docker Compose build (`f30afa4`) — building on earlier development runs and screenshots — simulated client Efe (`STK-03`, University IT Manager) accepted the MVP in writing (`19:08` Istanbul) and reconfirmed acceptance after explicit disclosure of the two known gaps (`UR-06` per-ticket badge and `NFR-04`, `19:22` Istanbul).

---

## 6. Known Limitations

Full operational list in [docs/operations/known-limitations.md](operations/known-limitations.md):
1. `campusWideOutage` flag exists in domain/service layers (`SR-13`) but is not yet exposed on a web form.
2. Individual ticket pages do not yet display live deadline/warning/overdue badges (overdue count is shown on `/manager/dashboard`); `UR-06` is therefore met only in part.
3. Synthetic demo accounts share a published local-only password; no self-registration or password reset; Docker Compose serves plain HTTP (demo/local use only).
4. Static holiday list covers 2027 whole days only (`helpdesk.public-holidays`).
5. Rolling back the application container image does not automatically roll back Flyway database schema migrations.

---

## 7. Process Learning and Continuous Improvement ([process-improvements.md](process/process-improvements.md))

- **`PI-01` (Review bottleneck → Kanban policy v1.1, PR `#90`):**
  - *Before:* Review exceeded WIP limit 2 in 7/8 snapshots of week 01 and for 83% of week 02 before v1.1; in week 01, approval→merge waited up to 41 h (`#71`), and only 29% of completed items had measurable cycle time.
  - *After (Week 03):* 100% of 39 merged PRs met the 24 h merge SLA (max 16.6 h), measurable cycle time rose to **86%** (32/37), and 0 items were pulled from Ready while Review was over its limit. Status-history tracking also exposed a 39 h 56 min batch breach that periodic snapshots missed — teaching the team to measure flow from status history rather than sparse snapshots. Review was still over its limit for 25% of week 03 (41.8 of 168 h) and for 6% of week 04 (6.5 of 110.4 h, until 1 Jan, 14:21; [week-04.md](process/flow-metrics/week-04.md)).
- **`PI-02` (CI catching integration failures after PR open → pre-PR `./mvnw verify` rule):**
  - *Trigger:* `DEF-01` (PR `#107` CI failure after running only unit tests locally).
  - *Action:* Step 1 (`PR #116`) required full `./mvnw verify` for Spring wiring changes (3/7 PRs documented it); Step 2 (`PR #143`) expanded the rule to every code PR with a PR template verification line (`#64`).
  - *Result (28–31 Dec):* 4 of 4 code PRs documented a full verify at opening (before step 2: 8 of 16), 2 of them for the exact last commit; no unplanned CI failure. Four PRs are too few to prove an effect.

---

## 8. Final Delivery Checklist (1 Jan 2027)

- [x] Final report (`docs/final-report.md`) and 15-minute demo script (`docs/demo-script.md`) prepared (`#58`)
- [x] Timed rehearsal held on 2026-12-31 (`14:00` Istanbul, `v1.0.0`, **`14 min 42 s`**, all 4 members) and recorded in `docs/demo-script.md` §4
- [x] Final CP6 evidence (`#64`, `contributions.md`, `week-04.md`, `risk-register.md`, final release `v1.0.2` tag `f30afa4`) merged on `main` (evidence index updated for `v1.0.2` under `#59`)
- [x] Final client acceptance recorded with simulated client Efe (`STK-03`) on 2027-01-01 (`19:08` and `19:22` Istanbul, including known gaps `UR-06`/`NFR-04`, [CF-03](requirements/client-feedback/CF-03-2027-01-01.md))
- [x] Public read access to the repository and the board (`#66`, `DEC-016`); the instructor has not confirmed it yet
- [ ] Progress report PDF (`#57`, `docs/progress-report.md`) included alongside final report in the 1 Jan 2027 Teams submission
