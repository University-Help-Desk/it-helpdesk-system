# Integrated Progress Report (project week 3)

| | |
|---|---|
| Work item | #57 (BL-64) · course ID CC-45 |
| Prepared by | Turhan Gündüzoğlu |
| Data as of | 25 Dec 2026, 12:01 (Europe/Istanbul), `main` at [`e7a8c8b`](https://github.com/University-Help-Desk/it-helpdesk-system/commit/e7a8c8b) |
| Project window | 8 Dec 2026 – 1 Jan 2027 ([DEC-001](process/decision-log.md)); project week 3 ends on 28 Dec |

This report explains results, decisions and open work. Details stay in the linked documents.

Two calendars are used. **Project weeks** are counted from the start on 8 Dec (week 3: 22–28 Dec). **Flow weeks** run from Monday to Sunday, as in the flow reports (week 03: 21–27 Dec).

## 1. Summary

- **Requirements:** baseline v1.0 is approved after a client review and an independent review.
- **Working increment:** a user can sign in and submit a ticket, which is stored in PostgreSQL. Assignment and status changes work as tested domain rules, but no page uses them yet.
- **Quality:** 267 automated tests pass on `main`; line coverage of the business logic is 99.5 %. Three of the five required TDD cycles are recorded.
- **Main problem: time.** 34 issues on the board are done and 37 are open. At the pace measured so far, about 13 to 25 more can be finished by 1 Jan (section 7).
- **Requirement change:** the client approved the first change after the baseline, CHG-01, on 25 Dec ([session record CF-01](requirements/client-feedback/CF-01-2026-12-25.md)). It is not implemented yet.
- **Not yet reached:** there is no released version and no test deployment (section 8).

## 2. Feasibility update

The first assessment is in [scope.md §6](requirements/scope.md#6-feasibility).

| Dimension | First assessment | Now |
|---|---|---|
| Technology | Feasible | Confirmed: application, database schema, login, tests against PostgreSQL and the container image all build in CI |
| Team skills | Known risk (`RISK-07`) | Lower: all four members have merged work, and three have completed a TDD cycle |
| Data | Synthetic only | Unchanged |
| Infrastructure | Local, no paid cloud | Unchanged; the release workflow and the test environment are still missing (#47) |
| Time | Tight | **Critical** (`RISK-01`), see section 7 |
| External systems | None | Unchanged |

## 3. Requirements

- 32 requirements are `Approved` in the [catalog](requirements/requirements-catalog.md): 7 user, 16 system, 5 non-functional and 4 organizational.
- The simulated client ([REV-01](requirements/reviews/REV-01.md)) and the independent reviewer ([REV-02](requirements/reviews/REV-02.md)) checked validity, consistency, completeness, realism, verifiability, comprehensibility and traceability.
- Decisions with the largest effect:

| Decision | Effect |
|---|---|
| Dashboard: the four counts are enough for the MVP (REV-01-11) | `SR-17` moves to v2; #33 becomes smaller |
| Seven-day windows are calendar days, and reopening is possible until 23:59 on day 7 (REV-01-01, REV-01-02) | Fixed boundary for TDD-05 (#29) |
| Cancellation uses a fixed list of reasons (REV-01-08) | `SR-12` changed; input for #28 |

These corrections were made **before** the baseline was approved, so they do not count as post-baseline changes. #112 lists the specification texts that still have to be aligned with the two reviews.

**First change after the baseline: CHG-01** (#115, [change log](requirements/change-log.md), [client record](requirements/client-feedback/CF-01-2026-12-25.md)). An overdue ticket is escalated automatically by one priority level, at most once per ticket. `SR-14` stays at version 1.0 until that version is implemented (#31); #32 then changes it to 1.1. The affected texts are listed in the change log.

## 4. Design

- Structure and dependencies: [architecture.md](architecture/architecture.md). Business rules stay in `domain`, without Spring or database code ([ADR-001](architecture/adr/ADR-001-business-rules-in-domain-layer.md)).
- Time comes from an injected clock ([ADR-002](architecture/adr/ADR-002-injectable-clock.md)); parallel changes are handled with a version column ([ADR-003](architecture/adr/ADR-003-optimistic-locking.md)).
- Models: [use case and class diagrams](architecture/uml/use-case-and-class-diagrams.md), [ticket states](architecture/uml/state-ticket-lifecycle.md), [sequence diagrams](architecture/uml/sequence-diagrams.md).
- Rules: [FS-01](requirements/specifications/FS-01-ticket-transition.md) (transitions), [FS-02](requirements/specifications/FS-02-deadline-overdue.md) (deadlines), [DT-01](requirements/specifications/DT-01-decision-table.md) (decision table).
- Open design point: `ticket_audit.actor_id` is mandatory, but automatic closing has no user. A proposal is on #30.

## 5. Working increment

| Capability | Status as of 25 Dec, 12:01 |
|---|---|
| Sign in with three roles | Works on `main`; the staff page is closed to requesters (PR #100). #25 is closed; its two open points were moved in writing to #34, #108 and #36 |
| Submit a ticket | Works on `main` from the form to the database (#23, PR #107 merged on 25 Dec 10:31) |
| Set priority and category | Not on `main` yet: PR #113 is in review (#24) |
| Assign a ticket | Domain rule on `main`, no page (#26) |
| Change status | Domain rules on `main` for transitions, roles and ownership, no page (#27) |
| Resolve, close, reopen | Implementation has not started (#28, #29) |
| Audit history | Implementation has not started; how to record the actor of an automatic closing is under discussion in #30 |
| Deadlines and overdue detection | Specified, not implemented (#31) |
| Ticket lists and dashboard | Placeholder pages (#34, #36), requester pages in progress (#35) |

## 6. Testing, TDD and CI

**Tests** ([CI run #260](https://github.com/University-Help-Desk/it-helpdesk-system/actions/runs/51752127033)): 267 passed, 0 failed. The largest group, 147 cases, checks the complete transition table. Integration tests run against PostgreSQL. No acceptance test exists yet (#39).

**TDD** ([register](testing/tdd-evidence/README.md)):

| Cycle | Rule | Owner | State |
|---|---|---|---|
| TDD-01 | A blank title is rejected | Ahmet | Done |
| TDD-02 | Only eligible technicians are assigned; second cycle TDD-02b after the review | Cem | Done |
| TDD-03 | Transitions that are not allowed are rejected | Rıdvan | Done |
| TDD-04 | Response deadline and overdue | Turhan | Open (#31) |
| TDD-05 | Reopening limit | Ahmet and Rıdvan | Open (#29) |

**CI:** since 10 Dec, CI has built the project and run the tests on every branch push and pull request. The coverage check (at least 80 %) was added on 22 Dec, the container image build and the script tests on 23 Dec. The image is built only if the tests and the coverage check pass. On 25 Dec GitHub shows 262 runs, of which 2 failed.

**The failed pipeline was a genuine failure:** both runs belong to commit [`2130ac4`](https://github.com/University-Help-Desk/it-helpdesk-system/actions/runs/51384905364) of PR #107. Three tests that start the application without a web server could not load it. The new controller needed `TicketVisibilityPolicy`, which was created only in web mode. Ahmet fixed it in `1a34d6b` by making the policy a normal component. The full record is in [ci-failures.md](operations/ci-failures.md) (#48, PR #114, merged on 25 Dec 12:23).

**Initial checks of the non-functional requirements:**

| Requirement | First result | Still open |
|---|---|---|
| NFR-01 performance | Not measured | Needs the ticket list and the dashboard |
| NFR-02 parallel changes | Not measured; the version column exists | Concurrency test (#38) |
| NFR-03 security | Partly met: login redirect, 403 on the staff page and closed actuator endpoints are tested (`AuthorizationIT03Tests`, `WalkingSkeletonTests`) | Ownership checks over the web |
| NFR-04 usability | Not measured | Needs the complete workflow in the browser |
| NFR-05 maintainability | Met for the existing code: 99.5 % line coverage (214 of 215); no direct `Instant.now()` or `LocalDateTime.now()` call in `src/main` | Repeat when the deadline rules exist |

## 7. Flow and remaining scope

| | Flow week 01 (7–13 Dec) | Week 02 (14–20 Dec) | Week 03 so far (21 Dec – 25 Dec 12:01) |
|---|---|---|---|
| Items done | 7 | 12 | 15 |

Sources: [week 01](process/flow-metrics/week-01.md) and [week 02](process/flow-metrics/week-02.md) reports; week 03 from the board snapshot of 25 Dec 12:01 and the GitHub status history. Only issue cards are counted, not pull requests. Between the evening of 24 Dec (31 done of 70 cards) and this snapshot (34 done of 71 cards), three cards reached Done: #25 (25 Dec 01:01), #23 (10:31) and #11 (11:03). The new card is #112, created on 25 Dec 10:33.

**Forecast for 1 Jan.** 37 cards are not in Done, and 7.5 days remain (25 Dec 12:00 to the end of 1 Jan).

| Pace used | Items per day | Expected by 1 Jan | Left open |
|---|---|---|---|
| Week 02 | 1.7 | about 13 | about 24 |
| All days since 8 Dec | 1.9 | about 15 | about 22 |
| Week 03 so far | 3.3 | about 25 | about 12 |
| **Needed to finish everything** | **4.9** | **37** | **0** |

This is a rough forecast: items differ in size, the period includes holidays, and several week 03 items had been written earlier and were only waiting for review. Even the best measured pace is not enough for all open items.

**Priorities do not help yet.** 35 of the 37 open issues are marked `Must`, one is `Should` and one has no priority. The only `Should` item, #36, contains the pages for technicians and managers, which the main workflow needs.

**Proposed order (to be agreed by the team):**

1. **Complete one ticket from submission to closing:** #24, #28, #30, #21, #108, #35, #34, #36.
2. **Rules the course asks for:** #31 (TDD-04), #29 (TDD-05), #32 (requirement change), #33 (dashboard counts).
3. **Evidence that needs the product:** #38, #39, #41, #42, #43, #45, #47, #48 (done at 12:23), #51, #52, #53, #54.
4. **Process and final documents:** #37, #56, #58, #59, #60, #61, #62, #63, #64, #112, #50, #66.

The list covers the other 36 open issues; #57 is this report.

If time runs out, we propose to defer the load check of `NFR-01` first, because it is rated `Should`. Any other cut needs a team decision and, for approved requirements, the [change process](requirements/change-log.md).

**Process improvement.** PI-01 (policy v1.1, in effect since 19 Dec 12:20) stops new work while Review is over its limit. There is no final result yet ([week 02, section 6](process/flow-metrics/week-02.md)). One observation for week 03: Review was over its limit for 39 h 56 min, from 22 Dec 00:41 to 23 Dec 16:38. The week 03 report will evaluate it. PI-02 is not defined (#64).

## 8. Open points of this checkpoint

The figures in this report are from 25 Dec 12:01. Later events of the same day are included only here and where they are named: #48 done at 12:23 (PR #114), #24 at 12:34 (PR #113), #35 at 13:04 (PR #119) and CHG-01 (#115) at 13:10 (PR #117).

| Missing evidence | Consequence | Next step | Owner |
|---|---|---|---|
| CHG-01 is approved and recorded, but not implemented | The course asks for a change to a rule that is already implemented, and the overdue rule is not implemented yet | Implement `SR-14` version 1.0 (#31), then change it to 1.1 with revised tests (#32, #42) | Turhan (#31), Ahmet (#32, #42) |
| NFR results are not in [nfr-checks.md](testing/nfr-checks.md) | Checks cannot be compared later | Record the first results (#43) | Rıdvan |
| No release and no test deployment | Rollback and independent setup cannot be tested | CI v2 (#45), then the release workflow (#47), after the ticket workflow items | Cem |
| Defect log is empty | At least three defects must be analysed | Record the defects found so far (#63) | Turhan |
| Traceability matrix has one row (`SR-05`) | Requirement-to-test trace is incomplete | Each author adds the row of the merged requirement | All |

The main risks are unchanged: time (`RISK-01`) and holidays (`RISK-06`). Four risks were updated on 10 Dec (`RISK-02`, `RISK-03`, `RISK-08`, `RISK-10`). In the review history of the [risk register](process/risk-register.md), however, the checkpoint columns CP2 to CP4 are empty except for `RISK-10`. They must be filled in.
