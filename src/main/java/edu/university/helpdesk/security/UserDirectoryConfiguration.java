package edu.university.helpdesk.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import edu.university.helpdesk.application.UserDirectory;

/** The login accounts are also needed without a web server, for example by {@code TicketService} (#126). */
@Configuration
class UserDirectoryConfiguration {

    @Bean
    UserDirectory userDirectory() {
        return SeedUserDirectory.fromClasspath();
    }
}
