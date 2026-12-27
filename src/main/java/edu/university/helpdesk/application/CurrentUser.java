package edu.university.helpdesk.application;

import edu.university.helpdesk.domain.Role;
import java.util.Objects;
import java.util.UUID;

/** The authenticated actor as the domain sees them: a user name and exactly one domain role. */
public record CurrentUser(UUID id, String username, Role role) {

    public CurrentUser {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(username, "username");
        Objects.requireNonNull(role, "role");
    }
}
