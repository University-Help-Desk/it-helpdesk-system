package edu.university.helpdesk.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;

/** #30 / SR-09: every accepted action adds one history entry, a rejected action adds none. */
class TicketHistoryTest {

    private static final Instant CREATED = Instant.parse("2027-01-04T07:00:00Z");
    private static final Instant T1 = CREATED.plusSeconds(60);
    private static final Instant T2 = CREATED.plusSeconds(120);
    private static final Instant T3 = CREATED.plusSeconds(180);
    private static final UserAccount MANAGER = new UserAccount(UUID.randomUUID(), Role.MANAGER, true);
    private static final UserAccount TECH_A = new UserAccount(UUID.randomUUID(), Role.TECHNICIAN, true);
    private static final UserAccount TECH_B = new UserAccount(UUID.randomUUID(), Role.TECHNICIAN, true);
    private static final UserAccount OWNER = new UserAccount(UUID.randomUUID(), Role.REQUESTER, true);

    @Test
    void creatingATicketAddsTheFirstEntry() {
        Ticket ticket = openTicket();

        assertEquals(1, ticket.getHistory().size());
        assertEquals(new AuditEntry(CREATED, AuditAction.CREATED, OWNER.id(), null, Status.OPEN, null, null, null),
                last(ticket));
    }

    @Test
    void assignmentStoresTheNewAssignee() {
        Ticket ticket = openTicket();

        ticket.assign(MANAGER, TECH_A, null, T1);

        assertEquals(2, ticket.getHistory().size());
        assertEquals(new AuditEntry(T1, AuditAction.ASSIGNED, MANAGER.id(), Status.OPEN, Status.ASSIGNED,
                null, TECH_A.id().toString(), null), last(ticket));
    }

    @Test
    void reassignmentStoresOldAndNewAssigneeAndReason() {
        Ticket ticket = inProgress();

        ticket.assign(TECH_A, TECH_B, "On leave", T3);

        assertEquals(new AuditEntry(T3, AuditAction.REASSIGNED, TECH_A.id(), Status.IN_PROGRESS, Status.IN_PROGRESS,
                TECH_A.id().toString(), TECH_B.id().toString(), "On leave"), last(ticket));
    }

    @Test
    void statusChangesStoreActorStatusesTimeAndNote() {
        Ticket ticket = inProgress();
        assertEquals(new AuditEntry(T2, AuditAction.STATUS_CHANGED, TECH_A.id(), Status.ASSIGNED, Status.IN_PROGRESS,
                null, null, null), last(ticket));

        ticket.resolve("Access point replaced", TECH_A, T3);

        assertEquals(new AuditEntry(T3, AuditAction.STATUS_CHANGED, TECH_A.id(), Status.IN_PROGRESS, Status.RESOLVED,
                null, null, "Access point replaced"), last(ticket));
    }

    @Test
    void reopeningAndCancellingAreRecorded() {
        Ticket ticket = inProgress();
        ticket.resolve("Access point replaced", TECH_A, T3);

        ticket.changeStatus(Status.ASSIGNED, OWNER, T3);
        assertEquals(Status.RESOLVED, last(ticket).fromStatus());
        assertEquals(Status.ASSIGNED, last(ticket).toStatus());

        ticket.cancel(CancellationReason.NO_LONGER_NEEDED, null, OWNER, T3);
        assertEquals(Status.CANCELLED, last(ticket).toStatus());
        assertEquals("No longer needed", last(ticket).note());
    }

    @Test
    void automaticClosingIsRecordedAsSystemAction() {
        Ticket ticket = inProgress();
        ticket.resolve("Access point replaced", TECH_A, T3);
        assertFalse(last(ticket).isBySystem());
        int before = ticket.getHistory().size();

        ticket.closeIfUnconfirmed(T3.plus(Duration.ofDays(7)).minusSeconds(1));
        assertEquals(before, ticket.getHistory().size());
        ticket.closeIfUnconfirmed(T3.plus(Duration.ofDays(7)));

        assertEquals(before + 1, ticket.getHistory().size());
        assertTrue(last(ticket).isBySystem());
        assertEquals(Status.CLOSED, last(ticket).toStatus());
    }

    @Test
    void priorityChangeStoresOldAndNewValue() {
        Ticket ticket = openTicket();

        ticket.changePriority(Priority.HIGH, MANAGER, T1);
        ticket.changePriority(Priority.HIGH, MANAGER, T2);

        assertEquals(2, ticket.getHistory().size());
        assertEquals(new AuditEntry(T1, AuditAction.PRIORITY_CHANGED, MANAGER.id(), Status.OPEN, Status.OPEN,
                "UNSET", "HIGH", null), last(ticket));
    }

    /** DT-01 R10, R11 and R13: a changed outage flag is recorded, clearing a flag that is off is not. */
    @Test
    void outageFlagIsRecordedOnlyWhenItChanges() {
        Ticket ticket = openTicket();
        ticket.setCampusWideOutage(false, MANAGER, T1);
        assertEquals(1, ticket.getHistory().size());

        ticket.changePriority(Priority.CRITICAL, MANAGER, T1);
        ticket.setCampusWideOutage(true, MANAGER, T2);
        assertEquals(new AuditEntry(T2, AuditAction.CAMPUS_WIDE_OUTAGE_CHANGED, MANAGER.id(), Status.OPEN, Status.OPEN,
                "false", "true", null), last(ticket));

        ticket.changePriority(Priority.LOW, MANAGER, T3);
        List<AuditEntry> history = ticket.getHistory();
        assertEquals(5, history.size());
        assertEquals(AuditAction.CAMPUS_WIDE_OUTAGE_CHANGED, history.get(3).action());
        assertEquals(AuditAction.PRIORITY_CHANGED, history.get(4).action());
    }

    @Test
    void rejectedActionsAddNothing() {
        Ticket ticket = inProgress();
        List<AuditEntry> before = ticket.getHistory();

        assertThrows(InvalidTransitionException.class, () -> ticket.changeStatus(Status.CLOSED, TECH_A, T3));
        assertThrows(InvalidTransitionException.class, () -> ticket.resolve("Fixed", TECH_B, T3));
        assertThrows(InvalidTransitionException.class, () -> ticket.resolve(" ", TECH_A, T3));
        assertThrows(InvalidTransitionException.class, () -> ticket.cancel(null, null, OWNER, T3));
        assertThrows(InvalidTransitionException.class, () -> ticket.assign(TECH_B, TECH_B, "Mine", T3));
        assertThrows(InvalidTicketException.class, () -> ticket.assign(TECH_A, TECH_B, " ", T3));
        assertThrows(InvalidTransitionException.class, () -> ticket.changePriority(Priority.HIGH, OWNER, T3));
        assertThrows(InvalidTransitionException.class, () -> ticket.setCampusWideOutage(true, MANAGER, T3));
        assertThrows(InvalidTicketException.class, () -> ticket.submitFor(OWNER.id()));

        assertEquals(before, ticket.getHistory());
    }

    @Test
    void historyIsReadOnly() {
        Ticket ticket = openTicket();
        List<AuditEntry> history = ticket.getHistory();

        assertThrows(UnsupportedOperationException.class, history::clear);
        assertEquals(1, ticket.getHistory().size());
    }

    /** Needed for the response deadline (FS-02 R-05): the first start counts, also after a reopen. */
    @Test
    void workStartedAtIsTheFirstStartOfWork() {
        Ticket ticket = openTicket();
        ticket.assign(MANAGER, TECH_A, null, T1);
        assertNull(ticket.getWorkStartedAt());

        ticket.changeStatus(Status.IN_PROGRESS, TECH_A, T2);
        ticket.resolve("Access point replaced", TECH_A, T3);
        ticket.changeStatus(Status.ASSIGNED, OWNER, T3);
        ticket.changeStatus(Status.IN_PROGRESS, TECH_A, T3);

        assertEquals(T2, ticket.getWorkStartedAt());
    }

    private static AuditEntry last(Ticket ticket) {
        return ticket.getHistory().get(ticket.getHistory().size() - 1);
    }

    private static Ticket inProgress() {
        Ticket ticket = openTicket();
        ticket.assign(MANAGER, TECH_A, null, T1);
        ticket.changeStatus(Status.IN_PROGRESS, TECH_A, T2);
        return ticket;
    }

    private static Ticket openTicket() {
        return Ticket.create("No Wi-Fi", "No connection in the lab", Category.NETWORK_WIFI,
                RequestType.INCIDENT, "Building B, Room 204", false, CREATED, OWNER.id());
    }
}
