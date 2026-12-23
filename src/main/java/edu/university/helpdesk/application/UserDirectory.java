package edu.university.helpdesk.application;

import java.util.Optional;

/**
 * Source of login accounts. Today it is backed by synthetic seed data; a database-backed
 * implementation can replace it now that the users table exists (V1), without touching the security setup.
 */
public interface UserDirectory {

    Optional<LoginAccount> findByUsername(String username);
}
