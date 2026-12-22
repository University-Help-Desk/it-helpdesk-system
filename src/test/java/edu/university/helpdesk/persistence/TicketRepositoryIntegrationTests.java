package edu.university.helpdesk.persistence;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;
import java.util.UUID;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.context.annotation.Import;
import org.springframework.transaction.annotation.Transactional;

import edu.university.helpdesk.TestcontainersConfiguration;
import edu.university.helpdesk.domain.Category;
import edu.university.helpdesk.domain.Priority;
import edu.university.helpdesk.domain.RequestType;
import edu.university.helpdesk.domain.Role;
import edu.university.helpdesk.domain.Status;
import edu.university.helpdesk.domain.Ticket;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

/**
 * IT-01 (BL-20, #20): the Flyway V1 schema on a real PostgreSQL 17 stores a new ticket
 * and gives it back unchanged. Synthetic data only.
 */
@SpringBootTest(webEnvironment = WebEnvironment.NONE)
@Import(TestcontainersConfiguration.class)
@Transactional
class TicketRepositoryIntegrationTests {

	@Autowired
	private UserRepository users;

	@Autowired
	private TicketRepository tickets;

	@PersistenceContext
	private EntityManager entityManager;

	@Test
	@DisplayName("IT-01: a new ticket is saved and read back with all fields")
	void newTicketIsSavedAndReadBack() {
		UserEntity requester = users.save(new UserEntity(UUID.randomUUID(), "Test Requester", Role.REQUESTER));
		Instant createdAt = Instant.parse("2027-01-04T09:00:00Z");
		Ticket ticket = Ticket.create(
				"Projector does not turn on",
				"The projector in room B-204 shows no image.",
				Category.CLASSROOM_EQUIPMENT,
				RequestType.INCIDENT,
				"Building B, room 204",
				true,
				createdAt);

		tickets.save(TicketEntity.newTicket(ticket, requester.getId()));
		entityManager.flush();
		entityManager.clear();

		TicketEntity found = tickets.findById(ticket.getId()).orElseThrow();
		assertThat(found.getTitle()).isEqualTo("Projector does not turn on");
		assertThat(found.getDescription()).isEqualTo("The projector in room B-204 shows no image.");
		assertThat(found.getCategory()).isEqualTo(Category.CLASSROOM_EQUIPMENT);
		assertThat(found.getRequestType()).isEqualTo(RequestType.INCIDENT);
		assertThat(found.getLocation()).isEqualTo("Building B, room 204");
		assertThat(found.isBlocksWorkflow()).isTrue();
		assertThat(found.getStatus()).isEqualTo(Status.OPEN);
		assertThat(found.getPriority()).isEqualTo(Priority.UNSET);
		assertThat(found.getRequesterId()).isEqualTo(requester.getId());
		assertThat(found.getAssigneeId()).isNull();
		assertThat(found.getCreatedAt()).isEqualTo(createdAt);
		assertThat(found.getStatusChangedAt()).isEqualTo(createdAt);
		assertThat(found.getResolvedAt()).isNull();
		assertThat(found.getReopenCount()).isZero();
		assertThat(found.getVersion()).isZero();
	}

}
