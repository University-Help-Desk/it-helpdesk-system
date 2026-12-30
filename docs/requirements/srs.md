# Software Requirements Specification – IT Help Desk

| | |
|---|---|
| Version | 1.6 |
| Date | 2026-12-30 |
| Work item | #13 (BL-13) · course ID CC-20 |
| Authors | Rıdvan Şevki Karslı (structure and chapters 1, 2, 3, 6, 7, 9); content from the requirements baseline of Ahmet Murat Akarsu (#7) |
| Status | Baseline v1.0 is **Approved** as of 2026-12-23 following validation in #11 ([REV-01](reviews/REV-01.md) with the simulated client, [REV-02](reviews/REV-02.md) with the independent reviewer): `UR-01` … `UR-07`, `SR-01` … `SR-16`, `NFR-01` … `NFR-05` and `ODR-01` … `ODR-04` are `Approved`; `SR-17` is `Deferred (v2)`. |

This SRS follows the course Chapter 4 structure. It **links** to the detailed files instead of copying
them; the linked file is the single source of truth for its content. Every later change to this document
raises the version (chapter 10).

## 1. Introduction and purpose

### 1.1 Purpose
This document states what the IT Help Desk system shall do, for whom, and under which constraints. It is
the common reference for the development team, the course instructor, the independent reviewer and the
simulated client.

### 1.2 Product overview
The system is a web application in which university students and staff report IT incidents and service
requests, and an IT support unit triages, assigns, resolves and monitors them. It gives one auditable
workflow from submission to closure, enforces who may do what, and tracks response and resolution
deadlines in business hours. The product context and problem statement are in the
[topic proposal](proposal.md) (sections 3–4).

### 1.3 Intended readers
| Reader | Uses this document to |
|---|---|
| Development team (4 members) | Understand scope and find the detailed requirement, specification or model |
| Simulated client (IT Manager, role-played by Efe) | Check that the stated rules match what he described in the interview |
| Independent reviewer (Ömer) | Review validity, consistency, completeness and traceability (#11) |
| Course instructor | Judge scope, feasibility and evidence |

### 1.4 Conventions and identifiers
| Prefix | Meaning | Where defined |
|---|---|---|
| `UR-nn` / `SR-nn` | User / system requirement | [requirements-catalog.md](requirements-catalog.md) |
| `NFR-nn` | Measurable non-functional requirement | [requirements-catalog.md](requirements-catalog.md) |
| `ODR-nn` | Organizational development requirement (process) | [requirements-catalog.md](requirements-catalog.md) |
| `FS-nn`, `T-nn`, `E-nn`, `A-nn` | Form-based specification, transition, error code, assumption | [specifications/](specifications/README.md) |
| `SC-nn` | Detailed scenario | [scenarios.md](scenarios.md) |
| `ELI-nn`, `F-nn`, `Q-nn`, `UQ-nn` | Elicitation record, finding, question, unresolved question | [elicitation/](elicitation/README.md) |
| `STK-nn` | Stakeholder | [stakeholder-register.md](stakeholder-register.md) |
| `DEC-nn`, `ADR-nn` | Decision, architecture decision | [decision-log.md](../process/decision-log.md), [adr/](../architecture/adr/README.md) |

Requirement statements use "shall". Times in examples use an injected clock (`ELI-01 AS-04`).

### 1.5 References
- [Topic proposal](proposal.md), [scope, MVP and feasibility](scope.md), [stakeholder register](stakeholder-register.md)
- Elicitation: [ELI-01 interview](elicitation/ELI-01-interview.md), [ELI-02 document analysis](elicitation/ELI-02-document-analysis.md)
- Specifications: [FS-01 ticket transition](specifications/FS-01-ticket-transition.md), [FS-02 deadline and overdue](specifications/FS-02-deadline-overdue.md)
- [Requirements catalog](requirements-catalog.md), [scenarios](scenarios.md), [traceability matrix](traceability-matrix.md), [change log](change-log.md)
- [Architecture description](../architecture/architecture.md), [UML models](../architecture/uml/README.md), [test strategy](../testing/test-strategy.md)

## 2. Scope, system boundary, out-of-scope items and feasibility

This chapter is the summary. Problem and intended outcome, the README capabilities adjusted after the interview, the named deferred features, the six-dimension feasibility table and the open scope points are in [scope.md](scope.md) (#6).

### 2.1 Inside the system
Taken from [proposal §5–6](proposal.md):
1. Ticket creation with validation (five fixed categories, request type Incident / Service Request, location, description, workflow-blockage flag).
2. Classification: four priority levels, set only by IT staff, starting as `Unset`.
3. Assignment and reassignment by IT managers; self-assignment and reasoned reassignment by technicians.
4. A controlled lifecycle: `Open`, `Assigned`, `In Progress`, `Waiting for Requester`, `Resolved`, `Closed`, `Cancelled`, with a mandatory resolution note, confirmation or automatic closure, cancellation with a reason, and bounded reopening.
5. Response and resolution deadlines in business hours, warning at 80 %, overdue highlighting, pause while waiting for the requester.
6. A manager dashboard with open, unassigned, overdue and resolved counts.

### 2.2 System boundary and external parties
| Outside the system | How it is handled |
|---|---|
| University identity provider (SSO / LDAP) | Not integrated; seeded synthetic accounts for the three roles (`ELI-01 AS-01`, `SR-16`) |
| E-mail, SMS, push notifications | Not integrated; warnings and overdue alerts are shown in the application (`ELI-01 AS-03`) |
| Real university data and staff | Not used; only synthetic data |

### 2.3 Out of scope
Listed in [proposal §7](proposal.md): automatic diagnosis or AI classification, asset management, real
notification services, enterprise identity providers, multi-tenancy, paid hosting and complex reporting.
Secondary dashboard analytics are lower priority (`SR-17`, `Deferred (v2)`). **Automatic priority escalation** was excluded from baseline v1.0 (`ELI-01 AS-05`, `F-13`) and subsequently approved via `CHG-01` (#115, `CF-01`, `DEC-009` Accepted) and implemented in `#32` (`SR-14` v1.1).

### 2.4 Feasibility
- **Time and team:** four members, active window 8 Dec 2026 – 1 Jan 2027 with checkpoints CP1–CP6 (`DEC-001`, `RISK-01`). The scope is limited to the six capabilities above, and extras are deferred first ([risk register](../process/risk-register.md), `RISK-01`).
- **Technology:** one web application with one relational database and no external integration. The stack (Java 21, Spring Boot, PostgreSQL, Maven, GitHub Actions) is fixed in `DEC-006` and described in the [toolchain](../architecture/toolchain.md); a walking skeleton already builds and passes CI.
- **Testability:** the time-dependent rules can be tested without waiting because time comes from an injected clock ([ADR-002](../architecture/adr/ADR-002-injectable-clock.md)).
- **Main risks:** the compressed window, availability of the simulated client, review queues and loss of TDD evidence; each has an owner and mitigation in the [risk register](../process/risk-register.md).

## 3. Stakeholders and glossary

### 3.1 Stakeholders
Six stakeholders (requester, IT technician, IT manager, affected department, instructor, independent
reviewer) with goals, conflicts and decision authority are listed in the
[stakeholder register](stakeholder-register.md). The IT manager (`STK-03`) is **simulated**, role-played by
Efe, and is marked as such everywhere (`DEC-011`).

### 3.2 Glossary
| Term | Meaning in this project | Source |
|---|---|---|
| Ticket | One reported problem or request with a unique ID, status, priority, history and optional assignee | `SR-03` |
| Incident / Service request | The two request types; a separate field from the category | `ELI-01 F-01` |
| Requester | A student or staff member who submits and follows tickets | `STK-01` |
| IT technician | Support staff who work on assigned tickets | `STK-02` |
| IT manager | Client role that sets rules, assigns and monitors tickets | `STK-03` |
| Category | One of Network/Wi-Fi, Hardware, Software, Account/Password, Classroom Equipment | `SR-02` |
| Priority | `Unset` (initial), `Low`, `Medium`, `High`, `Critical`; set only by IT staff | `ELI-01 F-04, F-05` |
| Status | One of `Open`, `Assigned`, `In Progress`, `Waiting for Requester`, `Resolved`, `Closed`, `Cancelled` | [FS-01](specifications/FS-01-ticket-transition.md) |
| Resolved / Closed | Resolved: the technician reports the fix. Closed: final state after confirmation or automatic closure | `ELI-01 F-09` |
| Cancelled | The requester withdraws the ticket before it is Resolved or Closed, with a reason | `ELI-01 F-11` |
| Reopen | Moving a Resolved or Closed ticket back to work; at most 2 times and, once Closed, within 7 calendar days from `Closed`, inclusive through 23:59 Europe/Istanbul on day 7 | `ELI-01 F-10`, `REV-01-01`, `REV-01-02` |
| Business hours | Monday–Friday 08:30–17:30, excluding public holidays; Critical campus-wide outages run 24/7 | `ELI-01 F-06` |
| Campus-wide outage | A Critical ticket flagged by IT staff at triage as affecting the whole campus (flag `campusWideOutage`) | `ELI-01 F-06`, `REV-01-05` |
| Response deadline | Time by which work on a ticket must start, from the priority target | [FS-02](specifications/FS-02-deadline-overdue.md) |
| Resolution deadline | Time by which the ticket must be resolved, from the priority target | [FS-02](specifications/FS-02-deadline-overdue.md) |
| SLA clock | Measures time against the deadlines; paused while the ticket waits for the requester | `SR-08` |
| Warning | Ticket has used at least 80 % of its response or resolution target | `SR-14` |
| Overdue | The deadline has passed (`now` is strictly after the deadline); highlighted for the manager | `SR-14`, `FS-02 A-16` |
| Escalation | Raising attention to an overdue ticket. Manual in baseline v1.0; from `SR-14` v1.1 (`CHG-01` #115 / #32, `CF-01`), running overdue tickets auto-escalate priority +1 level at most once per ticket (`campusWideOutage` stays `false`) with a `SYSTEM` audit entry | `CHG-01`, `DEC-009` (Accepted), `SR-14` v1.1 |
| Audit entry | Unchangeable record of one assignment, status or priority change with actor, time and note | `SR-09` |
| Clock | Injected time source (`java.time.Clock`) so that time rules are testable | [ADR-002](../architecture/adr/ADR-002-injectable-clock.md) |
| Simulated client | A role-player (Efe) who stands in for the university IT manager; his statements are not evidence from a real organization | `DEC-011` |
| Baseline | The agreed set of requirements at one version; changes after it go through the [change log](change-log.md) | – |

## 4. User requirements
Seven user requirements (`UR-01` … `UR-07`) are in the [requirements catalog §1](requirements-catalog.md). In short:

| Group | Requirements | What users need |
|---|---|---|
| Report and track | `UR-01` | A requester reports an incident or request and follows status and history |
| Triage and ownership | `UR-02`, `UR-03` | IT staff set priority; managers and technicians assign and reassign tickets |
| Work and resolve | `UR-04` | A technician moves a ticket through the work, asks the requester, resolves with an explanation |
| Close, cancel, reopen | `UR-05` | A requester confirms, cancels or (within limits) reopens |
| Deadlines and oversight | `UR-06`, `UR-07` | Staff are warned about deadlines; the manager sees the core ticket counts on a dashboard |

## 5. System requirements
Seventeen system requirements (`SR-01` … `SR-17`) are in the [requirements catalog §2](requirements-catalog.md), each with source, rationale, priority, verification method and linked tests.

| Group | Requirements | Detail in |
|---|---|---|
| Ticket intake | `SR-01`, `SR-02`, `SR-03` | Validation, categories, initial state |
| Priority and assignment | `SR-04`, `SR-06` | Who may set priority and assign |
| Lifecycle | `SR-05`, `SR-07`, `SR-10`, `SR-11`, `SR-12` | Allowed transitions, resolution note, closure, reopen limits, cancellation; [FS-01](specifications/FS-01-ticket-transition.md) |
| Time rules | `SR-08`, `SR-13`, `SR-14` | Pause, auto-close, deadlines, warning, overdue; [FS-02](specifications/FS-02-deadline-overdue.md) |
| Accountability | `SR-09` | Audit entries |
| Access control | `SR-16` | Seeded accounts, roles, ownership checks |
| Dashboard | `SR-15`, `SR-17` | Core counts (`Must`); secondary analytics are `Deferred (v2)` |

Organizational development requirements (`ODR-01` … `ODR-04`: peer review, CI, test-first cycles, AI-use log) are in [catalog §4](requirements-catalog.md); they constrain how the team works, not what the product does.

## 6. External interfaces and constraints

### 6.1 Interfaces
| Interface | Description | Source |
|---|---|---|
| Web pages | Server-rendered Thymeleaf pages in the Spring Boot application, with role-specific views for requester, technician and manager | `DEC-007`, [architecture §3](../architecture/architecture.md) |
| Database | PostgreSQL through JDBC, started with Docker Compose next to the application; no other data store | [architecture §3](../architecture/architecture.md), `DEC-006` |
| Health check | `GET /actuator/health`; only `health` and `info` are exposed | `NFR-03`, [setup guide](../operations/setup-guide.md) |
| Configuration | Environment variables listed in `.env.example`; no secret in the repository | [setup guide](../operations/setup-guide.md), `DEC-012` |
| E-mail / SMS / SSO | **None**; no integration in v1.0 | `ELI-01 AS-01, AS-03` |

### 6.2 Constraints
- Java 21, Spring Boot 4.2.0, Maven, JUnit 5, PostgreSQL, GitHub Actions (`DEC-006`; [toolchain](../architecture/toolchain.md)).
- Business rules live in a framework-free domain layer ([ADR-001](../architecture/adr/ADR-001-business-rules-in-domain-layer.md)); concurrent changes are detected with optimistic locking ([ADR-003](../architecture/adr/ADR-003-optimistic-locking.md)).
- Only synthetic data; no real personal data or credentials (`NFR-03`).
- Process constraints (`ODR-01` … `ODR-04`) and the [Kanban policy](../process/kanban-policy.md).

## 7. Use cases, scenarios and models
| Artifact | Where | Covers |
|---|---|---|
| Use case diagram (actors, use cases, timer) and domain class diagram | [use-case-and-class-diagrams.md](../architecture/uml/use-case-and-class-diagrams.md) (#16) | Who does what; core domain classes |
| Ticket lifecycle state diagram | [state-ticket-lifecycle.md](../architecture/uml/state-ticket-lifecycle.md) (#18) | Statuses, transitions, guards |
| Sequence diagrams SD-1 (create ticket) and SD-2 (failed status change) | [UML index](../architecture/uml/README.md) (#17) | Normal and failure interaction |
| Detailed scenarios `SC-01` … `SC-03` | [scenarios.md](scenarios.md) | Normal lifecycle, unauthorized and invalid paths, deadline boundaries with concurrency |
| Form-based specifications | [FS-01](specifications/FS-01-ticket-transition.md), [FS-02](specifications/FS-02-deadline-overdue.md) | Transition rules and deadline rules with boundary cases |
| Architecture and decisions | [architecture.md](../architecture/architecture.md), [ADR-001](../architecture/adr/ADR-001-business-rules-in-domain-layer.md) … [ADR-003](../architecture/adr/ADR-003-optimistic-locking.md) | Layers and trade-offs |

## 8. Measurable non-functional requirements
Five requirements, each with an observable measure, a threshold and measurement conditions, are in the [requirements catalog §3](requirements-catalog.md):

| ID | Quality | Measure in short |
|---|---|---|
| `NFR-01` | Performance | 95 % of list and dashboard requests within 500 ms with 20 users and 1,000 tickets |
| `NFR-02` | Reliability / concurrency | Under 10 conflicting requests on one ticket exactly 1 update commits |
| `NFR-03` | Security / privacy | 100 % of unauthorized requests denied; Actuator limited to health and info; no real personal data or secrets |
| `NFR-04` | Usability | At least 3 evaluators each complete the workflow in the web pages (submit, assign, resolve with a note, confirm close) within 3 minutes and with at most 1 recoverable validation error |
| `NFR-05` | Testability | At least 80 % line coverage of core logic; no direct system-time call in the domain |

How they are checked: [nfr-checks.md](../testing/nfr-checks.md) and the [test strategy](../testing/test-strategy.md).

## 9. Assumptions, dependencies and open points

### 9.1 Assumptions
- Elicitation assumptions `AS-01` … `AS-05` in [ELI-01 §4](elicitation/ELI-01-interview.md): seeded accounts, mapping of "team lead" to IT manager, in-application alerts, injected clock, no automatic escalation in v1.0.
- Specification assumptions: `A-01` … `A-06` in [FS-01](specifications/FS-01-ticket-transition.md), `A-07` … `A-16` in [FS-02](specifications/FS-02-deadline-overdue.md) and `A-17` … `A-20` in [DT-01](specifications/DT-01-decision-table.md). Each file states which of them the validation reviews confirmed.
- Decisions that fixed ambiguities: `DEC-013` (manual priority) and `DEC-014` (concrete thresholds), see [catalog §5](requirements-catalog.md).

### 9.2 Dependencies
| Dependency | Effect |
|---|---|
| Simulated client (Efe) and independent reviewer (Ömer) | Validated the baseline in #11 on 2026-12-23 ([REV-01](reviews/REV-01.md), [REV-02](reviews/REV-02.md)); the client also decides on later requirement changes (`CHG-01`, `CHG-02`) |
| GitHub Free plan | No branch protection or secret scanning; replaced by team rules (`DEC-003`, `DEC-012`) |
| Course schedule | Active window 8 Dec 2026 – 1 Jan 2027 (`DEC-001`: the instructor accepted a compressed schedule for Kanban teams, verbal answer of 9 Dec 2026 reported by Cem Ayyıldız; the checkpoint dates are the team's working schedule) |
| Other work items | #16–#18 (models), #20 (database, locking), #25 (authorization), #39 (acceptance tests) |

### 9.3 Open points
The interview left seven questions open ([ELI-01 §5](elicitation/ELI-01-interview.md)). The validation review [REV-01](reviews/REV-01.md) answered six of them:

| ID | Question | Result |
|---|---|---|
| `UQ-01` | Start of the 7-day reopen window | Resolved: from `Closed`, inclusive through 23:59 Europe/Istanbul on day 7 (`REV-01-02`) |
| `UQ-02` | Calendar or business days | Resolved: calendar days (`REV-01-01`) |
| `UQ-03` | Technician specialization on self-assignment | Deferred ([scope](scope.md) O-3, D-3) |
| `UQ-04` | Cancellation reasons | Resolved: fixed list, free text only for "Other" (`REV-01-08`) |
| `UQ-05` | Secondary dashboard analytics | Resolved: not needed for the MVP; `SR-17` is `Deferred (v2)` (`REV-01-11`) |
| `UQ-06` | How a campus-wide outage is marked | Resolved: flag set by IT staff at triage (`REV-01-05`) |
| `UQ-07` | Status and reopening of a ticket closed without a reply | Resolved: `Closed`, and it can be reopened (`REV-01-03`) |

## 10. Change history
| Version | Date | Change | Work item |
|---|---|---|---|
| 0.1 | 2026-12-08 | Chapter structure only | #55 |
| 1.0 | 2026-12-21 | All chapters filled; requirements, scenarios and models linked | #13 |
| 1.1 | 2026-12-23 | §9.2: the instructor accepted a compressed schedule for Kanban teams (`DEC-001`); no requirement changed | #1 |
| 1.2 | 2026-12-23 | Chapter 2 links the new scope document (deferred features, feasibility, open scope points) | #6 |
| 1.3 | 2026-12-25 | Status row updated to Baseline v1.0 Approved (`SR-17` Deferred to v2) after validation reviews `REV-01` and `REV-02` | #11 |
| 1.4 | 2026-12-26 | Updated §2.3 and §3.2 Glossary for approved and implemented `CHG-01` (`SR-14` v1.1 priority-based automatic escalation) | #115, #32 |
| 1.5 | 2026-12-29 | Recorded client-approved `CHG-02` (`NFR-03` `1.0 → 1.1`, `CF-02`): HTTP `404` allowed on single-ticket endpoints (`/tickets/{id}`) to hide ticket existence | #150, #34 |
| 1.6 | 2026-12-30 | §3, §5, §8 and §9 aligned with the decisions of `REV-01` and `REV-02` (resolved questions, `NFR-04` summary, `SR-17`); no requirement changed | #112 |

Requirement changes after baseline v1.0 are recorded in the [requirements change log](change-log.md), with
old and new versions of the affected requirements. The [traceability matrix](traceability-matrix.md) links requirements to issues, pull requests and tests.
