package edu.university.helpdesk.application;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * #144: enables Spring scheduling for {@link TicketAutomationScheduler} unless disabled in tests.
 */
@Configuration
@EnableScheduling
@ConditionalOnProperty(name = "helpdesk.automation.enabled", havingValue = "true", matchIfMissing = true)
public class SchedulingConfiguration {
}
