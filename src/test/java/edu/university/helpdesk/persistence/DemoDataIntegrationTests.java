package edu.university.helpdesk.persistence;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.UUID;

import javax.sql.DataSource;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.context.annotation.Import;
import org.springframework.core.io.FileSystemResource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;
import org.springframework.transaction.annotation.Transactional;

import edu.university.helpdesk.TestcontainersConfiguration;
import edu.university.helpdesk.domain.AuditAction;
import edu.university.helpdesk.domain.Category;
import edu.university.helpdesk.domain.Priority;
import edu.university.helpdesk.domain.RequestType;
import edu.university.helpdesk.domain.Role;
import edu.university.helpdesk.domain.Status;
import edu.university.helpdesk.security.SeedUserDirectory;

/**
 * BL-21 (#21): {@code scripts/demo-data.sql} fits the current schema, covers every role and ticket status,
 * and can be loaded again and again. A migration that breaks the demo data fails here.
 */
@SpringBootTest(webEnvironment = WebEnvironment.NONE)
@Import(TestcontainersConfiguration.class)
@Transactional
class DemoDataIntegrationTests {

    private static final String DEMO_DATA = "scripts/demo-data.sql";

    @Autowired
    private DataSource dataSource;

    @Autowired
    private JdbcTemplate jdbc;

    @Autowired
    private TicketRepository tickets;

    @Autowired
    private TicketAuditRepository audit;

    @BeforeEach
    void loadDemoData() {
        new ResourceDatabasePopulator(new FileSystemResource(DEMO_DATA)).execute(dataSource);
    }

    @Test
    void coversEveryStatusPriorityCategoryAndRequestType() {
        List<TicketEntity> all = tickets.findAll();

        assertThat(all).extracting(TicketEntity::getStatus).contains(Status.values());
        assertThat(all).extracting(TicketEntity::getPriority).contains(Priority.values());
        assertThat(all).extracting(TicketEntity::getCategory).contains(Category.values());
        assertThat(all).extracting(TicketEntity::getRequestType).contains(RequestType.values());
        assertThat(all).anyMatch(TicketEntity::isCampusWideOutage);
    }

    @Test
    void usersAreTheSignInAccountsAndCoverEveryRole() {
        List<UserEntity> users = jdbc.query("SELECT id, name, role FROM users",
                (row, n) -> new UserEntity(row.getObject("id", UUID.class), row.getString("name"),
                        Role.valueOf(row.getString("role"))));

        assertThat(users).extracting(UserEntity::getRole).contains(Role.values());
        SeedUserDirectory accounts = SeedUserDirectory.fromClasspath();
        assertThat(users).allSatisfy(user -> assertThat(accounts.findByUsername(user.getName()))
                .hasValueSatisfying(account -> assertThat(account.role()).isEqualTo(user.getRole())));
    }

    @Test
    void historyOfEveryTicketLeadsToItsCurrentStatus() {
        for (TicketEntity ticket : tickets.findAll()) {
            List<TicketAuditEntity> rows = audit.findByTicketIdOrderByIdAsc(ticket.getId());

            assertThat(rows).as(ticket.getTitle()).isNotEmpty();
            assertThat(rows.get(0).toEntry().action()).isEqualTo(AuditAction.CREATED);
            assertThat(rows.get(0).toEntry().occurredAt()).isEqualTo(ticket.getCreatedAt());
            for (int i = 1; i < rows.size(); i++) {
                assertThat(rows.get(i).toEntry().fromStatus()).as(ticket.getTitle())
                        .isEqualTo(rows.get(i - 1).toEntry().toStatus());
                assertThat(rows.get(i).toEntry().occurredAt()).as(ticket.getTitle())
                        .isAfter(rows.get(i - 1).toEntry().occurredAt());
            }
            assertThat(rows.get(rows.size() - 1).toEntry().toStatus()).as(ticket.getTitle())
                    .isEqualTo(ticket.getStatus());
        }
    }

    @Test
    void loadingAgainRemovesOtherDataAndGivesTheSameTickets() {
        List<String> before = ticketsWithStatus();
        jdbc.update("UPDATE tickets SET status = 'CANCELLED'");
        jdbc.update("INSERT INTO users (id, name, role) VALUES (gen_random_uuid(), 'extra', 'REQUESTER')");

        loadDemoData();

        assertThat(ticketsWithStatus()).isEqualTo(before);
        assertThat(jdbc.queryForObject("SELECT count(*) FROM users WHERE name = 'extra'", Integer.class)).isZero();
    }

    private List<String> ticketsWithStatus() {
        return jdbc.queryForList("SELECT id || ' ' || status FROM tickets ORDER BY id", String.class);
    }
}
