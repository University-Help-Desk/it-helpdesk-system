# Controlled Fault-Injection Check

**This is a controlled exercise (CC-34, #41), not a defect.** The fault existed only in a separate local clone. It was
never committed or pushed, so it is not in the defect log.

| | |
|---|---|
| Date | 2026-12-29 19:12 (Europe/Istanbul) |
| Performed by | Rıdvan Şevki Karslı, with a script prepared by Claude |
| Source revision | [`08fb734`](https://github.com/University-Help-Desk/it-helpdesk-system/commit/08fb734c8859f2d52517bd407f7f3b9950b9180a) of `main` |
| Isolated working copy | Separate clone outside the project folder, detached at this revision |
| Rule | A ticket is overdue strictly **after** its deadline; exactly at the deadline it is not (FS-02 A-16, SR-14) |
| Command | `./mvnw test "-Dtest=edu.university.helpdesk.domain.*Test"` |

## 1. Before the fault

`Tests run: 366, Failures: 0, Errors: 0, Skipped: 0`, BUILD SUCCESS

## 2. Injected fault

The comparison in `SlaRules.state` includes the deadline itself, as if `>` were changed to `>=`:

```diff
diff --git a/src/main/java/edu/university/helpdesk/domain/SlaRules.java b/src/main/java/edu/university/helpdesk/domain/SlaRules.java
--- a/src/main/java/edu/university/helpdesk/domain/SlaRules.java
+++ b/src/main/java/edu/university/helpdesk/domain/SlaRules.java
@@ -78,3 +78,3 @@ final class SlaRules {
         Instant at = stopped ? stops.getLast().from() : now;
-        if (at.isAfter(deadline)) {
+        if (!at.isBefore(deadline)) {
             return SlaState.OVERDUE;
```

## 3. The tests find it

`Tests run: 366, Failures: 17, Errors: 0, Skipped: 0`, BUILD FAILURE

```text
DashboardCountsTest.campusWideOutageIsOverdueAlsoAtTheWeekend:99 expected: <0> but was: <1>
DashboardCountsTest.stoppedTimeDoesNotCountAfterTheTicketContinues:86 expected: <0> but was: <1>
DashboardCountsTest.ticketIsOverdueAfterTheResolutionDeadlineAlthoughWorkStartedInTime:56 expected: <0> but was: <1>
DashboardCountsTest.ticketIsOverdueAfterTheResponseDeadlineIfWorkHasNotStarted:47 expected: <0> but was: <1>
ResponseDeadlineTest.highTicketIsNotOverdueExactlyAtTheResponseDeadline:36 expected: not equal but was: <OVERDUE>
SlaPauseTest.pauseExactlyAtTheDeadlineStillMovesIt:113 expected: <WARNING> but was: <OVERDUE>
SlaPauseTest.pauseMovesTheResolutionDeadlineByThePausedTime:43 expected: <WARNING> but was: <OVERDUE>
SlaPauseTest.reopenedTicketContinuesWithTheRemainingTime:163 expected: <WARNING> but was: <OVERDUE>
SlaPauseTest.reopenedTicketIsEscalatedAfterItsNewDeadline:184 expected: <false> but was: <true>
SlaPauseTest.waitingTicketIsNotEscalatedAfterItContinuesInTime:122 expected: <false> but was: <true>
SlaStateTest.criticalOutageIsOverdueAtTheWeekend:69 expected: <WARNING> but was: <OVERDUE>
SlaStateTest.resolutionState:60 High exactly at 4 hours ==> expected: <WARNING> but was: <OVERDUE>
SlaStateTest.resolutionState:60 Low exactly at 45 business hours ==> expected: <WARNING> but was: <OVERDUE>
SlaStateTest.resolutionState:60 Medium exactly at 18 business hours ==> expected: <WARNING> but was: <OVERDUE>
SlaStateTest.responseState:43 High exactly at the deadline ==> expected: <WARNING> but was: <OVERDUE>
TicketEscalationTest.mediumOverdueOnResolutionWhileInProgressEscalatesToHigh:127 expected: <false> but was: <true>
TicketEscalationTest.workedExampleLowEscalatesToMediumOnceAndDoesNotCascadeAfterRecalculation:66 expected: <false> but was: <true>
```

These tests check the exact moment of the deadline. Tests that look only at a time well before or well after it would
have passed with this fault.

## 4. Restored

`git checkout -- src/main/java/edu/university/helpdesk/domain/SlaRules.java` in the clone; `git status` then showed no change in `src`.

`Tests run: 366, Failures: 0, Errors: 0, Skipped: 0`, BUILD SUCCESS
