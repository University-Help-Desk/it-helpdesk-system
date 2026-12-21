package edu.university.helpdesk.application;

import edu.university.helpdesk.domain.Role;
import java.util.Objects;

/** A login account. The password is only ever held as a hash. */
public record UserAccount(String username, String passwordHash, Role role) {

    public UserAccount {
        Objects.requireNonNull(username, "username");
        Objects.requireNonNull(passwordHash, "passwordHash");
        Objects.requireNonNull(role, "role");
    }
}
