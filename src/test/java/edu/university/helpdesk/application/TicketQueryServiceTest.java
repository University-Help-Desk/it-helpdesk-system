package edu.university.helpdesk.application;

import edu.university.helpdesk.TestUsers;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import edu.university.helpdesk.domain.AuditAction;
import edu.university.helpdesk.domain.Category;
import edu.university.helpdesk.domain.RequestType;
import edu.university.helpdesk.domain.Role;
import edu.university.helpdesk.domain.Ticket;
import edu.university.helpdesk.persistence.TicketAuditEntity;
import edu.university.helpdesk.persistence.TicketAuditRepository;
import edu.university.helpdesk.persistence.TicketEntity;
import edu.university.helpdesk.persistence.TicketRepository;
import edu.university.helpdesk.persistence.UserEntity;
import edu.university.helpdesk.persistence.UserRepository;

/** BL-35 (#35), BL-34 (#34) / UR-01: unit tests for {@link TicketQueryService}. */
class TicketQueryServiceTest {

    private final TicketRepository ticketRepository = mock(TicketRepository.class);
    private final TicketAuditRepository auditRepository = mock(TicketAuditRepository.class);
    private final UserRepository userRepository = mock(UserRepository.class);
    private final TicketQueryService service = new TicketQueryService(ticketRepository, auditRepository,
            userRepository, new TicketVisibilityPolicy());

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

    /** #34: the answer for someone else's ticket is the same as for a ticket that does not exist. */
    @Test
    void ticketOfAnotherRequesterLooksLikeAMissingTicket() {
        TicketEntity ticket = storedTicketOf("requester2");
        UUID missing = UUID.randomUUID();
        when(ticketRepository.findById(missing)).thenReturn(Optional.empty());
        CurrentUser requester1 = TestUsers.current("requester1", Role.REQUESTER);

        TicketNotFoundException notMine = assertThrows(TicketNotFoundException.class,
                () -> service.viewTicket(ticket.getId(), requester1));
        TicketNotFoundException notThere = assertThrows(TicketNotFoundException.class,
                () -> service.viewTicket(missing, requester1));

        assertEquals("E-06", notMine.getCode());
        assertEquals(notThere.getMessage().replace(missing.toString(), "?"),
                notMine.getMessage().replace(ticket.getId().toString(), "?"));
        verifyNoInteractions(auditRepository);
    }

    @Test
    void requesterSeesOwnTicketWithHistoryAndNames() {
        TicketEntity ticket = storedTicketOf("requester1");
        when(userRepository.findAllById(any())).thenReturn(List.of(
                new UserEntity(TestUsers.idOf("requester1"), "requester1", Role.REQUESTER)));

        TicketDetails details = service.viewTicket(ticket.getId(), TestUsers.current("requester1", Role.REQUESTER));

        assertEquals(ticket.getId(), details.ticket().getId());
        assertEquals(1, details.history().size());
        assertEquals(AuditAction.CREATED, details.history().get(0).action());
        assertEquals("requester1", details.userNames().get(TestUsers.idOf("requester1")));
    }

    @Test
    void staffMayOpenEveryTicket() {
        TicketEntity ticket = storedTicketOf("requester2");

        assertEquals(ticket.getId(),
                service.viewTicket(ticket.getId(), TestUsers.current("tech1", Role.TECHNICIAN)).ticket().getId());
        assertEquals(ticket.getId(),
                service.viewTicket(ticket.getId(), TestUsers.current("manager1", Role.MANAGER)).ticket().getId());
    }

    private TicketEntity storedTicketOf(String owner) {
        UUID ownerId = TestUsers.idOf(owner);
        Ticket created = Ticket.create("VPN fails", "Cannot connect from home.", Category.NETWORK_WIFI,
                RequestType.INCIDENT, "Remote / Online", false, Instant.parse("2027-01-04T08:00:00Z"), ownerId);
        TicketEntity row = TicketEntity.newTicket(created, ownerId);
        when(ticketRepository.findById(row.getId())).thenReturn(Optional.of(row));
        when(auditRepository.findByTicketIdOrderByIdAsc(row.getId())).thenReturn(created.getHistory().stream()
                .map(entry -> TicketAuditEntity.of(row.getId(), entry)).toList());
        return row;
    }
}
