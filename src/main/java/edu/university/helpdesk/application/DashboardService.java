package edu.university.helpdesk.application;

import java.time.Clock;
import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import edu.university.helpdesk.domain.BusinessCalendar;
import edu.university.helpdesk.domain.DashboardCounts;
import edu.university.helpdesk.domain.Role;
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
        Map<UUID, Instant> workStarted = firstStartOfWork(rows.stream().map(TicketEntity::getId).toList());
        List<TicketFacts> facts = rows.stream()
                .map(row -> new TicketFacts(row.getStatus(), row.getPriority(), row.isCampusWideOutage(),
                        row.getAssigneeId(), row.getCreatedAt(), row.getStatusChangedAt(),
                        workStarted.get(row.getId()), row.getResolvedAt()))
                .toList();
        return DashboardCounts.of(facts, now, calendar);
    }

    /** First T-02 of every ticket (FS-02 R-05); later starts after a reopen do not count. */
    private Map<UUID, Instant> firstStartOfWork(List<UUID> ticketIds) {
        Map<UUID, Instant> first = new HashMap<>();
        for (TicketAuditEntity row : audit.findByTicketIdInAndFromStatusAndToStatusOrderByIdAsc(
                ticketIds, Status.ASSIGNED, Status.IN_PROGRESS)) {
            first.putIfAbsent(row.getTicketId(), row.toEntry().occurredAt());
        }
        return first;
    }
}
