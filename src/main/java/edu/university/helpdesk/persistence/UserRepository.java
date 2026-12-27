package edu.university.helpdesk.persistence;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import edu.university.helpdesk.domain.Role;

/** BL-20 (#20) & BL-42 (#36): access to the {@code users} table. */
public interface UserRepository extends JpaRepository<UserEntity, UUID> {

    Optional<UserEntity> findByName(String name);

    List<UserEntity> findByRoleOrderByNameAsc(Role role);
}
