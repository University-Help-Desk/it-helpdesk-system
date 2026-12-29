package edu.university.helpdesk.application;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;
import org.springframework.jdbc.core.JdbcTemplate;

import edu.university.helpdesk.TestUsers;
import edu.university.helpdesk.TestcontainersConfiguration;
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

/**
 * #144: PostgreSQL integration tests for {@link TicketAutomationService} with a controlled
 * {@code Europe/Istanbul} {@link Clock} covering {@code SR-08} (3-business-day auto-close),
 * {@code SR-10} (7-calendar-day auto-close), and {@code SR-14} v1.1 ({@code CHG-01} auto-escalation).
 */
@SpringBootTest(
        webEnvironment = WebEnvironment.NONE,
        properties = "helpdesk.automation.enabled=false")
@Import({ TestcontainersConfiguration.class, TicketAutomationIntegrationTests.ControlledClockConfig.class })
class TicketAutomationIntegrationTests {

    private static final ZoneId ISTANBUL = ZoneId.of("Europe/Istanbul");

    private static final CurrentUser REQUESTER = TestUsers.current("requester1", Role.REQUESTER);
    private static final CurrentUser TECH = TestUsers.current("tech1", Role.TECHNICIAN);
    private static final CurrentUser MANAGER = TestUsers.current("manager1", Role.MANAGER);

    @TestConfiguration
    static class ControlledClockConfig {

        @Bean
        @Primary
        MutableClock automationTestClock() {
            return new MutableClock(at("2027-01-04T10:00:00"), ISTANBUL);
        }
    }

    static final class MutableClock extends Clock {

        private final AtomicReference<Instant> current;
        private final ZoneId zone;

        MutableClock(Instant initial, ZoneId zone) {
            this.current = new AtomicReference<>(initial);
            this.zone = zone;
        }

        void set(Instant instant) {
            current.set(instant);
        }

        @Override
        public ZoneId getZone() {
            return zone;
        }

        @Override
        public Clock withZone(ZoneId newZone) {
            return new MutableClock(current.get(), newZone);
        }

        @Override
        public Instant instant() {
            return current.get();
        }
    }

    @Autowired
    private MutableClock clock;

    @Autowired
    private TicketCreationService creation;

    @Autowired
    private TicketService ticketService;

    @Autowired
    private TicketAutomationService automation;

    @Autowired
    private TicketRepository tickets;

    @Autowired
    private TicketAuditRepository audit;

    @Autowired
    private JdbcTemplate jdbc;

    @BeforeEach
    @AfterEach
    void clearTickets() {
        jdbc.update("DELETE FROM ticket_audit");
        jdbc.update("DELETE FROM tickets");
    }

    /** SR-08 (FS-01 T-05): waiting ticket stays open before 3 business days and closes at exact 27 business hours. */
    @Test
    void waitingTicketAutoClosesAfterThreeBusinessDaysAndIsIdempotent() {
        clock.set(at("2027-01-04T09:30:00"));
        UUID id = creation.createTicketFor(new CreateTicketCommand(
                "Software install", "Need IDE license", Category.SOFTWARE,
                RequestType.SERVICE_REQUEST, "Lab 101", false), REQUESTER).getId();
        TicketRef ref = new TicketRef(id, 0);
        ref = ticketService.assign(ref, "tech1", null, MANAGER);
        ref = ticketService.changeStatus(ref, Status.IN_PROGRESS, TECH);

        clock.set(at("2027-01-04T10:00:00"));
        ticketService.changeStatus(ref, Status.WAITING_FOR_REQUESTER, TECH);

        // 1 second before 3 business days (Thu 10:00:00)
        clock.set(at("2027-01-07T09:59:59"));
        assertThat(automation.runAll()).isEqualTo(new AutomationRunSummary(0, 0, 0));
        assertThat(row(id).getStatus()).isEqualTo(Status.WAITING_FOR_REQUESTER);

        // Exact 3 business days
        clock.set(at("2027-01-07T10:00:00"));
        assertThat(automation.runAll()).isEqualTo(new AutomationRunSummary(1, 0, 0));
        assertThat(row(id).getStatus()).isEqualTo(Status.CLOSED);
        AuditEntry last = history(id).getLast();
        assertThat(last.isBySystem()).isTrue();
        assertThat(last.note()).isEqualTo(Ticket.AUTO_CLOSE_NO_RESPONSE_NOTE);

        // Idempotent on second run
        int historySize = history(id).size();
        assertThat(automation.runAll()).isEqualTo(new AutomationRunSummary(0, 0, 0));
        assertThat(history(id)).hasSize(historySize);
    }

    /** SR-10 (FS-01 T-07): resolved ticket stays open until 7 calendar days elapse, then closes automatically. */
    @Test
    void resolvedTicketAutoClosesAfterSevenCalendarDaysAndIsIdempotent() {
        clock.set(at("2027-01-04T10:00:00"));
        UUID id = creation.createTicketFor(new CreateTicketCommand(
                "Keyboard broken", "Enter key stuck", Category.HARDWARE,
                RequestType.INCIDENT, "Lab 204", false), REQUESTER).getId();
        TicketRef ref = new TicketRef(id, 0);
        ref = ticketService.assign(ref, "tech1", null, MANAGER);
        ref = ticketService.changeStatus(ref, Status.IN_PROGRESS, TECH);

        clock.set(at("2027-01-04T13:00:00"));
        ticketService.resolve(ref, "Replaced keyboard", TECH);

        clock.set(at("2027-01-11T12:59:59"));
        assertThat(automation.runAll()).isEqualTo(new AutomationRunSummary(0, 0, 0));
        assertThat(row(id).getStatus()).isEqualTo(Status.RESOLVED);

        clock.set(at("2027-01-11T13:00:00"));
        assertThat(automation.runAll()).isEqualTo(new AutomationRunSummary(0, 1, 0));
        assertThat(row(id).getStatus()).isEqualTo(Status.CLOSED);
        assertThat(history(id).getLast().isBySystem()).isTrue();

        int historySize = history(id).size();
        assertThat(automation.runAll()).isEqualTo(new AutomationRunSummary(0, 0, 0));
        assertThat(history(id)).hasSize(historySize);
    }

    /** SR-14 v1.1 (CHG-01): overdue High ticket escalates once to Critical with campusWideOutage=false. */
    @Test
    void overdueTicketAutoEscalatesOnceAndPersistsSystemAuditEntry() {
        clock.set(at("2027-01-04T10:00:00"));
        UUID id = creation.createTicketFor(new CreateTicketCommand(
                "Projector offline", "No display in lecture hall", Category.CLASSROOM_EQUIPMENT,
                RequestType.INCIDENT, "Hall A", true), REQUESTER).getId();
        TicketRef ref = new TicketRef(id, 0);
        clock.set(at("2027-01-04T10:05:00"));
        ref = ticketService.changePriority(ref, Priority.HIGH, MANAGER);
        ticketService.assign(ref, "tech1", null, MANAGER);

        // Exact response deadline (11:00:00): still not overdue
        clock.set(at("2027-01-04T11:00:00"));
        assertThat(automation.runAll()).isEqualTo(new AutomationRunSummary(0, 0, 0));
        assertThat(row(id).getPriority()).isEqualTo(Priority.HIGH);

        // 1 second past deadline (11:00:01): escalates High -> Critical, campusWideOutage stays false
        clock.set(at("2027-01-04T11:00:01"));
        assertThat(automation.runAll()).isEqualTo(new AutomationRunSummary(0, 0, 1));
        TicketEntity escalated = row(id);
        assertThat(escalated.getPriority()).isEqualTo(Priority.CRITICAL);
        assertThat(escalated.isCampusWideOutage()).isFalse();
        AuditEntry last = history(id).getLast();
        assertThat(last.isBySystem()).isTrue();
        assertThat(last.action()).isEqualTo(AuditAction.PRIORITY_CHANGED);

        // Even after recalculated Critical resolution deadline (12:00:01), no second escalation occurs
        int historySize = history(id).size();
        clock.set(at("2027-01-04T12:00:01"));
        assertThat(automation.runAll()).isEqualTo(new AutomationRunSummary(0, 0, 0));
        assertThat(history(id)).hasSize(historySize);
    }

    private TicketEntity row(UUID id) {
        return tickets.findById(id).orElseThrow();
    }

    private List<AuditEntry> history(UUID id) {
        return audit.findByTicketIdOrderByIdAsc(id).stream().map(TicketAuditEntity::toEntry).toList();
    }

    private static Instant at(String localDateTime) {
        return LocalDateTime.parse(localDateTime).atZone(ISTANBUL).toInstant();
    }
}
