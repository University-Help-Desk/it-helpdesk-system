package edu.university.helpdesk.persistence;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.sql.Timestamp;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;

import edu.university.helpdesk.TestcontainersConfiguration;
import edu.university.helpdesk.domain.Category;
import edu.university.helpdesk.domain.Priority;
import edu.university.helpdesk.domain.RequestType;
import edu.university.helpdesk.domain.Role;
import edu.university.helpdesk.domain.Status;
import edu.university.helpdesk.domain.Ticket;
import edu.university.helpdesk.domain.UserAccount;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

/**
 * BL-30 (#30) / SR-09: the history is stored in PostgreSQL and read back unchanged and in order,
 * including the entry of the system timer, which has no user (Flyway V3). Synthetic data only.
 */
@SpringBootTest(webEnvironment = WebEnvironment.NONE)
@Import(TestcontainersConfiguration.class)
@Transactional
class TicketAuditIntegrationTests {

    private static final Instant CREATED = Instant.parse("2027-01-04T07:00:00Z");

    @Autowired
    private UserRepository users;

    @Autowired
    private TicketRepository tickets;

    @Autowired
    private TicketAuditRepository audit;

    @Autowired
    private JdbcTemplate jdbc;

    @PersistenceContext
    private EntityManager entityManager;

    @Test
    void historyIsStoredAndReadBackInOrder() {
        UserAccount owner = user("Audit Requester", Role.REQUESTER);
        UserAccount manager = user("Audit Manager", Role.MANAGER);
        UserAccount tech = user("Audit Technician", Role.TECHNICIAN);
        Ticket ticket = newTicket(owner);
        ticket.changePriority(Priority.HIGH, manager, CREATED.plusSeconds(60));
        ticket.assign(manager, tech, null, CREATED.plusSeconds(60));
        ticket.changeStatus(Status.IN_PROGRESS, tech, CREATED.plusSeconds(120));
        ticket.resolve("Access point replaced", tech, CREATED.plusSeconds(180));
        ticket.closeIfUnconfirmed(CREATED.plusSeconds(180).plus(Duration.ofDays(7)));

        tickets.save(TicketEntity.newTicket(ticket, owner.id()));
        ticket.getHistory().forEach(entry -> audit.save(TicketAuditEntity.of(ticket.getId(), entry)));
        entityManager.flush();
        entityManager.clear();

        List<TicketAuditEntity> rows = audit.findByTicketIdOrderByIdAsc(ticket.getId());
        assertThat(rows).hasSize(6);
        assertThat(rows.stream().map(TicketAuditEntity::toEntry)).containsExactlyElementsOf(ticket.getHistory());
        assertThat(rows.get(0).getActorType()).isEqualTo(TicketAuditEntity.ActorType.USER);
        assertThat(rows.get(5).getActorType()).isEqualTo(TicketAuditEntity.ActorType.SYSTEM);
    }

    @Test
    void userEntryWithoutActorIsRejectedByTheDatabase() {
        UserAccount owner = user("Audit Requester", Role.REQUESTER);
        Ticket ticket = newTicket(owner);
        tickets.save(TicketEntity.newTicket(ticket, owner.id()));
        entityManager.flush();

        assertThatThrownBy(() -> jdbc.update(
                "INSERT INTO ticket_audit (ticket_id, occurred_at, action, actor_type) VALUES (?, ?, 'CREATED', 'USER')",
                ticket.getId(), Timestamp.from(CREATED)))
                .isInstanceOf(DataIntegrityViolationException.class)
                .hasMessageContaining("ticket_audit_actor_check");
    }

    private UserAccount user(String name, Role role) {
        UserEntity saved = users.save(new UserEntity(UUID.randomUUID(), name, role));
        return new UserAccount(saved.getId(), role, true);
    }

    private static Ticket newTicket(UserAccount owner) {
        return Ticket.create("No Wi-Fi", "No connection in the lab", Category.NETWORK_WIFI,
                RequestType.INCIDENT, "Building B, Room 204", false, CREATED, owner.id());
    }
}
