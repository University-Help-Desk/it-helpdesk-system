package edu.university.helpdesk.web;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import edu.university.helpdesk.application.TicketDetails;
import edu.university.helpdesk.domain.AuditEntry;

/** One line of the ticket history in readable form (#34). Times are shown in Europe/Istanbul. */
public record TicketHistoryRow(String at, String who, String what, String note) {

    private static final DateTimeFormatter TIME =
            DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm").withZone(ZoneId.of("Europe/Istanbul"));

    static List<TicketHistoryRow> of(TicketDetails details) {
        Map<UUID, String> names = details.userNames();
        return details.history().stream()
                .map(entry -> new TicketHistoryRow(format(entry.occurredAt()),
                        entry.isBySystem() ? "System" : name(names, entry.actorId()),
                        describe(entry, names), entry.note()))
                .toList();
    }

    static String format(Instant instant) {
        return TIME.format(instant);
    }

    private static String describe(AuditEntry entry, Map<UUID, String> names) {
        return switch (entry.action()) {
            case CREATED -> "Ticket submitted";
            case ASSIGNED -> "Assigned to " + name(names, entry.newValue());
            case REASSIGNED -> "Reassigned from " + name(names, entry.oldValue()) + " to "
                    + name(names, entry.newValue());
            case STATUS_CHANGED -> "Status: " + entry.fromStatus() + " → " + entry.toStatus();
            case PRIORITY_CHANGED -> "Priority: " + entry.oldValue() + " → " + entry.newValue();
            case CAMPUS_WIDE_OUTAGE_CHANGED -> "Campus-wide outage: " + entry.oldValue() + " → " + entry.newValue();
        };
    }

    private static String name(Map<UUID, String> names, String id) {
        return id == null ? "nobody" : name(names, UUID.fromString(id));
    }

    private static String name(Map<UUID, String> names, UUID id) {
        return names.getOrDefault(id, "unknown user");
    }
}
