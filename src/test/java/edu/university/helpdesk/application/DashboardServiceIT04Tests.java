package edu.university.helpdesk.application;

import edu.university.helpdesk.TestUsers;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.sql.Timestamp;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.transaction.annotation.Transactional;

import edu.university.helpdesk.TestcontainersConfiguration;
import edu.university.helpdesk.domain.BusinessCalendar;
import edu.university.helpdesk.domain.DashboardCounts;
import edu.university.helpdesk.domain.Role;
import edu.university.helpdesk.persistence.TicketAuditRepository;
import edu.university.helpdesk.persistence.TicketRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

/**
 * IT-04 (#33) / SR-15: the dashboard counts are calculated from tickets stored in PostgreSQL and only a
 * manager gets them. The clock is fixed at Wednesday 6 Jan 2027, 12:00 in Istanbul. Synthetic data only.
 */
@SpringBootTest(webEnvironment = WebEnvironment.NONE)
@Import(TestcontainersConfiguration.class)
@Transactional
class DashboardServiceIT04Tests {

    private static final Instant NOW = Instant.parse("2027-01-06T09:00:00Z");
    private static final String MONDAY_10 = "2027-01-04T07:00:00Z";
    private static final CurrentUser MANAGER = TestUsers.current("manager1", Role.MANAGER);

    @Autowired
    private TicketRepository tickets;

    @Autowired
    private TicketAuditRepository audit;

    @Autowired
    private BusinessCalendar calendar;

    @Autowired
    private JdbcTemplate jdbc;

    @PersistenceContext
    private EntityManager entityManager;

    private DashboardService service;
    private UUID user;

    @BeforeEach
    void startWithoutTickets() {
        jdbc.update("DELETE FROM ticket_audit");
        jdbc.update("DELETE FROM tickets");
        user = UUID.randomUUID();
        jdbc.update("INSERT INTO users (id, name, role) VALUES (?, 'Dashboard Test User', 'TECHNICIAN')", user);
        service = new DashboardService(tickets, audit, calendar, Clock.fixed(NOW, ZoneOffset.UTC));
    }

    @Test
    void countsComeFromTheStoredTickets() {
        ticket("OPEN", "UNSET", false, null);                          // open, unassigned
        ticket("OPEN", "HIGH", false, null);                           // open, unassigned, overdue
        ticket("ASSIGNED", "HIGH", true, null);                        // open, overdue
        ticket("CANCELLED", "UNSET", false, null);                     // not counted
        ticket("RESOLVED", "HIGH", true, "2027-01-06T08:00:00Z");      // resolved today
        ticket("CLOSED", "LOW", true, "2027-01-04T10:00:00Z");         // resolved this week
        ticket("CLOSED", "LOW", true, "2027-01-01T10:00:00Z");         // resolved last week

        assertThat(service.countsFor(MANAGER)).isEqualTo(new DashboardCounts(3, 2, 2, 1, 2));
    }

    /** Low: response until Tuesday 10:00, resolution next week. Only the start of work decides. */
    @Test
    void startOfWorkIsReadFromTheHistory() {
        UUID started = ticket("IN_PROGRESS", "LOW", true, null);
        assertThat(service.countsFor(MANAGER).overdue()).isEqualTo(1);

        startOfWork(started, "2027-01-04T08:00:00Z");
        startOfWork(started, "2027-01-06T08:00:00Z");

        assertThat(service.countsFor(MANAGER).overdue()).isZero();
    }

    /** FS-02 R-04 (#122): the ticket waited from Monday 10:30 to Wednesday 11:00, so 1.5 of 4 hours are used. */
    @Test
    void timeWaitingForTheRequesterIsReadFromTheHistory() {
        UUID id = ticket("IN_PROGRESS", "HIGH", true, null);
        startOfWork(id, "2027-01-04T07:15:00Z");
        assertThat(service.countsFor(MANAGER).overdue()).isEqualTo(1);

        statusChange(id, "IN_PROGRESS", "WAITING_FOR_REQUESTER", "2027-01-04T07:30:00Z");
        statusChange(id, "WAITING_FOR_REQUESTER", "IN_PROGRESS", "2027-01-06T08:00:00Z");

        assertThat(service.countsFor(MANAGER).overdue()).isZero();
    }

    /** FS-02 R-09 (#122): resolved on Monday 13:00 and reopened on Wednesday 11:30, so 3.5 of 4 hours are used. */
    @Test
    void timeBetweenResolvedAndReopenedIsReadFromTheHistory() {
        UUID id = ticket("ASSIGNED", "HIGH", true, "2027-01-04T10:00:00Z");
        startOfWork(id, "2027-01-04T07:15:00Z");
        assertThat(service.countsFor(MANAGER).overdue()).isEqualTo(1);

        statusChange(id, "IN_PROGRESS", "RESOLVED", "2027-01-04T10:00:00Z");
        statusChange(id, "RESOLVED", "ASSIGNED", "2027-01-06T08:30:00Z");

        assertThat(service.countsFor(MANAGER).overdue()).isZero();
    }

    /** Submitted on Tuesday 20:00 and read at 22:00: only the outage counts outside business hours. */
    @Test
    void outageFlagIsReadFromTheTicket() {
        UUID id = ticket("ASSIGNED", "CRITICAL", true, null);
        jdbc.update("UPDATE tickets SET created_at = ? WHERE id = ?", time("2027-01-05T17:00:00Z"), id);
        DashboardService evening = new DashboardService(tickets, audit, calendar,
                Clock.fixed(Instant.parse("2027-01-05T19:00:00Z"), ZoneOffset.UTC));
        assertThat(evening.countsFor(MANAGER).overdue()).isZero();

        jdbc.update("UPDATE tickets SET campus_wide_outage = TRUE WHERE id = ?", id);
        entityManager.clear();

        assertThat(evening.countsFor(MANAGER).overdue()).isEqualTo(1);
    }

    @Test
    void noTicketsGiveZeroCounts() {
        assertThat(service.countsFor(MANAGER)).isEqualTo(new DashboardCounts(0, 0, 0, 0, 0));
    }

    @ParameterizedTest
    @EnumSource(value = Role.class, names = "MANAGER", mode = EnumSource.Mode.EXCLUDE)
    void otherRolesAreRejected(Role role) {
        assertThatThrownBy(() -> service.countsFor(TestUsers.current("other", role)))
                .isInstanceOf(AccessDeniedException.class);
    }

    @Test
    void missingUserIsRejected() {
        assertThatThrownBy(() -> service.countsFor(null)).isInstanceOf(AccessDeniedException.class);
    }

    @Test
    void publicHolidaysComeFromTheConfiguration() {
        assertThat(calendar.publicHolidays()).contains(LocalDate.of(2027, 1, 1));
    }

    /** #122: Ramazan Bayrami 9-11 March and Kurban Bayrami 16-19 May 2027 (Diyanet calendar). */
    @Test
    void religiousHolidaysOf2027AreConfigured() {
        assertThat(calendar.publicHolidays()).contains(
                LocalDate.of(2027, 3, 9), LocalDate.of(2027, 3, 10), LocalDate.of(2027, 3, 11),
                LocalDate.of(2027, 5, 16), LocalDate.of(2027, 5, 17), LocalDate.of(2027, 5, 18),
                LocalDate.of(2027, 5, 19));
    }

    private UUID ticket(String status, String priority, boolean assigned, String resolvedAt) {
        UUID id = UUID.randomUUID();
        jdbc.update("""
                INSERT INTO tickets (id, title, description, category, request_type, location, priority, status,
                                     requester_id, assignee_id, created_at, status_changed_at, resolved_at)
                VALUES (?, 'Test', 'Test', 'SOFTWARE', 'INCIDENT', 'Lab', ?, ?, ?, ?, ?, ?, ?)""",
                id, priority, status, user, assigned ? user : null, time(MONDAY_10), time(MONDAY_10),
                resolvedAt == null ? null : time(resolvedAt));
        return id;
    }

    private void startOfWork(UUID ticket, String at) {
        statusChange(ticket, "ASSIGNED", "IN_PROGRESS", at);
    }

    private void statusChange(UUID ticket, String from, String to, String at) {
        jdbc.update("""
                INSERT INTO ticket_audit (ticket_id, occurred_at, action, from_status, to_status, actor_id)
                VALUES (?, ?, 'STATUS_CHANGED', ?, ?, ?)""", ticket, time(at), from, to, user);
    }

    private static Timestamp time(String instant) {
        return Timestamp.from(Instant.parse(instant));
    }
}
