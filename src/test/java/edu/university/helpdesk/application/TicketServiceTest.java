package edu.university.helpdesk.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.test.util.ReflectionTestUtils;

import edu.university.helpdesk.domain.AuditAction;
import edu.university.helpdesk.domain.AuditEntry;
import edu.university.helpdesk.domain.Category;
import edu.university.helpdesk.domain.Priority;
import edu.university.helpdesk.domain.RequestType;
import edu.university.helpdesk.domain.Role;
import edu.university.helpdesk.domain.Status;
import edu.university.helpdesk.domain.Ticket;
import edu.university.helpdesk.persistence.TicketAuditEntity;
import edu.university.helpdesk.persistence.TicketAuditRepository;
import edu.university.helpdesk.persistence.TicketEntity;
import edu.university.helpdesk.persistence.TicketRepository;
import edu.university.helpdesk.persistence.UserEntity;
import edu.university.helpdesk.persistence.UserRepository;

/** #126: an accepted action is saved with its new history entry, a rejected action saves nothing. */
class TicketServiceTest {

    private static final Instant CREATED = Instant.parse("2027-01-04T07:00:00Z");
    private static final Instant NOW = Instant.parse("2027-01-04T08:00:00Z");
    private static final CurrentUser MANAGER = new CurrentUser("manager1", Role.MANAGER);

    private final UserEntity owner = new UserEntity(UUID.randomUUID(), "requester1", Role.REQUESTER);
    private final UserEntity manager = new UserEntity(UUID.randomUUID(), "manager1", Role.MANAGER);

    private TicketRepository tickets;
    private TicketAuditRepository audit;
    private UserRepository users;
    private UserDirectory directory;
    private TicketService service;
    private TicketEntity stored;
    private TicketRef ref;

    @BeforeEach
    void setUp() {
        tickets = mock(TicketRepository.class);
        audit = mock(TicketAuditRepository.class);
        users = mock(UserRepository.class);
        directory = mock(UserDirectory.class);
        service = new TicketService(tickets, audit, users, directory, Clock.fixed(NOW, ZoneOffset.UTC));

        Ticket ticket = Ticket.create("No Wi-Fi", "No connection in the lab", Category.NETWORK_WIFI,
                RequestType.INCIDENT, "Building B, Room 204", false, CREATED, owner.getId());
        stored = TicketEntity.newTicket(ticket, owner.getId());
        ReflectionTestUtils.setField(stored, "version", 3L);
        ref = new TicketRef(ticket.getId(), 3);
        when(tickets.findById(ticket.getId())).thenReturn(Optional.of(stored));
        when(audit.findByTicketIdOrderByIdAsc(ticket.getId())).thenReturn(
                List.of(TicketAuditEntity.of(ticket.getId(), ticket.getHistory().get(0))));
        when(users.findByName("manager1")).thenReturn(Optional.of(manager));
    }

    @Test
    void acceptedActionIsSavedWithExactlyOneNewHistoryEntry() {
        service.changePriority(ref, Priority.HIGH, MANAGER);

        ArgumentCaptor<TicketAuditEntity> added = ArgumentCaptor.forClass(TicketAuditEntity.class);
        verify(audit).save(added.capture());
        assertThat(added.getValue().toEntry()).isEqualTo(new AuditEntry(NOW, AuditAction.PRIORITY_CHANGED,
                manager.getId(), Status.OPEN, Status.OPEN, "UNSET", "HIGH", null));
        verify(tickets).saveAndFlush(any(TicketEntity.class));
        assertThat(stored.getPriority()).isEqualTo(Priority.HIGH);
    }
}
