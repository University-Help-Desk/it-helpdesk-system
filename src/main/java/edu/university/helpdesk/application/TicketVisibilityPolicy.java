package edu.university.helpdesk.application;

import edu.university.helpdesk.domain.Role;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Component;

/**
 * Who may see which ticket (SR-16 / BL-25): a requester sees only tickets they own; technicians and
 * managers see all tickets because they triage and assign them. Persistence and ticket lists are
 * not wired yet; callers pass the ticket owner's user name.
 */
@Component
public class TicketVisibilityPolicy {

    public boolean canView(CurrentUser user, UUID ticketOwnerId) {
        if (user.role() == Role.REQUESTER) {
            return ticketOwnerId != null && ticketOwnerId.equals(user.id());
        }
        return true;
    }

    /** Keeps only the owners (one entry per ticket) whose tickets the user may see. */
    public List<UUID> visibleOwners(CurrentUser user, List<UUID> ticketOwnerIds) {
        return ticketOwnerIds.stream().filter(owner -> canView(user, owner)).toList();
    }
}
