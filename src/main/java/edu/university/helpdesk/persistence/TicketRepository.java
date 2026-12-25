package edu.university.helpdesk.persistence;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

/** BL-20 (#20) & BL-35 (#35): access to the {@code tickets} table. */
public interface TicketRepository extends JpaRepository<TicketEntity, UUID> {

    List<TicketEntity> findByRequesterIdOrderByCreatedAtDesc(UUID requesterId);
}
