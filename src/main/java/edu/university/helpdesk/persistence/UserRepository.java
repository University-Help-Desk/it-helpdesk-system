package edu.university.helpdesk.persistence;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import edu.university.helpdesk.domain.Role;

/** BL-20 (#20): access to the {@code users} table. */
public interface UserRepository extends JpaRepository<UserEntity, UUID> {

    Optional<UserEntity> findFirstByRole(Role role);
}
