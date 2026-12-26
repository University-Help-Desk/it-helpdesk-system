package edu.university.helpdesk.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

import org.junit.jupiter.api.Test;

/** #126: a restored ticket has the same values and follows the same rules as before it was stored. */
class TicketRestoreTest {

    private static final Instant T0 = Instant.parse("2027-01-04T07:00:00Z");
    private static final UserAccount OWNER = new UserAccount(UUID.randomUUID(), Role.REQUESTER, true);
    private static final UserAccount MANAGER = new UserAccount(UUID.randomUUID(), Role.MANAGER, true);
    private static final UserAccount TECH = new UserAccount(UUID.randomUUID(), Role.TECHNICIAN, true);
    private static final UserAccount OTHER_TECH = new UserAccount(UUID.randomUUID(), Role.TECHNICIAN, true);

    @Test
    void restoringKeepsStateAndHistoryAndAddsNoEntry() {
        Ticket original = inProgress();
        original.changePriority(Priority.CRITICAL, MANAGER, T0.plusSeconds(180));
        original.setCampusWideOutage(true, MANAGER, T0.plusSeconds(180));

        Ticket restored = Ticket.restore(stateOf(original), original.getHistory());

        assertEquals(stateOf(original), stateOf(restored));
        assertEquals(original.getHistory(), restored.getHistory());
        assertEquals(original.getWorkStartedAt(), restored.getWorkStartedAt());
    }

    @Test
    void restoredTicketStillKnowsItsAssigneeAndOwner() {
        Ticket restored = Ticket.restore(stateOf(inProgress()), inProgress().getHistory());

        assertThrows(InvalidTransitionException.class,
                () -> restored.resolve("Fixed", OTHER_TECH, T0.plusSeconds(300)));
        restored.resolve("Access point replaced", TECH, T0.plusSeconds(300));
        restored.changeStatus(Status.CLOSED, OWNER, T0.plusSeconds(360));

        assertEquals(Status.CLOSED, restored.getStatus());
    }

    @Test
    void restoredResolvedTicketStillClosesAfterSevenDays() {
        Ticket original = inProgress();
        Instant resolvedAt = T0.plusSeconds(300);
        original.resolve("Access point replaced", TECH, resolvedAt);

        Ticket restored = Ticket.restore(stateOf(original), original.getHistory());

        assertTrue(restored.closeIfUnconfirmed(resolvedAt.plus(Duration.ofDays(7))));
        assertEquals(original.getHistory().size() + 1, restored.getHistory().size());
    }

    private static Ticket inProgress() {
        Ticket ticket = Ticket.create("No Wi-Fi", "No connection in the lab", Category.NETWORK_WIFI,
                RequestType.INCIDENT, "Building B, Room 204", true, T0, OWNER.id());
        ticket.assign(MANAGER, TECH, null, T0.plusSeconds(60));
        ticket.changeStatus(Status.IN_PROGRESS, TECH, T0.plusSeconds(120));
        return ticket;
    }

    private static TicketState stateOf(Ticket t) {
        return new TicketState(t.getId(), t.getTitle(), t.getDescription(), t.getCategory(), t.getRequestType(),
                t.getLocation(), t.isBlocksWorkflow(), t.getPriority(), t.isCampusWideOutage(), t.getStatus(),
                t.getRequesterId(), t.getAssigneeId(), t.getCreatedAt(), t.getStatusChangedAt(), t.getResolvedAt(),
                t.getReopenCount(), t.getResolutionNote(), t.getCancellationReason());
    }
}
