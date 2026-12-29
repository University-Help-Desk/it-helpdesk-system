# Defect Log

Record significant defects (or clearly labelled controlled diagnostic exercises). Raw counts are not a
quality measure; explain patterns and prevention actions.

| ID | Issue | Symptom | Discovery method | Affected behavior / req | Classification | Severity | Root cause | Corrective action | Regression evidence | Lesson → change |
|---|---|---|---|---|---|---|---|---|---|---|
| DEF-01 | #23, [PR #107](https://github.com/University-Help-Desk/it-helpdesk-system/pull/107) | On 23 Dec, 3 of 256 tests ended with an error on `2130ac4`: the application context did not load (`No qualifying bean of type TicketVisibilityPolicy`). | CI pipeline ([run 51384905364](https://github.com/University-Help-Desk/it-helpdesk-system/actions/runs/51384905364)); diagnosed by Cem in the review of 24 Dec | Start of the application without a web server; blocked the merge of SR-01 | Configuration | Major | `TicketSubmissionController` needed a bean that was defined in `SecurityConfig`. That class is active only in a web application, but the controller is always created. | `TicketVisibilityPolicy` is a `@Component`; the `@Bean` method was removed ([`1a34d6b`](https://github.com/University-Help-Desk/it-helpdesk-system/commit/1a34d6b), Ahmet) | `TicketRepositoryIntegrationTests.newTicketIsSavedAndReadBack` and both `ServerPortConfigurationTests` failed before the fix and pass since [run 51593528038](https://github.com/University-Help-Desk/it-helpdesk-system/actions/runs/51593528038) | Only the unit tests had been run before the push. **Policy change:** [CONTRIBUTING.md](../../CONTRIBUTING.md) section 5 now asks for the full `./mvnw verify` before Spring wiring changes are pushed ([PR #116](https://github.com/University-Help-Desk/it-helpdesk-system/pull/116)). Details: [ci-failures.md](../operations/ci-failures.md) |
| DEF-02 | #23, [PR #107](https://github.com/University-Help-Desk/it-helpdesk-system/pull/107) | A client could add `requesterId` to the POST of the ticket form, and the ticket was stored in the name of that user. | Code review (Cem, 23 Dec) | SR-01, SR-16, NFR-03 | Logic (security) | Major | The form object accepted `requesterId`, and the controller trusted it. A field that is missing in the page can still be sent by the client. | The field was removed; the requester is taken from the login ([`3107cdb`](https://github.com/University-Help-Desk/it-helpdesk-system/commit/3107cdb), Ahmet) | `TicketCreationIntegrationTests.spoofedRequesterIdParameterIsIgnoredAndAuthenticatedUserIsUsed`, added in [`2130ac4`](https://github.com/University-Help-Desk/it-helpdesk-system/commit/2130ac4) | The identity of the actor never comes from form data. **New test**, requested in the second review because the first fix had none |
| DEF-03 | #23, [PR #107](https://github.com/University-Help-Desk/it-helpdesk-system/pull/107) | Two first submissions of the same user at the same time could create two `users` rows. After that, every submission of this user would fail. Found by reading the code, not observed at run time. | Code review (Cem, 23 Dec) | SR-01, SR-16 | Concurrency | Major | The service looked for the user and created the row if it was missing. Nothing in V1 prevented a second row with the same name between these two steps. | Flyway V2 adds a unique constraint on `users.name` ([`2130ac4`](https://github.com/University-Help-Desk/it-helpdesk-system/commit/2130ac4), Ahmet) | `UserNameUniqueIntegrationTests.secondUserRowWithTheSameNameIsRejected`, added with this log (#63) | A check in the code does not replace a constraint in the database. **New migration and test.** Open when this log was written: the second of two simultaneous requests got an error page (HTTP 500). Since 27 Dec, #108 ([PR #132](https://github.com/University-Help-Desk/it-helpdesk-system/pull/132), Cem) has removed the code that looked for the user and created the row. No test sends two requests at the same time |
| DEF-04 | #26, [PR #99](https://github.com/University-Help-Desk/it-helpdesk-system/pull/99) | A manager whose account is inactive could assign and reassign tickets. | Code review (Turhan, 22 Dec) | SR-06 | Logic | Major | `AssignmentRules.mayAssign` returned `true` for the role manager before it checked the active flag. The tests covered only an inactive technician. | The active flag is checked first, for every role ([`699e1cc`](https://github.com/University-Help-Desk/it-helpdesk-system/commit/699e1cc), Cem) | `TicketAssignmentTest.inactiveManagerCannotAssign`; the test was committed first and failed (TDD-02b) | Test a permission rule for every role, not only for one. **Applied later** in `TicketPriorityAndClassificationTest.inactiveTechnicianOrManagerCannotChangePriority` (#24) |

All four are genuine defects; there is no controlled exercise in this table. The severity describes the
effect the defect would have had on `main`.

## Scope of this log

- Included are defects in program code that need an analysis. Corrections of document wording stay in the
  review of the pull request.
- The RED commits of the TDD cycles are not defects. Their CI runs fail on purpose.
- These four defects were found and fixed inside an open pull request, so they link to the work item and the
  pull request. A defect that is found after the merge gets its own issue with the Defect template.

## Patterns and prevention

- **Found before the merge.** Reviews found three defects and CI found one. None of them reached `main`.
- **Trust in something that was not checked.** DEF-02 trusted the client, DEF-03 trusted that no second request
  arrives, and DEF-04 trusted the role without looking at the account.
- **The normal case was tested, the exception was not.** Tests for these cases existed only after the review
  (DEF-02, DEF-03, DEF-04). For the next items, reviewers should ask for the test of the rejected case.
- **The team rule changed once.** DEF-01 led to the rule about the full `./mvnw verify`.
