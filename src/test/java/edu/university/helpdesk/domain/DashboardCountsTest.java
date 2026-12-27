package edu.university.helpdesk.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.Instant;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import org.junit.jupiter.api.Test;

/** #33 / SR-15: counts of the manager dashboard. Times are in UTC; Istanbul is three hours ahead. */
class DashboardCountsTest {

    private static final BusinessCalendar CALENDAR = new BusinessCalendar(Set.of());
    private static final UUID TECH = UUID.randomUUID();
    /** Monday 4 Jan 2027, 10:00 in Istanbul. High: response until 11:00, resolution until 14:00. */
    private static final Instant SUBMITTED = Instant.parse("2027-01-04T07:00:00Z");
    private static final Instant WORK_STARTED = Instant.parse("2027-01-04T07:30:00Z");
    /** Wednesday 6 Jan 2027, 12:00 in Istanbul. */
    private static final Instant WEDNESDAY_NOON = Instant.parse("2027-01-06T09:00:00Z");

    @Test
    void openCountsEveryTicketThatIsNotFinished() {
        List<TicketFacts> oneOfEachStatus = Arrays.stream(Status.values())
                .map(status -> ticket(status, Priority.UNSET, TECH, SUBMITTED, null, null))
                .toList();

        assertEquals(4, count(oneOfEachStatus, WEDNESDAY_NOON).open());
    }

    @Test
    void unassignedCountsOnlyUnfinishedTicketsWithoutAssignee() {
        List<TicketFacts> tickets = List.of(
                ticket(Status.OPEN, Priority.UNSET, null, SUBMITTED, null, null),
                ticket(Status.ASSIGNED, Priority.UNSET, TECH, SUBMITTED, null, null),
                ticket(Status.CANCELLED, Priority.UNSET, null, SUBMITTED, null, null));

        assertEquals(1, count(tickets, WEDNESDAY_NOON).unassigned());
    }

    @Test
    void ticketIsOverdueAfterTheResponseDeadlineIfWorkHasNotStarted() {
        List<TicketFacts> notStarted = List.of(ticket(Status.ASSIGNED, Priority.HIGH, TECH, SUBMITTED, null, null));

        assertEquals(0, count(notStarted, Instant.parse("2027-01-04T08:00:00Z")).overdue());
        assertEquals(1, count(notStarted, Instant.parse("2027-01-04T08:00:01Z")).overdue());
    }

    @Test
    void ticketIsOverdueAfterTheResolutionDeadlineAlthoughWorkStartedInTime() {
        List<TicketFacts> started = List.of(
                ticket(Status.IN_PROGRESS, Priority.HIGH, TECH, WORK_STARTED, WORK_STARTED, null));

        assertEquals(0, count(started, Instant.parse("2027-01-04T11:00:00Z")).overdue());
        assertEquals(1, count(started, Instant.parse("2027-01-04T11:00:01Z")).overdue());
    }

    @Test
    void finishedTicketsAndTicketsWithoutPriorityAreNotOverdue() {
        List<TicketFacts> tickets = List.of(
                ticket(Status.OPEN, Priority.UNSET, null, SUBMITTED, null, null),
                ticket(Status.RESOLVED, Priority.HIGH, TECH, WEDNESDAY_NOON, WORK_STARTED, WEDNESDAY_NOON),
                ticket(Status.CANCELLED, Priority.HIGH, null, SUBMITTED, null, null));

        assertEquals(0, count(tickets, WEDNESDAY_NOON).overdue());
    }

    /** FS-02 R-04: while a ticket waits for the requester, its state stays as it was before the pause. */
    @Test
    void waitingTicketKeepsTheStateItHadBeforeThePause() {
        TicketFacts pausedInTime = ticket(Status.WAITING_FOR_REQUESTER, Priority.HIGH, TECH,
                Instant.parse("2027-01-04T10:00:00Z"), WORK_STARTED, null);
        TicketFacts pausedTooLate = ticket(Status.WAITING_FOR_REQUESTER, Priority.HIGH, TECH,
                Instant.parse("2027-01-04T11:30:00Z"), WORK_STARTED, null);

        assertEquals(0, count(List.of(pausedInTime), WEDNESDAY_NOON).overdue());
        assertEquals(1, count(List.of(pausedTooLate), WEDNESDAY_NOON).overdue());
    }

    /** FS-02 R-08: a campus-wide outage counts 24/7. Saturday 03:00 in Istanbul, resolution until 05:00. */
    @Test
    void campusWideOutageIsOverdueAlsoAtTheWeekend() {
        Instant saturday = Instant.parse("2027-01-02T00:00:00Z");
        TicketFacts outage = new TicketFacts(Status.IN_PROGRESS, Priority.CRITICAL, true, TECH, saturday,
                saturday.plusSeconds(600), saturday.plusSeconds(600), null);
        TicketFacts sameWithoutFlag = new TicketFacts(Status.IN_PROGRESS, Priority.CRITICAL, false, TECH, saturday,
                saturday.plusSeconds(600), saturday.plusSeconds(600), null);

        assertEquals(0, count(List.of(outage), Instant.parse("2027-01-02T02:00:00Z")).overdue());
        assertEquals(1, count(List.of(outage), Instant.parse("2027-01-02T02:00:01Z")).overdue());
        assertEquals(0, count(List.of(sameWithoutFlag), Instant.parse("2027-01-02T02:00:01Z")).overdue());
    }

    @Test
    void resolvedTodayStartsAtMidnightInIstanbul() {
        List<TicketFacts> tickets = List.of(
                resolvedAt(Status.RESOLVED, "2027-01-05T21:00:00Z"),
                resolvedAt(Status.CLOSED, "2027-01-06T08:00:00Z"),
                resolvedAt(Status.RESOLVED, "2027-01-05T20:59:59Z"));

        assertEquals(2, count(tickets, WEDNESDAY_NOON).resolvedToday());
    }

    @Test
    void resolvedThisWeekStartsOnMonday() {
        List<TicketFacts> tickets = List.of(
                resolvedAt(Status.RESOLVED, "2027-01-03T21:00:00Z"),
                resolvedAt(Status.CLOSED, "2027-01-05T20:59:59Z"),
                resolvedAt(Status.CLOSED, "2027-01-03T20:59:59Z"));

        assertEquals(2, count(tickets, WEDNESDAY_NOON).resolvedThisWeek());
    }

    @Test
    void reopenedTicketCountsAsOpenAndNotAsResolved() {
        List<TicketFacts> reopened = List.of(resolvedAt(Status.ASSIGNED, "2027-01-06T08:00:00Z"));

        DashboardCounts counts = count(reopened, WEDNESDAY_NOON);

        assertEquals(1, counts.open());
        assertEquals(0, counts.resolvedToday());
        assertEquals(0, counts.resolvedThisWeek());
    }

    /** A ticket can be stored between reading the clock and reading the tickets. */
    @Test
    void ticketSubmittedAfterTheClockWasReadIsOpenButNotOverdue() {
        List<TicketFacts> tickets = List.of(ticket(Status.OPEN, Priority.HIGH, null, SUBMITTED, null, null));

        DashboardCounts counts = count(tickets, SUBMITTED.minusMillis(1));

        assertEquals(1, counts.open());
        assertEquals(0, counts.overdue());
    }

    private static DashboardCounts count(List<TicketFacts> tickets, Instant now) {
        return DashboardCounts.of(tickets, now, CALENDAR);
    }

    private static TicketFacts resolvedAt(Status status, String resolvedAt) {
        return ticket(status, Priority.UNSET, TECH, Instant.parse(resolvedAt), WORK_STARTED, Instant.parse(resolvedAt));
    }

    private static TicketFacts ticket(Status status, Priority priority, UUID assignee, Instant statusChangedAt,
            Instant workStartedAt, Instant resolvedAt) {
        return new TicketFacts(status, priority, false, assignee, SUBMITTED, statusChangedAt, workStartedAt, resolvedAt);
    }
}
