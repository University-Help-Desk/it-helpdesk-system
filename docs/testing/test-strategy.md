# Test Strategy

| | |
|---|---|
| Work item | #37 (BL-36) · course IDs CC-30, CC-33 |
| Version / status | 1.0 – 2026-12-27; agreed with the approval of its pull request |
| Author | Turhan Gündüzoğlu |
| Related | [Coverage scope](coverage.md) · [TDD evidence register](tdd-evidence/README.md) · [CONTRIBUTING.md](../../CONTRIBUTING.md) section 4 · [ADR-002 (injectable clock)](../architecture/adr/ADR-002-injectable-clock.md) |

**Written late.** #37 asks for this document before the first TDD cycle. The first cycle ran on 14 Dec 2026 (TDD-03),
so this was not met. The rules for TDD commits, tags and real RED output were already in CONTRIBUTING.md section 4 since
8 Dec 2026 and were used for all cycles. This document describes how the team tests today; it does not claim that it
existed earlier.

## 1. Goals

- Every business rule (permissions, lifecycle, deadlines, escalation, reopening) has automated tests that fail when the
  rule is broken.
- A test can be traced to its requirement or work item.
- The result does not depend on the real time, on the order of the tests or on data of another run.

## 2. Test levels

| Level | What it checks | How | ID | Examples |
|---|---|---|---|---|
| **Unit** | One rule of the `domain` package, or the logic of one service in `application` | JUnit 5 without Spring; services get mocked repositories (Mockito) | TDD-xx for a documented cycle, otherwise none | `SlaStateTest`, `TransitionTableTest`, `TicketServiceTest` |
| **Integration** | The parts together: Spring, Flyway, PostgreSQL 17, security and web pages | `@SpringBootTest` with Testcontainers, `MockMvc` for web requests | IT-01 to IT-04 for the four named scenarios, otherwise none | see section 3 |
| **Acceptance** | A complete workflow from [SC-01 to SC-03](../requirements/scenarios.md) | `@SpringBootTest` with Testcontainers and a controlled clock (#39) | AT-01 to AT-03 | `AcceptanceScenariosIntegrationTests` |

Most tests are unit tests, because the business rules are plain Java without a framework (ADR-001). We use real
PostgreSQL instead of an in-memory database, because constraints and migrations are part of what is tested.

Separate checks, each with its own record: [fault injection](fault-injection.md) (#41),
[non-functional requirements](nfr-checks.md) (#43) and the [requirement change CHG-01](requirement-change-evidence.md) (#42).

## 3. Naming and traceability

- Unit test class: `<Class or rule>Test`. Integration test class: `<Topic>IntegrationTests` or `<Topic>IT0nTests`.
- The name decides when a test runs (#38):

| Class name | Maven plugin | Command |
|---|---|---|
| `*IntegrationTests`, `*IT0?Tests` | Failsafe | `./mvnw verify` |
| all other test classes | Surefire | `./mvnw test` and `./mvnw verify` |

- The method name states the expected behaviour, for example `thirdReopenAttemptIsRejectedWithE05AndLeavesStatusUnchanged`.
- The class comment, the method comment or the display name gives the requirement, specification rule or issue
  (`SR-14`, `FS-02 R-04`, `#33`) and the test ID, if there is one.
- The [traceability matrix](../requirements/traceability-matrix.md) links each requirement to its tests.

| ID | Scenario | Test |
|---|---|---|
| IT-01 | A new ticket is stored in PostgreSQL and read back | `TicketRepositoryIntegrationTests` |
| IT-02 | Creating a ticket through the web form; rejected input stores nothing | `TicketCreationIntegrationTests` |
| IT-03 | Access rules: pages by role, and a user without the right role cannot change a ticket | `AuthorizationIT03Tests`, `TicketServiceIntegrationTests` |
| IT-04 | Dashboard counts from stored tickets, for managers only | `DashboardServiceIT04Tests` |

Docker must be running for `./mvnw test` and `./mvnw verify`, because a few Surefire tests also start the application
(for example `WalkingSkeletonTests`). A single unit test runs without Docker: `./mvnw test -Dtest=SlaStateTest`.

## 4. Time

- Production code never reads the system time directly. The only place is the `Clock` bean in `ClockConfiguration`;
  services use this clock and pass the time to the domain methods (ADR-002, NFR-05).
- Tests use fixed times or `Clock.fixed(...)`. A test that needs a moving time sets it itself.
- Every time limit is checked **just before, exactly at and just after** the limit. Example: a High ticket at 11:00:00
  (`Warning`) and at 11:00:01 (`Overdue`).
- `Thread.sleep` is not allowed.
- Times in tests are in Europe/Istanbul, or the comment says that they are in UTC.

## 5. What a feature pull request must test

| Case | Question | Example |
|---|---|---|
| Valid case | Does the rule work, and is the result stored? | `TicketRepositoryIntegrationTests` |
| Invalid input | Is wrong or missing input rejected, and does the ticket stay unchanged? | `TicketTest` |
| Boundary | Is the result right directly before, at and after the limit? | `SlaStateTest`, `TicketReopenTest` |
| Unauthorised actor | Is a wrong role, or a user who does not own the ticket, rejected? | `AuthorizationIT03Tests`, `TicketOwnershipTest` |
| State change | Do status, history and time have the expected values afterwards? | `TransitionTableTest`, `TicketHistoryTest` |

If a case does not apply, the pull request says why. Every test needs a meaningful assertion; `AssertionPresenceTests`
fails the build if a test method has none, and the reviewer checks whether the assertion is useful. A corrected defect
gets a regression test and an entry in the [defect log](../process/defect-log.md).

Test data is synthetic. Integration tests must not depend on rows that another test left behind.

## 6. TDD evidence

The core business rules are developed Red → Green → Refactor. The team documents at least five cycles, and every
member owns at least one:

| Cycle | Rule | Issue | Owner |
|---|---|---|---|
| TDD-01 | Required fields of a new ticket | #23 | Ahmet Murat Akarsu |
| TDD-02 | Who may assign a ticket to whom | #26 | Cem Ayyıldız |
| TDD-03 | Permitted status changes | #27 | Rıdvan Şevki Karslı |
| TDD-04 | Deadlines and overdue tickets | #31 | Turhan Gündüzoğlu |
| TDD-05 | Limit of two reopens and the time window | #29 | Ahmet Murat Akarsu and Rıdvan Şevki Karslı (pair) |

Steps of a documented cycle:

1. **RED.** Write the test. Add only the code that it needs to compile, without the rule. Run it and save the output:
   `./mvnw -B test -Dtest=<Class> 2>&1 | tee red.log`. Commit, set the tag `tdd/TDD-NN-red` and push **before** writing the rule.
2. **GREEN.** Write the rule without changing the test. Run the same command, commit and tag `tdd/TDD-NN-green`.
3. **REFACTOR.** Improve the code while the tests stay green and tag `tdd/TDD-NN-refactor`, or write down why there is no such step.
4. Add the cycle to the [register](tdd-evidence/README.md) with the template there.

RED evidence is valid only if

- the output comes from a run of the RED revision (saved log or CI run) and is **never written or reconstructed afterwards**;
- the failure is an assertion failure caused by the missing rule, not a compile error, a missing container or another
  problem of the environment;
- another person can check it: the tag exists on GitHub, so anyone can check out the RED revision and run the test again.

CI runs for every push and never cancels a run, so a RED commit that is pushed on its own gets its own failed run.
`main` must always pass; a RED commit may only live on a feature branch.

## 7. Coverage

At least 80 % line coverage of the `domain` and `application` packages, checked by JaCoCo in `./mvnw verify` (NFR-05).
The build fails below this value. Not measured are the main class, `web`, `persistence`, `security` and `config`; the
integration tests cover them. Reasons and figures are in [coverage.md](coverage.md). Coverage shows code without tests.
It does not prove that a test is good.

## 8. When tests run

| When | What |
|---|---|
| While working | The affected test class |
| Before opening a pull request with code, and before requesting another review | The full `./mvnw verify`: a local run with Docker, or the CI run of the branch push (CONTRIBUTING.md section 5) |
| Every push and every pull request | GitHub Actions: `./mvnw verify` and the image build; test and coverage reports are kept for 30 days |
| Before merging | CI is green and another member has approved |

A failed run on CI is recorded in [ci-failures.md](../operations/ci-failures.md) if there is something to learn from it.
