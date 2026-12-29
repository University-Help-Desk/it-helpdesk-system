package edu.university.helpdesk.application;

import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionOperations;

import edu.university.helpdesk.domain.AuditEntry;
import edu.university.helpdesk.domain.BusinessCalendar;
import edu.university.helpdesk.domain.Status;
import edu.university.helpdesk.domain.Ticket;
import edu.university.helpdesk.persistence.TicketAuditEntity;
import edu.university.helpdesk.persistence.TicketAuditRepository;
import edu.university.helpdesk.persistence.TicketEntity;
import edu.university.helpdesk.persistence.TicketRepository;

/**
 * #144: applies the system-triggered ticket lifecycle rules on stored tickets using the injected {@link Clock}
 * (ADR-002) and {@link BusinessCalendar}, keeping all business rules in {@link Ticket} (ADR-001):
 * <ul>
 *   <li>{@code SR-08} ({@code FS-01 T-05}): auto-close {@code WAITING_FOR_REQUESTER} tickets after 3 business days</li>
 *   <li>{@code SR-10} ({@code FS-01 T-07}): auto-close {@code RESOLVED} tickets after 7 calendar days</li>
 *   <li>{@code SR-14} v1.1 ({@code CHG-01}): auto-escalate overdue running tickets once by one priority level</li>
 * </ul>
 *
 * <p>Each candidate ticket is processed in its own transaction so a concurrent user edit
 * ({@link OptimisticLockingFailureException}, ADR-003) skips that ticket without aborting the rest of the sweep.
 */
@Service
public class TicketAutomationService {

    private static final Logger log = LoggerFactory.getLogger(TicketAutomationService.class);

    private static final List<Status> RUNNING_STATUSES =
            List.of(Status.OPEN, Status.ASSIGNED, Status.IN_PROGRESS);

    private final TicketRepository tickets;
    private final TicketAuditRepository audit;
    private final BusinessCalendar calendar;
    private final Clock clock;
    private final TransactionOperations transactions;

    public TicketAutomationService(
            TicketRepository tickets,
            TicketAuditRepository audit,
            BusinessCalendar calendar,
            Clock clock,
            TransactionOperations transactions) {
        this.tickets = tickets;
        this.audit = audit;
        this.calendar = calendar;
        this.clock = clock;
        this.transactions = transactions;
    }

    /** Runs all three automation sweeps at the current {@link Clock} instant and returns the counts changed. */
    public AutomationRunSummary runAll() {
        Instant now = clock.instant();
        int closedNoResponse = sweep(List.of(Status.WAITING_FOR_REQUESTER),
                ticket -> ticket.closeIfNoResponse(now, calendar));
        int closedUnconfirmed = sweep(List.of(Status.RESOLVED),
                ticket -> ticket.closeIfUnconfirmed(now));
        int escalated = sweep(RUNNING_STATUSES,
                ticket -> ticket.escalateIfOverdue(now, calendar));

        AutomationRunSummary summary = new AutomationRunSummary(closedNoResponse, closedUnconfirmed, escalated);
        if (summary.totalChanged() > 0) {
            // Safe logging (#51): counts only, never user names or ticket text.
            log.info("ticket automation completed closedNoResponse={} closedUnconfirmed={} escalated={}",
                    closedNoResponse, closedUnconfirmed, escalated);
        }
        return summary;
    }

    private int sweep(List<Status> statuses, DomainRule rule) {
        List<UUID> candidateIds = tickets.findByStatusIn(statuses).stream()
                .map(TicketEntity::getId)
                .toList();
        int changed = 0;
        for (UUID id : candidateIds) {
            try {
                Boolean updated = transactions.execute(tx -> applyToTicket(id, rule));
                if (Boolean.TRUE.equals(updated)) {
                    changed++;
                }
            } catch (OptimisticLockingFailureException ex) {
                // Safe logging (#51): ID and error type only; ticket will be re-evaluated on the next run.
                log.debug("ticket automation skipped concurrent edit ticketId={} error=OptimisticLockingFailureException",
                        id);
            } catch (RuntimeException ex) {
                // Safe logging (#51): ID and error type only; one bad ticket must not block the remaining batch.
                log.warn("ticket automation skipped failed ticket ticketId={} error={}",
                        id, ex.getClass().getSimpleName());
            }
        }
        return changed;
    }

    private boolean applyToTicket(UUID id, DomainRule rule) {
        TicketEntity row = tickets.findById(id).orElse(null);
        if (row == null) {
            return false;
        }
        List<AuditEntry> stored = audit.findByTicketIdOrderByIdAsc(id).stream()
                .map(TicketAuditEntity::toEntry)
                .toList();
        Ticket ticket = row.toTicket(stored);
        if (!rule.apply(ticket)) {
            return false;
        }
        row.update(ticket);
        tickets.saveAndFlush(row);
        List<AuditEntry> history = ticket.getHistory();
        history.subList(stored.size(), history.size())
                .forEach(entry -> audit.save(TicketAuditEntity.of(ticket.getId(), entry)));
        return true;
    }

    @FunctionalInterface
    private interface DomainRule {
        boolean apply(Ticket ticket);
    }
}
