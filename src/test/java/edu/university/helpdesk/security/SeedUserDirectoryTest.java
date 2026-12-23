package edu.university.helpdesk.security;

import static org.assertj.core.api.Assertions.assertThat;

import edu.university.helpdesk.application.LoginAccount;
import edu.university.helpdesk.domain.Role;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

/** BL-25 / NFR-03: seeded users are synthetic, cover all roles and store only BCrypt hashes. */
class SeedUserDirectoryTest {

    private final SeedUserDirectory directory = SeedUserDirectory.fromClasspath();

    @Test
    void seedContainsTheUsersOfScenarioSc02() {
        assertThat(directory.findByUsername("requester1")).map(LoginAccount::role).contains(Role.REQUESTER);
        assertThat(directory.findByUsername("requester2")).map(LoginAccount::role).contains(Role.REQUESTER);
        assertThat(directory.findByUsername("tech1")).map(LoginAccount::role).contains(Role.TECHNICIAN);
        assertThat(directory.findByUsername("tech2")).map(LoginAccount::role).contains(Role.TECHNICIAN);
        assertThat(directory.findByUsername("manager1")).map(LoginAccount::role).contains(Role.MANAGER);
    }

    @Test
    void unknownUserIsAbsent() {
        assertThat(directory.findByUsername("nobody")).isEmpty();
    }

    @Test
    void passwordsAreBcryptHashesAndNeverPlainText() {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        for (String name : new String[] {"requester1", "requester2", "tech1", "tech2", "manager1"}) {
            LoginAccount account = directory.findByUsername(name).orElseThrow();
            assertThat(account.passwordHash()).startsWith("$2");
            assertThat(account.passwordHash()).doesNotContain("helpdesk-demo-only");
            assertThat(encoder.matches("helpdesk-demo-only", account.passwordHash())).isTrue();
            assertThat(encoder.matches("wrong", account.passwordHash())).isFalse();
        }
    }
}
