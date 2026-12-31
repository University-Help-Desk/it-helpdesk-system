# ADR-003: Concurrent changes are detected with optimistic locking
Date: 2026-12-12 · Status: Accepted (reviewed in PR #82, merged 2026-12-16; compared with the code of v1.0.1 on 2026-12-31)

## Context
Two users can change the same ticket at nearly the same time, for example two technicians self-assigning the
same ticket, or a requester cancelling while a technician resolves. FS-01 requires that of two identical
concurrent transitions the first succeeds and the second is rejected, with the ticket unchanged.

## Options considered
1. **No protection.** The last write wins; a ticket can be assigned twice or change status from a state the second user never saw.
2. **Pessimistic locking** (`SELECT … FOR UPDATE`). Safe, but holds database locks during every use case and needs care with transaction scope.
3. **Optimistic locking with a version column.** Each ticket carries a version number; a save fails if the version changed since the ticket was loaded.

## Decision
Option 3. `Ticket` has a version field that the persistence layer checks on save. A failed save is reported to
the user as a conflict (the ticket has changed, reload and try again); nothing is changed.

## Consequences and trade-offs
- (+) Simple, no long-held locks; fits a small application with few concurrent users.
- (+) Matches the FS-01 outcome "second request rejected, ticket unchanged".
- (−) The user may have to repeat an action after a conflict.
- (−) Needs an integration test with a real database (two parallel changes), not only unit tests.

## Related requirements
FS-01 boundary case "same transition requested twice concurrently"; ELI-01 C-06 (self-assign).
