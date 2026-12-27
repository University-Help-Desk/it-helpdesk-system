package edu.university.helpdesk.security;

import edu.university.helpdesk.application.CurrentUser;
import edu.university.helpdesk.domain.Role;
import java.util.List;
import java.util.Optional;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;

/** The single place where Spring Security authorities and the domain {@link Role} are translated. */
public final class AuthorityRoleMapping {

    private static final String PREFIX = "ROLE_";

    private AuthorityRoleMapping() {
    }

    public static String authorityOf(Role role) {
        return PREFIX + role.name();
    }

    public static CurrentUser toCurrentUser(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new IllegalArgumentException("No authenticated user");
        }
        List<Role> roles = authentication.getAuthorities().stream()
            .map(GrantedAuthority::getAuthority)
            .map(AuthorityRoleMapping::roleOf)
            .flatMap(Optional::stream)
            .toList();
        if (roles.size() != 1) {
            throw new IllegalArgumentException("Expected exactly one domain role but found " + roles.size());
        }
        if (!(authentication.getPrincipal() instanceof LoginPrincipal principal)) {
            throw new IllegalArgumentException("The principal has no user id");
        }
        return new CurrentUser(principal.id(), authentication.getName(), roles.get(0));
    }

    private static Optional<Role> roleOf(String authority) {
        for (Role role : Role.values()) {
            if (authorityOf(role).equals(authority)) {
                return Optional.of(role);
            }
        }
        return Optional.empty();
    }
}
