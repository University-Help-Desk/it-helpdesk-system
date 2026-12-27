package edu.university.helpdesk.security;

import java.util.Optional;

import org.springframework.stereotype.Component;

import edu.university.helpdesk.application.LoginAccount;
import edu.university.helpdesk.application.UserDirectory;
import edu.university.helpdesk.persistence.UserRepository;

/** Login accounts from the {@code users} table (#108). A row without a password hash is not an account. */
@Component
class DatabaseUserDirectory implements UserDirectory {

    private final UserRepository users;

    DatabaseUserDirectory(UserRepository users) {
        this.users = users;
    }

    @Override
    public Optional<LoginAccount> findByUsername(String username) {
        return users.findByName(username)
                .filter(user -> user.getPasswordHash() != null)
                .map(user -> new LoginAccount(user.getId(), user.getName(), user.getPasswordHash(), user.getRole()));
    }
}
