package edu.university.helpdesk.security;

import java.util.List;
import java.util.UUID;

import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;

import edu.university.helpdesk.application.LoginAccount;

/** The signed-in account as Spring Security keeps it: the user name plus the {@code users.id} (#108). */
public final class LoginPrincipal extends User {

    private static final long serialVersionUID = 1L;

    private final UUID id;

    public LoginPrincipal(LoginAccount account) {
        super(account.username(), account.passwordHash(),
                List.of(new SimpleGrantedAuthority(AuthorityRoleMapping.authorityOf(account.role()))));
        this.id = account.id();
    }

    public UUID id() {
        return id;
    }
}
