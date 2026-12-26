package edu.university.helpdesk.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

/**
 * BL-24 (#24) / SR-04 / UR-02 / DT-01 R7–R15, E-07..E-09, A-17..A-20.
 * Verifies classification, priority assignment/updates, campus-wide outage rules,
 * role authorization, finished-ticket locking, and full state preservation on failure.
 */
class TicketPriorityAndClassificationTest {

    private static final Instant CREATED = Instant.parse("2027-01-04T07:00:00Z");
    private static final Instant ASSIGNED_AT = Instant.parse("2027-01-04T08:00:00Z");
    private static final Instant TRIAGED_AT = Instant.parse("2027-01-04T08:15:00Z");
    private static final Instant UPDATED_AT = Instant.parse("2027-01-04T09:00:00Z");

    private static final UserAccount MANAGER = new UserAccount(
            UUID.fromString("00000000-0000-0000-0000-0000000000a1"), Role.MANAGER, true);
    private static final UserAccount TECH = new UserAccount(
            UUID.fromString("00000000-0000-0000-0000-0000000000b1"), Role.TECHNICIAN, true);
    private static final UserAccount REQUESTER = new UserAccount(
            UUID.fromString("00000000-0000-0000-0000-0000000000c1"), Role.REQUESTER, true);
    private static final UserAccount INACTIVE_MANAGER = new UserAccount(
            UUID.fromString("00000000-0000-0000-0000-0000000000a2"), Role.MANAGER, false);
    private static final UserAccount INACTIVE_TECH = new UserAccount(
            UUID.fromString("00000000-0000-0000-0000-0000000000b2"), Role.TECHNICIAN, false);

    private static Ticket openTicket() {
        return Ticket.create("Campus Wi-Fi down", "No signal in Library floor 2.",
                Category.NETWORK_WIFI, RequestType.INCIDENT, "Library Floor 2", true, CREATED, REQUESTER.id());
    }

    private static Ticket ticketIn(Status status) {
        Ticket ticket = openTicket();
        if (status == Status.OPEN) {
            return ticket;
        }
        if (status == Status.CANCELLED) {
            ticket.changeStatus(Status.CANCELLED, Role.REQUESTER);
            return ticket;
        }
        ticket.assign(MANAGER, TECH, null, ASSIGNED_AT);
        if (status == Status.ASSIGNED) {
            return ticket;
        }
        ticket.changeStatus(Status.IN_PROGRESS, Role.TECHNICIAN);
        switch (status) {
            case WAITING_FOR_REQUESTER -> ticket.changeStatus(Status.WAITING_FOR_REQUESTER, Role.TECHNICIAN);
            case RESOLVED -> ticket.changeStatus(Status.RESOLVED, Role.TECHNICIAN);
            case CLOSED -> {
                ticket.changeStatus(Status.RESOLVED, Role.TECHNICIAN);
                ticket.changeStatus(Status.CLOSED, Role.REQUESTER);
            }
            default -> { }
        }
        return ticket;
    }

    private record Snapshot(
            Category category,
            RequestType requestType,
            Priority priority,
            boolean campusWideOutage,
            UUID campusWideOutageSetById,
            Instant campusWideOutageSetAt,
            UUID prioritySetById,
            Instant prioritySetAt,
            Status status) {
        static Snapshot of(Ticket t) {
            return new Snapshot(t.getCategory(), t.getRequestType(), t.getPriority(),
                    t.isCampusWideOutage(), t.getCampusWideOutageSetById(), t.getCampusWideOutageSetAt(),
                    t.getPrioritySetById(), t.getPrioritySetAt(), t.getStatus());
        }
    }

    // ---- DT-01 R7: authorized priority setting and updates ----

    @ParameterizedTest
    @EnumSource(value = Priority.class, names = {"LOW", "MEDIUM", "HIGH", "CRITICAL"})
    void managerSetsPriorityFromUnsetOnOpenTicket(Priority target) {
        Ticket ticket = openTicket();

        ticket.changePriority(target, MANAGER, TRIAGED_AT);

        assertEquals(target, ticket.getPriority());
        assertEquals(MANAGER.id(), ticket.getPrioritySetById());
        assertEquals(TRIAGED_AT, ticket.getPrioritySetAt());
        assertFalse(ticket.isCampusWideOutage());
    }

    @ParameterizedTest
    @EnumSource(value = Status.class, names = {"OPEN", "ASSIGNED", "IN_PROGRESS", "WAITING_FOR_REQUESTER"})
    void technicianChangesPriorityOnRunningOrPausedTicket(Status status) {
        Ticket ticket = ticketIn(status);

        ticket.changePriority(Priority.HIGH, TECH, TRIAGED_AT);

        assertEquals(Priority.HIGH, ticket.getPriority());
        assertEquals(TECH.id(), ticket.getPrioritySetById());
        assertEquals(TRIAGED_AT, ticket.getPrioritySetAt());
        assertEquals(status, ticket.getStatus());
    }

    @Test
    void managerUpdatesExistingPriorityToAnotherLevel() {
        Ticket ticket = openTicket();
        ticket.changePriority(Priority.MEDIUM, TECH, TRIAGED_AT);

        ticket.changePriority(Priority.CRITICAL, MANAGER, UPDATED_AT);

        assertEquals(Priority.CRITICAL, ticket.getPriority());
        assertEquals(MANAGER.id(), ticket.getPrioritySetById());
        assertEquals(UPDATED_AT, ticket.getPrioritySetAt());
    }

    // ---- DT-01 E-09: invalid priority values (null / UNSET) ----

    @Test
    void settingPriorityToUnsetIsRejectedWithE09AndLeavesTicketUnchanged() {
        Ticket ticket = openTicket();
        ticket.changePriority(Priority.HIGH, MANAGER, TRIAGED_AT);
        Snapshot before = Snapshot.of(ticket);

        InvalidTransitionException ex = assertThrows(InvalidTransitionException.class,
                () -> ticket.changePriority(Priority.UNSET, MANAGER, UPDATED_AT));

        assertEquals("E-09", ex.getCode());
        assertEquals(before, Snapshot.of(ticket));
    }

    @Test
    void settingPriorityToNullIsRejectedWithE09AndLeavesTicketUnchanged() {
        Ticket ticket = openTicket();
        Snapshot before = Snapshot.of(ticket);

        InvalidTransitionException ex = assertThrows(InvalidTransitionException.class,
                () -> ticket.changePriority(null, MANAGER, TRIAGED_AT));

        assertEquals("E-09", ex.getCode());
        assertEquals(before, Snapshot.of(ticket));
    }

    // ---- DT-01 R8: unauthorized actors rejected and state preserved ----

    @Test
    void requesterCannotSetOrChangePriorityAndStateIsPreserved() {
        Ticket ticket = openTicket();
        Snapshot before = Snapshot.of(ticket);

        InvalidTransitionException ex = assertThrows(InvalidTransitionException.class,
                () -> ticket.changePriority(Priority.CRITICAL, REQUESTER, TRIAGED_AT));

        assertEquals("E-02", ex.getCode());
        assertEquals(before, Snapshot.of(ticket));
        assertNull(ticket.getPrioritySetById());
    }

    @Test
    void inactiveTechnicianOrManagerCannotChangePriority() {
        Ticket ticket = openTicket();
        Snapshot before = Snapshot.of(ticket);

        InvalidTransitionException techEx = assertThrows(InvalidTransitionException.class,
                () -> ticket.changePriority(Priority.HIGH, INACTIVE_TECH, TRIAGED_AT));
        InvalidTransitionException mgrEx = assertThrows(InvalidTransitionException.class,
                () -> ticket.changePriority(Priority.HIGH, INACTIVE_MANAGER, TRIAGED_AT));

        assertEquals("E-02", techEx.getCode());
        assertEquals("E-02", mgrEx.getCode());
        assertEquals(before, Snapshot.of(ticket));
    }

    @Test
    void requesterGetsE02EvenOnFinishedTicketBecauseActorCheckRunsFirst() {
        Ticket ticket = ticketIn(Status.CLOSED);
        Snapshot before = Snapshot.of(ticket);

        InvalidTransitionException ex = assertThrows(InvalidTransitionException.class,
                () -> ticket.changePriority(Priority.HIGH, REQUESTER, UPDATED_AT));

        assertEquals("E-02", ex.getCode());
        assertEquals(before, Snapshot.of(ticket));
    }

    // ---- DT-01 R9 (A-18): finished tickets reject priority changes ----

    @ParameterizedTest
    @EnumSource(value = Status.class, names = {"RESOLVED", "CLOSED", "CANCELLED"})
    void finishedTicketRejectsPriorityChangeEvenByManager(Status finishedStatus) {
        Ticket ticket = ticketIn(finishedStatus);
        Snapshot before = Snapshot.of(ticket);

        InvalidTransitionException ex = assertThrows(InvalidTransitionException.class,
                () -> ticket.changePriority(Priority.HIGH, MANAGER, UPDATED_AT));

        assertEquals("E-01", ex.getCode());
        assertEquals(before, Snapshot.of(ticket));
    }

    @Test
    void reopenedTicketAllowsPriorityChangeAgain() {
        Ticket ticket = ticketIn(Status.RESOLVED);
        ticket.changeStatus(Status.ASSIGNED, MANAGER, UPDATED_AT);

        ticket.changePriority(Priority.HIGH, MANAGER, UPDATED_AT);

        assertEquals(Priority.HIGH, ticket.getPriority());
        assertEquals(MANAGER.id(), ticket.getPrioritySetById());
    }

    // ---- DT-01 R10–R15 (A-17, E-07, E-08): campusWideOutage rules ----

    @Test
    void loweringCriticalTicketWithCampusWideOutageClearsFlagAutomatically() {
        Ticket ticket = openTicket();
        ticket.changePriority(Priority.CRITICAL, MANAGER, TRIAGED_AT);
        ticket.setCampusWideOutage(true, MANAGER, TRIAGED_AT);
        assertTrue(ticket.isCampusWideOutage());

        ticket.changePriority(Priority.HIGH, TECH, UPDATED_AT);

        assertEquals(Priority.HIGH, ticket.getPriority());
        assertFalse(ticket.isCampusWideOutage());
        assertEquals(TECH.id(), ticket.getCampusWideOutageSetById());
        assertEquals(UPDATED_AT, ticket.getCampusWideOutageSetAt());
    }

    @Test
    void keepingCriticalPriorityPreservesCampusWideOutageFlag() {
        Ticket ticket = openTicket();
        ticket.changePriority(Priority.CRITICAL, MANAGER, TRIAGED_AT);
        ticket.setCampusWideOutage(true, MANAGER, TRIAGED_AT);

        ticket.changePriority(Priority.CRITICAL, TECH, UPDATED_AT);

        assertEquals(Priority.CRITICAL, ticket.getPriority());
        assertTrue(ticket.isCampusWideOutage());
    }

    @Test
    void authorizedActorCanSetAndClearCampusWideOutageOnCriticalTicket() {
        Ticket ticket = ticketIn(Status.WAITING_FOR_REQUESTER);
        ticket.changePriority(Priority.CRITICAL, TECH, TRIAGED_AT);

        ticket.setCampusWideOutage(true, TECH, TRIAGED_AT);
        assertTrue(ticket.isCampusWideOutage());
        assertEquals(TECH.id(), ticket.getCampusWideOutageSetById());
        assertEquals(TRIAGED_AT, ticket.getCampusWideOutageSetAt());

        ticket.setCampusWideOutage(false, MANAGER, UPDATED_AT);
        assertFalse(ticket.isCampusWideOutage());
        assertEquals(MANAGER.id(), ticket.getCampusWideOutageSetById());
        assertEquals(UPDATED_AT, ticket.getCampusWideOutageSetAt());
    }

    @ParameterizedTest
    @EnumSource(value = Priority.class, names = {"UNSET", "LOW", "MEDIUM", "HIGH"})
    void settingCampusWideOutageOnNonCriticalTicketIsRejectedWithE07(Priority nonCritical) {
        Ticket ticket = openTicket();
        if (nonCritical != Priority.UNSET) {
            ticket.changePriority(nonCritical, MANAGER, TRIAGED_AT);
        }
        Snapshot before = Snapshot.of(ticket);

        InvalidTransitionException ex = assertThrows(InvalidTransitionException.class,
                () -> ticket.setCampusWideOutage(true, MANAGER, UPDATED_AT));

        assertEquals("E-07", ex.getCode());
        assertEquals(before, Snapshot.of(ticket));
    }

    @Test
    void clearingCampusWideOutageOnNonCriticalTicketIsNoOp() {
        Ticket ticket = openTicket();
        ticket.changePriority(Priority.MEDIUM, MANAGER, TRIAGED_AT);
        Snapshot before = Snapshot.of(ticket);

        ticket.setCampusWideOutage(false, TECH, UPDATED_AT);

        assertEquals(before, Snapshot.of(ticket));
    }

    @Test
    void requesterCannotSetOrClearCampusWideOutageAndGetsE08() {
        Ticket ticket = openTicket();
        ticket.changePriority(Priority.CRITICAL, MANAGER, TRIAGED_AT);
        ticket.setCampusWideOutage(true, MANAGER, TRIAGED_AT);
        Snapshot before = Snapshot.of(ticket);

        InvalidTransitionException setEx = assertThrows(InvalidTransitionException.class,
                () -> ticket.setCampusWideOutage(true, REQUESTER, UPDATED_AT));
        InvalidTransitionException clearEx = assertThrows(InvalidTransitionException.class,
                () -> ticket.setCampusWideOutage(false, REQUESTER, UPDATED_AT));

        assertEquals("E-08", setEx.getCode());
        assertEquals("E-08", clearEx.getCode());
        assertEquals(before, Snapshot.of(ticket));
    }

    @Test
    void inactiveTechnicianCannotChangeCampusWideOutageAndGetsE08() {
        Ticket ticket = openTicket();
        ticket.changePriority(Priority.CRITICAL, MANAGER, TRIAGED_AT);
        Snapshot before = Snapshot.of(ticket);

        InvalidTransitionException setEx = assertThrows(InvalidTransitionException.class,
                () -> ticket.setCampusWideOutage(true, INACTIVE_TECH, UPDATED_AT));
        InvalidTransitionException clearEx = assertThrows(InvalidTransitionException.class,
                () -> ticket.setCampusWideOutage(false, INACTIVE_TECH, UPDATED_AT));

        assertEquals("E-08", setEx.getCode());
        assertEquals("E-08", clearEx.getCode());
        assertEquals(before, Snapshot.of(ticket));
    }

    @ParameterizedTest
    @EnumSource(value = Status.class, names = {"RESOLVED", "CLOSED", "CANCELLED"})
    void finishedTicketRejectsCampusWideOutageChange(Status finishedStatus) {
        Ticket ticket = ticketIn(finishedStatus);
        Snapshot before = Snapshot.of(ticket);

        InvalidTransitionException ex = assertThrows(InvalidTransitionException.class,
                () -> ticket.setCampusWideOutage(false, MANAGER, UPDATED_AT));

        assertEquals("E-01", ex.getCode());
        assertEquals(before, Snapshot.of(ticket));
    }

    // ---- UR-02 / DT-01 A-20 / #24: classification (category & requestType) ----

    @Test
    void technicianOrManagerCanReclassifyActiveTicket() {
        Ticket ticket = ticketIn(Status.ASSIGNED);

        ticket.reclassify(Category.HARDWARE, RequestType.SERVICE_REQUEST, TECH);

        assertEquals(Category.HARDWARE, ticket.getCategory());
        assertEquals(RequestType.SERVICE_REQUEST, ticket.getRequestType());
    }

    @Test
    void requesterCannotReclassifyTicketAndStateIsPreserved() {
        Ticket ticket = openTicket();
        Snapshot before = Snapshot.of(ticket);

        InvalidTransitionException ex = assertThrows(InvalidTransitionException.class,
                () -> ticket.reclassify(Category.SOFTWARE, RequestType.SERVICE_REQUEST, REQUESTER));

        assertEquals("E-02", ex.getCode());
        assertEquals(before, Snapshot.of(ticket));
    }

    @ParameterizedTest
    @EnumSource(value = Status.class, names = {"RESOLVED", "CLOSED", "CANCELLED"})
    void finishedTicketRejectsReclassification(Status finishedStatus) {
        Ticket ticket = ticketIn(finishedStatus);
        Snapshot before = Snapshot.of(ticket);

        InvalidTransitionException ex = assertThrows(InvalidTransitionException.class,
                () -> ticket.reclassify(Category.SOFTWARE, RequestType.SERVICE_REQUEST, MANAGER));

        assertEquals("E-01", ex.getCode());
        assertEquals(before, Snapshot.of(ticket));
    }

    // ---- Null argument guards ----

    @Test
    void nullArgumentsAreRejectedWithInvalidTicketException() {
        Ticket ticket = openTicket();
        Snapshot before = Snapshot.of(ticket);

        assertThrows(InvalidTicketException.class, () -> ticket.changePriority(Priority.LOW, null, TRIAGED_AT));
        assertThrows(InvalidTicketException.class, () -> ticket.changePriority(Priority.LOW, MANAGER, null));
        assertThrows(InvalidTicketException.class, () -> ticket.setCampusWideOutage(false, null, TRIAGED_AT));
        assertThrows(InvalidTicketException.class, () -> ticket.setCampusWideOutage(false, MANAGER, null));
        assertThrows(InvalidTicketException.class, () -> ticket.reclassify(Category.HARDWARE, RequestType.INCIDENT, null));
        assertThrows(InvalidTicketException.class, () -> ticket.reclassify(null, RequestType.INCIDENT, MANAGER));
        assertThrows(InvalidTicketException.class, () -> ticket.reclassify(Category.HARDWARE, null, MANAGER));

        assertEquals(before, Snapshot.of(ticket));
    }
}
