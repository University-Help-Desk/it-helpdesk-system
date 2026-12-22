package edu.university.helpdesk.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

/**
 * TDD-02 / SR-06 / UR-03. Expectations are taken from FS-01 (T-01, reassignment note, E-02, post-conditions)
 * and requirements catalog SR-06, not from the implementation.
 */
class TicketAssignmentTest {

    private static final Instant CREATED = Instant.parse("2027-01-04T07:00:00Z");
    private static final Instant FIRST_ASSIGNMENT = Instant.parse("2027-01-04T09:30:00Z");
    private static final Instant SECOND_ASSIGNMENT = Instant.parse("2027-01-05T10:15:00Z");

    private static final UUID MANAGER_ID = UUID.fromString("00000000-0000-0000-0000-0000000000a1");
    private static final UUID TECH_A_ID = UUID.fromString("00000000-0000-0000-0000-0000000000b1");
    private static final UUID TECH_B_ID = UUID.fromString("00000000-0000-0000-0000-0000000000b2");
    private static final UUID TECH_C_ID = UUID.fromString("00000000-0000-0000-0000-0000000000b3");
    private static final UUID INACTIVE_TECH_ID = UUID.fromString("00000000-0000-0000-0000-0000000000b4");
    private static final UUID REQUESTER_ID = UUID.fromString("00000000-0000-0000-0000-0000000000c1");
    private static final UUID OTHER_USER_ID = UUID.fromString("00000000-0000-0000-0000-0000000000d1");

    private static final UserAccount MANAGER = new UserAccount(MANAGER_ID, Role.MANAGER, true);
    private static final UserAccount TECH_A = new UserAccount(TECH_A_ID, Role.TECHNICIAN, true);
    private static final UserAccount TECH_B = new UserAccount(TECH_B_ID, Role.TECHNICIAN, true);
    private static final UserAccount INACTIVE_TECH = new UserAccount(INACTIVE_TECH_ID, Role.TECHNICIAN, false);
    private static final UserAccount REQUESTER = new UserAccount(REQUESTER_ID, Role.REQUESTER, true);

    private static Ticket openTicket() {
        return Ticket.create("Projector no signal", "HDMI port does not detect laptop.",
                Category.CLASSROOM_EQUIPMENT, RequestType.INCIDENT, "Building B, Room 204", true, CREATED);
    }

    private static Ticket assignedTo(UserAccount tech) {
        Ticket ticket = openTicket();
        ticket.assign(MANAGER, tech, null, FIRST_ASSIGNMENT);
        return ticket;
    }

    /** Builds a ticket in the given status by legal moves only. */
    private static Ticket ticketIn(Status status) {
        Ticket ticket = openTicket();
        if (status == Status.OPEN) {
            return ticket;
        }
        if (status == Status.CANCELLED) {
            ticket.changeStatus(Status.CANCELLED, Role.REQUESTER);
            return ticket;
        }
        ticket.assign(MANAGER, TECH_A, null, FIRST_ASSIGNMENT);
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

    /** Snapshot of everything an assignment may touch, used to prove "ticket unchanged". */
    private record Snapshot(Status status, Instant statusChangedAt, UUID assigneeId, UUID assignedById,
            Instant assignedAt, String reason) {
        static Snapshot of(Ticket t) {
            return new Snapshot(t.getStatus(), t.getStatusChangedAt(), t.getAssigneeId(),
                    t.getAssignedById(), t.getAssignedAt(), t.getAssignmentReason());
        }
    }

    private static void assertRejectedAndUnchanged(Class<? extends RuntimeException> type, Ticket ticket,
            UserAccount actor, UserAccount assignee, String reason) {
        Snapshot before = Snapshot.of(ticket);
        assertThrows(type, () -> ticket.assign(actor, assignee, reason, SECOND_ASSIGNMENT));
        assertEquals(before, Snapshot.of(ticket));
    }

    // ---- successful assignment (FS-01 T-01 post-condition) ----

    @Test
    void managerAssignsOpenTicketRecordingAssigneeActorTimeAndMovesToAssigned() {
        Ticket ticket = openTicket();

        ticket.assign(MANAGER, TECH_A, null, FIRST_ASSIGNMENT);

        assertEquals(Status.ASSIGNED, ticket.getStatus());
        assertEquals(TECH_A_ID, ticket.getAssigneeId());
        assertEquals(MANAGER_ID, ticket.getAssignedById());
        assertEquals(FIRST_ASSIGNMENT, ticket.getAssignedAt());
        assertEquals(FIRST_ASSIGNMENT, ticket.getStatusChangedAt());
    }

    @Test
    void technicianSelfAssignsUnassignedOpenTicket() {
        Ticket ticket = openTicket();

        ticket.assign(TECH_A, TECH_A, null, FIRST_ASSIGNMENT);

        assertEquals(Status.ASSIGNED, ticket.getStatus());
        assertEquals(TECH_A_ID, ticket.getAssigneeId());
        assertEquals(TECH_A_ID, ticket.getAssignedById());
        assertEquals(FIRST_ASSIGNMENT, ticket.getAssignedAt());
    }

    // ---- ineligible assignee (acceptance criterion 1) ----

    @ParameterizedTest
    @EnumSource(value = Role.class, names = {"REQUESTER", "MANAGER"})
    void rejectsAssigneeWhoIsNotATechnician(Role role) {
        UserAccount notTechnician = new UserAccount(OTHER_USER_ID, role, true);
        Ticket ticket = openTicket();

        assertRejectedAndUnchanged(InvalidTicketException.class, ticket, MANAGER, notTechnician, null);
        assertEquals(Status.OPEN, ticket.getStatus());
        assertNull(ticket.getAssigneeId());
    }

    @Test
    void rejectsInactiveTechnicianAsAssignee() {
        assertRejectedAndUnchanged(InvalidTicketException.class, openTicket(), MANAGER, INACTIVE_TECH, null);
    }

    @Test
    void rejectsNullAssignee() {
        Ticket ticket = openTicket();
        Snapshot before = Snapshot.of(ticket);

        InvalidTicketException ex = assertThrows(InvalidTicketException.class,
                () -> ticket.assign(MANAGER, null, null, FIRST_ASSIGNMENT));

        assertEquals("assignee", ex.getField());
        assertEquals(before, Snapshot.of(ticket));
    }

    @Test
    void rejectsNullActor() {
        Ticket ticket = openTicket();
        Snapshot before = Snapshot.of(ticket);

        InvalidTicketException ex = assertThrows(InvalidTicketException.class,
                () -> ticket.assign(null, TECH_A, null, FIRST_ASSIGNMENT));

        assertEquals("actor", ex.getField());
        assertEquals(before, Snapshot.of(ticket));
    }

    @Test
    void rejectsNullAssignmentTime() {
        Ticket ticket = openTicket();
        Snapshot before = Snapshot.of(ticket);

        InvalidTicketException ex = assertThrows(InvalidTicketException.class,
                () -> ticket.assign(MANAGER, TECH_A, null, null));

        assertEquals("assignedAt", ex.getField());
        assertEquals(before, Snapshot.of(ticket));
    }

    // ---- unauthorised actors (acceptance criterion 2, FS-01 E-02) ----

    @Test
    void requesterCannotAssign() {
        assertRejectedAndUnchanged(InvalidTransitionException.class, openTicket(), REQUESTER, TECH_A, null);
    }

    @Test
    void requesterCannotReassign() {
        assertRejectedAndUnchanged(InvalidTransitionException.class, assignedTo(TECH_A), REQUESTER, TECH_B,
                "please");
    }

    @Test
    void technicianCannotAssignAnotherTechnicianToOpenTicket() {
        assertRejectedAndUnchanged(InvalidTransitionException.class, openTicket(), TECH_A, TECH_B, null);
    }

    @Test
    void inactiveTechnicianCannotSelfAssign() {
        assertRejectedAndUnchanged(InvalidTransitionException.class, openTicket(), INACTIVE_TECH,
                INACTIVE_TECH, null);
    }

    @Test
    void technicianCannotTakeOverTicketAssignedToSomeoneElse() {
        assertRejectedAndUnchanged(InvalidTransitionException.class, assignedTo(TECH_A), TECH_B, TECH_B,
                "I have capacity");
    }

    @Test
    void technicianCannotReassignTicketOfAnotherTechnician() {
        UserAccount tech3 = new UserAccount(TECH_C_ID, Role.TECHNICIAN, true);
        assertRejectedAndUnchanged(InvalidTransitionException.class, assignedTo(TECH_A), tech3, TECH_B,
                "handover");
    }

    // ---- reassignment (FS-01 section 2 note, SR-06) ----

    @Test
    void managerReassignsAssignedTicketKeepingStatusAndRecordingNewAssignment() {
        Ticket ticket = assignedTo(TECH_A);

        ticket.assign(MANAGER, TECH_B, null, SECOND_ASSIGNMENT);

        assertEquals(Status.ASSIGNED, ticket.getStatus());
        assertEquals(FIRST_ASSIGNMENT, ticket.getStatusChangedAt());
        assertEquals(TECH_B_ID, ticket.getAssigneeId());
        assertEquals(MANAGER_ID, ticket.getAssignedById());
        assertEquals(SECOND_ASSIGNMENT, ticket.getAssignedAt());
    }

    @Test
    void assignedTechnicianReassignsOwnTicketWithReason() {
        Ticket ticket = assignedTo(TECH_A);

        ticket.assign(TECH_A, TECH_B, "  On leave from tomorrow  ", SECOND_ASSIGNMENT);

        assertEquals(TECH_B_ID, ticket.getAssigneeId());
        assertEquals(TECH_A_ID, ticket.getAssignedById());
        assertEquals(SECOND_ASSIGNMENT, ticket.getAssignedAt());
        assertEquals("On leave from tomorrow", ticket.getAssignmentReason());
        assertEquals(Status.ASSIGNED, ticket.getStatus());
    }

    @Test
    void technicianReassignmentWithBlankReasonIsRejected() {
        InvalidTicketException ex = assertThrows(InvalidTicketException.class,
                () -> assignedTo(TECH_A).assign(TECH_A, TECH_B, "   ", SECOND_ASSIGNMENT));
        assertEquals("reason", ex.getField());

        assertRejectedAndUnchanged(InvalidTicketException.class, assignedTo(TECH_A), TECH_A, TECH_B, "   ");
    }

    @Test
    void technicianReassignmentWithNullReasonIsRejected() {
        assertRejectedAndUnchanged(InvalidTicketException.class, assignedTo(TECH_A), TECH_A, TECH_B, null);
    }

    @Test
    void reassignmentToInactiveTechnicianIsRejected() {
        assertRejectedAndUnchanged(InvalidTicketException.class, assignedTo(TECH_A), MANAGER, INACTIVE_TECH,
                null);
    }

    @Test
    void reassignmentToTheCurrentAssigneeIsRejected() {
        assertRejectedAndUnchanged(InvalidTicketException.class, assignedTo(TECH_A), MANAGER, TECH_A, null);
    }

    // ---- states where FS-01 offers no assignment (E-01) ----

    @ParameterizedTest
    @EnumSource(value = Status.class, names = {"RESOLVED", "CLOSED", "CANCELLED"})
    void managerCannotAssignInStatesWithoutAnAssignmentTransition(Status status) {
        Ticket ticket = ticketIn(status);
        assertEquals(status, ticket.getStatus());

        assertRejectedAndUnchanged(InvalidTransitionException.class, ticket, MANAGER, TECH_B, null);
    }

    // ---- reassignment while the work is active (SR-06 "any open/active ticket", SC-02 step 4) ----

    @ParameterizedTest
    @EnumSource(value = Status.class, names = {"IN_PROGRESS", "WAITING_FOR_REQUESTER"})
    void managerReassignsActiveTicketKeepingItsStatus(Status status) {
        Ticket ticket = ticketIn(status);
        Instant statusChangedAt = ticket.getStatusChangedAt();

        ticket.assign(MANAGER, TECH_B, null, SECOND_ASSIGNMENT);

        assertEquals(status, ticket.getStatus());
        assertEquals(statusChangedAt, ticket.getStatusChangedAt());
        assertEquals(TECH_B_ID, ticket.getAssigneeId());
        assertEquals(MANAGER_ID, ticket.getAssignedById());
        assertEquals(SECOND_ASSIGNMENT, ticket.getAssignedAt());
    }

    @ParameterizedTest
    @EnumSource(value = Status.class, names = {"IN_PROGRESS", "WAITING_FOR_REQUESTER"})
    void assignedTechnicianReassignsOwnActiveTicketWithReason(Status status) {
        Ticket ticket = ticketIn(status);

        ticket.assign(TECH_A, TECH_B, "Moving to another site", SECOND_ASSIGNMENT);

        assertEquals(status, ticket.getStatus());
        assertEquals(TECH_B_ID, ticket.getAssigneeId());
        assertEquals(TECH_A_ID, ticket.getAssignedById());
        assertEquals("Moving to another site", ticket.getAssignmentReason());
    }

    @ParameterizedTest
    @EnumSource(value = Status.class, names = {"IN_PROGRESS", "WAITING_FOR_REQUESTER"})
    void technicianReassigningOwnActiveTicketNeedsAReason(Status status) {
        InvalidTicketException ex = assertThrows(InvalidTicketException.class,
                () -> ticketIn(status).assign(TECH_A, TECH_B, "   ", SECOND_ASSIGNMENT));
        assertEquals("reason", ex.getField());

        assertRejectedAndUnchanged(InvalidTicketException.class, ticketIn(status), TECH_A, TECH_B, null);
    }

    @ParameterizedTest
    @EnumSource(value = Status.class, names = {"IN_PROGRESS", "WAITING_FOR_REQUESTER"})
    void otherTechnicianCannotReassignActiveTicket(Status status) {
        assertRejectedAndUnchanged(InvalidTransitionException.class, ticketIn(status), TECH_B, TECH_B,
                "I have capacity");
    }

    @ParameterizedTest
    @EnumSource(value = Status.class, names = {"IN_PROGRESS", "WAITING_FOR_REQUESTER"})
    void requesterCannotReassignActiveTicket(Status status) {
        assertRejectedAndUnchanged(InvalidTransitionException.class, ticketIn(status), REQUESTER, TECH_B,
                "please");
    }

    // ---- inactive actors and invalid accounts ----

    @Test
    void inactiveManagerCannotAssign() {
        UserAccount inactiveManager = new UserAccount(MANAGER_ID, Role.MANAGER, false);

        assertRejectedAndUnchanged(InvalidTransitionException.class, openTicket(), inactiveManager, TECH_A, null);
        assertRejectedAndUnchanged(InvalidTransitionException.class, assignedTo(TECH_A), inactiveManager, TECH_B,
                null);
    }

    @Test
    void accountWithoutIdIsRejected() {
        InvalidTicketException ex = assertThrows(InvalidTicketException.class,
                () -> new UserAccount(null, Role.TECHNICIAN, true));

        assertEquals("id", ex.getField());
    }

    @Test
    void accountWithoutRoleIsRejected() {
        InvalidTicketException ex = assertThrows(InvalidTicketException.class,
                () -> new UserAccount(TECH_A_ID, null, true));

        assertEquals("role", ex.getField());
    }
}
