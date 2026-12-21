package edu.university.helpdesk.domain;

/**
 * Minimal domain view of a user: identity, role and active flag (SR-06, SR-16).
 * Used to decide who may assign tickets and who is an eligible assignee; no user store is modelled here.
 */
public record UserAccount(String id, Role role, boolean active) {
}
