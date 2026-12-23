package edu.university.helpdesk.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class TicketLifecycleTest {

    /** SR-05 / FS-01 E-01: a transition that is not in the allowed list is rejected. */
    @Test
    void rejectsTransitionNotInAllowedListAndKeepsStatus() {
        Ticket ticket = Ticket.open();

        InvalidTransitionException ex = assertThrows(InvalidTransitionException.class,
                () -> ticket.changeStatus(Status.CLOSED, Role.MANAGER));

        assertEquals("E-01", ex.getCode());
        assertEquals(Status.OPEN, ticket.getStatus());
    }

    /** SR-05 / FS-01 T-01, E-02: a requester may not assign a ticket. */
    @Test
    void rejectsAllowedTransitionWhenRoleIsNotPermittedAndKeepsStatus() {
        Ticket ticket = Ticket.open();

        InvalidTransitionException ex = assertThrows(InvalidTransitionException.class,
                () -> ticket.changeStatus(Status.ASSIGNED, Role.REQUESTER));

        assertEquals("E-02", ex.getCode());
        assertEquals(Status.OPEN, ticket.getStatus());
    }

    /** FS-01 T-01: an allowed transition by a permitted role changes the status. */
    @Test
    void managerAssignsOpenTicket() {
        Ticket ticket = Ticket.open();

        ticket.changeStatus(Status.ASSIGNED, Role.MANAGER);

        assertEquals(Status.ASSIGNED, ticket.getStatus());
    }

    /** FS-01 T-01 … T-07: a normal path through the lifecycle with the permitted roles. */
    @Test
    void followsNormalLifecycleWithPermittedRoles() {
        Ticket ticket = Ticket.open();

        ticket.changeStatus(Status.ASSIGNED, Role.TECHNICIAN);
        ticket.changeStatus(Status.IN_PROGRESS, Role.TECHNICIAN);
        ticket.changeStatus(Status.WAITING_FOR_REQUESTER, Role.TECHNICIAN);
        ticket.changeStatus(Status.IN_PROGRESS, Role.REQUESTER);
        ticket.changeStatus(Status.RESOLVED, Role.TECHNICIAN);
        ticket.changeStatus(Status.CLOSED, Role.REQUESTER);

        assertEquals(Status.CLOSED, ticket.getStatus());
    }

    /** FS-01 §4 boundary: a requester cancelling a Resolved ticket is rejected with E-01. */
    @Test
    void requesterCannotCancelResolvedTicket() {
        Ticket ticket = resolvedTicket();

        InvalidTransitionException ex = assertThrows(InvalidTransitionException.class,
                () -> ticket.changeStatus(Status.CANCELLED, Role.REQUESTER));

        assertEquals("E-01", ex.getCode());
        assertEquals(Status.RESOLVED, ticket.getStatus());
    }

    /** FS-01 T-06, E-02: a requester may not resolve a ticket. */
    @Test
    void requesterCannotResolveTicket() {
        Ticket ticket = Ticket.open();
        ticket.changeStatus(Status.ASSIGNED, Role.MANAGER);
        ticket.changeStatus(Status.IN_PROGRESS, Role.TECHNICIAN);

        InvalidTransitionException ex = assertThrows(InvalidTransitionException.class,
                () -> ticket.changeStatus(Status.RESOLVED, Role.REQUESTER));

        assertEquals("E-02", ex.getCode());
        assertEquals(Status.IN_PROGRESS, ticket.getStatus());
    }

    /** FS-01 T-05: only the system timer closes a waiting ticket; no user role may. */
    @Test
    void noUserRoleClosesWaitingTicket() {
        Ticket ticket = Ticket.open();
        ticket.changeStatus(Status.ASSIGNED, Role.MANAGER);
        ticket.changeStatus(Status.IN_PROGRESS, Role.TECHNICIAN);
        ticket.changeStatus(Status.WAITING_FOR_REQUESTER, Role.TECHNICIAN);

        for (Role role : Role.values()) {
            InvalidTransitionException ex = assertThrows(InvalidTransitionException.class,
                    () -> ticket.changeStatus(Status.CLOSED, role));
            assertEquals("E-02", ex.getCode());
        }
        assertEquals(Status.WAITING_FOR_REQUESTER, ticket.getStatus());
    }

    /** FS-01 T-08: a manager may reopen a resolved ticket. */
    @Test
    void managerReopensResolvedTicket() {
        Ticket ticket = resolvedTicket();

        ticket.changeStatus(Status.ASSIGNED, Role.MANAGER);

        assertEquals(Status.ASSIGNED, ticket.getStatus());
    }

    private static Ticket resolvedTicket() {
        Ticket ticket = Ticket.open();
        ticket.changeStatus(Status.ASSIGNED, Role.MANAGER);
        ticket.changeStatus(Status.IN_PROGRESS, Role.TECHNICIAN);
        ticket.changeStatus(Status.RESOLVED, Role.TECHNICIAN);
        return ticket;
    }
}
