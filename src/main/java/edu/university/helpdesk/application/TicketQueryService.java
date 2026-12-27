package edu.university.helpdesk.application;

import java.util.List;
import java.util.Objects;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import edu.university.helpdesk.persistence.TicketEntity;
import edu.university.helpdesk.persistence.TicketRepository;

/**
 * BL-35 (#35) / UR-01: read-only queries for listing tickets visible to the current user.
 * Keeps persistence lookup rules out of web controllers (ADR-001).
 */
@Service
public class TicketQueryService {

    private final TicketRepository ticketRepository;

    public TicketQueryService(TicketRepository ticketRepository) {
        this.ticketRepository = ticketRepository;
    }

    /**
     * Lists tickets submitted by the given authenticated user, newest first.
     * Returns an empty list if the user has not yet persisted any ticket row in {@code users}.
     */
    @Transactional(readOnly = true)
    public List<TicketEntity> listOwnTickets(CurrentUser currentUser) {
        Objects.requireNonNull(currentUser, "currentUser must not be null");
        return ticketRepository.findByRequesterIdOrderByCreatedAtDesc(currentUser.id());
    }
}
