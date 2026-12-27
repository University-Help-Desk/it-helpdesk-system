package edu.university.helpdesk.web;

import static edu.university.helpdesk.TestUsers.current;
import static edu.university.helpdesk.TestUsers.signedIn;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.matchesPattern;
import static org.hamcrest.Matchers.not;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import edu.university.helpdesk.TestcontainersConfiguration;
import edu.university.helpdesk.application.CreateTicketCommand;
import edu.university.helpdesk.application.DashboardService;
import edu.university.helpdesk.application.TicketCreationService;
import edu.university.helpdesk.application.TicketRef;
import edu.university.helpdesk.application.TicketService;
import edu.university.helpdesk.domain.Category;
import edu.university.helpdesk.domain.DashboardCounts;
import edu.university.helpdesk.domain.Priority;
import edu.university.helpdesk.domain.RequestType;
import edu.university.helpdesk.domain.Role;
import edu.university.helpdesk.domain.Status;
import edu.university.helpdesk.domain.Ticket;
import edu.university.helpdesk.persistence.TicketEntity;
import edu.university.helpdesk.persistence.TicketRepository;

/**
 * BL-42 (#36) / UR-03, UR-04, UR-07: verifies technician queue state-permitted actions,
 * staff action endpoints, role restrictions, and manager dashboard count consistency with {@link DashboardService}.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
@Transactional
class StaffQueueAndDashboardIntegrationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private TicketCreationService creationService;

    @Autowired
    private TicketService ticketService;

    @Autowired
    private DashboardService dashboardService;

    @Autowired
    private TicketRepository ticketRepository;

    @Test
    void managerDashboardIsRestrictedToManagersAndNavLinkMatchesRole() throws Exception {
        mockMvc.perform(get("/manager/dashboard").with(signedIn("requester1", "REQUESTER")))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/manager/dashboard").with(signedIn("tech1", "TECHNICIAN")))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/staff/queue").with(signedIn("tech1", "TECHNICIAN")))
                .andExpect(status().isOk())
                .andExpect(content().string(not(containsString("/manager/dashboard"))));

        mockMvc.perform(get("/manager/dashboard").with(signedIn("manager1", "MANAGER")))
                .andExpect(status().isOk())
                .andExpect(view().name("manager-dashboard"))
                .andExpect(content().string(containsString("Manager dashboard")));
    }

    @Test
    void managerDashboardDisplaysCountsConsistentWithDashboardService() throws Exception {
        Ticket openTicket = creationService.createTicketFor(
                new CreateTicketCommand("Lab Wi-Fi issue", "No connectivity.", Category.NETWORK_WIFI,
                        RequestType.INCIDENT, "Lab 1", false),
                current("requester1", Role.REQUESTER));
        Ticket resolvedTicket = creationService.createTicketFor(
                new CreateTicketCommand("Mouse broken", "Left button stuck.", Category.HARDWARE,
                        RequestType.INCIDENT, "Lab 2", false),
                current("requester1", Role.REQUESTER));

        TicketEntity toResolve = ticketRepository.findById(resolvedTicket.getId()).orElseThrow();
        TicketRef ref = ticketService.assign(new TicketRef(toResolve.getId(), toResolve.getVersion()),
                "tech1", null, current("manager1", Role.MANAGER));
        ref = ticketService.changeStatus(ref, Status.IN_PROGRESS, current("tech1", Role.TECHNICIAN));
        ticketService.resolve(ref, "Replaced mouse", current("tech1", Role.TECHNICIAN));

        DashboardCounts expected = dashboardService.countsFor(current("manager1", Role.MANAGER));
        assertEquals(1, expected.open());
        assertEquals(1, expected.unassigned());
        assertEquals(1, expected.resolvedToday());

        mockMvc.perform(get("/manager/dashboard").with(signedIn("manager1", "MANAGER")))
                .andExpect(status().isOk())
                .andExpect(content().string(matchesPattern("(?s).*data-metric=\"open\"[^>]*>\\s*<div class=\"kpi-value\">" + expected.open() + "</div>.*")))
                .andExpect(content().string(matchesPattern("(?s).*data-metric=\"unassigned\"[^>]*>\\s*<div class=\"kpi-value\">" + expected.unassigned() + "</div>.*")))
                .andExpect(content().string(matchesPattern("(?s).*data-metric=\"overdue\"[^>]*>\\s*<div class=\"kpi-value\">" + expected.overdue() + "</div>.*")))
                .andExpect(content().string(matchesPattern("(?s).*data-metric=\"resolved-today\"[^>]*>\\s*<div class=\"kpi-value\">" + expected.resolvedToday() + "</div>.*")))
                .andExpect(content().string(matchesPattern("(?s).*data-metric=\"resolved-week\"[^>]*>\\s*<div class=\"kpi-value\">" + expected.resolvedThisWeek() + "</div>.*")));

        assertEquals(Status.OPEN, ticketRepository.findById(openTicket.getId()).orElseThrow().getStatus());
    }

    @Test
    void technicianSeesOnlyActionsPermittedInCurrentStateAcrossLifecycle() throws Exception {
        Ticket created = creationService.createTicketFor(
                new CreateTicketCommand("Projector dim", "Bulb fading.", Category.CLASSROOM_EQUIPMENT,
                        RequestType.INCIDENT, "Room 102", true),
                current("requester1", Role.REQUESTER));
        UUID id = created.getId();

        // Unassigned OPEN -> technician claims ticket
        TicketEntity openRow = ticketRepository.findById(id).orElseThrow();
        mockMvc.perform(post("/staff/tickets/" + id + "/assign")
                        .with(signedIn("tech1", "TECHNICIAN"))
                        .with(csrf())
                        .param("version", String.valueOf(openRow.getVersion()))
                        .param("technician", "tech1"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/staff/queue"));

        // ASSIGNED -> shows description and Start work, hides Ask requester / Resolve / Resume work
        mockMvc.perform(get("/staff/queue").with(signedIn("tech1", "TECHNICIAN")))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Projector dim")))
                .andExpect(content().string(containsString("Bulb fading.")))
                .andExpect(content().string(containsString("Start work")))
                .andExpect(content().string(not(containsString("Ask requester"))))
                .andExpect(content().string(not(containsString("Resume work"))));

        // Start work -> IN_PROGRESS -> shows Ask requester & Resolve, hides Start work & Resume work
        TicketEntity assignedRow = ticketRepository.findById(id).orElseThrow();
        mockMvc.perform(post("/staff/tickets/" + id + "/status")
                        .with(signedIn("tech1", "TECHNICIAN"))
                        .with(csrf())
                        .param("version", String.valueOf(assignedRow.getVersion()))
                        .param("target", "IN_PROGRESS"))
                .andExpect(status().is3xxRedirection());

        mockMvc.perform(get("/staff/queue").with(signedIn("tech1", "TECHNICIAN")))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Ask requester")))
                .andExpect(content().string(containsString(">Resolve<")))
                .andExpect(content().string(not(containsString("Start work"))))
                .andExpect(content().string(not(containsString("Resume work"))));

        // Ask requester -> WAITING_FOR_REQUESTER -> shows Resume work, hides Start work & Resolve
        TicketEntity inProgressRow = ticketRepository.findById(id).orElseThrow();
        mockMvc.perform(post("/staff/tickets/" + id + "/status")
                        .with(signedIn("tech1", "TECHNICIAN"))
                        .with(csrf())
                        .param("version", String.valueOf(inProgressRow.getVersion()))
                        .param("target", "WAITING_FOR_REQUESTER"))
                .andExpect(status().is3xxRedirection());

        mockMvc.perform(get("/staff/queue").with(signedIn("tech1", "TECHNICIAN")))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Resume work")))
                .andExpect(content().string(not(containsString("Start work"))))
                .andExpect(content().string(not(containsString(">Resolve<"))));

        // Resume & Resolve -> RESOLVED -> shows No actions available
        TicketEntity waitingRow = ticketRepository.findById(id).orElseThrow();
        mockMvc.perform(post("/staff/tickets/" + id + "/status")
                        .with(signedIn("tech1", "TECHNICIAN"))
                        .with(csrf())
                        .param("version", String.valueOf(waitingRow.getVersion()))
                        .param("target", "IN_PROGRESS"))
                .andExpect(status().is3xxRedirection());

        TicketEntity resumedRow = ticketRepository.findById(id).orElseThrow();
        mockMvc.perform(post("/staff/tickets/" + id + "/resolve")
                        .with(signedIn("tech1", "TECHNICIAN"))
                        .with(csrf())
                        .param("version", String.valueOf(resumedRow.getVersion()))
                        .param("note", "Replaced projector bulb"))
                .andExpect(status().is3xxRedirection());

        mockMvc.perform(get("/staff/queue").with(signedIn("tech1", "TECHNICIAN")))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("No actions available")))
                .andExpect(content().string(not(containsString("Start work"))))
                .andExpect(content().string(not(containsString(">Resolve<"))));
    }

    @Test
    void managerCanSetPriorityAndRequesterIsForbiddenFromStaffActions() throws Exception {
        Ticket created = creationService.createTicketFor(
                new CreateTicketCommand("VPN slow", "High latency.", Category.NETWORK_WIFI,
                        RequestType.INCIDENT, "Remote / Online", false),
                current("requester1", Role.REQUESTER));
        TicketEntity row = ticketRepository.findById(created.getId()).orElseThrow();

        mockMvc.perform(post("/staff/tickets/" + created.getId() + "/priority")
                        .with(signedIn("requester1", "REQUESTER"))
                        .with(csrf())
                        .param("version", String.valueOf(row.getVersion()))
                        .param("priority", "HIGH"))
                .andExpect(status().isForbidden());

        mockMvc.perform(post("/staff/tickets/" + created.getId() + "/priority")
                        .with(signedIn("manager1", "MANAGER"))
                        .with(csrf())
                        .param("version", String.valueOf(row.getVersion()))
                        .param("priority", "HIGH"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/staff/queue"));

        assertEquals(Priority.HIGH, ticketRepository.findById(created.getId()).orElseThrow().getPriority());
    }

    /** Handover from #25: a role-disallowed domain action (manager starting work on tech1's ticket) is rejected with E-02 and leaves DB unchanged. */
    @Test
    void unauthorizedRoleActionThroughWebEndpointIsRejectedWithE02AndLeavesTicketUnchanged() throws Exception {
        Ticket created = creationService.createTicketFor(
                new CreateTicketCommand("Audio crackling", "Speakers buzz in Room 305.", Category.CLASSROOM_EQUIPMENT,
                        RequestType.INCIDENT, "Room 305", true),
                current("requester1", Role.REQUESTER));
        TicketEntity openRow = ticketRepository.findById(created.getId()).orElseThrow();
        TicketRef assignedRef = ticketService.assign(
                new TicketRef(openRow.getId(), openRow.getVersion()),
                "tech1", null, current("manager1", Role.MANAGER));

        mockMvc.perform(post("/staff/tickets/" + created.getId() + "/status")
                        .with(signedIn("manager1", "MANAGER"))
                        .with(csrf())
                        .param("version", String.valueOf(assignedRef.version()))
                        .param("target", "IN_PROGRESS"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/staff/queue"))
                .andExpect(flash().attribute("actionError", containsString("E-02")));

        TicketEntity unchanged = ticketRepository.findById(created.getId()).orElseThrow();
        assertEquals(Status.ASSIGNED, unchanged.getStatus());
        assertEquals(assignedRef.version(), unchanged.getVersion());
    }
}
