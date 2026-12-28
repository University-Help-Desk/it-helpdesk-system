package edu.university.helpdesk.acceptance;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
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
import edu.university.helpdesk.application.CreateTicketCommand;
import edu.university.helpdesk.application.CurrentUser;
import edu.university.helpdesk.application.DashboardService;
import edu.university.helpdesk.application.TicketCreationService;
import edu.university.helpdesk.application.TicketNotFoundException;
import edu.university.helpdesk.application.TicketRef;
import edu.university.helpdesk.application.TicketService;
import edu.university.helpdesk.domain.AuditAction;
import edu.university.helpdesk.domain.AuditEntry;
import edu.university.helpdesk.domain.BusinessCalendar;
import edu.university.helpdesk.domain.CancellationReason;
import edu.university.helpdesk.domain.Category;
import edu.university.helpdesk.domain.DashboardCounts;
import edu.university.helpdesk.domain.InvalidTicketException;
import edu.university.helpdesk.domain.InvalidTransitionException;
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
 * Automated acceptance scenarios {@code AT-01}..{@code AT-03} (#39, BL-38, CC-32) implementing
 * {@code SC-01}..{@code SC-03} ({@code docs/requirements/scenarios.md}) end-to-end against PostgreSQL
 * with a controlled {@code Europe/Istanbul} {@link Clock} (ADR-002).
 *
 * <p>Every service call commits its own transaction, matching production behavior. Synthetic seed
 * accounts only; ticket and audit rows are cleared before and after each scenario.
 */
@SpringBootTest(webEnvironment = WebEnvironment.NONE)
@Import({ TestcontainersConfiguration.class, AcceptanceScenariosIntegrationTests.ControlledClockConfig.class })
class AcceptanceScenariosIntegrationTests {

    private static final ZoneId ISTANBUL = ZoneId.of("Europe/Istanbul");

    private static final CurrentUser REQUESTER_1 = TestUsers.current("requester1", Role.REQUESTER);
    private static final CurrentUser REQUESTER_2 = TestUsers.current("requester2", Role.REQUESTER);
    private static final CurrentUser TECH_1 = TestUsers.current("tech1", Role.TECHNICIAN);
    private static final CurrentUser TECH_2 = TestUsers.current("tech2", Role.TECHNICIAN);
    private static final CurrentUser MANAGER_1 = TestUsers.current("manager1", Role.MANAGER);

    @TestConfiguration
    static class ControlledClockConfig {

        @Bean
        @Primary
        MutableClock controlledClock() {
            return new MutableClock(at("2027-01-04T10:00:00"), ISTANBUL);
        }
    }

    /** Thread-safe controllable clock for deterministic acceptance scenarios (ADR-002). */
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
    private TicketService service;

    @Autowired
    private DashboardService dashboard;

    @Autowired
    private BusinessCalendar calendar;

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

    /**
     * AT-01 (SC-01, #39 / CC-32): normal ticket lifecycle from submission through triage, assignment,
     * work start, requester pause/resume, resolution with note, and requester confirmation to closure,
     * alongside manager dashboard counts and chronological audit history.
     *
     * <p>Covers: UR-01..UR-05, UR-07; SR-01..SR-10, SR-13, SR-15.
     */
    @Test
    void at01_sc01_normalTicketLifecycleFromSubmissionToClosure() {
        clock.set(at("2027-01-04T10:00:00"));

        // Exception E1 (SR-01): blank title rejected and persists 0 tickets.
        InvalidTicketException blankTitle = assertThrows(InvalidTicketException.class,
                () -> creation.createTicketFor(new CreateTicketCommand(
                        "   ",
                        "Classroom projector stays blank when lecturer connects laptop.",
                        Category.CLASSROOM_EQUIPMENT,
                        RequestType.INCIDENT,
                        "Building B, Room 204",
                        true), REQUESTER_1));
        assertThat(blankTitle.getField()).isEqualTo("title");
        assertThat(tickets.count()).isZero();

        // Step 1 (10:00:00) – Submit (SR-01..SR-03)
        UUID id = creation.createTicketFor(new CreateTicketCommand(
                "Projector has no HDMI signal",
                "Classroom projector stays blank when lecturer connects laptop.",
                Category.CLASSROOM_EQUIPMENT,
                RequestType.INCIDENT,
                "Building B, Room 204",
                true), REQUESTER_1).getId();
        TicketRef ref = new TicketRef(id, 0);

        TicketEntity created = row(id);
        assertThat(created.getStatus()).isEqualTo(Status.OPEN);
        assertThat(created.getPriority()).isEqualTo(Priority.UNSET);
        assertThat(created.getCreatedAt()).isEqualTo(at("2027-01-04T10:00:00"));
        assertThat(created.getReopenCount()).isZero();
        assertThat(dashboard.countsFor(MANAGER_1)).isEqualTo(new DashboardCounts(1, 1, 0, 0, 0));

        // Step 2 (10:05:00) – Triage & Assign (SR-04, SR-06, FS-01 T-01)
        clock.set(at("2027-01-04T10:05:00"));
        ref = service.changePriority(ref, Priority.HIGH, MANAGER_1);
        ref = service.assign(ref, "tech1", null, MANAGER_1);

        assertThat(row(id).getStatus()).isEqualTo(Status.ASSIGNED);
        assertThat(row(id).getPriority()).isEqualTo(Priority.HIGH);
        assertThat(row(id).getAssigneeId()).isEqualTo(TECH_1.id());
        assertThat(dashboard.countsFor(MANAGER_1)).isEqualTo(new DashboardCounts(1, 0, 0, 0, 0));

        // Step 3 (10:15:00) – Start Work (FS-01 T-02, FS-02 R-05)
        clock.set(at("2027-01-04T10:15:00"));
        ref = service.changeStatus(ref, Status.IN_PROGRESS, TECH_1);
        assertThat(row(id).getStatus()).isEqualTo(Status.IN_PROGRESS);

        // Step 4 (10:30:00) – Request Info / Pause (SR-08, FS-01 T-03)
        clock.set(at("2027-01-04T10:30:00"));
        ref = service.changeStatus(ref, Status.WAITING_FOR_REQUESTER, TECH_1);
        assertThat(row(id).getStatus()).isEqualTo(Status.WAITING_FOR_REQUESTER);

        // Step 5 (11:30:00) – Resume (SR-08, FS-01 T-04)
        clock.set(at("2027-01-04T11:30:00"));
        ref = service.changeStatus(ref, Status.IN_PROGRESS, REQUESTER_1);
        assertThat(row(id).getStatus()).isEqualTo(Status.IN_PROGRESS);

        // Exception E2 (SR-07): blank resolution note rejected with E-03, state unchanged
        clock.set(at("2027-01-04T13:00:00"));
        TicketRef beforeInvalidResolve = ref;
        InvalidTransitionException blankNote = assertThrows(InvalidTransitionException.class,
                () -> service.resolve(beforeInvalidResolve, "   ", TECH_1));
        assertThat(blankNote.getCode()).isEqualTo("E-03");
        assertThat(row(id).getStatus()).isEqualTo(Status.IN_PROGRESS);

        // Step 6 (13:00:00) – Resolve (SR-07, FS-01 T-06)
        ref = service.resolve(ref, "Replaced damaged HDMI cable in lectern and verified display output", TECH_1);
        TicketEntity resolved = row(id);
        assertThat(resolved.getStatus()).isEqualTo(Status.RESOLVED);
        assertThat(resolved.getResolutionNote())
                .isEqualTo("Replaced damaged HDMI cable in lectern and verified display output");
        assertThat(resolved.getResolvedAt()).isEqualTo(at("2027-01-04T13:00:00"));
        assertThat(dashboard.countsFor(MANAGER_1)).isEqualTo(new DashboardCounts(0, 0, 0, 1, 1));

        // Step 7 (13:15:00) – Confirm & Close (SR-10, FS-01 T-07)
        clock.set(at("2027-01-04T13:15:00"));
        ref = service.changeStatus(ref, Status.CLOSED, REQUESTER_1);

        // Final state & chronological audit trail (SR-09)
        TicketEntity closed = row(id);
        assertThat(closed.getStatus()).isEqualTo(Status.CLOSED);
        assertThat(closed.getPriority()).isEqualTo(Priority.HIGH);
        assertThat(closed.getAssigneeId()).isEqualTo(TECH_1.id());
        assertThat(closed.getReopenCount()).isZero();
        assertThat(closed.getVersion()).isEqualTo(ref.version());

        List<AuditEntry> trail = history(id);
        assertThat(trail).extracting(AuditEntry::action).containsExactly(
                AuditAction.CREATED,
                AuditAction.PRIORITY_CHANGED,
                AuditAction.ASSIGNED,
                AuditAction.STATUS_CHANGED,
                AuditAction.STATUS_CHANGED,
                AuditAction.STATUS_CHANGED,
                AuditAction.STATUS_CHANGED,
                AuditAction.STATUS_CHANGED);
        assertThat(trail).extracting(AuditEntry::occurredAt).containsExactly(
                at("2027-01-04T10:00:00"),
                at("2027-01-04T10:05:00"),
                at("2027-01-04T10:05:00"),
                at("2027-01-04T10:15:00"),
                at("2027-01-04T10:30:00"),
                at("2027-01-04T11:30:00"),
                at("2027-01-04T13:00:00"),
                at("2027-01-04T13:15:00"));
    }

    /**
     * AT-02 (SC-02, #39 / CC-32): unauthorized and invalid actions are rejected with their
     * specified error codes, leaving ticket state, versions, and audit history untouched.
     *
     * <p>Covers: UR-03..UR-05; SR-04..SR-06, SR-11, SR-12, SR-16, NFR-03.
     */
    @Test
    void at02_sc02_unauthorizedAndInvalidTransitionsLeaveStateUnchanged() {
        clock.set(at("2027-01-04T09:00:00"));

        // T-2001: Open, Unset, unassigned, requester1
        UUID t2001 = creation.createTicketFor(new CreateTicketCommand(
                "Wi-Fi drops in library", "Signal drops every 10 minutes",
                Category.NETWORK_WIFI, RequestType.INCIDENT, "Library 2F", false), REQUESTER_1).getId();
        TicketRef ref2001 = new TicketRef(t2001, 0);

        // T-2002: In Progress, Medium, assigned to tech1, requester1
        UUID t2002 = creation.createTicketFor(new CreateTicketCommand(
                "VPN client fails", "Error 412 on campus VPN",
                Category.SOFTWARE, RequestType.INCIDENT, "Faculty Office 102", false), REQUESTER_1).getId();
        TicketRef ref2002 = new TicketRef(t2002, 0);
        ref2002 = service.changePriority(ref2002, Priority.MEDIUM, MANAGER_1);
        ref2002 = service.assign(ref2002, "tech1", null, MANAGER_1);
        ref2002 = service.changeStatus(ref2002, Status.IN_PROGRESS, TECH_1);

        // T-2003: Closed at 12:00:00, Low, assigned to tech1, requester1, reopenCount = 2
        UUID t2003 = creation.createTicketFor(new CreateTicketCommand(
                "Printer jam", "Tray 2 jams repeatedly",
                Category.HARDWARE, RequestType.INCIDENT, "Lab 101", false), REQUESTER_1).getId();
        TicketRef ref2003 = new TicketRef(t2003, 0);
        ref2003 = service.changePriority(ref2003, Priority.LOW, MANAGER_1);
        ref2003 = service.assign(ref2003, "tech1", null, MANAGER_1);
        for (int i = 0; i < 2; i++) {
            ref2003 = service.changeStatus(ref2003, Status.IN_PROGRESS, TECH_1);
            ref2003 = service.resolve(ref2003, "Cleared jam attempt " + (i + 1), TECH_1);
            ref2003 = service.changeStatus(ref2003, Status.ASSIGNED, REQUESTER_1);
        }
        ref2003 = service.changeStatus(ref2003, Status.IN_PROGRESS, TECH_1);
        ref2003 = service.resolve(ref2003, "Replaced pickup roller", TECH_1);
        clock.set(at("2027-01-04T12:00:00"));
        ref2003 = service.changeStatus(ref2003, Status.CLOSED, REQUESTER_1);

        // Snapshot before all 6 rejected attempts at 14:00:00
        clock.set(at("2027-01-04T14:00:00"));
        List<AuditEntry> h2001Before = history(t2001);
        List<AuditEntry> h2002Before = history(t2002);
        List<AuditEntry> h2003Before = history(t2003);
        TicketRef snap2001 = ref2001;
        TicketRef snap2002 = ref2002;
        TicketRef snap2003 = ref2003;

        // Step 1 – Invalid transition (E-01, SR-05): tech1 skips Resolved (In Progress -> Closed)
        InvalidTransitionException step1 = assertThrows(InvalidTransitionException.class,
                () -> service.changeStatus(snap2002, Status.CLOSED, TECH_1));
        assertThat(step1.getCode()).isEqualTo("E-01");

        // Step 2 – Unauthorized ownership (E-02, SR-05, SR-16): tech2 tries to resolve tech1's ticket
        InvalidTransitionException step2 = assertThrows(InvalidTransitionException.class,
                () -> service.resolve(snap2002, "Fixed", TECH_2));
        assertThat(step2.getCode()).isEqualTo("E-02");

        // Step 3 – Unauthorized priority change (E-02, SR-04, SR-16): requester1 sets Critical
        InvalidTransitionException step3 = assertThrows(InvalidTransitionException.class,
                () -> service.changePriority(snap2001, Priority.CRITICAL, REQUESTER_1));
        assertThat(step3.getCode()).isEqualTo("E-02");

        // Step 4 – Reassignment without justification (SR-06): tech1 reassigns to tech2 with blank reason
        InvalidTicketException step4 = assertThrows(InvalidTicketException.class,
                () -> service.assign(snap2002, "tech2", "", TECH_1));
        assertThat(step4.getField()).isEqualTo("reason");

        // Step 5 – Reopen limit exceeded (E-05, SR-11): requester1 attempts 3rd reopen on T-2003
        InvalidTransitionException step5 = assertThrows(InvalidTransitionException.class,
                () -> service.changeStatus(snap2003, Status.ASSIGNED, REQUESTER_1));
        assertThat(step5.getCode()).isEqualTo("E-05");

        // Step 6 – Cancel by non-owner (E-02) and from Closed (E-01) (SR-12, FS-01 T-09)
        InvalidTransitionException step6NonOwner = assertThrows(InvalidTransitionException.class,
                () -> service.cancel(snap2001, CancellationReason.NO_LONGER_NEEDED, null, REQUESTER_2));
        assertThat(step6NonOwner.getCode()).isEqualTo("E-02");

        InvalidTransitionException step6Closed = assertThrows(InvalidTransitionException.class,
                () -> service.cancel(snap2003, CancellationReason.NO_LONGER_NEEDED, null, REQUESTER_1));
        assertThat(step6Closed.getCode()).isEqualTo("E-01");

        // Exception E2 – Non-existent ticket (E-06)
        TicketNotFoundException notFound = assertThrows(TicketNotFoundException.class,
                () -> service.changeStatus(new TicketRef(UUID.randomUUID(), 0), Status.IN_PROGRESS, TECH_1));
        assertThat(notFound.getCode()).isEqualTo("E-06");

        // Final state: 0 state changes, 0 version bumps, 0 stray audit entries
        TicketEntity end2001 = row(t2001);
        assertThat(end2001.getStatus()).isEqualTo(Status.OPEN);
        assertThat(end2001.getPriority()).isEqualTo(Priority.UNSET);
        assertThat(end2001.getAssigneeId()).isNull();
        assertThat(end2001.getVersion()).isEqualTo(snap2001.version());
        assertThat(history(t2001)).isEqualTo(h2001Before);

        TicketEntity end2002 = row(t2002);
        assertThat(end2002.getStatus()).isEqualTo(Status.IN_PROGRESS);
        assertThat(end2002.getPriority()).isEqualTo(Priority.MEDIUM);
        assertThat(end2002.getAssigneeId()).isEqualTo(TECH_1.id());
        assertThat(end2002.getVersion()).isEqualTo(snap2002.version());
        assertThat(history(t2002)).isEqualTo(h2002Before);

        TicketEntity end2003 = row(t2003);
        assertThat(end2003.getStatus()).isEqualTo(Status.CLOSED);
        assertThat(end2003.getReopenCount()).isEqualTo(2);
        assertThat(end2003.getVersion()).isEqualTo(snap2003.version());
        assertThat(history(t2003)).isEqualTo(h2003Before);
    }

    /**
     * AT-03 (SC-03, #39 / CC-32): exact deadline boundary with controlled {@link Clock},
     * {@code CHG-01} one-level automatic escalation ({@code High -> Critical}, {@code campusWideOutage = false}),
     * late response clearing active overdue, and concurrent duplicate resolve conflict ({@code NFR-02}, {@code ADR-003}).
     *
     * <p>Covers: UR-06, UR-07; SR-05, SR-07, SR-09, SR-13, SR-14 v1.1, SR-15, NFR-02, NFR-05.
     */
    @Test
    void at03_sc03_overdueBoundaryEscalationAndConcurrentResolveConflict() throws Exception {
        // Initial state: T-3001 submitted Mon 2027-01-04 10:00:00, High, assigned to tech1 at 10:05:00
        clock.set(at("2027-01-04T10:00:00"));
        UUID id = creation.createTicketFor(new CreateTicketCommand(
                "Print spooler unresponsive", "Department printer queue frozen",
                Category.HARDWARE, RequestType.INCIDENT, "Building C, Room 105", false), REQUESTER_1).getId();
        TicketRef ref = new TicketRef(id, 0);

        clock.set(at("2027-01-04T10:05:00"));
        ref = service.changePriority(ref, Priority.HIGH, MANAGER_1);
        ref = service.assign(ref, "tech1", null, MANAGER_1);

        // Step 1 (10:47:59) – Before 80% threshold: not overdue, does not escalate
        clock.set(at("2027-01-04T10:47:59"));
        assertThat(dashboard.countsFor(MANAGER_1).overdue()).isZero();
        assertThat(restoreDomainTicket(id).escalateIfOverdue(clock.instant(), calendar)).isFalse();

        // Step 2 (10:48:00) – Exact 80% threshold: warning, not yet overdue
        clock.set(at("2027-01-04T10:48:00"));
        assertThat(dashboard.countsFor(MANAGER_1).overdue()).isZero();
        assertThat(restoreDomainTicket(id).escalateIfOverdue(clock.instant(), calendar)).isFalse();

        // Step 3 (11:00:00) – Exact response deadline (FS-02 A-16): still NOT overdue
        clock.set(at("2027-01-04T11:00:00"));
        assertThat(dashboard.countsFor(MANAGER_1).overdue()).isZero();
        assertThat(restoreDomainTicket(id).escalateIfOverdue(clock.instant(), calendar)).isFalse();

        // Step 4 (11:00:01) – One second past response deadline: Overdue + CHG-01 auto-escalation once
        clock.set(at("2027-01-04T11:00:01"));
        assertThat(dashboard.countsFor(MANAGER_1).overdue()).isEqualTo(1);

        Ticket overdueDomain = restoreDomainTicket(id);
        assertThat(overdueDomain.escalateIfOverdue(clock.instant(), calendar)).isTrue();
        assertThat(overdueDomain.getPriority()).isEqualTo(Priority.CRITICAL);
        assertThat(overdueDomain.isCampusWideOutage()).isFalse(); // CF-01 safeguard
        assertThat(overdueDomain.getAssigneeId()).isEqualTo(TECH_1.id());
        assertThat(overdueDomain.isAutoEscalated()).isTrue();
        assertThat(overdueDomain.getHistory().getLast().isBySystem()).isTrue();
        assertThat(overdueDomain.getHistory().getLast().action()).isEqualTo(AuditAction.PRIORITY_CHANGED);
        // At-most-once escalation guard
        assertThat(overdueDomain.escalateIfOverdue(at("2027-01-04T12:00:01"), calendar)).isFalse();

        // Step 5 (11:10:00) – Late response: Assigned -> In Progress clears active response overdue
        clock.set(at("2027-01-04T11:10:00"));
        ref = service.changeStatus(ref, Status.IN_PROGRESS, TECH_1);
        assertThat(dashboard.countsFor(MANAGER_1).overdue()).isZero();

        // Step 6 (14:00:01) – Past resolution deadline + concurrent duplicate resolve conflict (NFR-02, ADR-003)
        clock.set(at("2027-01-04T14:00:01"));
        assertThat(dashboard.countsFor(MANAGER_1).overdue()).isEqualTo(1);

        TicketRef staleRef = ref;
        CountDownLatch ready = new CountDownLatch(2);
        CountDownLatch start = new CountDownLatch(1);
        List<Object> outcomes = new ArrayList<>();

        ExecutorService pool = Executors.newFixedThreadPool(2);
        try {
            Future<Object> threadA = pool.submit(() -> runConcurrentResolve(ready, start, staleRef));
            Future<Object> threadB = pool.submit(() -> runConcurrentResolve(ready, start, staleRef));
            assertThat(ready.await(5, TimeUnit.SECONDS)).isTrue();
            start.countDown();
            outcomes.add(threadA.get(10, TimeUnit.SECONDS));
            outcomes.add(threadB.get(10, TimeUnit.SECONDS));
        } finally {
            pool.shutdownNow();
        }

        List<TicketRef> successes = outcomes.stream()
                .filter(TicketRef.class::isInstance)
                .map(TicketRef.class::cast)
                .toList();
        List<InvalidTransitionException> conflicts = outcomes.stream()
                .filter(InvalidTransitionException.class::isInstance)
                .map(InvalidTransitionException.class::cast)
                .toList();

        assertThat(successes).hasSize(1);
        assertThat(conflicts).hasSize(1);
        assertThat(conflicts.getFirst().getCode()).isEqualTo("E-01");

        TicketEntity finalRow = row(id);
        assertThat(finalRow.getStatus()).isEqualTo(Status.RESOLVED);
        assertThat(finalRow.getResolutionNote()).isEqualTo("Cleared print spooler and restarted service");
        assertThat(finalRow.getVersion()).isEqualTo(staleRef.version() + 1);

        long resolvedAuditEntries = history(id).stream()
                .filter(e -> e.action() == AuditAction.STATUS_CHANGED && e.toStatus() == Status.RESOLVED)
                .count();
        assertThat(resolvedAuditEntries).isEqualTo(1);

        // Finished ticket is no longer actively overdue; daily Resolved count incremented by 1
        DashboardCounts afterResolve = dashboard.countsFor(MANAGER_1);
        assertThat(afterResolve.overdue()).isZero();
        assertThat(afterResolve.resolvedToday()).isEqualTo(1);
    }

    /**
     * AT-03 exceptions E1 & E2 (SC-03, #39 / CC-32): holiday/weekend business-time rollover
     * ({@code 2027-01-01} public holiday) and 24/7 Critical campus-wide outage clock on a weekend.
     */
    @Test
    void at03_sc03_exceptions_holidayRolloverAnd24x7CampusOutage() {
        // Exception E1: Medium submitted Thu 2026-12-31 16:00:00 (1.5h Thu + 2.5h Mon = Mon 2027-01-04 11:00:00)
        clock.set(at("2026-12-31T16:00:00"));
        UUID holidayTicket = creation.createTicketFor(new CreateTicketCommand(
                "Software license renewal", "MATLAB seat expired",
                Category.SOFTWARE, RequestType.SERVICE_REQUEST, "Lab 301", false), REQUESTER_1).getId();
        service.changePriority(new TicketRef(holidayTicket, 0), Priority.MEDIUM, MANAGER_1);

        clock.set(at("2027-01-04T11:00:00"));
        assertThat(dashboard.countsFor(MANAGER_1).overdue()).isZero();

        clock.set(at("2027-01-04T11:00:01"));
        assertThat(dashboard.countsFor(MANAGER_1).overdue()).isEqualTo(1);

        clearTickets();

        // Exception E2: Critical campus-wide outage submitted Sat 2027-01-09 03:00:00 (24/7 -> 03:15:00 response)
        clock.set(at("2027-01-09T03:00:00"));
        UUID outageTicket = creation.createTicketFor(new CreateTicketCommand(
                "Campus core network down", "All buildings lost connectivity",
                Category.NETWORK_WIFI, RequestType.INCIDENT, "Campus-wide", true), REQUESTER_1).getId();
        TicketRef outageRef = service.changePriority(new TicketRef(outageTicket, 0), Priority.CRITICAL, MANAGER_1);
        service.setCampusWideOutage(outageRef, true, MANAGER_1);

        clock.set(at("2027-01-09T03:15:00"));
        assertThat(dashboard.countsFor(MANAGER_1).overdue()).isZero();

        clock.set(at("2027-01-09T03:15:01"));
        assertThat(dashboard.countsFor(MANAGER_1).overdue()).isEqualTo(1);
    }

    private Object runConcurrentResolve(CountDownLatch ready, CountDownLatch start, TicketRef staleRef)
            throws InterruptedException {
        ready.countDown();
        start.await(5, TimeUnit.SECONDS);
        try {
            return service.resolve(staleRef, "Cleared print spooler and restarted service", TECH_1);
        } catch (InvalidTransitionException ex) {
            return ex;
        }
    }

    private TicketEntity row(UUID id) {
        return tickets.findById(id).orElseThrow();
    }

    private List<AuditEntry> history(UUID id) {
        return audit.findByTicketIdOrderByIdAsc(id).stream().map(TicketAuditEntity::toEntry).toList();
    }

    private Ticket restoreDomainTicket(UUID id) {
        return row(id).toTicket(history(id));
    }

    private static Instant at(String localDateTime) {
        return LocalDateTime.parse(localDateTime).atZone(ISTANBUL).toInstant();
    }
}
