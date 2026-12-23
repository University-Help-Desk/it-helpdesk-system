package edu.university.helpdesk.security;

import edu.university.helpdesk.application.TicketVisibilityPolicy;
import edu.university.helpdesk.application.UserDirectory;
import edu.university.helpdesk.domain.Role;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Form login with seeded synthetic users (DEC-008). Only authentication and coarse page access are
 * decided here; business permissions (assign, resolve, reopen) stay in the domain.
 */
@Configuration
@ConditionalOnWebApplication
class SecurityConfig {

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http) {
        http.authorizeHttpRequests(requests -> requests
                .requestMatchers("/", "/login", "/error", "/actuator/**").permitAll()
                .requestMatchers("/css/**", "/js/**", "/images/**", "/favicon.ico").permitAll()
                .requestMatchers("/staff/**").hasAnyRole(Role.TECHNICIAN.name(), Role.MANAGER.name())
                .anyRequest().authenticated())
            .formLogin(form -> form.loginPage("/login").defaultSuccessUrl("/tickets", true).permitAll())
            .logout(logout -> logout.logoutSuccessUrl("/login?logout"));
        return http.build();
    }

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    UserDirectory userDirectory() {
        return SeedUserDirectory.fromClasspath();
    }

    @Bean
    UserDetailsService userDetailsService(UserDirectory directory) {
        return username -> directory.findByUsername(username)
            .map(account -> User.withUsername(account.username())
                .password(account.passwordHash())
                .authorities(AuthorityRoleMapping.authorityOf(account.role()))
                .build())
            .orElseThrow(() -> new UsernameNotFoundException("Unknown user"));
    }

    @Bean
    TicketVisibilityPolicy ticketVisibilityPolicy() {
        return new TicketVisibilityPolicy();
    }
}
