# ELI-01 – Stakeholder Interview with Simulated IT Manager

| | |
|---|---|
| ID | ELI-01 |
| Work item | #4 (BL-04) · course ID CC-08 |
| Technique | Semi-structured interview (first elicitation technique; ELI-02 is document analysis, #5) |
| Date | 2026-12-09 |
| Duration | 36 minutes |
| Participants | Efe (Simulated – role-played University IT Manager, external to team); Ahmet Murat Akarsu (interviewer); Rıdvan Şevki Karslı (note-taker) |
| Status | Completed – the findings are inputs; the approved requirements are in the [catalog](../requirements-catalog.md) |

## 1. Purpose and Preparation

Before defining requirements baseline v1.0 (#7), we conducted a semi-structured interview with our
designated simulated client (STK-03, University IT Manager) to elicit concrete domain rules for ticket
categories, mandatory fields, priorities, assignment, lifecycle transitions, SLA deadlines, overdue
handling, reopening, cancellation, and dashboard metrics.

Questions `Q-01`–`Q-11` incorporate the open questions identified during document analysis (`ELI-02`, #5),
and `Q-12` covers the manager dashboard metrics required by #4.

## 2. Interview Questions and Client Responses

> All responses below reflect the statements made by the simulated IT Manager (Efe) during the interview.
> No unstated rules were added; open points and MVP scope mappings are recorded separately in Sections 4 and 5.

| ID | Question | Client Response (Summary) |
|---|---|---|
| Q-01 | Which categories does the desk use, and is "incident vs service request" a separate field? | Five main categories: **Network/Wi-Fi**, **Hardware** (printers, computers, etc.), **Software**, **Account/Password**, and **Classroom Equipment** (projectors, audio systems). **Incident** vs **Service Request** must be a separate field because restoring a broken system has higher priority than a new installation. |
| Q-02 | Which fields are mandatory for every request? *(Follow-up: Is location mandatory for remote issues such as Account/Password?)* | Mandatory fields: **title**, **category**, **request type** (incident/service request), **location** (building and room/classroom number), and **short description**. Contact info must also be mandatory if not automatically pulled from the user's account. Location remains mandatory for all tickets, with **"Remote / Online"** as the first option; selecting **Account/Password** should auto-fill **"Remote / Online"** to save time. |
| Q-03 | How many priority levels should exist, and who sets or changes priority? Can the requester suggest one? *(Follow-up: Initial priority on submission?)* | Four priority levels: **Low**, **Medium**, **High**, **Critical**. Only IT staff and managers may set or change priority (if students choose priority, everyone marks their issue as Critical). The requester only indicates whether the issue blocks a lecture or workflow. On creation, priority must remain **Unset** so untriaged tickets are not confused with genuinely triaged Medium tickets. |
| Q-04 | What response and resolution targets apply per priority? Business hours or 24/7? *(Follow-up: When does the clock start?)* | Targets: **Critical** 15 min response / 2 h resolution; **High** 1 h response / 4 h resolution; **Medium** 4 h response / 2 business days resolution; **Low** 1 business day response / 5 business days resolution. Measured during business hours (**weekdays 08:30–17:30**, excluding public holidays), except **Critical** campus-wide outages (e.g. campus network outage), which run **24/7** via on-call staff. Clock starts immediately on **submission** (or at the next business-hour start if submitted outside working hours) so queue wait time is measured accurately. |
| Q-05 | Does the SLA clock pause while waiting for the requester? | Yes, the clock must **pause** while waiting for requester input so slow user replies do not penalize IT staff. To prevent tickets staying open indefinitely, tickets with no requester reply for **3 business days** should **auto-close**. |
| Q-06 | What is the difference between Resolved and Closed? Requester confirmation, auto-close, or both? | **Resolved** is the intermediate state where the technician reports the fix; **Closed** is the final state. Both apply: the ticket closes immediately if the requester confirms the resolution, or **auto-closes after 7 days** with no response. |
| Q-07 | Who may reopen a ticket, from which states, within how many days, and how many times? What happens after the limit? | Only the **requester** (or the **IT Manager** in exceptional cases) may reopen a ticket from **Resolved** or **Closed**, within **7 days**, and at most **2 times**. Once the limit is reached, the ticket is permanently locked and the user must open a new ticket referencing the old ticket ID. |
| Q-08 | Can a requester cancel their own ticket, and until which state? | Yes, if the requester resolved the issue themselves or no longer needs help, they may cancel **before** the ticket reaches **Resolved** or **Closed**. A short cancellation reason (selected or written) is mandatory. |
| Q-09 | Who may assign or reassign a ticket? Can a technician take a ticket themselves? | Managers and team leads may assign and reassign any ticket. Technicians may **self-assign** unassigned tickets from the queue within their area of expertise, and may **reassign** their assigned ticket to another technician or sub-team with a mandatory short justification note if different expertise is needed. *(Note: client expressed some uncertainty on fine-grained team-lead/sub-team boundaries.)* |
| Q-10 | What should escalation/overdue handling do, and after which threshold? | At **80%** of the target SLA time, send a warning to the assigned technician. When the deadline is exceeded (**overdue**), do **not** auto-change priority; instead highlight the ticket in **red** on the manager dashboard and alert the manager/team lead. Escalating priority or reassigning to a senior technician remains a manual manager decision. |
| Q-11 | Is a resolution note mandatory when resolving a ticket? | Yes, a **resolution note is mandatory** when marking a ticket Resolved, so the requester sees how it was fixed and the team can reference past resolutions for recurring problems. |
| Q-12 | Which metrics should the manager dashboard show? | Real-time counts of **open**, **unassigned**, **overdue** (SLA breached), and **daily/weekly resolved** tickets; plus **per-technician workload distribution**, **average resolution time**, and **top issue categories**. |

## 3. Findings

| ID | Finding | Source |
|---|---|---|
| F-01 | Tickets are classified into five fixed categories (Network/Wi-Fi, Hardware, Software, Account/Password, Classroom Equipment) plus a separate request-type field (Incident vs Service Request). | Q-01 |
| F-02 | Mandatory creation fields are title, category, request type, location (building + room, or "Remote / Online"), and short description; contact info is mandatory if not auto-populated from the user profile. | Q-02 |
| F-03 | Selecting Account/Password should default the location field to "Remote / Online". | Q-02 |
| F-04 | Four priority levels exist (Low, Medium, High, Critical); only IT staff/managers may set or change priority, while requesters only indicate lecture/workflow blockage. | Q-03 |
| F-05 | Newly created tickets start with priority = `Unset` to distinguish untriaged tickets from triaged Medium tickets. | Q-03 |
| F-06 | Response / resolution targets are: Critical 15 min / 2 h (24/7 for campus-wide outages), High 1 h / 4 h, Medium 4 h / 2 business days, Low 1 business day / 5 business days. Business hours are weekdays 08:30–17:30 excluding public holidays. | Q-04 |
| F-07 | The SLA clock starts at submission (or next business-hour start if submitted after hours, except 24/7 Critical). | Q-04 |
| F-08 | The SLA clock pauses in `Waiting for Requester`; tickets with no requester reply for 3 business days auto-close. | Q-05 |
| F-09 | `Resolved` and `Closed` are distinct states: requester confirmation closes immediately, otherwise a Resolved ticket auto-closes after 7 days. | Q-06 |
| F-10 | Only the requester (or IT Manager in exceptional cases) can reopen a `Resolved` or `Closed` ticket within 7 days, at most 2 times; thereafter it is permanently locked and requires a new ticket referencing the old ID. | Q-07 |
| F-11 | Requesters can cancel their own ticket prior to `Resolved`/`Closed` with a mandatory cancellation reason. | Q-08 |
| F-12 | Managers can assign/reassign any ticket; technicians can self-assign unassigned tickets and reassign their assigned ticket with a mandatory justification note. | Q-09 |
| F-13 | At 80% of SLA time, the assigned technician is warned; once overdue, the ticket is highlighted in red on the manager dashboard without automatic priority escalation (escalation remains manual in baseline). | Q-10 |
| F-14 | A non-empty resolution note is mandatory when transitioning a ticket to `Resolved`. | Q-11 |
| F-15 | The manager dashboard needs counts of open, unassigned, overdue, and daily/weekly resolved tickets, plus per-technician workload, average resolution time, and top categories. | Q-12 |

## 4. Assumptions

| ID | Assumption | Rationale / Scope Note |
|---|---|---|
| AS-01 | Institutional user accounts and contact details are simulated via seeded accounts (`Requester`, `IT Technician`, `IT Manager`); real SSO/LDAP is out of scope. | Consistent with README scope and `ELI-02` `AS-01`. |
| AS-02 | "Team leads" and "sub-teams" mentioned in Q-09/Q-10 map to `IT Manager` and `IT Technician` roles in the 6-week MVP. | Keeps authorization model aligned with the 3 MVP roles (`#25`). |
| AS-03 | Warnings (80% SLA) and overdue alerts (Q-10) are displayed in-app on the dashboard/ticket views rather than via real email or push notifications. | External email/notification services are explicitly out of scope. |
| AS-04 | All time-dependent rules (business hours, 3-day waiting auto-close, 7-day resolved auto-close, 7-day reopen window, 80% warning, overdue) use an injected `Clock` for deterministic testing. | Required by assignment §13 (Topic 4) and test strategy (#37). |
| AS-05 | Automatic priority-based escalation is intentionally excluded from baseline v1.0 (per F-13) and reserved for the planned course change challenge (#32 / DEC-009). | Aligns client baseline preference with course requirement-change evidence. |

## 5. Unresolved Questions

| ID | Unresolved Question | Impact / Next Action |
|---|---|---|
| UQ-01 | Should the 7-day reopen window (F-10) count from the `Resolved` timestamp or the `Closed` timestamp when a ticket auto-closes after 7 days? | Confirm with client during requirements validation review (`#11` / REV-01); affects `FS-01` and boundary tests. |
| UQ-02 | Are the 7-day auto-close (F-09) and 7-day reopen window (F-10) measured in calendar days or business days? (F-08 explicitly specified *business days*, while F-09/F-10 said *days*.) | Clarify in `#11` (REV-01) and record resolution as a `DEC` entry in `#7`. |
| UQ-03 | Does the MVP need category-based technician specialization enforcement for self-assignment (Q-09), or may any IT Technician self-assign any unassigned ticket? | Confirm scope in `#6` (MVP scope) and `#11`. |
| UQ-04 | Should cancellation reasons (Q-08) be a fixed dropdown, free text, or both? | Clarify during `#7` / `#11`. |
| UQ-05 | Are secondary dashboard analytics (average resolution time, top issue categories in Q-12) Must-have for MVP or Should/Could deferred items? | Prioritize in `#6` (MVP scope) and `#7` (Requirements baseline). |
| UQ-06 | Since 24/7 SLA applies only to Critical *campus-wide outages* (F-06), how does the system distinguish a campus-wide outage from a regular Critical ticket (e.g. a flag set by IT staff during triage)? | Clarify during `#7` / `#11` (REV-01) and align with `FS-02` / `DT-01`. |
| UQ-07 | When a ticket in `Waiting for Requester` auto-closes after 3 business days of no reply (F-08), does it transition to `Closed` or `Cancelled`, and is it eligible for reopening under F-10? | Clarify during `#11` (REV-01) and ensure consistency with `FS-01` (#8). |

## 6. Requirement Candidates

Candidates are not approved requirements until baseline v1.0 (#7) and validation review (#11) are completed.

| ID | Candidate Requirement (Draft) | Level / Nature | Traced Finding(s) |
|---|---|---|---|
| C-01 | A requester shall be able to submit an IT ticket specifying title, category, request type (Incident/Service Request), location, description, and whether it blocks a lecture/workflow. | User / Functional | F-01, F-02, F-04 |
| C-02 | The system shall reject any new ticket with a missing or blank title, description, category, request type, or location, and shall persist no ticket. | System / Functional | F-01, F-02 |
| C-03 | The system shall provide "Remote / Online" as a valid location option and default location to "Remote / Online" when category is Account/Password. | System / Functional | F-03 |
| C-04 | The system shall create every valid new ticket with a unique ID, initial status per FS-01, creation timestamp from the injected `Clock`, and initial priority = `Unset`. | System / Functional | F-05 |
| C-05 | Only IT Technicians and IT Managers shall be able to set or change a ticket's priority (`Low`, `Medium`, `High`, `Critical`); Requesters shall be denied. | System / Functional | F-04 |
| C-06 | IT Managers shall be able to assign or reassign any ticket; IT Technicians shall be able to self-assign unassigned tickets and reassign their own assigned tickets with a mandatory justification note. | System / Functional | F-12 |
| C-07 | The system shall enforce the permitted ticket lifecycle transitions (`Open`, `Assigned`, `In Progress`, `Waiting for Requester`, `Resolved`, `Closed`, `Cancelled`) and reject unauthorized or invalid transitions without modifying state. | System / Functional | F-08, F-09, F-11 |
| C-08 | The system shall require a non-empty resolution note whenever a ticket is transitioned to `Resolved`. | System / Functional | F-14 |
| C-09 | A requester shall be able to confirm a `Resolved` ticket to transition it to `Closed`; otherwise the system shall auto-close it after 7 days. | System / Functional | F-09 |
| C-10 | A requester (or IT Manager) shall be able to reopen a `Resolved` or `Closed` ticket within 7 days and at most 2 times; a third reopen attempt or an attempt after 7 days shall be rejected. | System / Functional | F-10 |
| C-11 | A requester shall be able to cancel their own ticket prior to `Resolved`/`Closed` by providing a mandatory cancellation reason. | System / Functional | F-11 |
| C-12 | The system shall calculate response and resolution deadlines from submission time using business hours (Mon–Fri 08:30–17:30, excluding holidays; 24/7 for Critical campus-wide outages), pause the clock in `Waiting for Requester`, and auto-close tickets awaiting requester input for 3 business days. | System / Functional | F-06, F-07, F-08 |
| C-13 | The system shall flag tickets reaching 80% of their SLA target as approaching-deadline warnings and highlight overdue tickets on the manager dashboard without auto-changing priority. | System / Functional | F-13 |
| C-14 | An IT Manager shall be able to view a dashboard showing open, unassigned, overdue, and resolved ticket counts (and workload/category summary as prioritized in MVP). | User / Functional | F-15 |
