package edu.university.helpdesk.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.Instant;
import java.util.UUID;

import org.junit.jupiter.api.Test;

/** #30 / SR-09: every accepted action adds one history entry, a rejected action adds none. */
class TicketHistoryTest {

    private static final Instant CREATED = Instant.parse("2027-01-04T07:00:00Z");
    private static final UserAccount OWNER = new UserAccount(UUID.randomUUID(), Role.REQUESTER, true);

    @Test
    void creatingATicketAddsTheFirstEntry() {
        Ticket ticket = openTicket();

        assertEquals(1, ticket.getHistory().size());
    }

    private static Ticket openTicket() {
        return Ticket.create("No Wi-Fi", "No connection in the lab", Category.NETWORK_WIFI,
                RequestType.INCIDENT, "Building B, Room 204", false, CREATED, OWNER.id());
    }
}
