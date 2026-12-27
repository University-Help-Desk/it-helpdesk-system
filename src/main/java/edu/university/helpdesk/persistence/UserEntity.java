package edu.university.helpdesk.persistence;

import java.util.UUID;

import edu.university.helpdesk.domain.Role;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * BL-20 (#20): row of the {@code users} table (Flyway V1).
 * Kept outside the domain package so the domain stays framework-free (ADR-001).
 */
@Entity
@Table(name = "users")
public class UserEntity {

    @Id
    private UUID id;

    @Column(nullable = false, length = 100)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Role role;

    /** BCrypt hash; {@code null} for a row that cannot sign in. Written by Flyway and the demo data only. */
    @Column(name = "password_hash", length = 100, insertable = false, updatable = false)
    private String passwordHash;

    protected UserEntity() {
        // for JPA
    }

    public UserEntity(UUID id, String name, Role role) {
        this.id = id;
        this.name = name;
        this.role = role;
    }

    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public Role getRole() {
        return role;
    }

    public String getPasswordHash() {
        return passwordHash;
    }
}
