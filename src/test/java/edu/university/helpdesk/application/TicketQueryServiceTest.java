package edu.university.helpdesk.application;

import edu.university.helpdesk.TestUsers;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import edu.university.helpdesk.domain.Category;
import edu.university.helpdesk.domain.RequestType;
import edu.university.helpdesk.domain.Role;
import edu.university.helpdesk.domain.Ticket;
import edu.university.helpdesk.persistence.TicketEntity;
import edu.university.helpdesk.persistence.TicketRepository;

/** BL-35 (#35) / UR-01: unit tests for {@link TicketQueryService}. */
class TicketQueryServiceTest {

    private final TicketRepository ticketRepository = mock(TicketRepository.class);
    private final TicketQueryService service = new TicketQueryService(ticketRepository);

    @Test
    void returnsEmptyListWhenUserHasNoTickets() {
        assertTrue(service.listOwnTickets(TestUsers.current("requester1", Role.REQUESTER)).isEmpty());
    }

    @Test
    void returnsOwnTicketsOrderedNewestFirstForKnownUser() {
        UUID userId = TestUsers.idOf("requester1");
        Ticket domainTicket = Ticket.create(
                "Wi-Fi disconnects",
                "Frequent drops in Lab 3.",
                Category.NETWORK_WIFI,
                RequestType.INCIDENT,
                "Building A, Lab 3",
                false,
                Instant.parse("2027-01-04T08:00:00Z"),
                userId);
        TicketEntity entity = TicketEntity.newTicket(domainTicket, userId);

        when(ticketRepository.findByRequesterIdOrderByCreatedAtDesc(userId)).thenReturn(List.of(entity));

        List<TicketEntity> result = service.listOwnTickets(TestUsers.current("requester1", Role.REQUESTER));

        assertEquals(1, result.size());
        assertEquals("Wi-Fi disconnects", result.get(0).getTitle());
        verify(ticketRepository).findByRequesterIdOrderByCreatedAtDesc(userId);
    }

    @Test
    void rejectsNullCurrentUser() {
        assertThrows(NullPointerException.class, () -> service.listOwnTickets(null));
        verifyNoInteractions(ticketRepository);
    }
}
