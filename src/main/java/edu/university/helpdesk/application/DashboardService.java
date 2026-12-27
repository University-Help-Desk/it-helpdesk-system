package edu.university.helpdesk.application;

import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import edu.university.helpdesk.domain.AuditAction;
import edu.university.helpdesk.domain.AuditEntry;
import edu.university.helpdesk.domain.BusinessCalendar;
import edu.university.helpdesk.domain.DashboardCounts;
import edu.university.helpdesk.domain.Role;
import edu.university.helpdesk.domain.SlaStop;
import edu.university.helpdesk.domain.Status;
import edu.university.helpdesk.domain.TicketFacts;
import edu.university.helpdesk.persistence.TicketAuditEntity;
import edu.university.helpdesk.persistence.TicketAuditRepository;
import edu.university.helpdesk.persistence.TicketEntity;
import edu.university.helpdesk.persistence.TicketRepository;

/**
 * BL-33 (#33) / SR-15: counts of the manager dashboard, calculated from the stored tickets on every call.
 * The counting rules are in {@link DashboardCounts}; this class only loads the data and checks the role.
 */
@Service
public class DashboardService {

    private final TicketRepository tickets;
    private final TicketAuditRepository audit;
    private final BusinessCalendar calendar;
    private final Clock clock;

    public DashboardService(TicketRepository tickets, TicketAuditRepository audit, BusinessCalendar calendar,
            Clock clock) {
        this.tickets = tickets;
        this.audit = audit;
        this.calendar = calendar;
        this.clock = clock;
    }

    /**
     * @throws AccessDeniedException if the user is not a manager (UR-07); a web request then gets HTTP 403
     */
    @Transactional(readOnly = true)
    public DashboardCounts countsFor(CurrentUser user) {
        if (user == null || user.role() != Role.MANAGER) {
            throw new AccessDeniedException("Only an IT manager may see the dashboard");
        }
        Instant now = clock.instant();
        List<TicketEntity> rows = tickets.findByStatusInOrResolvedAtGreaterThanEqual(
                DashboardCounts.OPEN_STATUSES, calendar.startOfWeek(now));
        Map<UUID, List<AuditEntry>> statusChanges = statusChanges(rows.stream().map(TicketEntity::getId).toList());
        List<TicketFacts> facts = rows.stream()
                .map(row -> facts(row, statusChanges.getOrDefault(row.getId(), List.of())))
                .toList();
        return DashboardCounts.of(facts, now, calendar);
    }

    private static TicketFacts facts(TicketEntity row, List<AuditEntry> statusChanges) {
        return new TicketFacts(row.getStatus(), row.getPriority(), row.isCampusWideOutage(), row.getAssigneeId(),
                row.getCreatedAt(), firstStartOfWork(statusChanges), row.getResolvedAt(),
                SlaStop.fromHistory(statusChanges));
    }

    private Map<UUID, List<AuditEntry>> statusChanges(List<UUID> ticketIds) {
        return audit.findByTicketIdInAndActionOrderByIdAsc(ticketIds, AuditAction.STATUS_CHANGED).stream()
                .collect(Collectors.groupingBy(TicketAuditEntity::getTicketId,
                        Collectors.mapping(TicketAuditEntity::toEntry, Collectors.toList())));
    }

    /** First T-02 of the ticket (FS-02 R-05), null if there is none; later starts after a reopen do not count. */
    private static Instant firstStartOfWork(List<AuditEntry> statusChanges) {
        return statusChanges.stream()
                .filter(entry -> entry.fromStatus() == Status.ASSIGNED && entry.toStatus() == Status.IN_PROGRESS)
                .map(AuditEntry::occurredAt)
                .findFirst()
                .orElse(null);
    }
}
