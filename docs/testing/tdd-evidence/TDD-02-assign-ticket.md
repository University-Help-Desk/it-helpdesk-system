# TDD-02 – Assign a ticket to an eligible technician (SR-06 / #26)

| | |
|---|---|
| Cycle | TDD-02 |
| Requirements | UR-03, SR-06 (catalog); SR-04/SR-16 only as context (role checks) |
| Specification | FS-01 T-01 and the reassignment note, E-01, E-02; DT-01 (R8: unauthorised actors are rejected, ticket unchanged) |
| Issue / branch | #26 (BL-26) / `feat/26-SR-06-assign-ticket` |
| Owner | Cem Ayyıldız |
| Test class | `src/test/java/edu/university/helpdesk/domain/TicketAssignmentTest.java` (25 test executions incl. parameterized cases in the first cycle, 36 after TDD-02b) |
| Environment | JDK 21, `./mvnw -B test` on a clean Linux VM (not a local IDE) |

## Revisions

| Step | Commit | Tag |
|---|---|---|
| RED | `8060157d6a17e3ee2909e3aa806c9add659c1239` | `tdd/TDD-02-red` |
| GREEN | `088506e89c7c6ba5315eabeb965e2d0fc7cd67f9` | `tdd/TDD-02-green` |
| REFACTOR | `0e398fc48624a4185540275984fabfdaf6a3e400` | `tdd/TDD-02-refactor` |

The tags point at these commits and are pushed to GitHub (`git ls-remote --tags origin 'tdd/TDD-02*'`). They were created after the
fact on the recorded commits (see "Tags" below).

## Tests derived from the specification

| Source | Test behaviour |
|---|---|
| FS-01 T-01 post-condition (status Assigned, records assignee, time from injected clock) | manager assigns Open ticket; technician self-assigns |
| SR-06 "reject assignment to ineligible or unknown users" | requester/manager as assignee, inactive technician, null assignee |
| FS-01 T-01 "who may do it", E-02 | requester cannot assign/reassign; technician cannot assign another technician or take over a ticket; inactive technician cannot self-assign |
| FS-01 reassignment note, SR-06 | manager reassigns (status unchanged); technician reassigns own ticket only with a non-blank reason; same assignee rejected |
| FS-01 E-01, "Post-condition (failure): ticket unchanged" | no assignment in In Progress, Waiting for Requester, Resolved, Closed, Cancelled; every rejection asserts a full snapshot (status, status time, assignee, actor, time, reason) is unchanged |
| FS-01 §4 "all time-based cases use an injectable clock" | fixed `Clock` values, no real time |

## RED

Command (at 8060157d6a17e3ee2909e3aa806c9add659c1239): `./mvnw -B test` → exit status non-zero, BUILD FAILURE.
`Ticket.assign` and the getters existed as compiling stubs (no behaviour), so the tests compiled and failed on
assertions. 4 of the 25 failing executions are errors thrown while building a fixture
(`ticketIn` calls the unimplemented `assign`); the other 21 are assertion failures.

Saved output (verbatim, unedited tail of the run; full file kept as the run log):

```text
[ERROR] Failures: 
[ERROR]   TicketAssignmentTest.assignedTechnicianReassignsOwnTicketWithReason:225 expected: <tech-b> but was: <null>
[ERROR]   TicketAssignmentTest.inactiveTechnicianCannotSelfAssign:187->assertRejectedAndUnchanged:82 Expected edu.university.helpdesk.domain.InvalidTransitionException to be thrown, but nothing was thrown.
[ERROR]   TicketAssignmentTest.managerAssignsOpenTicketRecordingAssigneeActorTimeAndMovesToAssigned:94 expected: <ASSIGNED> but was: <OPEN>
[ERROR]   TicketAssignmentTest.managerCannotAssignInStatesWithoutAnAssignmentTransition:266->assertRejectedAndUnchanged:82 Expected edu.university.helpdesk.domain.InvalidTransitionException to be thrown, but nothing was thrown.
[ERROR]   TicketAssignmentTest.managerReassignsAssignedTicketKeepingStatusAndRecordingNewAssignment:212 expected: <ASSIGNED> but was: <OPEN>
[ERROR]   TicketAssignmentTest.reassignmentToInactiveTechnicianIsRejected:248->assertRejectedAndUnchanged:82 Expected edu.university.helpdesk.domain.InvalidTicketException to be thrown, but nothing was thrown.
[ERROR]   TicketAssignmentTest.reassignmentToTheCurrentAssigneeIsRejected:254->assertRejectedAndUnchanged:82 Expected edu.university.helpdesk.domain.InvalidTicketException to be thrown, but nothing was thrown.
[ERROR]   TicketAssignmentTest.rejectsAssigneeWhoIsNotATechnician:121->assertRejectedAndUnchanged:82 Expected edu.university.helpdesk.domain.InvalidTicketException to be thrown, but nothing was thrown.
[ERROR]   TicketAssignmentTest.rejectsAssigneeWhoIsNotATechnician:121->assertRejectedAndUnchanged:82 Expected edu.university.helpdesk.domain.InvalidTicketException to be thrown, but nothing was thrown.
[ERROR]   TicketAssignmentTest.rejectsInactiveTechnicianAsAssignee:128->assertRejectedAndUnchanged:82 Expected edu.university.helpdesk.domain.InvalidTicketException to be thrown, but nothing was thrown.
[ERROR]   TicketAssignmentTest.rejectsNullActor:148 Expected edu.university.helpdesk.domain.InvalidTicketException to be thrown, but nothing was thrown.
[ERROR]   TicketAssignmentTest.rejectsNullAssignee:136 Expected edu.university.helpdesk.domain.InvalidTicketException to be thrown, but nothing was thrown.
[ERROR]   TicketAssignmentTest.rejectsNullClock:160 Expected edu.university.helpdesk.domain.InvalidTicketException to be thrown, but nothing was thrown.
[ERROR]   TicketAssignmentTest.requesterCannotAssign:171->assertRejectedAndUnchanged:82 Expected edu.university.helpdesk.domain.InvalidTransitionException to be thrown, but nothing was thrown.
[ERROR]   TicketAssignmentTest.requesterCannotReassign:176->assertRejectedAndUnchanged:82 Expected edu.university.helpdesk.domain.InvalidTransitionException to be thrown, but nothing was thrown.
[ERROR]   TicketAssignmentTest.technicianCannotAssignAnotherTechnicianToOpenTicket:182->assertRejectedAndUnchanged:82 Expected edu.university.helpdesk.domain.InvalidTransitionException to be thrown, but nothing was thrown.
[ERROR]   TicketAssignmentTest.technicianCannotReassignTicketOfAnotherTechnician:200->assertRejectedAndUnchanged:82 Expected edu.university.helpdesk.domain.InvalidTransitionException to be thrown, but nothing was thrown.
[ERROR]   TicketAssignmentTest.technicianCannotTakeOverTicketAssignedToSomeoneElse:193->assertRejectedAndUnchanged:82 Expected edu.university.helpdesk.domain.InvalidTransitionException to be thrown, but nothing was thrown.
[ERROR]   TicketAssignmentTest.technicianReassignmentWithBlankReasonIsRejected:234 Expected edu.university.helpdesk.domain.InvalidTicketException to be thrown, but nothing was thrown.
[ERROR]   TicketAssignmentTest.technicianReassignmentWithNullReasonIsRejected:243->assertRejectedAndUnchanged:82 Expected edu.university.helpdesk.domain.InvalidTicketException to be thrown, but nothing was thrown.
[ERROR]   TicketAssignmentTest.technicianSelfAssignsUnassignedOpenTicket:107 expected: <ASSIGNED> but was: <OPEN>
[ERROR] Errors: 
[ERROR]   TicketAssignmentTest.managerCannotAssignInStatesWithoutAnAssignmentTransition:263->ticketIn:57 » InvalidTransition
[ERROR]   TicketAssignmentTest.managerCannotAssignInStatesWithoutAnAssignmentTransition:263->ticketIn:57 » InvalidTransition
[ERROR]   TicketAssignmentTest.managerCannotAssignInStatesWithoutAnAssignmentTransition:263->ticketIn:57 » InvalidTransition
[ERROR]   TicketAssignmentTest.managerCannotAssignInStatesWithoutAnAssignmentTransition:263->ticketIn:57 » InvalidTransition
[INFO] 
[ERROR] Tests run: 46, Failures: 21, Errors: 4, Skipped: 0
[INFO] BUILD FAILURE
```

Why this is a valid RED: the failures are `Expected ... to be thrown, but nothing was thrown` and
`expected: <ASSIGNED> but was: <OPEN>`, i.e. the missing assignment behaviour, not a compile or environment error.

## GREEN

Command (at 088506e89c7c6ba5315eabeb965e2d0fc7cd67f9): `./mvnw -B test`

```text
[INFO] Tests run: 12, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.352 s -- in edu.university.helpdesk.domain.TicketTest
[INFO] Tests run: 25, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.302 s -- in edu.university.helpdesk.domain.TicketAssignmentTest
[INFO] Tests run: 1, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.012 s -- in edu.university.helpdesk.domain.TicketLifecycleTest
[INFO] Tests run: 3, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 6.340 s -- in edu.university.helpdesk.web.WalkingSkeletonTests
[INFO] Tests run: 2, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.130 s -- in edu.university.helpdesk.config.ConfigurationHygieneTests
[INFO] Tests run: 2, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.938 s -- in edu.university.helpdesk.config.ServerPortConfigurationTests
[INFO] Tests run: 1, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.788 s -- in edu.university.helpdesk.ItHelpdeskSystemApplicationTests
[INFO] Tests run: 46, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

## REFACTOR

Permission and eligibility decisions moved from `Ticket.assign` into the package-private `AssignmentRules`
(same pattern as `TransitionRules`); behaviour unchanged. Command (at 0e398fc48624a4185540275984fabfdaf6a3e400): `./mvnw -B verify`

```text
[INFO] Tests run: 12, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.369 s -- in edu.university.helpdesk.domain.TicketTest
[INFO] Tests run: 25, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.373 s -- in edu.university.helpdesk.domain.TicketAssignmentTest
[INFO] Tests run: 1, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.024 s -- in edu.university.helpdesk.domain.TicketLifecycleTest
[INFO] Tests run: 3, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 11.11 s -- in edu.university.helpdesk.web.WalkingSkeletonTests
[INFO] Tests run: 2, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.223 s -- in edu.university.helpdesk.config.ConfigurationHygieneTests
[INFO] Tests run: 2, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 2.542 s -- in edu.university.helpdesk.config.ServerPortConfigurationTests
[INFO] Tests run: 1, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 1.874 s -- in edu.university.helpdesk.ItHelpdeskSystemApplicationTests
[INFO] Tests run: 46, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

## Follow-up after the review of PR #99 (TDD-02b)

Review findings on PR #99 changed the rules, so a second, smaller cycle was run on the same test class. The first
cycle above is unchanged.

| Step | Commit | Tag |
|---|---|---|
| Refactor (API only, behaviour unchanged): `UUID` ids, `Instant` instead of `Clock` (ADR-002) | `3478ce6` | – |
| RED | `98281c72f19b2a34bb049f4883ef8f9f9676965e` | `tdd/TDD-02b-red` |
| GREEN | `699e1cc991f84f2368df2159b79771cce6bad20f` | `tdd/TDD-02b-green` |

New expectations, taken from SR-06 ("any open/active ticket", "unknown users") and SC-02 step 4:

| Source | Test behaviour |
|---|---|
| SR-06 "any open/active ticket", SC-02 step 4 (`T-2002` is In Progress) | reassignment is allowed in Assigned, In Progress and Waiting for Requester and keeps the status; Resolved, Closed and Cancelled stay rejected |
| SR-06 reason note | a technician reassigning their own active ticket needs a non-blank reason; another technician or a requester is rejected |
| FS-01 E-02 | an inactive manager cannot assign or reassign |
| SR-06 "reject … unknown users" | a `UserAccount` without id or without role cannot be created |

RED, `./mvnw -B test -Dtest=TicketAssignmentTest` at `98281c7` (unedited failure lines):

```text
[ERROR] Tests run: 36, Failures: 5, Errors: 4, Skipped: 0, Time elapsed: 0.466 s <<< FAILURE! -- in edu.university.helpdesk.domain.TicketAssignmentTest
[ERROR]   TicketAssignmentTest.accountWithoutIdIsRejected:340 Expected edu.university.helpdesk.domain.InvalidTicketException to be thrown, but nothing was thrown.
[ERROR]   TicketAssignmentTest.accountWithoutRoleIsRejected:348 Expected edu.university.helpdesk.domain.InvalidTicketException to be thrown, but nothing was thrown.
[ERROR]   TicketAssignmentTest.inactiveManagerCannotAssign:333->assertRejectedAndUnchanged:87 Expected edu.university.helpdesk.domain.InvalidTransitionException to be thrown, but nothing was thrown.
[ERROR]   TicketAssignmentTest.technicianReassigningOwnActiveTicketNeedsAReason:306 Unexpected exception type thrown, expected: <edu.university.helpdesk.domain.InvalidTicketException> but was: <edu.university.helpdesk.domain.InvalidTransitionException>
[ERROR]   TicketAssignmentTest.technicianReassigningOwnActiveTicketNeedsAReason:306 Unexpected exception type thrown, expected: <edu.university.helpdesk.domain.InvalidTicketException> but was: <edu.university.helpdesk.domain.InvalidTransitionException>
[ERROR]   TicketAssignmentTest.assignedTechnicianReassignsOwnActiveTicketWithReason:295 » InvalidTransition assignment not allowed in status IN_PROGRESS
[ERROR]   TicketAssignmentTest.assignedTechnicianReassignsOwnActiveTicketWithReason:295 » InvalidTransition assignment not allowed in status WAITING_FOR_REQUESTER
[ERROR]   TicketAssignmentTest.managerReassignsActiveTicketKeepingItsStatus:281 » InvalidTransition assignment not allowed in status IN_PROGRESS
[ERROR]   TicketAssignmentTest.managerReassignsActiveTicketKeepingItsStatus:281 » InvalidTransition assignment not allowed in status WAITING_FOR_REQUESTER
[ERROR] Tests run: 36, Failures: 5, Errors: 4, Skipped: 0
[ERROR] BUILD FAILURE
```

GREEN, `./mvnw -B test -Dtest=TicketAssignmentTest,TicketTest,TicketLifecycleTest` at `699e1cc`:

```text
[INFO] Tests run: 12, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.074 s -- in edu.university.helpdesk.domain.TicketTest
[INFO] Tests run: 36, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.074 s -- in edu.university.helpdesk.domain.TicketAssignmentTest
[INFO] Tests run: 1, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.001 s -- in edu.university.helpdesk.domain.TicketLifecycleTest
[INFO] Tests run: 49, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

Why this is a valid RED: the failures are `nothing was thrown` and `assignment not allowed in status IN_PROGRESS`, i.e.
the missing behaviour; the code compiled. Four executions (another technician or a requester
reassigning an active ticket) already passed in RED, but only because the old code rejected every active status; after
GREEN they pass because of the actor rule.

## Tags

The first cycle was recorded on the commits above before any tag existed on GitHub. The tags `tdd/TDD-02-red`, `-green`
and `-refactor` were created afterwards on exactly those commits. As a check, the tests of the RED commit were run
again on 22 Dec 2026 in a clean checkout: `Tests run: 25, Failures: 21, Errors: 4`; at the GREEN commit all 25 pass.

## State after merging main

After merging `origin/main` (PostgreSQL, JPA, Flyway, Testcontainers from PR #96) into this branch, `./mvnw -B verify` (JDK 21, Docker for Testcontainers):

```text
[INFO] Tests run: 47, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

The RED, GREEN and REFACTOR numbers above are historical and unchanged; the extra test is the repository integration test from main. `UserAccount` stays a plain domain record, independent of the persistence `UserEntity`.

## Assumptions made where FS-01 / DT-01 are silent

- Assignment is allowed from `Open` (T-01); reassignment from `Assigned`, `In Progress` and `Waiting for Requester` (SR-06 "open/active", SC-02 step 4); `Resolved`, `Closed` and `Cancelled` are rejected. FS-01 is aligned (note in section 2).
- Reassignment keeps the status `Assigned` and does not change `statusChangedAt`.
- A manager is not an eligible assignee; the assignee must be an active `TECHNICIAN`.
- An inactive user (technician or manager) acting as actor cannot assign or reassign.
- Reassigning to the current assignee is rejected (no real change).
- The reason note is mandatory only for a technician reassigning their own ticket (SR-06); managers may add one.
