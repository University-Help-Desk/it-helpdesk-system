package edu.university.helpdesk.application;

import edu.university.helpdesk.domain.Role;
import java.util.Objects;

/** A login account. The password is only ever held as a hash. */
public record LoginAccount(String username, String passwordHash, Role role) {

    public LoginAccount {
        Objects.requireNonNull(username, "username");
        Objects.requireNonNull(passwordHash, "passwordHash");
        Objects.requireNonNull(role, "role");
    }
}
