package edu.university.helpdesk.application;

import java.time.Clock;
import java.time.Instant;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import edu.university.helpdesk.domain.InvalidTicketException;
import edu.university.helpdesk.domain.Ticket;
import edu.university.helpdesk.persistence.TicketAuditEntity;
import edu.university.helpdesk.persistence.TicketAuditRepository;
import edu.university.helpdesk.persistence.TicketEntity;
import edu.university.helpdesk.persistence.TicketRepository;
import edu.university.helpdesk.persistence.UserEntity;
import edu.university.helpdesk.persistence.UserRepository;

/**
 * BL-23 (#23) / SR-01..SR-03: validates and persists newly submitted tickets using
 * the injected {@link Clock} (ADR-002) and the authenticated {@link CurrentUser} (#25 / SR-16).
 * Invalid requests throw {@link InvalidTicketException} before any repository write,
 * guaranteeing zero persisted records.
 */
@Service
public class TicketCreationService {

    private static final Logger log = LoggerFactory.getLogger(TicketCreationService.class);

    private final TicketRepository ticketRepository;
    private final UserRepository userRepository;
    private final TicketAuditRepository auditRepository;
    private final Clock clock;

    public TicketCreationService(
            TicketRepository ticketRepository,
            UserRepository userRepository,
            TicketAuditRepository auditRepository,
            Clock clock) {
        this.ticketRepository = ticketRepository;
        this.userRepository = userRepository;
        this.auditRepository = auditRepository;
        this.clock = clock;
    }

    /**
     * Creates a ticket on behalf of the authenticated {@link CurrentUser} (#25 / SR-16).
     * Domain validation runs before any repository write so invalid input persists nothing.
     * Interim lookup-or-provision by unique login name until #108 links login accounts to users.id.
     */
    @Transactional
    public Ticket createTicketFor(CreateTicketCommand command, CurrentUser actor) {
        if (command == null) {
            throw new InvalidTicketException("ticket", "Ticket submission must not be null");
        }
        if (actor == null) {
            throw new InvalidTicketException("requester", "Authenticated user is required");
        }

        Instant now = clock.instant();
        Ticket ticket = Ticket.create(
                command.title(),
                command.description(),
                command.category(),
                command.requestType(),
                command.location(),
                command.blocksWorkflow(),
                now);

        UserEntity requester = userRepository.findByName(actor.username())
                .orElseGet(() -> userRepository.save(
                        new UserEntity(UUID.randomUUID(), actor.username(), actor.role())));

        ticket.submitFor(requester.getId());
        ticketRepository.save(TicketEntity.newTicket(ticket, requester.getId()));
        ticket.getHistory().forEach(entry -> auditRepository.save(TicketAuditEntity.of(ticket.getId(), entry)));
        // Safe logging (#51): IDs and fixed values only; never the title, the description or the user name.
        log.info("ticket created ticketId={} category={} requestType={}", ticket.getId(), command.category(),
                command.requestType());
        return ticket;
    }
}
