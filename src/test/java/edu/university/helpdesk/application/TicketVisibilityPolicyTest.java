package edu.university.helpdesk.application;

import edu.university.helpdesk.TestUsers;
import static org.assertj.core.api.Assertions.assertThat;

import edu.university.helpdesk.domain.Role;
import org.junit.jupiter.api.Test;

/** SR-16 / BL-25: a requester sees only their own tickets; staff see all. */
class TicketVisibilityPolicyTest {

    private final TicketVisibilityPolicy policy = new TicketVisibilityPolicy();

    @Test
    void requesterSeesOwnTicket() {
        assertThat(policy.canView(TestUsers.current("requester1", Role.REQUESTER), TestUsers.idOf("requester1"))).isTrue();
    }

    @Test
    void requesterDoesNotSeeSomeoneElsesTicket() {
        assertThat(policy.canView(TestUsers.current("requester1", Role.REQUESTER), TestUsers.idOf("requester2"))).isFalse();
    }

    @Test
    void requesterDoesNotSeeTicketWithoutOwner() {
        assertThat(policy.canView(TestUsers.current("requester1", Role.REQUESTER), null)).isFalse();
    }

    @Test
    void technicianAndManagerSeeAnyTicket() {
        assertThat(policy.canView(TestUsers.current("tech1", Role.TECHNICIAN), TestUsers.idOf("requester2"))).isTrue();
        assertThat(policy.canView(TestUsers.current("manager1", Role.MANAGER), TestUsers.idOf("requester1"))).isTrue();
    }

    @Test
    void ownerIsComparedByIdNotByName() {
        assertThat(policy.canView(TestUsers.current("requester1", Role.REQUESTER), java.util.UUID.randomUUID())).isFalse();
    }

    @Test
    void filterKeepsOnlyVisibleOwners() {
        var owners = java.util.List.of(TestUsers.idOf("requester1"), TestUsers.idOf("requester2"),
                TestUsers.idOf("requester1"));
        assertThat(policy.visibleOwners(TestUsers.current("requester1", Role.REQUESTER), owners))
            .containsExactly(TestUsers.idOf("requester1"), TestUsers.idOf("requester1"));
        assertThat(policy.visibleOwners(TestUsers.current("manager1", Role.MANAGER), owners)).hasSize(3);
    }
}
