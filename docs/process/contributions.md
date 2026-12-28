# Individual Contributions

This record describes the kind and the effect of each member's work, with links. It does not use commit or line counts,
because they do not show the value of the work.

| | |
|---|---|
| Work item | [#56](https://github.com/University-Help-Desk/it-helpdesk-system/issues/56) (BL-63) · course ID CC-27 |
| State | GitHub export completed 28 Dec 2026 at 16:36 Istanbul time. Open work and confirmations will be checked before delivery on 1 Jan 2027. |
| Sources | Pull requests, reviews, issues and documents in this repository |
| Confirmation | Drafted by Turhan Gündüzoğlu from the sources above. Each member checks and completes their own section. Work that GitHub does not show can only be added by the member. |

| Member | Main ownership | TDD cycle | Section confirmed by the member |
|---|---|---|---|
| Ahmet Murat Akarsu (A) | Client contact, requirements, change requests, web pages | TDD-01, TDD-05 (pair) | _pending_ |
| Cem Ayyıldız (B) | Repository, CI, Docker, authentication, operations | TDD-02 | 28 Dec 2026, [comment on #56](https://github.com/University-Help-Desk/it-helpdesk-system/issues/56) |
| Rıdvan Şevki Karslı (C) | SRS, UML, architecture, ticket lifecycle | TDD-03, TDD-05 (pair) | _pending_ |
| Turhan Gündüzoğlu (D) | Board, flow metrics, SLA rules, process improvement | TDD-04 | 28 Dec 2026, [comment on #56](https://github.com/University-Help-Desk/it-helpdesk-system/issues/56) |

All members used AI assistance. What was used, how it was checked and what was corrected is in the
[AI assistance log](ai-assistance-log.md).

The [TDD register](../testing/tdd-evidence/README.md) records the Ahmet–Rıdvan pair for TDD-05 and no other pair work.
Turhan reviewed the work independently. The [Kanban policy](kanban-policy.md) defines the roles and review rotation.

## Ahmet Murat Akarsu

- **Requirements:** topic proposal ([#78](https://github.com/University-Help-Desk/it-helpdesk-system/pull/78)), stakeholder register ([#73](https://github.com/University-Help-Desk/it-helpdesk-system/pull/73)), client interview ELI-01 as interviewer
  ([#74](https://github.com/University-Help-Desk/it-helpdesk-system/pull/74)), requirements catalog v1.0 ([#85](https://github.com/University-Help-Desk/it-helpdesk-system/pull/85)), scenarios SC-01 to SC-03 ([#88](https://github.com/University-Help-Desk/it-helpdesk-system/pull/88)) and the change process ([#91](https://github.com/University-Help-Desk/it-helpdesk-system/pull/91)). He led
  the validation reviews with the simulated client and the independent reviewer that led to the approved baseline
  ([#111](https://github.com/University-Help-Desk/it-helpdesk-system/pull/111)), and documented change request CHG-01 ([#117](https://github.com/University-Help-Desk/it-helpdesk-system/pull/117)).
- **Tests and TDD:** TDD-01, required fields of a ticket ([#93](https://github.com/University-Help-Desk/it-helpdesk-system/pull/93)). In TDD-05 he wrote the RED test and the boundary
  tests; one of them showed that an open ticket was rejected with the wrong error ([#134](https://github.com/University-Help-Desk/it-helpdesk-system/pull/134)). Acceptance tests AT-01 to
  AT-03 are in an open PR awaiting its first submitted review ([#139](https://github.com/University-Help-Desk/it-helpdesk-system/pull/139)). AT-03 calls the escalation rule directly.
- **Implementation:** ticket creation from the rule to the form ([#93](https://github.com/University-Help-Desk/it-helpdesk-system/pull/93), [#107](https://github.com/University-Help-Desk/it-helpdesk-system/pull/107)), classification and priority ([#113](https://github.com/University-Help-Desk/it-helpdesk-system/pull/113)),
  the rule for automatic escalation of CHG-01 ([#128](https://github.com/University-Help-Desk/it-helpdesk-system/pull/128)), the common page layout with "My tickets" ([#119](https://github.com/University-Help-Desk/it-helpdesk-system/pull/119)), and the
  technician queue with the manager dashboard ([#135](https://github.com/University-Help-Desk/it-helpdesk-system/pull/135)).
- **Reviews:** SLA specification FS-02, where his note on the outage flag became assumption A-17 of DT-01 ([review #84](https://github.com/University-Help-Desk/it-helpdesk-system/pull/84#pullrequestreview-6363798330)); role
  checks of the lifecycle ([review #105](https://github.com/University-Help-Desk/it-helpdesk-system/pull/105#pullrequestreview-6471945054)); login accounts in the database ([review #132](https://github.com/University-Help-Desk/it-helpdesk-system/pull/132#pullrequestreview-6520502463)); integration test setup ([review #133](https://github.com/University-Help-Desk/it-helpdesk-system/pull/133#pullrequestreview-6520707631)).
- **Pairing, defects, operations:** pair work on TDD-05 with Rıdvan. Fixed the missing bean (DEF-01, [`1a34d6b`](https://github.com/University-Help-Desk/it-helpdesk-system/commit/1a34d6b)), removed requester ID binding (DEF-02, [`3107cdb`](https://github.com/University-Help-Desk/it-helpdesk-system/commit/3107cdb)) and added a unique constraint to prevent duplicate user rows (DEF-03, [`2130ac4`](https://github.com/University-Help-Desk/it-helpdesk-system/commit/2130ac4)). See the [defect log](defect-log.md). Showed the effect of CHG-01 on the tests ([#131](https://github.com/University-Help-Desk/it-helpdesk-system/pull/131)).

## Cem Ayyıldız

- **Requirements:** MVP scope, system boundary and feasibility ([#104](https://github.com/University-Help-Desk/it-helpdesk-system/pull/104)). Clarified the project dates with the instructor
  ([#106](https://github.com/University-Help-Desk/it-helpdesk-system/pull/106)).
- **Tests and TDD:** TDD-02, who may assign a ticket ([#99](https://github.com/University-Help-Desk/it-helpdesk-system/pull/99)). Tests for access by role ([#100](https://github.com/University-Help-Desk/it-helpdesk-system/pull/100)), the minimum 80% line coverage check for `domain` and `application` and the guard against tests without assertions ([#98](https://github.com/University-Help-Desk/it-helpdesk-system/pull/98)), and the split into unit and integration tests ([#133](https://github.com/University-Help-Desk/it-helpdesk-system/pull/133)).
- **Implementation:** application skeleton ([#68](https://github.com/University-Help-Desk/it-helpdesk-system/pull/68)), assignment rules ([#99](https://github.com/University-Help-Desk/it-helpdesk-system/pull/99)), login and access by role ([#100](https://github.com/University-Help-Desk/it-helpdesk-system/pull/100)), login
  accounts in the database ([#132](https://github.com/University-Help-Desk/it-helpdesk-system/pull/132)), health check and safe logging ([#130](https://github.com/University-Help-Desk/it-helpdesk-system/pull/130)).
- **Reviews:** found DEF-02 (a client could submit a ticket in another user's name) and DEF-03 (duplicate users) in
  the reviews of #107 ([first](https://github.com/University-Help-Desk/it-helpdesk-system/pull/107#pullrequestreview-6478728127), [second](https://github.com/University-Help-Desk/it-helpdesk-system/pull/107#pullrequestreview-6482264346)). Before the first database schema was merged, he asked for three corrections, among them that deleting a ticket must not delete its history ([review #96](https://github.com/University-Help-Desk/it-helpdesk-system/pull/96#pullrequestreview-6445896988)). Before the requirements baseline was approved, he asked for four changes, among them a contradiction in the reopen window between SR-11 and FS-01 ([review #111](https://github.com/University-Help-Desk/it-helpdesk-system/pull/111#pullrequestreview-6505381731)). Asked for a traceable client approval of CHG-01 ([review #117](https://github.com/University-Help-Desk/it-helpdesk-system/pull/117#pullrequestreview-6506388049)), and flagged the name clash with `java.time.Clock`, suggesting reuse or renaming ([review #82](https://github.com/University-Help-Desk/it-helpdesk-system/pull/82#pullrequestreview-6354201232)). Repeated the demo data reset on his own machine ([review #125](https://github.com/University-Help-Desk/it-helpdesk-system/pull/125#pullrequestreview-6515390479)).
- **Pairing, defects, operations:** repository standards ([#67](https://github.com/University-Help-Desk/it-helpdesk-system/pull/67)), the process-deviation field and issues-only counting rule in the flow report template ([#72](https://github.com/University-Help-Desk/it-helpdesk-system/pull/72)), CI pipeline ([#69](https://github.com/University-Help-Desk/it-helpdesk-system/pull/69), [#136](https://github.com/University-Help-Desk/it-helpdesk-system/pull/136)), secret hygiene ([#81](https://github.com/University-Help-Desk/it-helpdesk-system/pull/81)),
  toolchain overview ([#97](https://github.com/University-Help-Desk/it-helpdesk-system/pull/97)), Docker setup ([#101](https://github.com/University-Help-Desk/it-helpdesk-system/pull/101)), repository settings ([#102](https://github.com/University-Help-Desk/it-helpdesk-system/pull/102)) and release process ([#103](https://github.com/University-Help-Desk/it-helpdesk-system/pull/103)).
  Diagnosed the failed CI run of DEF-01 and turned it into a team rule ([#114](https://github.com/University-Help-Desk/it-helpdesk-system/pull/114), [#116](https://github.com/University-Help-Desk/it-helpdesk-system/pull/116)). Fixed DEF-04 through TDD-02b ([`98281c7`](https://github.com/University-Help-Desk/it-helpdesk-system/commit/98281c7) and [`699e1cc`](https://github.com/University-Help-Desk/it-helpdesk-system/commit/699e1cc)) and removed the lookup-or-create path involved in DEF-03 ([#132](https://github.com/University-Help-Desk/it-helpdesk-system/pull/132)). The release workflow is in progress ([#47](https://github.com/University-Help-Desk/it-helpdesk-system/issues/47)).

## Rıdvan Şevki Karslı

- **Requirements:** document analysis ELI-02 ([#70](https://github.com/University-Help-Desk/it-helpdesk-system/pull/70)), note-taker in the client interview ELI-01 ([#74](https://github.com/University-Help-Desk/it-helpdesk-system/pull/74)), specification
  of the ticket transitions FS-01 ([#76](https://github.com/University-Help-Desk/it-helpdesk-system/pull/76)) and the SRS ([#92](https://github.com/University-Help-Desk/it-helpdesk-system/pull/92)).
- **Tests and TDD:** TDD-03, permitted status changes ([#86](https://github.com/University-Help-Desk/it-helpdesk-system/pull/86)), extended to a table test of every status and role
  ([#105](https://github.com/University-Help-Desk/it-helpdesk-system/pull/105)). GREEN and REFACTOR of TDD-05 ([#134](https://github.com/University-Help-Desk/it-helpdesk-system/pull/134)). Added a regression test and fixed a path that bypassed the reopen rules through `changeStatus` ([`333bea9`](https://github.com/University-Help-Desk/it-helpdesk-system/commit/333bea9), [`671246f`](https://github.com/University-Help-Desk/it-helpdesk-system/commit/671246f)).
- **Implementation:** ticket lifecycle with roles and ownership ([#86](https://github.com/University-Help-Desk/it-helpdesk-system/pull/86), [#105](https://github.com/University-Help-Desk/it-helpdesk-system/pull/105), [#109](https://github.com/University-Help-Desk/it-helpdesk-system/pull/109)), resolving, closing and
  cancelling ([#121](https://github.com/University-Help-Desk/it-helpdesk-system/pull/121)), history of all actions ([#123](https://github.com/University-Help-Desk/it-helpdesk-system/pull/123)), the service that loads, changes and saves tickets ([#127](https://github.com/University-Help-Desk/it-helpdesk-system/pull/127)), and
  reopening with limit and time window ([#134](https://github.com/University-Help-Desk/it-helpdesk-system/pull/134)).
- **Reviews:** found that the limit "one escalation per ticket" was lost when a ticket was loaded from the database
  ([review #128](https://github.com/University-Help-Desk/it-helpdesk-system/pull/128#pullrequestreview-6515574507)). Diagnosed a failing CI test caused by an HTML comment in `staff-queue.html` ([review #135](https://github.com/University-Help-Desk/it-helpdesk-system/pull/135#pullrequestreview-6520892503)). Recalculated the flow report of week 02
  with a separate script ([review #110](https://github.com/University-Help-Desk/it-helpdesk-system/pull/110#pullrequestreview-6498410286)).
- **Pairing, defects, operations:** pair work on TDD-05 with Ahmet. Risk register ([#71](https://github.com/University-Help-Desk/it-helpdesk-system/pull/71)), architecture description and
  decisions ADR-001 to ADR-003 ([#82](https://github.com/University-Help-Desk/it-helpdesk-system/pull/82)), and the UML diagrams ([#77](https://github.com/University-Help-Desk/it-helpdesk-system/pull/77), [#83](https://github.com/University-Help-Desk/it-helpdesk-system/pull/83), [#87](https://github.com/University-Help-Desk/it-helpdesk-system/pull/87)).

## Turhan Gündüzoğlu

- **Requirements:** specification of deadlines and overdue tickets FS-02 ([#84](https://github.com/University-Help-Desk/it-helpdesk-system/pull/84)) and the SLA decision table DT-01
  ([#95](https://github.com/University-Help-Desk/it-helpdesk-system/pull/95)).
- **Tests and TDD:** TDD-04 with four cycles for deadlines, business time, SLA state, and pause and reopen ([#120](https://github.com/University-Help-Desk/it-helpdesk-system/pull/120),
  [#137](https://github.com/University-Help-Desk/it-helpdesk-system/pull/137)). PostgreSQL integration test IT-01 with Testcontainers ([#96](https://github.com/University-Help-Desk/it-helpdesk-system/pull/96)) and the DEF-03 regression test ([#124](https://github.com/University-Help-Desk/it-helpdesk-system/pull/124)). Wrote the test strategy and TDD evidence template after TDD had started ([#140](https://github.com/University-Help-Desk/it-helpdesk-system/pull/140)).
- **Implementation:** database schema with Flyway ([#96](https://github.com/University-Help-Desk/it-helpdesk-system/pull/96)), SLA rules and business calendar ([#120](https://github.com/University-Help-Desk/it-helpdesk-system/pull/120), [#137](https://github.com/University-Help-Desk/it-helpdesk-system/pull/137)), dashboard
  counts ([#129](https://github.com/University-Help-Desk/it-helpdesk-system/pull/129)), and demo data with a reset script ([#125](https://github.com/University-Help-Desk/it-helpdesk-system/pull/125)).
- **Reviews:** found DEF-04 (an inactive manager could assign tickets) in [review #99](https://github.com/University-Help-Desk/it-helpdesk-system/pull/99#pullrequestreview-6450075377). Checked the original sources of ELI-02,
  where one link was dead and one citation relied on struck-through SLA columns ([review #70](https://github.com/University-Help-Desk/it-helpdesk-system/pull/70#pullrequestreview-6282277803)). Pointed out that CI could cancel a RED run and lose the TDD
  evidence ([review #69](https://github.com/University-Help-Desk/it-helpdesk-system/pull/69#pullrequestreview-6261982694)). Asked for three boundary tests in TDD-01 ([review #93](https://github.com/University-Help-Desk/it-helpdesk-system/pull/93#pullrequestreview-6424657510)). Independently reviewed the Ahmet–Rıdvan pair’s TDD-05 work ([review #134](https://github.com/University-Help-Desk/it-helpdesk-system/pull/134#pullrequestreview-6520821674)).
- **Pairing, defects, operations:** maintained the board and [flow log](flow-metrics/flow-log.md), identified missing status transitions ([#72](https://github.com/University-Help-Desk/it-helpdesk-system/pull/72)) and prepared weekly flow reports ([#80](https://github.com/University-Help-Desk/it-helpdesk-system/pull/80), [#110](https://github.com/University-Help-Desk/it-helpdesk-system/pull/110), [#142](https://github.com/University-Help-Desk/it-helpdesk-system/pull/142) open and awaiting first review), Kanban
  policy v1.1 ([#90](https://github.com/University-Help-Desk/it-helpdesk-system/pull/90)) and the agreement records ([#138](https://github.com/University-Help-Desk/it-helpdesk-system/pull/138)), progress report ([#118](https://github.com/University-Help-Desk/it-helpdesk-system/pull/118)), defect log with the analysis of four
  defects ([#124](https://github.com/University-Help-Desk/it-helpdesk-system/pull/124)), and process improvements ([#64](https://github.com/University-Help-Desk/it-helpdesk-system/issues/64), open).
