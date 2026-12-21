-- BL-20 (#20): initial schema.
-- Follows the domain class diagram (#16) and the enums in edu.university.helpdesk.domain.
-- Enum values are stored as text (JPA EnumType.STRING); CHECK constraints keep them valid.

CREATE TABLE users (
    id    UUID         PRIMARY KEY,
    name  VARCHAR(100) NOT NULL,
    role  VARCHAR(20)  NOT NULL,
    CONSTRAINT users_role_check
        CHECK (role IN ('REQUESTER', 'TECHNICIAN', 'MANAGER'))
);

CREATE TABLE tickets (
    id                  UUID         PRIMARY KEY,
    title               TEXT         NOT NULL,
    description         TEXT         NOT NULL,
    category            VARCHAR(30)  NOT NULL,
    request_type        VARCHAR(20)  NOT NULL,
    location            TEXT         NOT NULL,
    blocks_workflow     BOOLEAN      NOT NULL DEFAULT FALSE,
    priority            VARCHAR(10)  NOT NULL DEFAULT 'UNSET',
    status              VARCHAR(30)  NOT NULL DEFAULT 'OPEN',
    requester_id        UUID         NOT NULL REFERENCES users (id),
    assignee_id         UUID                  REFERENCES users (id),
    created_at          TIMESTAMPTZ  NOT NULL,
    status_changed_at   TIMESTAMPTZ  NOT NULL,
    resolved_at         TIMESTAMPTZ,
    reopen_count        INTEGER      NOT NULL DEFAULT 0,
    resolution_note     TEXT,
    cancellation_reason TEXT,
    -- ADR-003: optimistic locking; a save with an old version is rejected.
    version             BIGINT       NOT NULL DEFAULT 0,
    CONSTRAINT tickets_category_check
        CHECK (category IN ('NETWORK_WIFI', 'HARDWARE', 'SOFTWARE', 'ACCOUNT_PASSWORD', 'CLASSROOM_EQUIPMENT')),
    CONSTRAINT tickets_request_type_check
        CHECK (request_type IN ('INCIDENT', 'SERVICE_REQUEST')),
    CONSTRAINT tickets_priority_check
        CHECK (priority IN ('UNSET', 'LOW', 'MEDIUM', 'HIGH', 'CRITICAL')),
    CONSTRAINT tickets_status_check
        CHECK (status IN ('OPEN', 'ASSIGNED', 'IN_PROGRESS', 'WAITING_FOR_REQUESTER', 'RESOLVED', 'CLOSED', 'CANCELLED')),
    CONSTRAINT tickets_reopen_count_check
        CHECK (reopen_count >= 0)
);

CREATE INDEX tickets_status_idx   ON tickets (status);
CREATE INDEX tickets_assignee_idx ON tickets (assignee_id);
CREATE INDEX tickets_requester_idx ON tickets (requester_id);

-- Status history and audit trail: every assignment and status change, with actor and time (FS-01, ELI-01 C-11).
-- No ON DELETE CASCADE: deleting a ticket must not delete its history (SR-09, immutable audit).
CREATE TABLE ticket_audit (
    id          BIGINT       GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    ticket_id   UUID         NOT NULL REFERENCES tickets (id),
    occurred_at TIMESTAMPTZ  NOT NULL,
    action      VARCHAR(30)  NOT NULL,
    from_status VARCHAR(30),
    to_status   VARCHAR(30),
    note        TEXT,
    actor_id    UUID         NOT NULL REFERENCES users (id),
    CONSTRAINT ticket_audit_from_status_check
        CHECK (from_status IN ('OPEN', 'ASSIGNED', 'IN_PROGRESS', 'WAITING_FOR_REQUESTER', 'RESOLVED', 'CLOSED', 'CANCELLED')),
    CONSTRAINT ticket_audit_to_status_check
        CHECK (to_status IN ('OPEN', 'ASSIGNED', 'IN_PROGRESS', 'WAITING_FOR_REQUESTER', 'RESOLVED', 'CLOSED', 'CANCELLED'))
);

CREATE INDEX ticket_audit_ticket_idx ON ticket_audit (ticket_id, occurred_at);
