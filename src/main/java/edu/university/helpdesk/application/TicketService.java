package edu.university.helpdesk.application;

import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import edu.university.helpdesk.domain.AuditEntry;
import edu.university.helpdesk.domain.CancellationReason;
import edu.university.helpdesk.domain.InvalidTicketException;
import edu.university.helpdesk.domain.InvalidTransitionException;
import edu.university.helpdesk.domain.Priority;
import edu.university.helpdesk.domain.Role;
import edu.university.helpdesk.domain.Status;
import edu.university.helpdesk.domain.Ticket;
import edu.university.helpdesk.domain.UserAccount;
import edu.university.helpdesk.persistence.TicketAuditEntity;
import edu.university.helpdesk.persistence.TicketAuditRepository;
import edu.university.helpdesk.persistence.TicketEntity;
import edu.university.helpdesk.persistence.TicketRepository;
import edu.university.helpdesk.persistence.UserEntity;
import edu.university.helpdesk.persistence.UserRepository;

/**
 * #126: loads a stored ticket, applies one action and saves it with its new history entries in one transaction.
 * The rules themselves stay in {@link Ticket} (ADR-001). Every method returns the ticket's new version.
 *
 * <p>Common errors: {@link TicketNotFoundException} (E-06), {@link InvalidTransitionException} with E-01 if someone
 * else changed the ticket in the meantime (ADR-003) or with the code of the violated rule. Then nothing is saved.
 */
@Service
public class TicketService {

    private final TicketRepository tickets;
    private final TicketAuditRepository audit;
    private final UserRepository users;
    private final UserDirectory directory;
    private final Clock clock;

    public TicketService(TicketRepository tickets, TicketAuditRepository audit, UserRepository users,
            UserDirectory directory, Clock clock) {
        this.tickets = tickets;
        this.audit = audit;
        this.users = users;
        this.directory = directory;
        this.clock = clock;
    }

    /** Assigns or reassigns the ticket to the technician with this login name (SR-06). */
    @Transactional
    public TicketRef assign(TicketRef ref, String technician, String reason, CurrentUser actor) {
        LoginAccount assignee = directory.findByUsername(technician)
                .orElseThrow(() -> new InvalidTicketException("assignee", "unknown user"));
        return apply(ref, actor, (ticket, user, now) -> ticket.assign(user,
                account(assignee.username(), assignee.role()), reason, now));
    }

    /** Status changes that need no note or reason: start work, ask, resume, confirm, reopen (SR-05, SR-10). */
    @Transactional
    public TicketRef changeStatus(TicketRef ref, Status target, CurrentUser actor) {
        return apply(ref, actor, (ticket, user, now) -> ticket.changeStatus(target, user, now));
    }

    @Transactional
    public TicketRef resolve(TicketRef ref, String note, CurrentUser actor) {
        return apply(ref, actor, (ticket, user, now) -> ticket.resolve(note, user, now));
    }

    @Transactional
    public TicketRef cancel(TicketRef ref, CancellationReason reason, String explanation, CurrentUser actor) {
        return apply(ref, actor, (ticket, user, now) -> ticket.cancel(reason, explanation, user, now));
    }

    @Transactional
    public TicketRef changePriority(TicketRef ref, Priority priority, CurrentUser actor) {
        return apply(ref, actor, (ticket, user, now) -> ticket.changePriority(priority, user, now));
    }

    @Transactional
    public TicketRef setCampusWideOutage(TicketRef ref, boolean outage, CurrentUser actor) {
        return apply(ref, actor, (ticket, user, now) -> ticket.setCampusWideOutage(outage, user, now));
    }

    private TicketRef apply(TicketRef ref, CurrentUser actor, Action action) {
        TicketEntity row = tickets.findById(ref.id()).orElseThrow(() -> new TicketNotFoundException(ref.id()));
        if (!Objects.equals(row.getVersion(), ref.version())) {
            throw changedMeanwhile();
        }
        List<AuditEntry> stored = audit.findByTicketIdOrderByIdAsc(ref.id()).stream()
                .map(TicketAuditEntity::toEntry)
                .toList();
        Ticket ticket = row.toTicket(stored);

        action.on(ticket, account(actor.username(), actor.role()), clock.instant());

        row.update(ticket);
        try {
            tickets.saveAndFlush(row);
        } catch (OptimisticLockingFailureException ex) {
            throw changedMeanwhile();
        }
        List<AuditEntry> history = ticket.getHistory();
        history.subList(stored.size(), history.size())
                .forEach(entry -> audit.save(TicketAuditEntity.of(ticket.getId(), entry)));
        return new TicketRef(ref.id(), row.getVersion());
    }

    /** Finds or adds the {@code users} row of a login account. Interim, like ticket creation, until #108. */
    private UserAccount account(String username, Role role) {
        UserEntity user = users.findByName(username)
                .orElseGet(() -> users.save(new UserEntity(UUID.randomUUID(), username, role)));
        return new UserAccount(user.getId(), role, true);
    }

    private static InvalidTransitionException changedMeanwhile() {
        return new InvalidTransitionException("E-01", "the ticket was changed in the meantime, please reload it");
    }

    @FunctionalInterface
    private interface Action {
        void on(Ticket ticket, UserAccount actor, Instant now);
    }
}
