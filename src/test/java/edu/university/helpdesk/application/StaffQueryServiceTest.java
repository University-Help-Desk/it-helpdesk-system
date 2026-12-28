package edu.university.helpdesk.application;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import edu.university.helpdesk.TestUsers;
import edu.university.helpdesk.domain.Category;
import edu.university.helpdesk.domain.RequestType;
import edu.university.helpdesk.domain.Role;
import edu.university.helpdesk.domain.Status;
import edu.university.helpdesk.domain.Ticket;
import edu.university.helpdesk.persistence.TicketEntity;
import edu.university.helpdesk.persistence.TicketRepository;
import edu.university.helpdesk.persistence.UserEntity;
import edu.university.helpdesk.persistence.UserRepository;

/** BL-42 (#36): unit tests for {@link StaffQueryService}. */
class StaffQueryServiceTest {

    private final TicketRepository ticketRepository = mock(TicketRepository.class);
    private final UserRepository userRepository = mock(UserRepository.class);
    private final StaffQueryService service = new StaffQueryService(ticketRepository, userRepository);

    @Test
    void listsAssignedTicketsByTechnicianId() {
        CurrentUser tech = TestUsers.current("tech1", Role.TECHNICIAN);
        TicketEntity entity = sampleTicket(TestUsers.idOf("requester1"));
        when(ticketRepository.findByAssigneeIdOrderByCreatedAtDesc(tech.id())).thenReturn(List.of(entity));

        List<TicketEntity> result = service.listAssignedTickets(tech);

        assertEquals(1, result.size());
        verify(ticketRepository).findByAssigneeIdOrderByCreatedAtDesc(tech.id());
    }

    @Test
    void listsUnassignedOpenTicketsAndAllTickets() {
        TicketEntity entity = sampleTicket(TestUsers.idOf("requester1"));
        when(ticketRepository.findByStatusOrderByCreatedAtDesc(Status.OPEN)).thenReturn(List.of(entity));
        when(ticketRepository.findAllByOrderByCreatedAtDesc()).thenReturn(List.of(entity));

        assertEquals(1, service.listUnassignedOpenTickets().size());
        assertEquals(1, service.listAllTickets().size());
        verify(ticketRepository).findByStatusOrderByCreatedAtDesc(Status.OPEN);
        verify(ticketRepository).findAllByOrderByCreatedAtDesc();
    }

    @Test
    void listsEligibleTechnicianUsernames() {
        when(userRepository.findByRoleOrderByNameAsc(Role.TECHNICIAN)).thenReturn(List.of(
                new UserEntity(TestUsers.idOf("tech1"), "tech1", Role.TECHNICIAN),
                new UserEntity(TestUsers.idOf("tech2"), "tech2", Role.TECHNICIAN)));

        assertEquals(List.of("tech1", "tech2"), service.listTechnicianUsernames());
    }

    @Test
    void rejectsNullTechnician() {
        assertThrows(NullPointerException.class, () -> service.listAssignedTickets(null));
        verifyNoInteractions(ticketRepository, userRepository);
    }

    private static TicketEntity sampleTicket(UUID requesterId) {
        Ticket ticket = Ticket.create("Printer jam", "Tray 2 jammed.", Category.HARDWARE, RequestType.INCIDENT,
                "Library", false, Instant.parse("2027-01-04T08:00:00Z"), requesterId);
        return TicketEntity.newTicket(ticket, requesterId);
    }
}
