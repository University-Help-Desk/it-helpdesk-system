-- BL-30 (#30) / SR-09: history entries of the system timer (FS-01 T-05, T-07) have no user,
-- and assignment and priority changes store the old and the new value.
ALTER TABLE ticket_audit ALTER COLUMN actor_id DROP NOT NULL;
ALTER TABLE ticket_audit ADD COLUMN actor_type VARCHAR(10) NOT NULL DEFAULT 'USER';
ALTER TABLE ticket_audit ADD COLUMN old_value TEXT;
ALTER TABLE ticket_audit ADD COLUMN new_value TEXT;

-- A user action without an actor is still rejected.
ALTER TABLE ticket_audit ADD CONSTRAINT ticket_audit_actor_check
    CHECK ((actor_type = 'USER' AND actor_id IS NOT NULL)
        OR (actor_type = 'SYSTEM' AND actor_id IS NULL));
