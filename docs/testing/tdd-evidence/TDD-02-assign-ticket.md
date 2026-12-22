# TDD-02 – Assign a ticket to an eligible technician (SR-06 / #26)

| | |
|---|---|
| Cycle | TDD-02 |
| Requirements | UR-03, SR-06 (catalog); SR-04/SR-16 only as context (role checks) |
| Specification | FS-01 T-01 and the reassignment note, E-01, E-02; DT-01 (R8: unauthorised actors are rejected, ticket unchanged) |
| Issue / branch | #26 (BL-26) / `feat/26-SR-06-assign-ticket` |
| Owner | Cem Ayyıldız |
| Test class | `src/test/java/edu/university/helpdesk/domain/TicketAssignmentTest.java` (25 test executions incl. parameterized cases) |
| Environment | JDK 21, `./mvnw -B test` on a clean Linux VM (not a local IDE) |

## Revisions

| Step | Commit | Tag |
|---|---|---|
| RED | `8060157d6a17e3ee2909e3aa806c9add659c1239` | `tdd/TDD-02-red` |
| GREEN | `088506e89c7c6ba5315eabeb965e2d0fc7cd67f9` | `tdd/TDD-02-green` |
| REFACTOR | `0e398fc48624a4185540275984fabfdaf6a3e400` | `tdd/TDD-02-refactor` |

The tags exist locally; a maintainer pushes them with `git push origin --tags`.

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

## State after merging main

After merging `origin/main` (PostgreSQL, JPA, Flyway, Testcontainers from PR #96) into this branch, `./mvnw -B verify` (JDK 21, Docker for Testcontainers):

```text
[INFO] Tests run: 47, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

The RED, GREEN and REFACTOR numbers above are historical and unchanged; the extra test is the repository integration test from main. `UserAccount` stays a plain domain record, independent of the persistence `UserEntity`.

## Assumptions made where FS-01 / DT-01 are silent

- Assignment is allowed only from `Open` (T-01) and `Assigned` (reassignment note); In Progress and Waiting for Requester are rejected because FS-01 lists no assignment there (SR-06 says "open/active", open point for the client).
- Reassignment keeps the status `Assigned` and does not change `statusChangedAt`.
- A manager is not an eligible assignee; the assignee must be an active `TECHNICIAN`.
- An inactive technician acting as actor cannot self-assign or reassign.
- Reassigning to the current assignee is rejected (no real change).
- The reason note is mandatory only for a technician reassigning their own ticket (SR-06); managers may add one.
