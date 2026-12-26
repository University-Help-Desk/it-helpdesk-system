# Scope, MVP, System Boundary and Feasibility

| | |
|---|---|
| Work item | #6 (BL-06) · course ID CC-06 |
| Status | Draft for review; validated together with the baseline in #11 |
| Date | 2026-12-22 |
| Linked from | [SRS chapter 2](srs.md#2-scope-system-boundary-out-of-scope-items-and-feasibility) |
| Sources | [proposal](proposal.md), [ELI-01](elicitation/ELI-01-interview.md), [ELI-02](elicitation/ELI-02-document-analysis.md), [requirements catalog](requirements-catalog.md), [stakeholder register](stakeholder-register.md), [decision log](../process/decision-log.md), [risk register](../process/risk-register.md), [architecture](../architecture/architecture.md), [README](../../README.md) |

SRS chapter 2 already lists what is inside the system (§2.1), the external parties (§2.2), the out-of-scope
items (§2.3) and a short feasibility note (§2.4). This file does **not** repeat those lists. It adds what the
chapter lacks: problem and intended outcome, the link between the README capabilities and the interview, the
named deferred features, and feasibility along the six dimensions required by #6. Where a source is silent
or two sources disagree, this is stated as an open point (section 7). Statements of the client (`STK-03`) are
those of a **simulated** client (`DEC-011`), not of a real organization.

## 1. Problem and intended outcome

**Problem** ([proposal §3](proposal.md)): IT requests reach the unit through ad-hoc channels, tickets lack
essential information such as the room, requesters mark everything as urgent (`ELI-01 Q-03`), response
targets are not tracked against working hours (`ELI-01 F-06`), and the manager has no view of unassigned or
overdue tickets (`UR-07`).

**Intended outcome** ([proposal §4](proposal.md)): one reliable, auditable workflow from submission to
closure, with role-enforced priority, assignment and transitions (`UR-01` … `UR-05`), deterministic deadlines
and overdue detection (`UR-06`), and a manager dashboard (`UR-07`). It is a single end-to-end workflow built
with an evidence-based process, not a full ITSM platform ([README](../../README.md) overview).

## 2. System boundary and interfaces

The inside of the system is [SRS §2.1](srs.md#21-inside-the-system); the external parties and their handling
are [SRS §2.2](srs.md#22-system-boundary-and-external-parties); the interfaces are
[SRS §6.1](srs.md#61-interfaces). Two points are added here.

| Boundary element | Position | Source |
|---|---|---|
| People | Requester, IT technician and IT manager use the same application through a browser; the department that depends on IT (`STK-04`) does not use the system | `STK-01` … `STK-04`, [architecture §3](../architecture/architecture.md) |
| University login | Outside. Seeded synthetic accounts for the three roles stand in for it | `ELI-01 AS-01`, `ELI-02 AS-01`, `SR-16` |
| E-mail / SMS / push | Outside. Warnings and overdue alerts appear inside the application | `ELI-01 AS-03`, `UR-06` |
| Time | A system clock is the only other input; it is injected so time rules can be tested | `ELI-01 AS-04`, [ADR-002](../architecture/adr/ADR-002-injectable-clock.md) |
| Database | PostgreSQL next to the application, no other data store | [architecture §3](../architecture/architecture.md), `DEC-006` |

## 3. MVP: README capabilities adjusted after the interview

The six capabilities in the README are kept. The interview (`ELI-01`, 9 Dec 2026) sharpened all six; the
last column shows the wording that now applies. Detailed statements are in the
[requirements catalog](requirements-catalog.md).

| # | README capability (before) | Adjusted after the interview | Requirements |
|---|---|---|---|
| 1 | Ticket creation: title, description, category; "priority per an agreed rule" | Five fixed categories, separate request type (Incident / Service Request), mandatory location with "Remote / Online", workflow-blockage flag; priority is **not** derived by a rule but starts as `Unset` (`DEC-013`) | `UR-01`, `SR-01` … `SR-03`; `ELI-01 F-01` … `F-05` |
| 2 | Classification: category and priority rules | Four manual priority levels, set only by IT staff and managers; the ELI-02 impact x urgency matrix was dropped (`DEC-013`) | `UR-02`, `SR-04` |
| 3 | Assignment: only to eligible technicians | Manager assigns anyone; technician self-assigns and reassigns own tickets with a reason | `UR-03`, `SR-06`; `ELI-01 F-12` |
| 4 | Status lifecycle: transitions, resolution criteria, reopening limit | Seven statuses, mandatory resolution note, confirmation or 7-day auto-close, cancellation with reason, reopening within 7 days at most 2 times | `UR-04`, `UR-05`, `SR-05`, `SR-07`, `SR-10` … `SR-12` |
| 5 | Deadlines: response deadline and overdue detection | Response **and** resolution deadlines in business hours, 80 % warning, pause while waiting for the requester, 3-business-day auto-close; automatic +1 priority escalation on running overdue tickets added via `CHG-01` (#115 / #32, `SR-14` v1.1) | `UR-06`, `SR-08`, `SR-13`, `SR-14` (v1.1); `ELI-01 F-06` … `F-08`, `F-13`; `DEC-009`, `DEC-014`, `CHG-01` |
| 6 | Dashboard: open, assigned, overdue, resolved counts | Counts of open, **unassigned**, overdue and resolved (daily/weekly); the second group of analytics is `Should` (section 5) | `UR-07`, `SR-15` |

Capability 6 changes "assigned" to "unassigned" because `ELI-01 Q-12` names unassigned tickets and the
catalog (`SR-15`) follows the interview; the README table still shows the older wording (open point O-5).

## 4. Out of scope

Out of scope for the whole project (README; [proposal §7](proposal.md); [SRS §2.3](srs.md#23-out-of-scope)):
automatic diagnosis, AI classification, asset management, real e-mail/SMS/push notifications, enterprise
identity providers (SSO / LDAP), multi-tenancy, paid cloud infrastructure and complex reporting / BI. These
are exclusions, not postponements: no later phase is planned for them in the sources. [Proposal §7](proposal.md)
lists the same items under the heading "Deferred Features (Out of Scope)"; this document treats them as out of
scope and keeps "deferred" for the features in section 5.

## 5. Deferred features

Deferred means: wanted or discussed in the sources, but not required for the baseline v1.0 MVP. The three
below are the ones the sources actually support.

| # | Deferred feature | What the sources say | Why deferred | Trace |
|---|---|---|---|---|
| D-1 | Secondary dashboard analytics: per-technician workload, average resolution time, top issue categories | The client listed them with the counts (`ELI-01 Q-12`, `F-15`); whether they are Must was left to scope (`UQ-05`) | Proposed here as `Should` and the first item dropped if the schedule tightens; this matches `SR-17` (`Should`) and the core counts in `SR-15` (`Must`). `UR-07` (`Must`) also names "team workload", so dropping D-1 leaves `UR-07` only partly met (open point O-7) | `UR-07`, `SR-17`, `UQ-05`, `RISK-01`; [proposal §7](proposal.md) |
| D-2 | Automatic priority-based escalation *(implemented via `CHG-01`)* | Originally excluded from baseline v1.0 (`ELI-01 Q-10`, `F-13`); subsequently approved by the simulated client on 2026-12-25 (`CF-01`, `CHG-01` #115) | No longer deferred: implemented in `#32` (`SR-14` v1.1, `DT-01` v1.1) | `AS-05`, `SR-14` (v1.1), `DEC-009` (Accepted), `CHG-01`, [change log](change-log.md) |
| D-3 | Technician specialization checks on self-assignment (only tickets of the technician's own area) | The client said technicians self-assign "within their area of expertise" but was unsure about team and sub-team boundaries (`ELI-01 Q-09`); the team mapped team leads to the manager role (`AS-02`) | MVP allows any technician to self-assign any unassigned ticket (`SR-06`); the specialization rule needs data (areas per technician) the sources do not define. Proposed by the team, not yet confirmed by the client | `UQ-03`, `AS-02`, `SR-06` |

Two features named as examples in #6 are **not** deferred features in the sources:

- **E-mail notifications** are out of scope (section 4), not deferred (`ELI-01 AS-03`, README).
- **File attachments** and **SLA reports** appear nowhere in `ELI-01`, `ELI-02`, the proposal or the catalog.
  No attachment field is part of the mandatory ticket data (`ELI-01 Q-02`). Reporting beyond the dashboard is
  covered by "complex reporting" in section 4. Neither is claimed as a client wish here (open point O-4).

## 6. Feasibility

| Dimension | Assessment | Evidence |
|---|---|---|
| Technology | Feasible. One Spring Boot web application (Java 21, Spring Boot 4.2.0, Thymeleaf pages), PostgreSQL with Flyway, JUnit 5 and Testcontainers; no external integration to build. A walking skeleton with schema V1 builds and passes CI | `DEC-006`, `DEC-007`, [toolchain](../architecture/toolchain.md), [README status](../../README.md) |
| Team skills | Four members with assigned areas (requirements, CI and Docker, models and SRS, Kanban and flow). Limited experience with Spring Boot, Testcontainers and Docker is a known risk, reduced by the skeleton, the setup guide and pairing | [proposal §1](proposal.md), `RISK-07` |
| Data | Synthetic only: seeded accounts and generated tickets; no real names, e-mails or support records; a load check uses 1,000 synthetic tickets | [CONTRIBUTING §7](../../CONTRIBUTING.md), `NFR-01`, `NFR-03`, `SR-16` |
| Infrastructure | Local only: Docker (PostgreSQL 17 containers for tests and the local database), Maven wrapper, GitHub Actions for CI; no paid cloud. The Free plan has no branch protection or secret scanning, replaced by team rules; CI minutes are a watched risk | [setup guide](../operations/setup-guide.md), `DEC-003`, `DEC-012`, `RISK-02`, `RISK-03` |
| Time | Tight. Active window 8 Dec 2026 – 1 Jan 2027 (about 3.5 weeks, CP1–CP6) over the holidays. Mitigation: narrow MVP, finish Must items before 25 Dec, defer D-1 first. The instructor accepted the compressed schedule for Kanban teams (`DEC-001`, verbal answer of 9 Dec 2026); the checkpoint dates are the team's working schedule | `DEC-001` (accepted), `RISK-01`, `RISK-06` |
| External systems | None integrated. University login and notification channels are simulated or replaced by in-application features; the client and independent reviewer are role-players, which limits validation but not construction | `ELI-01 AS-01`, `AS-03`, `DEC-011`, `RISK-04`, `RISK-09` |

**Conclusion:** the six-capability MVP is feasible with this stack and team if the deferred features (section
5) are dropped first when the schedule slips. The largest threats are time (`RISK-01`) and availability over
the holidays (`RISK-06`), not technology.

## 7. Open points

| ID | Open point | Where it is resolved |
|---|---|---|
| O-1 | Closed: the instructor accepted the compressed schedule (`DEC-001`, accepted; #1 closed). The checkpoint dates stay the team's working schedule | - |
| O-2 | Authentication: `DEC-008` (form login, seeded synthetic accounts, PR #100) is proposed and matches `SR-16` and `ELI-01 AS-01`; this point closes when the team accepts `DEC-008` | Team (PR #100) |
| O-3 | Deferred feature D-3 and the `Should` rating of D-1 are team proposals; `UQ-03` and `UQ-05` stay open until the client validation | #11 (`REV-01`) |
| O-4 | The sources are silent on file attachments and SLA reports; if the client wants either, it enters through the [change process](change-log.md) | Change log |
| O-5 | The README capability table still shows the pre-interview wording ("assigned" count, "priority per an agreed rule") | README update by the owner of the README |
| O-6 | The catalog and proposal speak of a "6-week MVP": six weeks is the course maximum, and `DEC-001` (accepted) lets the team finish inside it in about 3.5 weeks (`RISK-01`). The wording can stay; no requirement changes | - |
| O-7 | `UR-07` (`Must`) includes "team workload", while the per-technician workload is `SR-17` (`Should`) and part of D-1. If D-1 is dropped, `UR-07` is only partly met. To be settled in the client validation: either the workload stays in the MVP, or `UR-07` is corrected through the [change process](change-log.md) | #11 (`REV-01`) |
