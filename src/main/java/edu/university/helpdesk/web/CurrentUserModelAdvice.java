package edu.university.helpdesk.web;

import edu.university.helpdesk.application.CurrentUser;
import edu.university.helpdesk.security.AuthorityRoleMapping;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

/**
 * Populates {@code username} and {@code role} on every Thymeleaf view when a user is signed in,
 * so the shared navigation header renders consistently across public and protected pages (#35).
 */
@ControllerAdvice
class CurrentUserModelAdvice {

    @ModelAttribute
    void populateCurrentUser(Authentication authentication, Model model) {
        if (authentication == null
                || !authentication.isAuthenticated()
                || authentication instanceof AnonymousAuthenticationToken) {
            return;
        }
        CurrentUser user = AuthorityRoleMapping.toCurrentUser(authentication);
        model.addAttribute("username", user.username());
        model.addAttribute("role", user.role());
    }
}
