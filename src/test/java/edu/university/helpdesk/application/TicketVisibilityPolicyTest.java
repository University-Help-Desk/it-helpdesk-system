package edu.university.helpdesk.application;

import static org.assertj.core.api.Assertions.assertThat;

import edu.university.helpdesk.domain.Role;
import org.junit.jupiter.api.Test;

/** SR-16 / BL-25: a requester sees only their own tickets; staff see all. */
class TicketVisibilityPolicyTest {

    private final TicketVisibilityPolicy policy = new TicketVisibilityPolicy();

    @Test
    void requesterSeesOwnTicket() {
        assertThat(policy.canView(new CurrentUser("requester1", Role.REQUESTER), "requester1")).isTrue();
    }

    @Test
    void requesterDoesNotSeeSomeoneElsesTicket() {
        assertThat(policy.canView(new CurrentUser("requester1", Role.REQUESTER), "requester2")).isFalse();
    }

    @Test
    void requesterDoesNotSeeTicketWithoutOwner() {
        assertThat(policy.canView(new CurrentUser("requester1", Role.REQUESTER), null)).isFalse();
    }

    @Test
    void technicianAndManagerSeeAnyTicket() {
        assertThat(policy.canView(new CurrentUser("tech1", Role.TECHNICIAN), "requester2")).isTrue();
        assertThat(policy.canView(new CurrentUser("manager1", Role.MANAGER), "requester1")).isTrue();
    }

    @Test
    void ownerNamesAreComparedExactly() {
        assertThat(policy.canView(new CurrentUser("requester1", Role.REQUESTER), "Requester1")).isFalse();
    }

    @Test
    void filterKeepsOnlyVisibleOwners() {
        var owners = java.util.List.of("requester1", "requester2", "requester1");
        assertThat(policy.visibleOwners(new CurrentUser("requester1", Role.REQUESTER), owners))
            .containsExactly("requester1", "requester1");
        assertThat(policy.visibleOwners(new CurrentUser("manager1", Role.MANAGER), owners)).hasSize(3);
    }
}
