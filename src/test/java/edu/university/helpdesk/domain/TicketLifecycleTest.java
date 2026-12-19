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
}
