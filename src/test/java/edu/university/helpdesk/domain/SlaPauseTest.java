package edu.university.helpdesk.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import org.junit.jupiter.api.Test;

/**
 * TDD-04d / SR-08, SR-13 (#122): the SLA clock stands still while a ticket waits for the requester (FS-02 R-04,
 * DT-01 R2 and R7, A-19) and continues from the time already used after a reopen (FS-02 R-09, A-14).
 * The example is the ticket of FS-02 section 6: High, submitted Monday 4 Jan 2027 10:00, resolution target 4 hours.
 * The current time is always a fixed clock.
 */
class SlaPauseTest {

    private static final ZoneId ISTANBUL = ZoneId.of("Europe/Istanbul");
    private static final BusinessCalendar CALENDAR =
            new BusinessCalendar(Set.of(LocalDate.parse("2027-01-01")));

    private static final UserAccount REQUESTER = new UserAccount(UUID.randomUUID(), Role.REQUESTER, true);
    private static final UserAccount MANAGER = new UserAccount(UUID.randomUUID(), Role.MANAGER, true);
    private static final UserAccount TECH = new UserAccount(UUID.randomUUID(), Role.TECHNICIAN, true);

    // ---- Pause while waiting for the requester (FS-02 R-04) ----

    @Test
    void pauseMovesTheResolutionDeadlineByThePausedTime() {
        Ticket ticket = startedTicket(Priority.HIGH);
        pause(ticket, "2027-01-04T10:30", "2027-01-04T13:00");

        assertEquals(Optional.of(at("2027-01-04T16:30")), deadlineOf(ticket));
        assertEquals(SlaState.WARNING, stateOf(ticket, "2027-01-04T16:30:00"));
        assertEquals(SlaState.OVERDUE, stateOf(ticket, "2027-01-04T16:30:01"));
    }

    /** 80 % of 4 hours is 3 h 12 min of used time; the pause of 2 h 30 min does not count. */
    @Test
    void warningStartsAfterEightyPercentOfTheUsedTime() {
        Ticket ticket = startedTicket(Priority.HIGH);
        pause(ticket, "2027-01-04T10:30", "2027-01-04T13:00");

        assertEquals(SlaState.ON_TRACK, stateOf(ticket, "2027-01-04T15:41:59"));
        assertEquals(SlaState.WARNING, stateOf(ticket, "2027-01-04T15:42:00"));
    }

    @Test
    void severalPausesAddUp() {
        Ticket ticket = startedTicket(Priority.HIGH);
        pause(ticket, "2027-01-04T10:30", "2027-01-04T11:30");
        pause(ticket, "2027-01-04T12:00", "2027-01-04T13:00");

        assertEquals(Optional.of(at("2027-01-04T16:00")), deadlineOf(ticket));
    }

    /** Medium has 18 business hours. 9 are used until Tuesday 10:00; the clock continues on Friday. */
    @Test
    void remainingTimeContinuesInBusinessTime() {
        Ticket ticket = startedTicket(Priority.MEDIUM);
        pause(ticket, "2027-01-05T10:00", "2027-01-08T16:30");

        assertEquals(Optional.of(at("2027-01-11T16:30")), deadlineOf(ticket));
    }

    @Test
    void pauseOfACampusWideOutageCountsAroundTheClock() {
        Ticket ticket = newTicket("2027-01-09T03:00");
        ticket.changePriority(Priority.CRITICAL, MANAGER, at("2027-01-09T03:00"));
        ticket.setCampusWideOutage(true, MANAGER, at("2027-01-09T03:00"));
        startWork(ticket, "2027-01-09T03:05");
        pause(ticket, "2027-01-09T03:30", "2027-01-09T04:30");

        assertEquals(Optional.of(at("2027-01-09T06:00")), deadlineOf(ticket));
    }

    /** DT-01 R2 (TC-DT-02): a waiting ticket does not become overdue, however long the requester needs. */
    @Test
    void waitingTicketDoesNotBecomeOverdue() {
        Ticket ticket = startedTicket(Priority.HIGH);
        ticket.changeStatus(Status.WAITING_FOR_REQUESTER, TECH, at("2027-01-04T10:30"));

        assertEquals(SlaState.ON_TRACK, stateOf(ticket, "2027-01-06T12:00:00"));
    }

    @Test
    void overdueTicketStaysOverdueDuringAndAfterThePause() {
        Ticket ticket = startedTicket(Priority.HIGH);
        ticket.changeStatus(Status.WAITING_FOR_REQUESTER, TECH, at("2027-01-04T14:30"));
        assertEquals(SlaState.OVERDUE, stateOf(ticket, "2027-01-04T15:00:00"));

        ticket.changeStatus(Status.IN_PROGRESS, REQUESTER, at("2027-01-04T16:00"));

        assertEquals(Optional.of(at("2027-01-04T14:00")), deadlineOf(ticket));
        assertEquals(SlaState.OVERDUE, stateOf(ticket, "2027-01-04T16:00:00"));
    }

    /** A-16: at the deadline itself the ticket is not overdue, so a pause that starts there still moves it. */
    @Test
    void pauseExactlyAtTheDeadlineStillMovesIt() {
        Ticket ticket = startedTicket(Priority.HIGH);
        pause(ticket, "2027-01-04T14:00", "2027-01-04T15:00");

        assertEquals(SlaState.WARNING, stateOf(ticket, "2027-01-04T15:00:00"));
        assertEquals(SlaState.OVERDUE, stateOf(ticket, "2027-01-04T15:00:01"));
    }

    @Test
    void waitingTicketIsNotEscalatedAfterItContinuesInTime() {
        Ticket ticket = startedTicket(Priority.HIGH);
        pause(ticket, "2027-01-04T10:30", "2027-01-04T13:00");

        assertFalse(ticket.escalateIfOverdue(at("2027-01-04T16:30:00"), CALENDAR));
        assertTrue(ticket.escalateIfOverdue(at("2027-01-04T16:30:01"), CALENDAR));
    }

    // ---- Priority change during the pause (DT-01 R7, A-19) ----

    @Test
    void priorityChangeDuringThePauseUsesOnlyTheTimeBeforeThePause() {
        Ticket ticket = startedTicket(Priority.LOW);
        ticket.changeStatus(Status.WAITING_FOR_REQUESTER, TECH, at("2027-01-04T10:30"));
        ticket.changePriority(Priority.HIGH, MANAGER, at("2027-01-05T12:00"));

        assertEquals(Status.WAITING_FOR_REQUESTER, ticket.getStatus());
        assertEquals(SlaState.ON_TRACK, stateOf(ticket, "2027-01-05T12:00:00"));

        ticket.changeStatus(Status.IN_PROGRESS, REQUESTER, at("2027-01-05T13:00"));

        assertEquals(Optional.of(at("2027-01-05T16:30")), deadlineOf(ticket));
    }

    /** Five hours were used before the pause: within the Medium target, but more than the 4 hours of High. */
    @Test
    void priorityChangeDuringThePauseCanMakeTheTicketOverdue() {
        Ticket ticket = startedTicket(Priority.MEDIUM);
        ticket.changeStatus(Status.WAITING_FOR_REQUESTER, TECH, at("2027-01-04T15:00"));
        assertEquals(SlaState.ON_TRACK, stateOf(ticket, "2027-01-08T12:00:00"));

        ticket.changePriority(Priority.HIGH, MANAGER, at("2027-01-08T12:00"));

        assertEquals(SlaState.OVERDUE, stateOf(ticket, "2027-01-08T12:00:00"));
    }

    // ---- Reopen (FS-02 R-09, A-14) ----

    @Test
    void reopenedTicketContinuesWithTheRemainingTime() {
        Ticket ticket = startedTicket(Priority.HIGH);
        ticket.resolve("Replaced the cable", TECH, at("2027-01-04T13:00"));
        ticket.reopen(REQUESTER, at("2027-01-05T09:00"));

        assertEquals(Optional.of(at("2027-01-05T10:00")), deadlineOf(ticket));
        assertEquals(SlaState.WARNING, stateOf(ticket, "2027-01-05T10:00:00"));
        assertEquals(SlaState.OVERDUE, stateOf(ticket, "2027-01-05T10:00:01"));
    }

    @Test
    void timeBetweenResolvedClosedAndReopenedDoesNotCount() {
        Ticket ticket = startedTicket(Priority.HIGH);
        ticket.resolve("Replaced the cable", TECH, at("2027-01-04T13:00"));
        ticket.changeStatus(Status.CLOSED, REQUESTER, at("2027-01-04T14:00"));
        ticket.reopen(REQUESTER, at("2027-01-06T09:00"));

        assertEquals(Optional.of(at("2027-01-06T10:00")), deadlineOf(ticket));
    }

    /** The previous resolution must not hide that the reopened ticket is late. */
    @Test
    void reopenedTicketIsEscalatedAfterItsNewDeadline() {
        Ticket ticket = startedTicket(Priority.HIGH);
        ticket.resolve("Replaced the cable", TECH, at("2027-01-04T13:00"));
        ticket.reopen(REQUESTER, at("2027-01-05T09:00"));

        assertFalse(ticket.escalateIfOverdue(at("2027-01-05T10:00:00"), CALENDAR));
        assertTrue(ticket.escalateIfOverdue(at("2027-01-05T10:00:01"), CALENDAR));
    }

    /** FS-01 T-05 and T-08: closed by the timer while waiting, so the clock stands still from the start of the wait. */
    @Test
    void waitingClosedAndReopenedIsOneStop() {
        Instant waiting = at("2027-01-04T10:30");
        Instant closed = at("2027-01-07T10:30");
        Instant reopened = at("2027-01-08T09:00");
        List<AuditEntry> history = List.of(
                statusChange(waiting, Status.IN_PROGRESS, Status.WAITING_FOR_REQUESTER),
                statusChange(closed, Status.WAITING_FOR_REQUESTER, Status.CLOSED),
                statusChange(reopened, Status.CLOSED, Status.ASSIGNED));

        assertEquals(List.of(new SlaStop(waiting, reopened)), SlaStop.fromHistory(history));
    }

    // ---- Helpers ----

    /** Submitted Monday 10:00, work started 10:15 (FS-02 section 6). */
    private static Ticket startedTicket(Priority priority) {
        Ticket ticket = newTicket("2027-01-04T10:00");
        ticket.changePriority(priority, MANAGER, at("2027-01-04T10:00"));
        startWork(ticket, "2027-01-04T10:15");
        return ticket;
    }

    private static Ticket newTicket(String submitted) {
        return Ticket.create("Projector shows no picture", "No signal from the laptop", Category.CLASSROOM_EQUIPMENT,
                RequestType.INCIDENT, "Building B, Room 204", true, at(submitted), REQUESTER.id());
    }

    private static void startWork(Ticket ticket, String time) {
        ticket.assign(MANAGER, TECH, null, at(time).minusSeconds(120));
        ticket.changeStatus(Status.IN_PROGRESS, TECH, at(time));
    }

    private static void pause(Ticket ticket, String from, String to) {
        ticket.changeStatus(Status.WAITING_FOR_REQUESTER, TECH, at(from));
        ticket.changeStatus(Status.IN_PROGRESS, REQUESTER, at(to));
    }

    private static AuditEntry statusChange(Instant time, Status from, Status to) {
        return new AuditEntry(time, AuditAction.STATUS_CHANGED, null, from, to, null, null, null);
    }

    private static Optional<Instant> deadlineOf(Ticket ticket) {
        return SlaRules.resolutionDeadline(ticket.getPriority(), ticket.isCampusWideOutage(), ticket.getCreatedAt(),
                SlaStop.fromHistory(ticket.getHistory()), CALENDAR);
    }

    private static SlaState stateOf(Ticket ticket, String now) {
        return SlaRules.resolutionState(ticket.getPriority(), ticket.isCampusWideOutage(), ticket.getCreatedAt(),
                SlaStop.fromHistory(ticket.getHistory()), null, Clock.fixed(at(now), ISTANBUL).instant(), CALENDAR);
    }

    private static Instant at(String istanbulTime) {
        return LocalDateTime.parse(istanbulTime).atZone(ISTANBUL).toInstant();
    }
}
