package edu.university.helpdesk.application;

import java.util.List;
import java.util.Objects;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import edu.university.helpdesk.persistence.TicketEntity;
import edu.university.helpdesk.persistence.TicketRepository;
import edu.university.helpdesk.persistence.UserRepository;

/**
 * BL-35 (#35) / UR-01: read-only queries for listing tickets visible to the current user.
 * Keeps persistence lookup rules out of web controllers (ADR-001).
 */
@Service
public class TicketQueryService {

    private final TicketRepository ticketRepository;
    private final UserRepository userRepository;

    public TicketQueryService(TicketRepository ticketRepository, UserRepository userRepository) {
        this.ticketRepository = ticketRepository;
        this.userRepository = userRepository;
    }

    /**
     * Lists tickets submitted by the given authenticated user, newest first.
     * Returns an empty list if the user has not yet persisted any ticket row in {@code users}.
     */
    @Transactional(readOnly = true)
    public List<TicketEntity> listOwnTickets(CurrentUser currentUser) {
        Objects.requireNonNull(currentUser, "currentUser must not be null");
        return userRepository.findByName(currentUser.username())
                .map(user -> ticketRepository.findByRequesterIdOrderByCreatedAtDesc(user.getId()))
                .orElseGet(List::of);
    }
}
