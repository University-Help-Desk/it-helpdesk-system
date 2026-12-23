package edu.university.helpdesk.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import edu.university.helpdesk.domain.Category;
import edu.university.helpdesk.domain.InvalidTicketException;
import edu.university.helpdesk.domain.Priority;
import edu.university.helpdesk.domain.RequestType;
import edu.university.helpdesk.domain.Role;
import edu.university.helpdesk.domain.Status;
import edu.university.helpdesk.domain.Ticket;
import edu.university.helpdesk.persistence.TicketEntity;
import edu.university.helpdesk.persistence.TicketRepository;
import edu.university.helpdesk.persistence.UserEntity;
import edu.university.helpdesk.persistence.UserRepository;

/**
 * BL-23 (#23) / SR-01..SR-03: verifies TicketCreationService uses the injected Clock (ADR-002)
 * and persists nothing when validation fails.
 */
class TicketCreationServiceTest {

    private static final Instant FIXED_TIME = Instant.parse("2027-01-04T07:00:00Z");
    private static final Clock FIXED_CLOCK = Clock.fixed(FIXED_TIME, ZoneOffset.UTC);

    private TicketRepository ticketRepository;
    private UserRepository userRepository;
    private TicketCreationService service;

    @BeforeEach
    void setUp() {
        ticketRepository = mock(TicketRepository.class);
        userRepository = mock(UserRepository.class);
        service = new TicketCreationService(ticketRepository, userRepository, FIXED_CLOCK);
    }

    @Test
    void validSubmissionPersistsTicketWithClockTimestampAndInitialState() {
        UUID requesterId = UUID.randomUUID();
        when(userRepository.existsById(requesterId)).thenReturn(true);
        when(ticketRepository.save(any(TicketEntity.class))).thenAnswer(inv -> inv.getArgument(0));

        Ticket created = service.createTicket(new CreateTicketCommand(
                "Projector has no signal",
                "HDMI input stays blank.",
                Category.CLASSROOM_EQUIPMENT,
                RequestType.INCIDENT,
                "Building B, Room 204",
                true), requesterId);

        assertThat(created.getId()).isNotNull();
        assertThat(created.getStatus()).isEqualTo(Status.OPEN);
        assertThat(created.getPriority()).isEqualTo(Priority.UNSET);
        assertThat(created.getCreatedAt()).isEqualTo(FIXED_TIME);
        assertThat(created.getStatusChangedAt()).isEqualTo(FIXED_TIME);

        ArgumentCaptor<TicketEntity> captor = ArgumentCaptor.forClass(TicketEntity.class);
        verify(ticketRepository).save(captor.capture());
        assertThat(captor.getValue().getId()).isEqualTo(created.getId());
        assertThat(captor.getValue().getRequesterId()).isEqualTo(requesterId);
        assertThat(captor.getValue().getCreatedAt()).isEqualTo(FIXED_TIME);
    }

    @Test
    void blankTitleIsRejectedWithoutPersistingAnything() {
        UUID requesterId = UUID.randomUUID();
        when(userRepository.existsById(requesterId)).thenReturn(true);

        InvalidTicketException ex = assertThrows(InvalidTicketException.class, () -> service.createTicket(
                new CreateTicketCommand(
                        "   ",
                        "Valid description",
                        Category.HARDWARE,
                        RequestType.INCIDENT,
                        "Lab 101",
                        false),
                requesterId));

        assertThat(ex.getField()).isEqualTo("title");
        verifyNoInteractions(ticketRepository);
    }

    @Test
    void unknownRequesterIsRejectedWithoutPersistingAnything() {
        UUID missingRequester = UUID.randomUUID();
        when(userRepository.existsById(missingRequester)).thenReturn(false);

        InvalidTicketException ex = assertThrows(InvalidTicketException.class, () -> service.createTicket(
                new CreateTicketCommand(
                        "Printer jam",
                        "Paper jammed in tray 2.",
                        Category.HARDWARE,
                        RequestType.INCIDENT,
                        "Library Floor 2",
                        false),
                missingRequester));

        assertThat(ex.getField()).isEqualTo("requesterId");
        verifyNoInteractions(ticketRepository);
    }

    @Test
    void nullCommandIsRejectedWithoutPersistingAnything() {
        InvalidTicketException ex = assertThrows(InvalidTicketException.class,
                () -> service.createTicket(null, UUID.randomUUID()));

        assertThat(ex.getField()).isEqualTo("ticket");
        verifyNoInteractions(ticketRepository);
    }

    @Test
    void createTicketForAuthenticatedUserPersistsUnderActorAndValidatesBeforeDbWrite() {
        CurrentUser actor = new CurrentUser("requester1", Role.REQUESTER);
        UserEntity existing = new UserEntity(UUID.randomUUID(), "requester1", Role.REQUESTER);
        when(userRepository.findByName("requester1")).thenReturn(Optional.of(existing));
        when(ticketRepository.save(any(TicketEntity.class))).thenAnswer(inv -> inv.getArgument(0));

        Ticket created = service.createTicketFor(new CreateTicketCommand(
                "Wi-Fi disconnects",
                "Frequent drops in Building A.",
                Category.NETWORK_WIFI,
                RequestType.INCIDENT,
                "Building A, Hall 1",
                false), actor);

        assertThat(created.getCreatedAt()).isEqualTo(FIXED_TIME);
        ArgumentCaptor<TicketEntity> captor = ArgumentCaptor.forClass(TicketEntity.class);
        verify(ticketRepository).save(captor.capture());
        assertThat(captor.getValue().getRequesterId()).isEqualTo(existing.getId());
    }

    @Test
    void createTicketForInvalidInputDoesNotTouchUserOrTicketRepositories() {
        CurrentUser actor = new CurrentUser("requester1", Role.REQUESTER);

        InvalidTicketException ex = assertThrows(InvalidTicketException.class, () -> service.createTicketFor(
                new CreateTicketCommand(
                        "   ",
                        "Valid description",
                        Category.HARDWARE,
                        RequestType.INCIDENT,
                        "Lab 101",
                        false),
                actor));

        assertThat(ex.getField()).isEqualTo("title");
        verifyNoInteractions(userRepository, ticketRepository);
    }
}
