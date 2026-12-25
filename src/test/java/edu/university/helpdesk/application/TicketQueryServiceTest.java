package edu.university.helpdesk.application;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import edu.university.helpdesk.domain.Category;
import edu.university.helpdesk.domain.RequestType;
import edu.university.helpdesk.domain.Role;
import edu.university.helpdesk.domain.Ticket;
import edu.university.helpdesk.persistence.TicketEntity;
import edu.university.helpdesk.persistence.TicketRepository;
import edu.university.helpdesk.persistence.UserEntity;
import edu.university.helpdesk.persistence.UserRepository;

/** BL-35 (#35) / UR-01: unit tests for {@link TicketQueryService}. */
class TicketQueryServiceTest {

    private final TicketRepository ticketRepository = mock(TicketRepository.class);
    private final UserRepository userRepository = mock(UserRepository.class);
    private final TicketQueryService service = new TicketQueryService(ticketRepository, userRepository);

    @Test
    void returnsEmptyListWhenUserHasNoDatabaseRecordYet() {
        CurrentUser user = new CurrentUser("requester1", Role.REQUESTER);
        when(userRepository.findByName("requester1")).thenReturn(Optional.empty());

        List<TicketEntity> result = service.listOwnTickets(user);

        assertTrue(result.isEmpty());
        verifyNoInteractions(ticketRepository);
    }

    @Test
    void returnsOwnTicketsOrderedNewestFirstForKnownUser() {
        UUID userId = UUID.fromString("00000000-0000-0000-0000-0000000000c1");
        UserEntity userEntity = new UserEntity(userId, "requester1", Role.REQUESTER);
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

        when(userRepository.findByName("requester1")).thenReturn(Optional.of(userEntity));
        when(ticketRepository.findByRequesterIdOrderByCreatedAtDesc(userId)).thenReturn(List.of(entity));

        List<TicketEntity> result = service.listOwnTickets(new CurrentUser("requester1", Role.REQUESTER));

        assertEquals(1, result.size());
        assertEquals("Wi-Fi disconnects", result.get(0).getTitle());
        verify(ticketRepository).findByRequesterIdOrderByCreatedAtDesc(userId);
    }

    @Test
    void rejectsNullCurrentUser() {
        assertThrows(NullPointerException.class, () -> service.listOwnTickets(null));
        verifyNoInteractions(userRepository, ticketRepository);
    }
}
