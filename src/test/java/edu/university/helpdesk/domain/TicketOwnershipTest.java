package edu.university.helpdesk.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.Instant;
import java.util.UUID;

import org.junit.jupiter.api.Test;

/** SR-05 / FS-01 section 2: a status change also needs the right person, not only the right role. */
class TicketOwnershipTest {

    private static final Instant NOW = Instant.parse("2027-01-04T07:00:00Z");
    private static final UserAccount MANAGER = new UserAccount(UUID.randomUUID(), Role.MANAGER, true);
    private static final UserAccount TECH_A = new UserAccount(UUID.randomUUID(), Role.TECHNICIAN, true);
    private static final UserAccount TECH_B = new UserAccount(UUID.randomUUID(), Role.TECHNICIAN, true);
    private static final UserAccount OWNER = new UserAccount(UUID.randomUUID(), Role.REQUESTER, true);
    private static final UserAccount OTHER_REQUESTER = new UserAccount(UUID.randomUUID(), Role.REQUESTER, true);

    /** FS-01 section 4: technician B resolves a ticket assigned to A. */
    @Test
    void rejectsTechnicianWhoIsNotTheAssignee() {
        Ticket ticket = inProgressByTechA();

        assertRejected("E-02", ticket, Status.RESOLVED, TECH_B);
    }

    @Test
    void assigneeMayResolve() {
        Ticket ticket = inProgressByTechA();

        ticket.resolve("Access point replaced", TECH_A, NOW);

        assertEquals(Status.RESOLVED, ticket.getStatus());
    }

    @Test
    void afterReassignmentOnlyTheNewAssigneeMayAct() {
        Ticket ticket = inProgressByTechA();
        ticket.assign(MANAGER, TECH_B, null, NOW);

        assertRejected("E-02", ticket, Status.RESOLVED, TECH_A);
        ticket.resolve("Access point replaced", TECH_B, NOW);
        assertEquals(Status.RESOLVED, ticket.getStatus());
    }

    @Test
    void onlyTheOwnerMayCancel() {
        Ticket ticket = openTicket();

        assertRejected("E-02", ticket, Status.CANCELLED, OTHER_REQUESTER);
        ticket.cancel(CancellationReason.NO_LONGER_NEEDED, null, OWNER, NOW);
        assertEquals(Status.CANCELLED, ticket.getStatus());
    }

    @Test
    void onlyTheOwnerMayConfirmAResolvedTicket() {
        Ticket ticket = inProgressByTechA();
        ticket.resolve("Access point replaced", TECH_A, NOW);

        assertRejected("E-02", ticket, Status.CLOSED, OTHER_REQUESTER);
        ticket.changeStatus(Status.CLOSED, OWNER, NOW);
        assertEquals(Status.CLOSED, ticket.getStatus());
    }

    @Test
    void ownerAndManagerMayReopenButNotAnotherRequester() {
        for (UserAccount permitted : new UserAccount[] {OWNER, MANAGER}) {
            Ticket ticket = inProgressByTechA();
            ticket.resolve("Access point replaced", TECH_A, NOW);
            assertRejected("E-02", ticket, Status.ASSIGNED, OTHER_REQUESTER);
            ticket.changeStatus(Status.ASSIGNED, permitted, NOW);
            assertEquals(Status.ASSIGNED, ticket.getStatus());
        }
    }

    @Test
    void ownershipDoesNotReplaceTheRoleCheck() {
        assertRejected("E-02", inProgressByTechA(), Status.RESOLVED, OWNER);
        assertRejected("E-02", inProgressByTechA(), Status.RESOLVED, MANAGER);
    }

    @Test
    void transitionOutsideTheTableIsStillE01() {
        assertRejected("E-01", inProgressByTechA(), Status.CLOSED, TECH_B);
    }

    @Test
    void inactiveAssigneeIsRejected() {
        UserAccount inactive = new UserAccount(TECH_A.id(), Role.TECHNICIAN, false);

        assertRejected("E-02", inProgressByTechA(), Status.RESOLVED, inactive);
    }

    @Test
    void openTicketIsAssignedOnlyThroughAssign() {
        Ticket ticket = openTicket();

        assertThrows(InvalidTicketException.class, () -> ticket.changeStatus(Status.ASSIGNED, MANAGER, NOW));
        assertEquals(Status.OPEN, ticket.getStatus());
    }

    @Test
    void missingActorOrRequesterIsRejected() {
        Ticket ticket = openTicket();

        assertThrows(InvalidTicketException.class, () -> ticket.changeStatus(Status.CANCELLED, null, NOW));
        assertEquals(Status.OPEN, ticket.getStatus());
        assertThrows(InvalidTicketException.class, () -> Ticket.create("No Wi-Fi", "No connection",
                Category.NETWORK_WIFI, RequestType.INCIDENT, "Library", false, NOW, null));
    }

    private static void assertRejected(String code, Ticket ticket, Status target, UserAccount actor) {
        Status before = ticket.getStatus();
        InvalidTransitionException ex = assertThrows(InvalidTransitionException.class,
                () -> ticket.changeStatus(target, actor, NOW));
        assertEquals(code, ex.getCode());
        assertEquals(before, ticket.getStatus());
    }

    private static Ticket openTicket() {
        return Ticket.create("No Wi-Fi", "No connection in the lab", Category.NETWORK_WIFI,
                RequestType.INCIDENT, "Building B, Room 204", false, NOW, OWNER.id());
    }

    private static Ticket inProgressByTechA() {
        Ticket ticket = openTicket();
        ticket.assign(MANAGER, TECH_A, null, NOW);
        ticket.changeStatus(Status.IN_PROGRESS, TECH_A, NOW);
        return ticket;
    }
}
