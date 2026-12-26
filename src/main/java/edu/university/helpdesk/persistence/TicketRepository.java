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

    /** BL-33 (#33): the tickets that the dashboard counts need: open ones and recently resolved ones. */
    List<TicketEntity> findByStatusInOrResolvedAtGreaterThanEqual(Collection<Status> statuses, Instant resolvedSince);
}
