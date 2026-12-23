package edu.university.helpdesk.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.Instant;
import java.util.UUID;

import org.junit.jupiter.api.Test;

/** SR-05 / FS-01 section 2: a status change also needs the right person, not only the right role. */
class TicketOwnershipTest {

    private static final Instant NOW = Instant.parse("2027-01-04T07:00:00Z");
    private static final UserAccount MANAGER = new UserAccount(UUID.randomUUID(), Role.MANAGER, true);
    private static final UserAccount TECH_A = new UserAccount(UUID.randomUUID(), Role.TECHNICIAN, true);
    private static final UserAccount TECH_B = new UserAccount(UUID.randomUUID(), Role.TECHNICIAN, true);

    /** FS-01 section 4: technician B resolves a ticket assigned to A. */
    @Test
    void rejectsTechnicianWhoIsNotTheAssignee() {
        Ticket ticket = inProgressByTechA();

        assertRejected("E-02", ticket, Status.RESOLVED, TECH_B);
    }

    private static void assertRejected(String code, Ticket ticket, Status target, UserAccount actor) {
        Status before = ticket.getStatus();
        InvalidTransitionException ex = assertThrows(InvalidTransitionException.class,
                () -> ticket.changeStatus(target, actor));
        assertEquals(code, ex.getCode());
        assertEquals(before, ticket.getStatus());
    }

    private static Ticket inProgressByTechA() {
        Ticket ticket = Ticket.create("No Wi-Fi", "No connection in the lab", Category.NETWORK_WIFI,
                RequestType.INCIDENT, "Building B, Room 204", false, NOW);
        ticket.assign(MANAGER, TECH_A, null, NOW);
        ticket.changeStatus(Status.IN_PROGRESS, TECH_A);
        return ticket;
    }
}
