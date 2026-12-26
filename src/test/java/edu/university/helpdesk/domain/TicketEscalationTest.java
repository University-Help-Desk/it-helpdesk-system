package edu.university.helpdesk.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

/**
 * BL-32 (#32) / CHG-01 (#115) / SR-14 v1.1 / DT-01 R6 v1.1 (replaces Baseline v1.0 "priority unchanged"
 * expectation of TC-DT-07 for overdue running tickets).
 * Verifies +1 priority escalation on SLA breach, max-1-per-ticket cap even after FS-02 R-07 recalculation,
 * the CF-01 client safeguard (High -> Critical keeps campusWideOutage = false), SYSTEM audit logging,
 * and strict non-escalation for Waiting for Requester and finished tickets.
 */
class TicketEscalationTest {

    private static final ZoneId ISTANBUL = ZoneId.of("Europe/Istanbul");
    private static final BusinessCalendar CALENDAR =
            new BusinessCalendar(Set.of(LocalDate.parse("2027-01-01")));

    private static final UserAccount REQUESTER = new UserAccount(
            UUID.fromString("00000000-0000-0000-0000-0000000000c1"), Role.REQUESTER, true);
    private static final UserAccount MANAGER = new UserAccount(
            UUID.fromString("00000000-0000-0000-0000-0000000000a1"), Role.MANAGER, true);
    private static final UserAccount TECH = new UserAccount(
            UUID.fromString("00000000-0000-0000-0000-0000000000b1"), Role.TECHNICIAN, true);

    private static Ticket openTicketWithPriority(Priority priority, String submittedIstanbul) {
        Instant submitted = at(submittedIstanbul);
        Ticket ticket = Ticket.create(
                "Wi-Fi drops in Building C",
                "Frequent disconnections during lectures.",
                Category.NETWORK_WIFI,
                RequestType.INCIDENT,
                "Building C, Room 101",
                true,
                submitted,
                REQUESTER.id());
        if (priority != Priority.UNSET) {
            ticket.changePriority(priority, MANAGER, submitted);
        }
        return ticket;
    }

    /** CF-01 worked example: Low submitted Mon 09:00 (deadline Tue 09:00) escalates once at 09:01 and does not cascade. */
    @Test
    void workedExampleLowEscalatesToMediumOnceAndDoesNotCascadeAfterRecalculation() {
        Ticket ticket = openTicketWithPriority(Priority.LOW, "2027-01-04T09:00:00");
        int historyBefore = ticket.getHistory().size();

        // Exactly at deadline (09:00:00) -> Warning, not Overdue -> no escalation
        assertFalse(ticket.escalateIfOverdue(clockAt("2027-01-05T09:00:00").instant(), CALENDAR));
        assertEquals(Priority.LOW, ticket.getPriority());
        assertFalse(ticket.isAutoEscalated());
        assertEquals(historyBefore, ticket.getHistory().size());

        // Past deadline (09:01:00) -> Overdue -> escalates once LOW -> MEDIUM
        Instant breachTime = clockAt("2027-01-05T09:01:00").instant();
        assertTrue(ticket.escalateIfOverdue(breachTime, CALENDAR));
        assertEquals(Priority.MEDIUM, ticket.getPriority());
        assertTrue(ticket.isAutoEscalated());
        assertFalse(ticket.isCampusWideOutage());
        assertNull(ticket.getPrioritySetById());
        assertEquals(breachTime, ticket.getPrioritySetAt());

        List<AuditEntry> history = ticket.getHistory();
        assertEquals(historyBefore + 1, history.size());
        AuditEntry entry = history.get(history.size() - 1);
        assertTrue(entry.isBySystem());
        assertEquals(AuditAction.PRIORITY_CHANGED, entry.action());
        assertEquals("LOW", entry.oldValue());
        assertEquals("MEDIUM", entry.newValue());
        assertEquals(Ticket.AUTO_ESCALATION_NOTE, entry.note());
        assertEquals(breachTime, entry.occurredAt());

        // Under FS-02 R-07, recalculated Medium deadline (Mon 13:00) is already passed at Tue 09:01,
        // but max-1-per-ticket cap prevents cascading to HIGH.
        assertFalse(ticket.escalateIfOverdue(clockAt("2027-01-05T09:02:00").instant(), CALENDAR));
        assertEquals(Priority.MEDIUM, ticket.getPriority());
        assertEquals(historyBefore + 1, ticket.getHistory().size());
    }

    /** PR #128 review: the max-1-per-ticket cap survives persistence round-trip via Ticket.restore. */
    @Test
    void restoredTicketRemembersPreviousAutoEscalationAndDoesNotEscalateAgain() {
        Ticket ticket = openTicketWithPriority(Priority.LOW, "2027-01-04T09:00:00");
        assertTrue(ticket.escalateIfOverdue(clockAt("2027-01-05T09:01:00").instant(), CALENDAR));
        assertEquals(Priority.MEDIUM, ticket.getPriority());

        TicketState savedState = new TicketState(
                ticket.getId(), ticket.getTitle(), ticket.getDescription(), ticket.getCategory(),
                ticket.getRequestType(), ticket.getLocation(), ticket.isBlocksWorkflow(), ticket.getPriority(),
                ticket.isCampusWideOutage(), ticket.getStatus(), ticket.getRequesterId(), ticket.getAssigneeId(),
                ticket.getCreatedAt(), ticket.getStatusChangedAt(), ticket.getResolvedAt(), ticket.getReopenCount(),
                ticket.getResolutionNote(), ticket.getCancellationReason());
        Ticket restored = Ticket.restore(savedState, ticket.getHistory());

        assertTrue(restored.isAutoEscalated());
        int historySize = restored.getHistory().size();
        assertFalse(restored.escalateIfOverdue(clockAt("2027-01-05T09:02:00").instant(), CALENDAR));
        assertEquals(Priority.MEDIUM, restored.getPriority());
        assertEquals(historySize, restored.getHistory().size());
    }

    @Test
    void mediumOverdueOnResolutionWhileInProgressEscalatesToHigh() {
        Instant submitted = at("2027-01-04T10:00:00");
        Ticket ticket = openTicketWithPriority(Priority.MEDIUM, "2027-01-04T10:00:00");
        ticket.assign(MANAGER, TECH, null, at("2027-01-04T10:05:00"));
        // Work started on time -> response SLA is MET, only resolution SLA (18h -> Wed 10:00) can breach
        ticket.changeStatus(Status.IN_PROGRESS, TECH, at("2027-01-04T10:15:00"));

        assertFalse(ticket.escalateIfOverdue(clockAt("2027-01-06T10:00:00").instant(), CALENDAR));
        assertTrue(ticket.escalateIfOverdue(clockAt("2027-01-06T10:00:01").instant(), CALENDAR));
        assertEquals(Priority.HIGH, ticket.getPriority());
        assertTrue(ticket.isAutoEscalated());
        assertFalse(ticket.isCampusWideOutage());
    }

    /** CF-01 client safeguard: automatic High -> Critical escalation MUST NOT enable campusWideOutage. */
    @Test
    void highOverdueEscalatesToCriticalWithoutEnablingCampusWideOutage() {
        Ticket ticket = openTicketWithPriority(Priority.HIGH, "2027-01-04T10:00:00");
        ticket.assign(MANAGER, TECH, null, at("2027-01-04T10:05:00"));

        // Response deadline for High is 11:00:00; at 11:00:01 it breaches
        assertTrue(ticket.escalateIfOverdue(clockAt("2027-01-04T11:00:01").instant(), CALENDAR));
        assertEquals(Priority.CRITICAL, ticket.getPriority());
        assertFalse(ticket.isCampusWideOutage());
        assertTrue(ticket.isAutoEscalated());
    }

    @Test
    void criticalOverdueTicketStaysCriticalWithNoAuditEntry() {
        Ticket ticket = openTicketWithPriority(Priority.CRITICAL, "2027-01-04T10:00:00");
        int historyBefore = ticket.getHistory().size();

        assertFalse(ticket.escalateIfOverdue(clockAt("2027-01-04T10:20:00").instant(), CALENDAR));
        assertEquals(Priority.CRITICAL, ticket.getPriority());
        assertFalse(ticket.isAutoEscalated());
        assertEquals(historyBefore, ticket.getHistory().size());
    }

    @Test
    void unsetPriorityTicketNeverEscalates() {
        Ticket ticket = openTicketWithPriority(Priority.UNSET, "2027-01-04T10:00:00");
        int historyBefore = ticket.getHistory().size();

        assertFalse(ticket.escalateIfOverdue(clockAt("2027-01-11T10:00:00").instant(), CALENDAR));
        assertEquals(Priority.UNSET, ticket.getPriority());
        assertFalse(ticket.isAutoEscalated());
        assertEquals(historyBefore, ticket.getHistory().size());
    }

    /** DT-01 R2 & CHG-01 rule 2: Waiting for Requester tickets never auto-escalate. */
    @Test
    void waitingForRequesterTicketNeverEscalatesEvenPastOriginalDeadline() {
        Ticket ticket = openTicketWithPriority(Priority.HIGH, "2027-01-04T10:00:00");
        ticket.assign(MANAGER, TECH, null, at("2027-01-04T10:05:00"));
        ticket.changeStatus(Status.IN_PROGRESS, TECH, at("2027-01-04T10:15:00"));
        ticket.changeStatus(Status.WAITING_FOR_REQUESTER, TECH, at("2027-01-04T10:30:00"));
        int historyBefore = ticket.getHistory().size();

        assertFalse(ticket.escalateIfOverdue(clockAt("2027-01-06T12:00:00").instant(), CALENDAR));
        assertEquals(Priority.HIGH, ticket.getPriority());
        assertFalse(ticket.isAutoEscalated());
        assertEquals(historyBefore, ticket.getHistory().size());
    }

    /** DT-01 R1 & #32 acceptance criteria: completed/finished tickets never escalate. */
    @ParameterizedTest
    @EnumSource(value = Status.class, names = {"RESOLVED", "CLOSED", "CANCELLED"})
    void finishedTicketsNeverEscalateEvenWayPastOriginalDeadline(Status finishedStatus) {
        Ticket ticket = openTicketWithPriority(Priority.HIGH, "2027-01-04T10:00:00");
        if (finishedStatus == Status.CANCELLED) {
            ticket.cancel(CancellationReason.SOLVED_IT_MYSELF, null, REQUESTER, at("2027-01-04T10:10:00"));
        } else {
            ticket.assign(MANAGER, TECH, null, at("2027-01-04T10:05:00"));
            ticket.changeStatus(Status.IN_PROGRESS, TECH, at("2027-01-04T10:15:00"));
            ticket.resolve("Replaced access point", TECH, at("2027-01-04T11:30:00"));
            if (finishedStatus == Status.CLOSED) {
                ticket.changeStatus(Status.CLOSED, REQUESTER, at("2027-01-04T12:00:00"));
            }
        }
        int historyBefore = ticket.getHistory().size();

        assertFalse(ticket.escalateIfOverdue(clockAt("2027-01-12T12:00:00").instant(), CALENDAR));
        assertEquals(Priority.HIGH, ticket.getPriority());
        assertFalse(ticket.isAutoEscalated());
        assertEquals(historyBefore, ticket.getHistory().size());
    }

    @Test
    void nullArgumentsAndTimeBeforeSubmissionAreRejected() {
        Ticket ticket = openTicketWithPriority(Priority.HIGH, "2027-01-04T10:00:00");

        assertThrows(InvalidTicketException.class, () -> ticket.escalateIfOverdue(null, CALENDAR));
        assertThrows(InvalidTicketException.class, () -> ticket.escalateIfOverdue(at("2027-01-04T11:00:00"), null));
        InvalidTicketException beforeSub = assertThrows(InvalidTicketException.class,
                () -> ticket.escalateIfOverdue(at("2027-01-04T09:59:59"), CALENDAR));
        assertEquals("now", beforeSub.getField());
        assertEquals(Priority.HIGH, ticket.getPriority());
    }

    private static Clock clockAt(String istanbulTime) {
        return Clock.fixed(at(istanbulTime), ISTANBUL);
    }

    private static Instant at(String istanbulTime) {
        return LocalDateTime.parse(istanbulTime).atZone(ISTANBUL).toInstant();
    }
}
