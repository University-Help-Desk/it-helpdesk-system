# Architecture Description

| | |
|---|---|
| Work item | #15 (BL-15) |
| Status | v1.0 – compared with the code of release v1.0.1 on 2026-12-31 |
| Stack | Java 21, Spring Boot 4.2.0, Maven, JUnit 5, PostgreSQL, Docker Compose, GitHub Actions (DEC-006); server-rendered Thymeleaf pages (DEC-007) |

## 1. Context and constraints

One Spring Boot application serves the web pages and holds all business rules. A relational database stores
tickets, users and audit history. There are no external systems: e-mail, notifications and identity
providers are out of scope (README, ELI-01 AS-01, AS-03).

Constraints that shape the design:

- **Testability of time rules.** Deadlines, 3-day and 7-day rules and the reopen window must be testable
  without waiting (assignment §4, ELI-01 AS-04).
- **Rules before framework.** Core rules (transitions, permissions, reopening, deadlines) are developed
  test-first and must be testable without starting Spring or a database.
- **One deployable unit.** One image and one CI build (DEC-007).
- **Authentication** uses Spring Security form login with seeded synthetic users (DEC-008); the application layer only needs "the current user and role" as input (`CurrentUser`).

## 2. Components and responsibilities

The code is split into five packages.

| Package | Responsibility | Depends on |
|---|---|---|
| `web` | HTTP and Thymeleaf pages: reads input, validates its format, calls the application layer, shows results and error messages. Contains no business rules. | `application`, `domain` types; `security` for the current user; `persistence` in one place (section 6) |
| `application` | Use cases: create a ticket (`TicketCreationService`), assign, change status, reopen, resolve, cancel, set priority (`TicketService`), read tickets and queues (`TicketQueryService`, `StaffQueryService`), dashboard counts (`DashboardService`), timed closing and escalation (`TicketAutomationService`). Loads and saves tickets, calls domain rules, writes the audit entries, runs one transaction per change of a ticket by a user. | `domain`, `persistence` |
| `domain` | Business rules and concepts: `Ticket`, `Status`, `Priority`, `Role`, transition rules (FS-01), reopen limits, SLA deadlines, escalation. The current time is passed in by the caller (ADR-002). Pure Java; no Spring, no database. | nothing |
| `persistence` | Spring Data JPA repositories for PostgreSQL; entities map tickets, users and audit entries to tables and to the domain `Ticket`. | `domain` |
| `security` | Spring Security configuration (form login, page access by role), the `UserDirectory` that reads the accounts from the `users` table (`DatabaseUserDirectory`) and the mapping from Spring authorities to the domain `Role` (`AuthorityRoleMapping`). Business permissions stay in `domain`. | `application`, `domain`, `persistence` |

Main direction: `web → application → persistence → domain`. The application layer also calls the domain directly, and `domain` depends on no other package. `security` sits next to `web` and gives the application layer the current user.

## 3. Interfaces

| Interface | Kind | Description |
|---|---|---|
| Browser ↔ `web` | HTTP, HTML forms | Requester, Technician and Manager use the same application with role-specific pages. |
| `application` → `persistence` repositories | Spring Data JPA interfaces (`TicketRepository`, `TicketAuditRepository`, `UserRepository`) | Implemented by Spring Data; replaced by mocks in unit tests. |
| Time source | `java.time.Clock` (JDK) | Injected where time is needed; production uses `Clock.systemUTC()`, tests use `Clock.fixed()` or `Clock.offset()` (ADR-002). |
| Health check | `GET /actuator/health` | Used by the smoke test and the deployment check. |
| Database | PostgreSQL via JDBC | Started with Docker Compose next to the application. |

## 4. Runtime view (short)

*Change status:* page → `web` checks format → `TicketService` with the ticket id and the version the user saw →
loads ticket, rejects an older version (ADR-003) → domain rule checks role, guard and time (FS-01) → on success the ticket and an audit entry are
saved in one transaction; on failure nothing is saved and an error code is returned to the page.

*Timer:* `TicketAutomationScheduler` starts `TicketAutomationService` every 5 minutes (`helpdesk.automation.interval`) → tickets
that are due are closed (SR-08, SR-10) or escalated (SR-14) by the domain rules, with an audit entry without a user.

Sequence diagrams for create ticket (SD-1) and a failure path (SD-2) are in [sequence-diagrams.md](uml/sequence-diagrams.md).

## 5. Decisions and trade-offs

| ADR | Decision | Status |
|---|---|---|
| [ADR-001](adr/ADR-001-business-rules-in-domain-layer.md) | Business rules live in a framework-free domain layer | Accepted |
| [ADR-002](adr/ADR-002-injectable-clock.md) | Time comes from an injected `java.time.Clock` | Accepted |
| [ADR-003](adr/ADR-003-optimistic-locking.md) | Concurrent changes are detected with optimistic locking | Accepted |

Related earlier decisions: DEC-006 (stack), DEC-007 (Thymeleaf instead of a separate SPA).

## 6. Open points

- The first draft planned repository interfaces in `domain`. The code uses the Spring Data repositories of `persistence` directly in the application layer. The rules stay free of frameworks (ADR-001), but the use cases depend on JPA.
- `TicketSubmissionController` reads the created ticket for the confirmation page directly from `TicketRepository` instead of through the application layer.
- Whether the SLA targets become configuration or database data (ELI-01 F-06); today they are in `SlaRules`. The public holidays are configuration (`helpdesk.public-holidays`, FS-02 A-13); only whole days are supported, so the half days before the religious holidays and before 29 October count as business time.
