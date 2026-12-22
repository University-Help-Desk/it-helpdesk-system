package edu.university.helpdesk.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class TicketLifecycleTest {

    /** SR-05 / FS-01 E-01: a transition that is not in the allowed list is rejected. */
    @Test
    void rejectsTransitionNotInAllowedListAndKeepsStatus() {
        Ticket ticket = Ticket.open();

        assertThrows(InvalidTransitionException.class,
                () -> ticket.changeStatus(Status.CLOSED, Role.MANAGER));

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
}
