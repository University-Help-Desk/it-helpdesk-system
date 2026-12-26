package edu.university.helpdesk.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;
import java.util.function.Consumer;

import org.junit.jupiter.api.Test;

/** #28: resolving (SR-07, FS-01 T-06), closing (SR-10, T-07) and cancelling (SR-12, T-09). */
class TicketResolutionTest {

    private static final Instant CREATED = Instant.parse("2027-01-04T07:00:00Z");
    private static final Instant STARTED = Instant.parse("2027-01-04T08:00:00Z");
    private static final Instant RESOLVED = Instant.parse("2027-01-04T10:00:00Z");
    private static final Instant LATER = Instant.parse("2027-01-04T11:00:00Z");
    private static final UserAccount MANAGER = new UserAccount(UUID.randomUUID(), Role.MANAGER, true);
    private static final UserAccount TECH = new UserAccount(UUID.randomUUID(), Role.TECHNICIAN, true);
    private static final UserAccount OTHER_TECH = new UserAccount(UUID.randomUUID(), Role.TECHNICIAN, true);
    private static final UserAccount OWNER = new UserAccount(UUID.randomUUID(), Role.REQUESTER, true);
    private static final UserAccount OTHER_REQUESTER = new UserAccount(UUID.randomUUID(), Role.REQUESTER, true);

    /** FS-01 section 4: a note of only spaces is rejected with E-03 and the ticket stays unchanged. */
    @Test
    void rejectsResolvingWithBlankNote() {
        Ticket ticket = inProgress();

        InvalidTransitionException ex = assertThrows(InvalidTransitionException.class,
                () -> ticket.resolve("   ", TECH, RESOLVED));

        assertEquals("E-03", ex.getCode());
        assertEquals(Status.IN_PROGRESS, ticket.getStatus());
    }

    @Test
    void rejectsResolvingWithoutNote() {
        assertRejected("E-03", inProgress(), t -> t.resolve(null, TECH, RESOLVED));
    }

    @Test
    void resolvingStoresTrimmedNoteAndTime() {
        Ticket ticket = inProgress();

        ticket.resolve("  Access point replaced ", TECH, RESOLVED);

        assertEquals(Status.RESOLVED, ticket.getStatus());
        assertEquals("Access point replaced", ticket.getResolutionNote());
        assertEquals(RESOLVED, ticket.getResolvedAt());
        assertEquals(RESOLVED, ticket.getStatusChangedAt());
    }

    @Test
    void permissionIsCheckedBeforeTheNote() {
        assertRejected("E-02", inProgress(), t -> t.resolve(" ", OTHER_TECH, RESOLVED));
        assertRejected("E-01", resolved(), t -> t.resolve(" ", TECH, LATER));
    }

    @Test
    void genericStatusChangeCannotSkipNoteOrReason() {
        assertRejected("E-03", inProgress(), t -> t.changeStatus(Status.RESOLVED, TECH, RESOLVED));
        assertRejected("E-03", inProgress(), t -> t.changeStatus(Status.CANCELLED, OWNER, RESOLVED));
    }

    @Test
    void requesterConfirmationClosesImmediately() {
        Ticket ticket = resolved();

        ticket.changeStatus(Status.CLOSED, OWNER, LATER);

        assertEquals(Status.CLOSED, ticket.getStatus());
        assertEquals(LATER, ticket.getStatusChangedAt());
        assertEquals("Access point replaced", ticket.getResolutionNote());
    }

    @Test
    void technicianAndOtherRequesterCannotConfirm() {
        assertRejected("E-02", resolved(), t -> t.changeStatus(Status.CLOSED, TECH, LATER));
        assertRejected("E-02", resolved(), t -> t.changeStatus(Status.CLOSED, OTHER_REQUESTER, LATER));
    }

    /** SR-10 boundary: 7 calendar days after Resolved, inclusive. */
    @Test
    void unconfirmedTicketClosesExactlyAfterSevenDays() {
        Ticket ticket = resolved();
        Instant due = RESOLVED.plus(Duration.ofDays(7));

        assertFalse(ticket.closeIfUnconfirmed(due.minusSeconds(1)));
        assertEquals(Status.RESOLVED, ticket.getStatus());
        assertTrue(ticket.closeIfUnconfirmed(due));
        assertEquals(Status.CLOSED, ticket.getStatus());
        assertEquals(due, ticket.getStatusChangedAt());
    }

    @Test
    void timerIgnoresTicketsThatAreNotResolved() {
        Ticket ticket = inProgress();
        Ticket closed = resolved();
        closed.changeStatus(Status.CLOSED, OWNER, LATER);
        Instant muchLater = RESOLVED.plus(Duration.ofDays(30));

        assertFalse(ticket.closeIfUnconfirmed(muchLater));
        assertFalse(closed.closeIfUnconfirmed(muchLater));
        assertEquals(LATER, closed.getStatusChangedAt());
    }

    @Test
    void resolvingAgainAfterReopenRestartsTheSevenDays() {
        Ticket ticket = resolved();
        ticket.changeStatus(Status.ASSIGNED, OWNER, LATER);
        ticket.changeStatus(Status.IN_PROGRESS, TECH, LATER);
        Instant secondResolution = RESOLVED.plus(Duration.ofDays(3));
        ticket.resolve("Cable replaced", TECH, secondResolution);

        assertFalse(ticket.closeIfUnconfirmed(RESOLVED.plus(Duration.ofDays(7))));
        assertTrue(ticket.closeIfUnconfirmed(secondResolution.plus(Duration.ofDays(7))));
        assertEquals("Cable replaced", ticket.getResolutionNote());
    }

    @Test
    void ownerCancelsWithAFixedReason() {
        Ticket ticket = inProgress();

        ticket.cancel(CancellationReason.SOLVED_IT_MYSELF, null, OWNER, LATER);

        assertEquals(Status.CANCELLED, ticket.getStatus());
        assertEquals("Solved it myself", ticket.getCancellationReason());
        assertEquals(LATER, ticket.getStatusChangedAt());
    }

    @Test
    void otherReasonNeedsAnExplanation() {
        assertRejected("E-03", inProgress(), t -> t.cancel(null, "text", OWNER, LATER));
        assertRejected("E-03", inProgress(), t -> t.cancel(CancellationReason.OTHER, null, OWNER, LATER));
        assertRejected("E-03", inProgress(), t -> t.cancel(CancellationReason.OTHER, "  ", OWNER, LATER));

        Ticket ticket = inProgress();
        ticket.cancel(CancellationReason.OTHER, " Moved to another room ", OWNER, LATER);
        assertEquals("Other: Moved to another room", ticket.getCancellationReason());
    }

    @Test
    void cancellingFollowsTableAndOwnership() {
        assertRejected("E-01", resolved(), t -> t.cancel(CancellationReason.NO_LONGER_NEEDED, null, OWNER, LATER));
        assertRejected("E-02", inProgress(),
                t -> t.cancel(CancellationReason.NO_LONGER_NEEDED, null, OTHER_REQUESTER, LATER));
        assertRejected("E-02", inProgress(), t -> t.cancel(CancellationReason.NO_LONGER_NEEDED, null, MANAGER, LATER));
    }

    @Test
    void missingActorOrTimeIsRejected() {
        Ticket ticket = inProgress();

        assertThrows(InvalidTicketException.class, () -> ticket.resolve("note", null, RESOLVED));
        assertThrows(InvalidTicketException.class, () -> ticket.resolve("note", TECH, null));
        assertThrows(InvalidTicketException.class, () -> ticket.closeIfUnconfirmed(null));
        assertEquals(Status.IN_PROGRESS, ticket.getStatus());
    }

    private static void assertRejected(String code, Ticket ticket, Consumer<Ticket> action) {
        Status status = ticket.getStatus();
        Instant changedAt = ticket.getStatusChangedAt();
        String note = ticket.getResolutionNote();
        InvalidTransitionException ex = assertThrows(InvalidTransitionException.class, () -> action.accept(ticket));
        assertEquals(code, ex.getCode());
        assertEquals(status, ticket.getStatus());
        assertEquals(changedAt, ticket.getStatusChangedAt());
        assertEquals(note, ticket.getResolutionNote());
        assertNull(ticket.getCancellationReason());
    }

    private static Ticket resolved() {
        Ticket ticket = inProgress();
        ticket.resolve("Access point replaced", TECH, RESOLVED);
        return ticket;
    }

    private static Ticket inProgress() {
        Ticket ticket = Ticket.create("No Wi-Fi", "No connection in the lab", Category.NETWORK_WIFI,
                RequestType.INCIDENT, "Building B, Room 204", false, CREATED, OWNER.id());
        ticket.assign(MANAGER, TECH, null, CREATED);
        ticket.changeStatus(Status.IN_PROGRESS, TECH, STARTED);
        return ticket;
    }
}
