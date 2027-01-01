# Topic Proposal – IT Help Desk and Service Request Workflow

| | |
|---|---|
| Work item | #2 (BL-02) · course ID CC-48 (Assignment §14) |
| Course / Project | Software Engineering Semester Project · Topic 4 |
| Active Window | 8 Dec 2026 – 1 Jan 2027 (compressed schedule, CP1–CP6; `DEC-001`) |
| Date | 2026-12-12 |
| Status | Final – reviewed in PR #78; part of the submission on 1 Jan 2027 |

## 1. Team Members and Method

| Role | Member | Primary Ownership | TDD Cycle |
|---|---|---|---|
| Member A | Ahmet Murat Akarsu | Client contact, elicitation, requirements catalog, scenarios, change log | TDD-01 |
| Member B | Cem Ayyıldız | Repository standards, CI/CD, Docker, build/run documentation, integration | TDD-02 |
| Member C | Rıdvan Şevki Karslı | SRS, UML models, ticket transition spec (`FS-01`), domain model, ADRs | TDD-03 |
| Member D | Turhan Gündüzoğlu | Kanban board, flow metrics, deadline/decision specs (`FS-02`, `DT-01`), defect log, process improvements | TDD-04 |

*(TDD-05 is completed in a pair with both contributions recorded.)*

**Chosen Method – Kanban:** We selected **Kanban** with explicit workflow columns (`Backlog → Ready → In Progress → Review → Done`), WIP limits (**In Progress: 3**, **Review: 2**), a Definition of Ready, a Definition of Done, and weekly flow metrics (WIP, throughput, cycle time, work item age, bottlenecks). Kanban fits our 4-student team and our IT help desk domain because both the product and our development work are continuous request/ticket workflows where controlling queue buildup and review bottlenecks matters more than fixed-length Sprint velocity. Full policies and review rotation live in [docs/process/kanban-policy.md](../process/kanban-policy.md) and [docs/process/definition-of-done.md](../process/definition-of-done.md).

## 2. Client Profile

Our client is a **University IT Support Unit** responsible for handling technical incidents and service requests from students and university staff across campus classrooms, laboratories, and online services. Because a real university IT representative was unavailable within the compressed project window, the IT Manager role (`STK-03`) is **explicitly simulated** by an external non-team role-player (**Efe**), recorded in [docs/requirements/stakeholder-register.md](stakeholder-register.md) and `DEC-011` ([docs/process/decision-log.md](../process/decision-log.md)). All domain rules are elicited directly from Efe and documented without fabricating statements ([ELI-01](elicitation/ELI-01-interview.md)).

## 3. Problem

Without a structured service-desk workflow, university IT requests arrive through ad-hoc channels (email, chat, walk-ins). Tickets are missing essential information (such as building/room location), requesters mark every issue as urgent, response targets are not tracked against working hours, technicians lack clear transition/reopen rules, and the IT Manager has no real-time visibility into unassigned or overdue tickets.

## 4. Expected Value

The system provides one reliable, auditable end-to-end workflow from ticket submission to closure:
- Complete, validated intake with clear category, request type, and location data.
- Role-enforced prioritization, assignment, and lifecycle transitions with mandatory resolution notes.
- Deterministic SLA deadline calculation (business hours vs 24/7 critical outages) and overdue detection.
- A basic manager dashboard showing open, unassigned, overdue, and resolved ticket counts so bottlenecks are spotted immediately.

## 5. System Boundary

- **Inside the system:** Web-based ticket submission and validation, classification/prioritization, technician assignment/reassignment, controlled ticket lifecycle (`Open`, `Assigned`, `In Progress`, `Waiting for Requester`, `Resolved`, `Closed`, `Cancelled`), SLA deadline & overdue tracking, and a manager service dashboard.
- **External interfaces / boundaries:** Institutional user accounts and roles (`Requester`, `IT Technician`, `IT Manager`) are simulated via synthetic seeded accounts; SLA warnings and overdue alerts are displayed in-app rather than via external email/SMS gateways; time-dependent rules use an injected `Clock` for deterministic testing.

## 6. Core Capabilities (MVP)

Aligned with [README.md](../../README.md) and [ELI-01](elicitation/ELI-01-interview.md):
1. **Ticket Creation & Validation:** Submit title, category (5 fixed categories), request type (*Incident* / *Service Request*), location (with *"Remote / Online"* default for *Account/Password*), short description, and workflow-blockage indicator; reject invalid input without persisting.
2. **Classification & Prioritization:** Four priority levels (`Low`, `Medium`, `High`, `Critical`), initially `Unset`; set or changed only by IT Technicians and IT Managers.
3. **Assignment & Reassignment:** IT Managers assign/reassign any ticket; IT Technicians self-assign unassigned tickets and reassign their own tickets with a mandatory justification note.
4. **Controlled Status Lifecycle & Reopening:** Enforce permitted state transitions, mandatory resolution notes on `Resolved`, requester confirmation or 7-day auto-close to `Closed`, requester cancellation before `Resolved`/`Closed` with reason, and bounded reopening (within 7 days, max 2 times).
5. **SLA Deadlines & Overdue Detection:** Calculate response/resolution deadlines from submission time using business hours (Mon–Fri 08:30–17:30, excluding holidays; 24/7 for Critical campus-wide outages), pause in `Waiting for Requester` (auto-close after 3 business days), warn at 80% SLA, and highlight overdue tickets on the dashboard.
6. **Manager Dashboard:** Display real-time counts of open, unassigned, overdue, and daily/weekly resolved tickets.

## 7. Deferred Features (Out of Scope)

- Automatic machine diagnosis, AI ticket classification, and asset/inventory management.
- Real email/SMS/push notification services and enterprise identity providers (SSO/LDAP).
- Multi-tenancy, paid cloud hosting, and complex reporting/BI suites.
- Secondary dashboard analytics (average resolution time, top categories) are lower priority (`Should`/`Could`) and deferred if the compressed schedule tightens.
- **Automatic priority-based escalation** is intentionally excluded from baseline v1.0 (per `ELI-01 F-13`) and reserved for the planned course **requirement change challenge** (`#32` / `DEC-009`).

## 8. Stakeholders

Six stakeholder roles are maintained in [docs/requirements/stakeholder-register.md](stakeholder-register.md):
- `STK-01` **Requester** (student/staff – simulated/synthetic users)
- `STK-02` **IT Technician** (system operator – simulated)
- `STK-03` **IT Manager** (client – **Simulated**, role-played by Efe, external to team)
- `STK-04` **Affected Department / Academic Staff** (affected non-user relying on classroom/lab IT)
- `STK-05` **Course Instructor** (real – approves proposal, scope, and checkpoints)
- `STK-06` **Independent Reviewer** (real – Ömer, external peer outside the team, not the client)

## 9. Initial Risks

Full register with owners, likelihood/impact, and mitigations is tracked in [docs/process/risk-register.md](../process/risk-register.md). Top initial risks:
- `RISK-01` (**High/High**): Compressed 3.5-week window (8 Dec – 1 Jan) over holidays → keep MVP narrow, start CI & TDD in week 1, defer non-Must extras first.
- `RISK-04` / `RISK-05` / `RISK-09` (**Medium/High**): Client availability and rule ambiguity blocking TDD → role-player named early (#3), `ELI-01` completed on 9 Dec (#4), open questions logged explicitly (`UQ-01`–`UQ-07`).
- `RISK-06` (**High/Medium**): Holiday availability gaps → finish Must items before 25 Dec; 24 h review takeover rule.
- `RISK-08` (**High/Medium**, *occurred*): Review WIP queue exceeding limit of 2 → review rotation (`Kanban policy §9.1`) and daily coordination checks.
- `RISK-11` (**Medium/High**): Loss of TDD Red commits after branch deletion → mandatory `tdd/TDD-NN-red|green|refactor` tags pushed to origin.

## 10. Stack and Toolchain

Confirmed in [docs/process/decision-log.md](../process/decision-log.md) (`DEC-006`, `DEC-007`) and detailed in [docs/architecture/toolchain.md](../architecture/toolchain.md):
- **Application stack:** Java 21, Spring Boot 4.2.0, Maven Wrapper (`./mvnw`), server-rendered Thymeleaf UI, PostgreSQL, Flyway.
- **Testing & quality:** JUnit 5, Spring Boot MockMvc, Testcontainers (PostgreSQL integration tests), JaCoCo coverage, injected `Clock` for deadline/boundary TDD.
- **Collaboration & DevOps:** GitHub Issues & Projects (Kanban board), GitHub PRs (merge commits only, `DEC-004`), GitHub Actions CI, Docker / Docker Compose, GHCR.

## 11. Three Candidate Requirements (from ELI-01)

*(Candidates until requirements baseline v1.0 is approved in #7 and validated in #11.)*
1. **C-02 (System / Functional, from ELI-01 F-01, F-02):** The system shall reject any new ticket with a missing or blank title, description, category, request type, or location, and shall persist no ticket.
2. **C-07 (System / Functional, from ELI-01 F-08, F-09, F-11):** The system shall enforce the permitted ticket lifecycle transitions (`Open`, `Assigned`, `In Progress`, `Waiting for Requester`, `Resolved`, `Closed`, `Cancelled`) and reject unauthorized or invalid transitions without modifying ticket state.
3. **C-10 (System / Functional, from ELI-01 F-10):** The system shall allow a requester (or IT Manager) to reopen a `Resolved` or `Closed` ticket within 7 days and at most 2 times, and shall reject any further reopen attempt.

## 12. Preliminary Scenario

**Scenario – Normal Ticket Resolution & Confirmation (from ELI-01):**
- **Initial state:** No active ticket for Building B Room 204 projector; requester (student), IT Manager, and IT Technician accounts exist; business hours active (Wednesday 10:00).
- **Flow:** (1) Requester submits an *Incident* under *Classroom Equipment* for Building B Room 204 ("Projector has no signal", blocks lecture = true). System creates ticket in `Open` with priority `Unset` and starts the SLA clock. (2) IT Manager sets priority to `High` (1 h response / 4 h resolution) and assigns the ticket to an IT Technician (`Assigned`). (3) Technician starts work (`In Progress`), replaces the HDMI cable, enters a mandatory resolution note, and marks the ticket `Resolved`. (4) Requester confirms the fix → ticket transitions to `Closed`.
- **Exception:** If the Technician attempts to mark `Resolved` with an empty resolution note, the system rejects the transition and keeps the ticket in `In Progress`.

## 13. Example of a Testable Rule

**Reopening Limit Rule (`ELI-01 F-10`):**
> *Given a ticket in `Resolved` or `Closed` status that has already been reopened 2 times (or whose elapsed time since resolution/closure exceeds 7 days according to the injected `Clock`), when the requester attempts to reopen it, the system shall reject the request with a validation error, leave the ticket permanently locked, and keep the reopen count unchanged.*

## 14. Feedback and Independent Review Plan

- **Simulated client (`STK-03`, Efe):** Initial 36-minute interview completed on 9 Dec 2026 ([ELI-01](elicitation/ELI-01-interview.md)); requirements validation review (`REV-01`, #11) planned by 13 Dec and held on 23 Dec 2026 to resolve `UQ-01`–`UQ-07`; short checkpoint demo feedback at CP3, CP5, and CP6.
- **Independent reviewer (`STK-06`, Ömer – external peer, not the client):** Independent review of the requirements catalog, `FS-01`/`FS-02`, and `DT-01` (`REV-02`, #11, target 13 Dec, held on 23 Dec 2026) checking validity, consistency, completeness, realism, verifiability, comprehensibility, and traceability.
- **Instructor governance (`STK-05`):** This proposal is part of the submission via Microsoft Teams on 1 Jan 2027. The [decision log](../process/decision-log.md) has no earlier feedback of the instructor on this proposal; it records only the accepted schedule (`DEC-001`).
