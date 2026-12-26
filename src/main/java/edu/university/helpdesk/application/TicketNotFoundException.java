package edu.university.helpdesk.application;

import java.util.UUID;

/** The requested ticket does not exist (FS-01 E-06). */
public class TicketNotFoundException extends RuntimeException {

    public TicketNotFoundException(UUID ticketId) {
        super("E-06: ticket " + ticketId + " not found");
    }

    public String getCode() {
        return "E-06";
    }
}
