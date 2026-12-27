package edu.university.helpdesk;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;

import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.UUID;

import org.springframework.test.web.servlet.request.RequestPostProcessor;

import edu.university.helpdesk.application.CurrentUser;
import edu.university.helpdesk.application.LoginAccount;
import edu.university.helpdesk.domain.Role;
import edu.university.helpdesk.security.LoginPrincipal;

/** Signed-in users for tests. The five seeded names have the ids of V5__login_accounts.sql. */
public final class TestUsers {

    private static final Map<String, String> SEEDED = Map.of(
            "requester1", "a1", "requester2", "a2", "tech1", "b1", "tech2", "b2", "manager1", "c1");

    private TestUsers() {
    }

    public static UUID idOf(String name) {
        String suffix = SEEDED.get(name);
        return suffix == null
                ? UUID.nameUUIDFromBytes(name.getBytes(StandardCharsets.UTF_8))
                : UUID.fromString("00000000-0000-4000-8000-0000000000" + suffix);
    }

    public static CurrentUser current(String name, Role role) {
        return new CurrentUser(idOf(name), name, role);
    }

    public static RequestPostProcessor signedIn(String name, String role) {
        return user(new LoginPrincipal(new LoginAccount(idOf(name), name, "n/a", Role.valueOf(role))));
    }
}
