package edu.university.helpdesk.security;

import edu.university.helpdesk.application.LoginAccount;
import edu.university.helpdesk.TestUsers;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import edu.university.helpdesk.domain.Role;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

/** BL-25: Spring Security authorities are mapped to the domain Role in one place. */
class AuthorityRoleMappingTest {

    private static UsernamePasswordAuthenticationToken auth(String name, String... authorities) {
        return UsernamePasswordAuthenticationToken.authenticated(
            new LoginPrincipal(new LoginAccount(TestUsers.idOf(name), name, "n/a", Role.REQUESTER)), "n/a",
            java.util.Arrays.stream(authorities).map(SimpleGrantedAuthority::new).toList());
    }

    @Test
    void mapsEachAuthorityToItsDomainRole() {
        assertThat(AuthorityRoleMapping.toCurrentUser(auth("a", "ROLE_REQUESTER")))
            .isEqualTo(TestUsers.current("a", Role.REQUESTER));
        assertThat(AuthorityRoleMapping.toCurrentUser(auth("b", "ROLE_TECHNICIAN")).role()).isEqualTo(Role.TECHNICIAN);
        assertThat(AuthorityRoleMapping.toCurrentUser(auth("c", "ROLE_MANAGER")).role()).isEqualTo(Role.MANAGER);
    }

    @Test
    void authorityNameIsDerivedFromTheDomainRole() {
        assertThat(AuthorityRoleMapping.authorityOf(Role.MANAGER)).isEqualTo("ROLE_MANAGER");
    }

    @Test
    void userWithoutKnownRoleIsRejected() {
        assertThatThrownBy(() -> AuthorityRoleMapping.toCurrentUser(auth("x", "ROLE_GUEST")))
            .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> AuthorityRoleMapping.toCurrentUser(auth("x")))
            .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void userWithSeveralRolesIsRejectedBecauseTheDomainHasOneRolePerActor() {
        assertThatThrownBy(() -> AuthorityRoleMapping.toCurrentUser(auth("x", "ROLE_REQUESTER", "ROLE_MANAGER")))
            .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void missingAuthenticationIsRejected() {
        assertThat(List.of(Role.values())).hasSize(3);
        assertThatThrownBy(() -> AuthorityRoleMapping.toCurrentUser(null)).isInstanceOf(IllegalArgumentException.class);
    }
}
