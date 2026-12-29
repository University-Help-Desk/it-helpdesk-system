package edu.university.helpdesk.persistence;

import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import edu.university.helpdesk.domain.Status;

/** BL-20 (#20) & BL-35 (#35): access to the {@code tickets} table. */
public interface TicketRepository extends JpaRepository<TicketEntity, UUID> {

    List<TicketEntity> findByRequesterIdOrderByCreatedAtDesc(UUID requesterId);

    /** BL-42 (#36): technician's assigned tickets, newest first. */
    List<TicketEntity> findByAssigneeIdOrderByCreatedAtDesc(UUID assigneeId);

    /** BL-42 (#36): unassigned open tickets available for self-assignment. */
    List<TicketEntity> findByStatusOrderByCreatedAtDesc(Status status);

    /** BL-42 (#36): all tickets for the IT manager queue view. */
    List<TicketEntity> findAllByOrderByCreatedAtDesc();

    /** BL-33 (#33): the tickets that the dashboard counts need: open ones and recently resolved ones. */
    List<TicketEntity> findByStatusInOrResolvedAtGreaterThanEqual(Collection<Status> statuses, Instant resolvedSince);

    /** #144: tickets in specific statuses for scheduled auto-close and auto-escalation sweeps. */
    List<TicketEntity> findByStatusIn(Collection<Status> statuses);
}
