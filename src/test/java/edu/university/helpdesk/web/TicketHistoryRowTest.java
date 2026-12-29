package edu.university.helpdesk.web;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import edu.university.helpdesk.application.TicketDetails;
import edu.university.helpdesk.domain.AuditAction;
import edu.university.helpdesk.domain.AuditEntry;
import edu.university.helpdesk.domain.Status;

/** BL-34 (#34) / UR-01, SR-09: the history is readable: names instead of ids, local time. */
class TicketHistoryRowTest {

    private static final UUID MANAGER = UUID.fromString("00000000-0000-4000-8000-0000000000c1");
    private static final UUID TECH_1 = UUID.fromString("00000000-0000-4000-8000-0000000000b1");
    private static final UUID TECH_2 = UUID.fromString("00000000-0000-4000-8000-0000000000b2");
    private static final Map<UUID, String> NAMES = Map.of(MANAGER, "manager1", TECH_1, "tech1", TECH_2, "tech2");
    private static final Instant AT = Instant.parse("2027-01-04T21:30:00Z");

    @Test
    void showsNamesAndIstanbulTime() {
        assertEquals(new TicketHistoryRow("05.01.2027 00:30", "manager1", "Assigned to tech1", null),
                row(AuditAction.ASSIGNED, MANAGER, Status.OPEN, Status.ASSIGNED, null, TECH_1.toString(), null));
        assertEquals(new TicketHistoryRow("05.01.2027 00:30", "tech1", "Reassigned from tech1 to tech2", "Holiday"),
                row(AuditAction.REASSIGNED, TECH_1, Status.ASSIGNED, Status.ASSIGNED,
                        TECH_1.toString(), TECH_2.toString(), "Holiday"));
    }

    @Test
    void showsStatusChangesOfTheSystem() {
        assertEquals(new TicketHistoryRow("05.01.2027 00:30", "System", "Status: RESOLVED → CLOSED", "Closed"),
                row(AuditAction.STATUS_CHANGED, null, Status.RESOLVED, Status.CLOSED, null, null, "Closed"));
    }

    @Test
    void unknownUserIsNotAnError() {
        assertEquals("unknown user",
                row(AuditAction.CREATED, UUID.randomUUID(), null, Status.OPEN, null, null, null).who());
    }

    private static TicketHistoryRow row(AuditAction action, UUID actor, Status from, Status to,
            String oldValue, String newValue, String note) {
        AuditEntry entry = new AuditEntry(AT, action, actor, from, to, oldValue, newValue, note);
        return TicketHistoryRow.of(new TicketDetails(null, List.of(entry), NAMES)).get(0);
    }
}
