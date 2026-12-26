package edu.university.helpdesk.persistence;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

import org.springframework.data.repository.Repository;

import edu.university.helpdesk.domain.Status;

/**
 * BL-30 (#30) / SR-09: access to the {@code ticket_audit} table. Offers adding and reading only,
 * so application code cannot change or delete history.
 */
public interface TicketAuditRepository extends Repository<TicketAuditEntity, Long> {

    TicketAuditEntity save(TicketAuditEntity row);

    List<TicketAuditEntity> findByTicketIdOrderByIdAsc(UUID ticketId);

    /** BL-33 (#33): all entries of one status change for the given tickets, oldest first. */
    List<TicketAuditEntity> findByTicketIdInAndFromStatusAndToStatusOrderByIdAsc(
            Collection<UUID> ticketIds, Status fromStatus, Status toStatus);
}
