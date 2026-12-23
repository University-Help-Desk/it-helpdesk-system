package edu.university.helpdesk.application;

import java.time.Clock;
import java.time.Instant;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import edu.university.helpdesk.domain.InvalidTicketException;
import edu.university.helpdesk.domain.Ticket;
import edu.university.helpdesk.persistence.TicketEntity;
import edu.university.helpdesk.persistence.TicketRepository;
import edu.university.helpdesk.persistence.UserEntity;
import edu.university.helpdesk.persistence.UserRepository;

/**
 * BL-23 (#23) / SR-01..SR-03: validates and persists newly submitted tickets using
 * the injected {@link Clock} (ADR-002). Invalid requests throw {@link InvalidTicketException}
 * before any repository write, guaranteeing zero persisted records.
 */
@Service
public class TicketCreationService {

    private final TicketRepository ticketRepository;
    private final UserRepository userRepository;
    private final Clock clock;

    public TicketCreationService(
            TicketRepository ticketRepository,
            UserRepository userRepository,
            Clock clock) {
        this.ticketRepository = ticketRepository;
        this.userRepository = userRepository;
        this.clock = clock;
    }

    @Transactional
    public Ticket createTicket(CreateTicketCommand command, UUID requesterId) {
        if (command == null) {
            throw new InvalidTicketException("ticket", "Ticket submission must not be null");
        }
        if (requesterId == null || !userRepository.existsById(requesterId)) {
            throw new InvalidTicketException("requesterId", "Requester does not exist");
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

        ticketRepository.save(TicketEntity.newTicket(ticket, requesterId));
        return ticket;
    }

    /**
     * Creates a ticket on behalf of the authenticated {@link CurrentUser} (#25 / SR-16).
     * Domain validation runs before any repository write so invalid input persists nothing.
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

        ticketRepository.save(TicketEntity.newTicket(ticket, requester.getId()));
        return ticket;
    }
}
