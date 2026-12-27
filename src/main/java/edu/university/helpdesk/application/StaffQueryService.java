package edu.university.helpdesk.application;

import java.util.List;
import java.util.Objects;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import edu.university.helpdesk.domain.Role;
import edu.university.helpdesk.domain.Status;
import edu.university.helpdesk.persistence.TicketEntity;
import edu.university.helpdesk.persistence.TicketRepository;
import edu.university.helpdesk.persistence.UserEntity;
import edu.university.helpdesk.persistence.UserRepository;

/**
 * BL-42 (#36): read-only queries for the technician queue and manager ticket list.
 * Keeps repository access out of web controllers (ADR-001).
 */
@Service
public class StaffQueryService {

    private final TicketRepository ticketRepository;
    private final UserRepository userRepository;

    public StaffQueryService(TicketRepository ticketRepository, UserRepository userRepository) {
        this.ticketRepository = ticketRepository;
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public List<TicketEntity> listAssignedTickets(CurrentUser technician) {
        Objects.requireNonNull(technician, "technician must not be null");
        return ticketRepository.findByAssigneeIdOrderByCreatedAtDesc(technician.id());
    }

    @Transactional(readOnly = true)
    public List<TicketEntity> listUnassignedOpenTickets() {
        return ticketRepository.findByStatusOrderByCreatedAtDesc(Status.OPEN);
    }

    @Transactional(readOnly = true)
    public List<TicketEntity> listAllTickets() {
        return ticketRepository.findAllByOrderByCreatedAtDesc();
    }

    @Transactional(readOnly = true)
    public List<String> listTechnicianUsernames() {
        return userRepository.findByRoleOrderByNameAsc(Role.TECHNICIAN).stream()
                .map(UserEntity::getName)
                .toList();
    }
}
