package edu.university.helpdesk.application;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import edu.university.helpdesk.domain.AuditAction;
import edu.university.helpdesk.domain.AuditEntry;
import edu.university.helpdesk.persistence.TicketAuditEntity;
import edu.university.helpdesk.persistence.TicketAuditRepository;
import edu.university.helpdesk.persistence.TicketEntity;
import edu.university.helpdesk.persistence.TicketRepository;
import edu.university.helpdesk.persistence.UserEntity;
import edu.university.helpdesk.persistence.UserRepository;

/**
 * BL-35 (#35), BL-34 (#34) / UR-01: read-only queries for the tickets that the current user may see.
 * Keeps persistence lookup rules out of web controllers (ADR-001).
 */
@Service
public class TicketQueryService {

    private final TicketRepository ticketRepository;
    private final TicketAuditRepository auditRepository;
    private final UserRepository userRepository;
    private final TicketVisibilityPolicy visibilityPolicy;

    public TicketQueryService(TicketRepository ticketRepository, TicketAuditRepository auditRepository,
            UserRepository userRepository, TicketVisibilityPolicy visibilityPolicy) {
        this.ticketRepository = ticketRepository;
        this.auditRepository = auditRepository;
        this.userRepository = userRepository;
        this.visibilityPolicy = visibilityPolicy;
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

    /**
     * Opens one ticket with its history (#34).
     *
     * @throws TicketNotFoundException if the ticket does not exist or the user may not see it; the answer is
     *                                 the same, so that it does not tell whether the ticket exists
     */
    @Transactional(readOnly = true)
    public TicketDetails viewTicket(UUID ticketId, CurrentUser currentUser) {
        Objects.requireNonNull(currentUser, "currentUser must not be null");
        TicketEntity ticket = ticketRepository.findById(ticketId)
                .filter(row -> visibilityPolicy.canView(currentUser, row.getRequesterId()))
                .orElseThrow(() -> new TicketNotFoundException(ticketId));
        List<AuditEntry> history = auditRepository.findByTicketIdOrderByIdAsc(ticketId).stream()
                .map(TicketAuditEntity::toEntry)
                .toList();
        return new TicketDetails(ticket, history, namesIn(ticket, history));
    }

    private Map<UUID, String> namesIn(TicketEntity ticket, List<AuditEntry> history) {
        Set<UUID> ids = new HashSet<>();
        ids.add(ticket.getRequesterId());
        ids.add(ticket.getAssigneeId());
        for (AuditEntry entry : history) {
            ids.add(entry.actorId());
            if (entry.action() == AuditAction.ASSIGNED || entry.action() == AuditAction.REASSIGNED) {
                ids.add(idOrNull(entry.oldValue()));
                ids.add(idOrNull(entry.newValue()));
            }
        }
        ids.remove(null);
        return userRepository.findAllById(ids).stream()
                .collect(Collectors.toMap(UserEntity::getId, UserEntity::getName));
    }

    private static UUID idOrNull(String value) {
        return value == null ? null : UUID.fromString(value);
    }
}
