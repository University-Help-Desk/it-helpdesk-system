# Non-functional Requirement Checks

Work item #43 (BL-43) · CC-12 · requirements: [requirements catalog](../requirements/requirements-catalog.md)

| NFR | Measure | Threshold | Result | Date |
|---|---|---|---|---|
| NFR-01 | 95th percentile of `GET /tickets` and `GET /manager/dashboard` | ≤ 500 ms | 196 ms, 0 errors. **Met** | 2026-12-30 |
| NFR-02 | Updates that are stored when 10 requests change the same ticket at once | exactly 1 | 40 of 40 rounds. **Met** | 2026-12-30 |
| NFR-03 | Unauthorized requests that are refused; Actuator exposure | all; `/actuator/env` gives 404 | 22 security tests passed; HTTP 404. **Met** | 2026-12-30 |
| NFR-04 | Walkthrough of the complete workflow by at least 3 evaluators | ≤ 3 min, ≤ 1 wrong input, no help | 2 evaluators, one over the time and without the last step. **Not met** | 2026-12-30 |
| NFR-05 | Line coverage of `domain` and `application`; direct `now()` calls in `domain` | ≥ 80 %; 0 | 99.5 %; 0. **Met** | 2026-12-30 |

## Conditions

| | |
|---|---|
| Source revision | [`16e40f4`](https://github.com/University-Help-Desk/it-helpdesk-system/commit/16e40f4b53f7a65f34796757e6ec695f93e0bdd5) of `main` |
| Machine | Apple M4, 10 CPUs, 16 GB, macOS 27.2.1 |
| Docker | 29.10.2, 10 CPUs, 7.7 GB memory |
| Application | Docker Compose as in the [setup guide](../operations/setup-guide.md), default configuration, empty database at the start |

## NFR-01: response time

- **Data:** 1,000 synthetic tickets, 500 for each of the two requesters; 250 each `Open`, `Assigned`, `In Progress` and
  `Resolved`, with history.
- **Workload:** 20 signed-in users at the same time without pauses: 10 open "My tickets" as `requester1` (500 tickets
  on one page), 10 open the dashboard as `manager1`. Each sends 10 requests to warm up, which are not counted, and
  then 50 measured requests.

| Page | Requests | Errors | Median | 95 % within | Slowest |
|---|---|---|---|---|---|
| `/tickets` | 500 | 0 | 97 ms | 203 ms | 384 ms |
| `/manager/dashboard` | 500 | 0 | 85 ms | 186 ms | 393 ms |
| Both | 1000 | 0 | 89 ms | 196 ms | 393 ms |

**Limits:** the load generator ran on the same computer, so there is no network delay. One run on one fast laptop; a
slower server gives other values.

## NFR-02: conflicting changes

20 rounds each for assigning (10 requests of the manager, two different technicians) and resolving (10 requests of the same
technician). All 10 requests of a round start together with the same ticket version. After every round the database must
show the version raised by exactly 1 and exactly one new history entry of that kind.

| Action | Rounds | Requests per round | Rounds with exactly one update | Unexpected HTTP answers |
|---|---|---|---|---|
| Assign | 20 | 10 | 20 | 0 |
| Resolve | 20 | 10 | 20 | 0 |

The catalog names an automated test for this requirement: `AcceptanceScenariosIntegrationTests` (AT-03) checks two parallel
requests in every CI run. This check adds the 10 requests of the requirement against the running application.

**Limits:** conflicts between a user and the background job of #144 were not part of this check; both use the same
version check (ADR-003).

## NFR-03: access and exposure

- `WalkingSkeletonTests`: 3 tests passed
- `AuthorizationIT03Tests`: 12 tests passed
- `TicketDetailIntegrationTests`: 7 tests passed
- `GET /actuator/env` without sign-in on the running application: HTTP 404
- No personal data: only the synthetic seed users and demo tickets are used; `ConfigurationHygieneTests` checks the
  configuration and `SafeLoggingIntegrationTests` the log lines.

## NFR-04: walkthrough

**Task:** as `requester1` submit a ticket; as `manager1` assign it to `tech1`; as `tech1` start the work and resolve it with
a note; as `requester1` confirm and close it. The time runs from the sign-in page until the ticket is closed.

Two team members did the walkthrough by hand on 2026-12-30 and reported it in [#43](https://github.com/University-Help-Desk/it-helpdesk-system/issues/43):

| Evaluator | Time | What the time covers | Wrong inputs | Help | Finished | Within the limits |
|---|---|---|---|---|---|---|
| Ahmet Murat Akarsu | 2 min 17 s | From the submitted ticket to the closed ticket, from the ticket history. Sign-in and form are not included | 0 | None | Yes | Not shown for the whole task |
| Turhan Gündüzoğlu | 3 min 57 s | Stopwatch, with sign-in and form | 1 | None with the pages; he asked for the account names and about the ticket text | No, the ticket was not confirmed and closed | No |

**Result: not met.** The requirement asks for at least three evaluators who all stay within the limits. One evaluator was
over 3 minutes and did not do the last step, and there are only two evaluators.

- **Ahmet** first signed in as `tech1` at 20:32:34 and created a ticket there by mistake, then started again as
  `requester1`. From that first sign-in to the closed ticket it took 3 min 20 s.
- **Turhan** needed the longest time, 1 min 52 s, between the submission and the first action as `manager1`. He also set
  the priority, which was not part of the task. His first comment in #43 says 0 wrong inputs; a later comment there
  corrects it to 1.

**Limits:** both are team members who know the application, not external persons. Nobody moderated the walkthrough, and
the two times were not measured in the same way.

Only the function was checked: on 2026-12-30 an AI tool (Claude, started by Cem) did all steps in the browser on `d16a8de`
without an error ([comment on #156](https://github.com/University-Help-Desk/it-helpdesk-system/pull/156)). This does not count as an evaluator.

## NFR-05: coverage and clock

- JaCoCo in `./mvnw verify`: 752 of 756 lines of `domain` and `application` (99.5 %).
- Search for `Instant.now(`, `LocalDateTime.now(`, `LocalDate.now(` and `ZonedDateTime.now(` in `domain`: 0 matches.
- The same run: 422 tests with Surefire and 83 integration tests with Failsafe, 0 failures.

## Repeat the checks

```bash
docker compose up --build -d --wait
python3 scripts/nfr-check.py . /tmp       # NFR-01, NFR-02; deletes the data of the local demo database
scripts/reset-demo-data.sh                # loads the demo tickets again
./mvnw verify                             # NFR-03, NFR-05
```
