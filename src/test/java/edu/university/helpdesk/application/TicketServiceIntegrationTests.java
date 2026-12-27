package edu.university.helpdesk.application;

import edu.university.helpdesk.TestUsers;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;

import edu.university.helpdesk.TestcontainersConfiguration;
import edu.university.helpdesk.domain.AuditAction;
import edu.university.helpdesk.domain.AuditEntry;
import edu.university.helpdesk.domain.CancellationReason;
import edu.university.helpdesk.domain.Category;
import edu.university.helpdesk.domain.InvalidTransitionException;
import edu.university.helpdesk.domain.Priority;
import edu.university.helpdesk.domain.RequestType;
import edu.university.helpdesk.domain.Role;
import edu.university.helpdesk.domain.Status;
import edu.university.helpdesk.persistence.TicketAuditEntity;
import edu.university.helpdesk.persistence.TicketAuditRepository;
import edu.university.helpdesk.persistence.TicketEntity;
import edu.university.helpdesk.persistence.TicketRepository;

/**
 * #126 on PostgreSQL. Every service call commits its own transaction, as in the running application, so the class
 * is not {@code @Transactional} and removes its rows afterwards. Uses the synthetic seed accounts.
 */
@SpringBootTest(webEnvironment = WebEnvironment.NONE)
@Import(TestcontainersConfiguration.class)
class TicketServiceIntegrationTests {

    private static final CurrentUser OWNER = TestUsers.current("requester1", Role.REQUESTER);
    private static final CurrentUser MANAGER = TestUsers.current("manager1", Role.MANAGER);
    private static final CurrentUser TECH = TestUsers.current("tech1", Role.TECHNICIAN);
    private static final CurrentUser OTHER_TECH = TestUsers.current("tech2", Role.TECHNICIAN);

    @Autowired
    private TicketCreationService creation;

    @Autowired
    private TicketService service;

    @Autowired
    private TicketRepository tickets;

    @Autowired
    private TicketAuditRepository audit;

    @Autowired
    private JdbcTemplate jdbc;

    private UUID id;
    private TicketRef ref;

    @BeforeEach
    void createTicket() {
        id = creation.createTicketFor(new CreateTicketCommand("No Wi-Fi", "No connection in the lab",
                Category.NETWORK_WIFI, RequestType.INCIDENT, "Building B, Room 204", false), OWNER).getId();
        ref = new TicketRef(id, 0);
    }

    @AfterEach
    void removeRows() {
        jdbc.update("DELETE FROM ticket_audit WHERE ticket_id = ?", id);
        jdbc.update("DELETE FROM tickets WHERE id = ?", id);
    }

    @Test
    void ticketGoesFromSubmissionToClosing() {
        ref = service.changePriority(ref, Priority.HIGH, MANAGER);
        ref = service.assign(ref, "tech1", null, MANAGER);
        ref = service.changeStatus(ref, Status.IN_PROGRESS, TECH);
        ref = service.resolve(ref, "Access point replaced", TECH);
        ref = service.changeStatus(ref, Status.CLOSED, OWNER);

        TicketEntity row = row();
        assertThat(row.getStatus()).isEqualTo(Status.CLOSED);
        assertThat(row.getPriority()).isEqualTo(Priority.HIGH);
        assertThat(row.getAssigneeId()).isNotNull();
        assertThat(row.getResolvedAt()).isNotNull();
        assertThat(row.getResolutionNote()).isEqualTo("Access point replaced");
        assertThat(row.getVersion()).isEqualTo(5).isEqualTo(ref.version());
        assertThat(history().stream().map(AuditEntry::action)).containsExactly(AuditAction.CREATED,
                AuditAction.PRIORITY_CHANGED, AuditAction.ASSIGNED, AuditAction.STATUS_CHANGED,
                AuditAction.STATUS_CHANGED, AuditAction.STATUS_CHANGED);
    }

    /** SR-11 (#29): the reopen count is stored, so the limit also holds after the ticket is loaded again. */
    @Test
    void thirdReopenIsRejectedForAStoredTicket() {
        ref = service.assign(ref, "tech1", null, MANAGER);
        for (int i = 0; i < 2; i++) {
            ref = service.changeStatus(ref, Status.IN_PROGRESS, TECH);
            ref = service.resolve(ref, "Access point replaced", TECH);
            ref = service.changeStatus(ref, Status.ASSIGNED, OWNER);
        }
        ref = service.changeStatus(ref, Status.IN_PROGRESS, TECH);
        ref = service.resolve(ref, "Cable replaced", TECH);

        InvalidTransitionException ex = assertThrows(InvalidTransitionException.class,
                () -> service.changeStatus(ref, Status.ASSIGNED, OWNER));

        assertThat(ex.getCode()).isEqualTo("E-05");
        assertThat(row().getStatus()).isEqualTo(Status.RESOLVED);
        assertThat(row().getReopenCount()).isEqualTo(2);
    }

    @Test
    void rejectedActionChangesNeitherTicketNorHistory() {
        ref = service.assign(ref, "tech1", null, MANAGER);
        ref = service.changeStatus(ref, Status.IN_PROGRESS, TECH);
        List<AuditEntry> before = history();

        InvalidTransitionException wrongPerson = assertThrows(InvalidTransitionException.class,
                () -> service.resolve(ref, "Fixed", OTHER_TECH));
        InvalidTransitionException blankNote = assertThrows(InvalidTransitionException.class,
                () -> service.resolve(ref, " ", TECH));

        assertThat(wrongPerson.getCode()).isEqualTo("E-02");
        assertThat(blankNote.getCode()).isEqualTo("E-03");
        assertThat(row().getStatus()).isEqualTo(Status.IN_PROGRESS);
        assertThat(row().getVersion()).isEqualTo(ref.version());
        assertThat(history()).isEqualTo(before);
    }

    /** IT-03 (#38, CC-31): a user without the right role cannot change a ticket, and nothing is stored. */
    @Test
    void unauthorizedTransitionLeavesTicketAndHistoryUnchanged() {
        ref = service.assign(ref, "tech1", null, MANAGER);
        List<AuditEntry> before = history();

        InvalidTransitionException byRequester = assertThrows(InvalidTransitionException.class,
                () -> service.changeStatus(ref, Status.IN_PROGRESS, OWNER));
        InvalidTransitionException byOtherTechnician = assertThrows(InvalidTransitionException.class,
                () -> service.changeStatus(ref, Status.IN_PROGRESS, OTHER_TECH));

        assertThat(byRequester.getCode()).isEqualTo("E-02");
        assertThat(byOtherTechnician.getCode()).isEqualTo("E-02");
        assertThat(row().getStatus()).isEqualTo(Status.ASSIGNED);
        assertThat(row().getVersion()).isEqualTo(ref.version());
        assertThat(history()).isEqualTo(before);
    }

    @Test
    void secondActionOnTheSameVersionIsRejected() {
        service.assign(ref, "tech1", null, MANAGER);

        InvalidTransitionException ex = assertThrows(InvalidTransitionException.class,
                () -> service.cancel(ref, CancellationReason.NO_LONGER_NEEDED, null, OWNER));

        assertThat(ex.getCode()).isEqualTo("E-01");
        assertThat(row().getStatus()).isEqualTo(Status.ASSIGNED);
        assertThat(history()).hasSize(2);
    }

    @Test
    void unknownTicketIsRejected() {
        TicketNotFoundException ex = assertThrows(TicketNotFoundException.class,
                () -> service.changePriority(new TicketRef(UUID.randomUUID(), 0), Priority.LOW, MANAGER));

        assertThat(ex.getCode()).isEqualTo("E-06");
    }

    /** DT-01 R10, R11: the flag is stored, and lowering the priority clears it. */
    @Test
    void campusWideOutageIsStoredAndCleared() {
        ref = service.changePriority(ref, Priority.CRITICAL, MANAGER);
        ref = service.setCampusWideOutage(ref, true, MANAGER);
        assertThat(row().isCampusWideOutage()).isTrue();

        ref = service.changePriority(ref, Priority.LOW, MANAGER);
        assertThat(row().isCampusWideOutage()).isFalse();
        assertThat(row().getPriority()).isEqualTo(Priority.LOW);
    }

    private TicketEntity row() {
        return tickets.findById(id).orElseThrow();
    }

    private List<AuditEntry> history() {
        return audit.findByTicketIdOrderByIdAsc(id).stream().map(TicketAuditEntity::toEntry).toList();
    }
}
