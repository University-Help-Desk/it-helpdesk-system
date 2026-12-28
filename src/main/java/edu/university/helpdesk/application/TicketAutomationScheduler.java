package edu.university.helpdesk.application;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * #144: periodically triggers {@link TicketAutomationService} for {@code SR-08}, {@code SR-10}, and {@code SR-14}.
 */
@Component
@ConditionalOnProperty(name = "helpdesk.automation.enabled", havingValue = "true", matchIfMissing = true)
public class TicketAutomationScheduler {

    private final TicketAutomationService automationService;

    public TicketAutomationScheduler(TicketAutomationService automationService) {
        this.automationService = automationService;
    }

    @Scheduled(fixedDelayString = "${helpdesk.automation.interval:PT5M}")
    public void runAutomation() {
        automationService.runAll();
    }
}
