# ELI-02 – Document Analysis of University IT Service Desk Policies

| | |
|---|---|
| ID | ELI-02 |
| Work item | #5 (BL-05) · course ID CC-08 |
| Technique | Document analysis (second technique; ELI-01 is the client interview, #4) |
| Analyst | Rıdvan Şevki Karslı |
| Date | 2026-12-09 |
| Status | Completed – the findings are inputs; the approved requirements are in the [catalog](../requirements-catalog.md) |

## 1. Purpose and focus

Before the client interview (planned for 11 Dec, held on 9 Dec 2026) we studied how real university IT service desks define their request
process, so that our questions are concrete and our requirement candidates have a traceable source.

Focus questions:
1. Which fields does a request form ask for, and which are mandatory?
2. Which categories / request types exist?
3. How is priority decided, and who may change it?
4. What response and resolution targets exist, and in which hours are they measured?
5. Which ticket statuses exist? What is the difference between Resolved and Closed?
6. Can a ticket be reopened, by whom and within what time?
7. What is recorded when a ticket changes (audit)?

## 2. Sources

All sources are public web pages or documents, accessed on 2026-12-09 and re-checked on 2026-12-10.

| ID | Organisation | Document | URL |
|---|---|---|---|
| S1 | Saint Louis University (US) | ITS response times based on prioritization | https://ask.slu.edu/TDClient/30/Portal/KB/PrintArticle?ID=273 |
| S2 | Cornell University (US) | Ticket status definitions (TDX) | https://tdx.cornell.edu/TDClient/189/Portal/KB/ArticleDet?ID=7714 |
| S3 | Purdue University (US) | How to update tickets in TDX as a technician | https://service.purdue.edu/TDClient/32/Purdue/KB/PrintArticle?ID=366 |
| S4 | University of Arkansas (US) | Issue resolution time guidelines | https://its.uark.edu/about/policies/incident-response-resolution.php |
| S5 | University of Michigan (US) | ITS general service level expectations | https://its.umich.edu/services/general-service-level-expectations |
| S6 | University of Illinois (US) | Incident management standards | https://answers.illinois.edu/86165 |
| S7 | Grand Valley State University (US) | Service commitment goals | https://services.gvsu.edu/TDClient/60/Portal/KB/Article/3944/Service-Commitment-Goals |
| S8 | Selçuk Üniversitesi BİDB (TR) | Destek Selçuk user guide | https://eski.selcuk.edu.tr/contents/bilgi_islem/icerik/61435/destek_selcuk_kılavuz_639041794166452928.pdf |
| S9 | Konya Teknik Üniversitesi BİDB (TR) | Technical service workflow form (BİDB-İA-1.27.008) and technical services procedure | https://ktun.edu.tr/Dosyalar/1070/files/Teknik%20Servis%20%c4%b0%c5%9f%20Ak%c4%b1%c5%9f%20Formu.pdf |

Limitations: our own university's request page is not included yet. The first S1 (Manchester Metropolitan University, service levels page) returned "Page not found" on 10 Dec and no archived copy could be opened, so it was replaced by Saint Louis University. S8 could only be read partly (the PDF did not load fully); S2 marks its SLA columns as no longer
current, so only its status names, reopen window and auto-close rule are used. No source is from our client;
the findings show common practice, not our client's policy.

## 3. Findings

| ID | Finding | Sources |
|---|---|---|
| F-01 | Request forms ask at least for a title or short summary, a description, and a category or affected service. S6 also lists priority as a minimum field on every incident record. | S6, S8 |
| F-02 | Requests are split by **type**: an incident / fault (*Arıza*) versus a service request (*İstek*). Targets differ by type (S4 gives service requests their own, longer targets). | S4, S8 |
| F-03 | Turkish university portals require the institutional e-mail account to log in and route the request to a unit (BİDB, faculty technical staff). | S8, S9 |
| F-04 | Priority is usually derived from **impact × urgency**, not chosen freely by the requester (S1 maps e.g. university-wide + high urgency to Emergency). | S1, S4 |
| F-05 | The service desk sets the initial priority; S4 allows the help desk to change it **before** assignment, and every change is written to the ticket journal. | S4 |
| F-06 | Targets are given per priority as **response time** (first response / assignment) and **resolution time**. Example: S1 uses four levels, from 15 min response / 2 h resolution (Emergency) down to 1 day / 5 days (Low). | S1, S4 |
| F-07 | Targets are measured in **business hours** (e.g. Mon–Fri 08:00–17:00, excluding holidays). | S5 |
| F-08 | The clock **pauses** while the ticket waits for the requester (Awaiting Customer Response / Waiting for Reply). S2 also lists such pauses, but in SLA columns marked as outdated, so it is not used here. | S3, S5, S7 |
| F-09 | Common statuses: New, Assigned, In Process, Waiting on Customer, Resolved, Closed, Cancelled, Reopened. | S2, S3, S7 |
| F-10 | **Resolved** = fixed from the technician's view; **Closed** = the requester confirms, **or** automatically 7 days after Resolved. | S2, S3, S7 |
| F-11 | **Reopen** is allowed within **7 days**. S2 allows reopening from Resolved, Closed or Cancelled; S7 describes reopening a closed ticket when the requester responds within 7 days. | S2, S7 |
| F-12 | **Cancelled** is used when the requester withdraws the request or for duplicates / non-work tickets. | S2, S3 |
| F-13 | Assignment actions are Take, Assign, Unassign / Reassign; reassignment is a recorded status change. | S2, S3 |
| F-14 | Software / OS faults are first handled remotely or by phone; hardware is handed to technical service only if remote support fails. Only university-owned hardware is supported. | S9 |
| F-15 | S9's workflow has no requester confirmation step and no named statuses; the requester is notified only when a repair fails. | S9 |
| F-16 | When several users report the same incident, S6 requires a separate ticket per user report. | S6 |
| F-17 | Escalation rules are documented per service and the desk must follow them; none of the sources states an automatic "escalate after X hours" rule. | S6 |

## 4. Differences and conflicts between sources

| ID | Topic | Difference | Effect on us |
|---|---|---|---|
| D-01 | Resolved → Closed | Requester confirmation (S3, S7) vs automatic after 7 days (S2, S3) vs no confirmation at all (S9) | Client must choose; both may apply together |
| D-02 | Reopen from Closed | Allowed within 7 days (S2, S7) vs not described (S3, S9) | Client must decide eligible states and limit |
| D-03 | Clock hours | Business hours (S5) vs not stated (S1) | Decide; affects deadline tests with a fake clock |
| D-04 | Priority levels | 5 levels (S4) vs 4 levels (S1) | Keep the number of levels small for the MVP |

## 5. Assumptions (until the client answers)

| ID | Assumption | Based on |
|---|---|---|
| AS-01 | The requester logs in with an institutional account; we simulate this with seeded users and roles. | F-03 |
| AS-02 | Mandatory fields are title, description and category. | F-01 |
| AS-03 | Priority is set or changed by IT staff, not by the requester. | F-04, F-05 |
| AS-04 | Resolution targets pause while waiting for the requester. | F-08 |
| AS-05 | Resolved and Closed are different states. | F-10 |

## 6. Requirement candidates

Candidates are not approved requirements; they are validated in the interview and the requirements review.

| ID | Candidate (draft wording) | Level / nature | Finding |
|---|---|---|---|
| C-01 | The system shall reject a ticket that has no title, description or category. | System / functional | F-01 |
| C-02 | The system shall record the ticket type (incident or service request). | System / functional | F-02 |
| C-03 | The system shall derive the ticket priority from impact and urgency using a configurable matrix. | System / functional | F-04 |
| C-04 | Only IT staff shall be able to change a ticket's priority; each change shall be recorded with actor and time. | System / functional | F-05 |
| C-05 | The system shall calculate a response deadline and a resolution deadline from the ticket's priority. | System / functional | F-06 |
| C-06 | Deadline calculation shall pause while the ticket is waiting for the requester. | System / functional | F-08 |
| C-07 | The system shall allow only the transitions defined in the ticket lifecycle (FS-01). | System / functional | F-09 |
| C-08 | A resolved ticket shall be closed when the requester confirms, or automatically after N days. | System / functional | F-10 |
| C-09 | The requester shall be able to reopen a resolved ticket within N days, at most M times. | User / functional | F-11 |
| C-10 | The requester shall be able to cancel their own ticket before it is resolved. | User / functional | F-12 |
| C-11 | Every assignment, reassignment and status change shall be stored with actor and timestamp. | System / functional | F-05, F-13 |
| C-12 | A resolution note shall be mandatory when a technician resolves a ticket. | System / functional | F-10, F-15 |

## 7. Open questions for the client interview (→ Ahmet, #4)

| ID | Question | Related |
|---|---|---|
| Q-01 | Which categories does your desk use, and is "incident vs service request" a separate field? | F-02, C-02 |
| Q-02 | Which fields are mandatory for every request? | F-01, C-01 |
| Q-03 | How many priority levels do you want, and who sets / changes the priority? Can the requester suggest one? | F-04, F-05 |
| Q-04 | What response and resolution targets apply per priority? Business hours or calendar hours? Which hours and holidays? | F-06, F-07, D-03 |
| Q-05 | Does the clock pause while waiting for the requester? | F-08 |
| Q-06 | What is the difference between Resolved and Closed for you? Requester confirmation, automatic closing, or both? After how many days? | F-10, D-01 |
| Q-07 | Who may reopen a ticket, from which states, within how many days, and how many times? What happens after the limit? | F-11, D-02 |
| Q-08 | Can a requester cancel a ticket? Until which state? | F-12 |
| Q-09 | Who may assign or reassign a ticket? Can a technician take a ticket themselves? | F-13 |
| Q-10 | What should "escalation" do: raise priority, reassign to a senior, show on the manager dashboard? After which threshold? | F-17 |
| Q-11 | Is a resolution note mandatory when resolving? | C-12 |

## 8. Comparison with ELI-01 (interview)

ELI-01 (#4, PR #74) was recorded on 2026-12-09. The client's answers compared with the document findings:

| Finding / candidate | ELI-01 answer | Agree / differ | Decision |
|---|---|---|---|
| F-01, C-01 mandatory fields | Title, category, request type, location (or "Remote / Online") and description; contact info if not taken from the account | Differ – client adds request type, location, contact | Use ELI-01 fields; C-01 superseded by ELI-01 C-02 |
| F-02, C-02 incident vs service request | Separate field, incidents first | Agree | Keep |
| F-04, C-03 priority from impact × urgency | Four levels (Low–Critical), set only by IT staff; requester only says whether a lecture/work is blocked; new tickets start as `Unset` | Differ – no automatic matrix | Drop C-03; priority is set manually by IT staff (ELI-01 C-04, C-05) |
| F-05, C-04 who changes priority | Only IT staff and managers | Agree | Keep |
| F-06, F-07, C-05 targets and hours | Critical 15 min / 2 h, High 1 h / 4 h, Medium 4 h / 2 business days, Low 1 business day / 5 business days; weekdays 08:30–17:30 excl. holidays; Critical campus-wide outages 24/7; clock starts at submission | Agree in structure; client gives values | Use client values (ELI-01 C-12) |
| F-08, C-06 clock pauses while waiting | Pauses in `Waiting for Requester`; no reply for 3 business days → auto-close | Agree, plus a new auto-close rule | Keep; add 3-day rule |
| F-10, C-08 Resolved vs Closed | Requester confirmation closes; otherwise auto-close after 7 days | Agree | Keep |
| F-11, C-09 reopening | Requester (or manager) from Resolved or Closed, within 7 days, at most 2 times; then a new ticket is needed | Agree, client adds limit and actors | Use ELI-01 C-10; calendar vs business days open (ELI-01 UQ-02) |
| F-12, C-10 cancelling | Requester may cancel before Resolved with a mandatory reason | Agree, adds reason | Use ELI-01 C-11 |
| F-13, C-11 assignment and audit | Managers assign anyone; technicians self-assign and reassign own tickets with a note | Agree | Keep |
| C-12 resolution note | Mandatory | Agree | Keep |
| F-17 escalation | No automatic priority change; warning at 80 % of target, overdue highlighted for the manager | Agree – no automatic escalation | Automatic escalation stays the course change challenge (DEC-009) |
