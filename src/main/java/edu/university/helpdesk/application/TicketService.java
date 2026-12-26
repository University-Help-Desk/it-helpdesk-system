package edu.university.helpdesk.application;

import java.time.Clock;

import org.springframework.stereotype.Service;

import edu.university.helpdesk.domain.Priority;
import edu.university.helpdesk.persistence.TicketAuditRepository;
import edu.university.helpdesk.persistence.TicketRepository;
import edu.university.helpdesk.persistence.UserRepository;

/** #126: loads a stored ticket, applies one action and saves it with its new history entries. */
@Service
public class TicketService {

    public TicketService(TicketRepository tickets, TicketAuditRepository audit, UserRepository users,
            UserDirectory directory, Clock clock) {
    }

    public TicketRef changePriority(TicketRef ref, Priority priority, CurrentUser actor) {
        return ref;
    }
}
