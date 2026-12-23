package edu.university.helpdesk.application;

import edu.university.helpdesk.domain.Role;
import java.util.Objects;

/** The authenticated actor as the domain sees them: a user name and exactly one domain role. */
public record CurrentUser(String username, Role role) {

    public CurrentUser {
        Objects.requireNonNull(username, "username");
        Objects.requireNonNull(role, "role");
    }
}
