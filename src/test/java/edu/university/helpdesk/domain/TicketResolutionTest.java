package edu.university.helpdesk.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.Instant;
import java.util.UUID;

import org.junit.jupiter.api.Test;

/** #28: resolving (SR-07, FS-01 T-06), closing (SR-10, T-07) and cancelling (SR-12, T-09). */
class TicketResolutionTest {

    private static final Instant CREATED = Instant.parse("2027-01-04T07:00:00Z");
    private static final Instant RESOLVED = Instant.parse("2027-01-04T10:00:00Z");
    private static final UserAccount MANAGER = new UserAccount(UUID.randomUUID(), Role.MANAGER, true);
    private static final UserAccount TECH = new UserAccount(UUID.randomUUID(), Role.TECHNICIAN, true);
    private static final UserAccount OWNER = new UserAccount(UUID.randomUUID(), Role.REQUESTER, true);

    /** FS-01 section 4: a note of only spaces is rejected with E-03 and the ticket stays unchanged. */
    @Test
    void rejectsResolvingWithBlankNote() {
        Ticket ticket = inProgress();

        InvalidTransitionException ex = assertThrows(InvalidTransitionException.class,
                () -> ticket.resolve("   ", TECH, RESOLVED));

        assertEquals("E-03", ex.getCode());
        assertEquals(Status.IN_PROGRESS, ticket.getStatus());
    }

    private static Ticket inProgress() {
        Ticket ticket = Ticket.create("No Wi-Fi", "No connection in the lab", Category.NETWORK_WIFI,
                RequestType.INCIDENT, "Building B, Room 204", false, CREATED, OWNER.id());
        ticket.assign(MANAGER, TECH, null, CREATED);
        ticket.changeStatus(Status.IN_PROGRESS, TECH);
        return ticket;
    }
}
