package edu.university.helpdesk.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.transaction.support.TransactionOperations;

import edu.university.helpdesk.domain.BusinessCalendar;
import edu.university.helpdesk.domain.Category;
import edu.university.helpdesk.domain.Priority;
import edu.university.helpdesk.domain.RequestType;
import edu.university.helpdesk.domain.Role;
import edu.university.helpdesk.domain.Status;
import edu.university.helpdesk.domain.Ticket;
import edu.university.helpdesk.domain.UserAccount;
import edu.university.helpdesk.persistence.TicketAuditEntity;
import edu.university.helpdesk.persistence.TicketAuditRepository;
import edu.university.helpdesk.persistence.TicketEntity;
import edu.university.helpdesk.persistence.TicketRepository;

/**
 * Unit tests for {@link TicketAutomationService} and {@link TicketAutomationScheduler} (#144).
 */
class TicketAutomationServiceTest {

    private static final ZoneId ISTANBUL = ZoneId.of("Europe/Istanbul");
    private static final BusinessCalendar CALENDAR =
            new BusinessCalendar(Set.of(LocalDate.parse("2027-01-01")));

    private static final UserAccount REQUESTER = new UserAccount(UUID.randomUUID(), Role.REQUESTER, true);
    private static final UserAccount TECH = new UserAccount(UUID.randomUUID(), Role.TECHNICIAN, true);
    private static final UserAccount MANAGER = new UserAccount(UUID.randomUUID(), Role.MANAGER, true);

    private TicketRepository tickets;
    private TicketAuditRepository audit;
    private TicketAutomationService service;

    @BeforeEach
    void setUp() {
        tickets = mock(TicketRepository.class);
        audit = mock(TicketAuditRepository.class);
        Clock fixed = Clock.fixed(at("2027-01-12T10:00:00"), ISTANBUL);
        service = new TicketAutomationService(tickets, audit, CALENDAR, fixed,
                TransactionOperations.withoutTransaction());
    }

    @Test
    void runAllReturnsZeroCountsWhenNoCandidatesExist() {
        when(tickets.findByStatusIn(any())).thenReturn(List.of());

        AutomationRunSummary summary = service.runAll();

        assertThat(summary).isEqualTo(new AutomationRunSummary(0, 0, 0));
        assertThat(summary.totalChanged()).isZero();
        verify(tickets, never()).saveAndFlush(any());
        verify(audit, never()).save(any());
    }

    @Test
    void concurrentOptimisticLockFailureSkipsTicketWithoutAbortingBatch() {
        Ticket first = overdueAssignedHigh(at("2027-01-04T10:00:00"));
        Ticket second = overdueAssignedHigh(at("2027-01-04T10:00:00"));
        TicketEntity firstEntity = TicketEntity.newTicket(first, REQUESTER.id());
        firstEntity.update(first);
        TicketEntity secondEntity = TicketEntity.newTicket(second, REQUESTER.id());
        secondEntity.update(second);

        when(tickets.findByStatusIn(List.of(Status.WAITING_FOR_REQUESTER))).thenReturn(List.of());
        when(tickets.findByStatusIn(List.of(Status.RESOLVED))).thenReturn(List.of());
        when(tickets.findByStatusIn(List.of(Status.OPEN, Status.ASSIGNED, Status.IN_PROGRESS)))
                .thenReturn(List.of(firstEntity, secondEntity));

        when(tickets.findById(first.getId())).thenReturn(Optional.of(firstEntity));
        when(tickets.findById(second.getId())).thenReturn(Optional.of(secondEntity));
        when(audit.findByTicketIdOrderByIdAsc(first.getId()))
                .thenReturn(first.getHistory().stream().map(e -> TicketAuditEntity.of(first.getId(), e)).toList());
        when(audit.findByTicketIdOrderByIdAsc(second.getId()))
                .thenReturn(second.getHistory().stream().map(e -> TicketAuditEntity.of(second.getId(), e)).toList());

        when(tickets.saveAndFlush(firstEntity)).thenThrow(new OptimisticLockingFailureException("stale version"));
        when(tickets.saveAndFlush(secondEntity)).thenReturn(secondEntity);

        AutomationRunSummary summary = service.runAll();

        assertThat(summary).isEqualTo(new AutomationRunSummary(0, 0, 1));
        assertThat(secondEntity.getPriority()).isEqualTo(Priority.CRITICAL);
        verify(audit, times(1)).save(any());
    }

    @Test
    void unexpectedRuntimeExceptionSkipsOnlyFailingTicketAndContinuesBatch() {
        Ticket first = overdueAssignedHigh(at("2027-01-04T10:00:00"));
        Ticket second = overdueAssignedHigh(at("2027-01-04T10:00:00"));
        TicketEntity firstEntity = TicketEntity.newTicket(first, REQUESTER.id());
        firstEntity.update(first);
        TicketEntity secondEntity = TicketEntity.newTicket(second, REQUESTER.id());
        secondEntity.update(second);

        when(tickets.findByStatusIn(List.of(Status.WAITING_FOR_REQUESTER))).thenReturn(List.of());
        when(tickets.findByStatusIn(List.of(Status.RESOLVED))).thenReturn(List.of());
        when(tickets.findByStatusIn(List.of(Status.OPEN, Status.ASSIGNED, Status.IN_PROGRESS)))
                .thenReturn(List.of(firstEntity, secondEntity));

        when(tickets.findById(first.getId())).thenThrow(new IllegalStateException("corrupt row"));
        when(tickets.findById(second.getId())).thenReturn(Optional.of(secondEntity));
        when(audit.findByTicketIdOrderByIdAsc(second.getId()))
                .thenReturn(second.getHistory().stream().map(e -> TicketAuditEntity.of(second.getId(), e)).toList());
        when(tickets.saveAndFlush(secondEntity)).thenReturn(secondEntity);

        AutomationRunSummary summary = service.runAll();

        assertThat(summary).isEqualTo(new AutomationRunSummary(0, 0, 1));
        assertThat(secondEntity.getPriority()).isEqualTo(Priority.CRITICAL);
        verify(audit, times(1)).save(any());
    }

    @Test
    void schedulerDelegatesToAutomationService() {
        TicketAutomationService mockService = mock(TicketAutomationService.class);
        TicketAutomationScheduler scheduler = new TicketAutomationScheduler(mockService);

        scheduler.runAutomation();

        verify(mockService, times(1)).runAll();
    }

    private static Ticket overdueAssignedHigh(Instant createdAt) {
        Ticket ticket = Ticket.create("Network switch down", "Building A lab offline", Category.NETWORK_WIFI,
                RequestType.INCIDENT, "Building A", true, createdAt, REQUESTER.id());
        ticket.changePriority(Priority.HIGH, MANAGER, createdAt.plusSeconds(60));
        ticket.assign(MANAGER, TECH, null, createdAt.plusSeconds(120));
        return ticket;
    }

    private static Instant at(String localDateTime) {
        return LocalDateTime.parse(localDateTime).atZone(ISTANBUL).toInstant();
    }
}
