-- BL-25b (#108): the login accounts are rows of users; users.name is the login name (unique since V2).
-- A row without a password hash cannot sign in.
ALTER TABLE users
    ADD COLUMN password_hash VARCHAR(100);

-- Synthetic accounts for local development and tests only (DEC-008). No real people. All five share the
-- documented demo password (docs/operations/setup-guide.md). Rows created before this migration keep their id.
INSERT INTO users (id, name, role, password_hash) VALUES
    ('00000000-0000-4000-8000-0000000000a1', 'requester1', 'REQUESTER', '$2y$10$5RrCAZzLmUPcYoHIodPnuuflqbQgTW/PevMlgu4golGab.vXb8VXK'),
    ('00000000-0000-4000-8000-0000000000a2', 'requester2', 'REQUESTER', '$2y$10$qRw1tpQg9DQvVPFMu3MaE.44OvP9d1rEiBlOk4U9yvJR28VZsDo5S'),
    ('00000000-0000-4000-8000-0000000000b1', 'tech1', 'TECHNICIAN', '$2y$10$0F2/3QpAEWUS7tFA8st11OcYzT7AFul.Me/bNK2U7joZWj.rOzKoa'),
    ('00000000-0000-4000-8000-0000000000b2', 'tech2', 'TECHNICIAN', '$2y$10$C6wQ01Zqo8vtaOBaBJutkei4te/FDOgde8W/P65d/MGHMw56odDNO'),
    ('00000000-0000-4000-8000-0000000000c1', 'manager1', 'MANAGER', '$2y$10$oxNr0hJx2MZXRk/qgeGidur3d/rkDRBLD4PQ4XM6Pr7eslqQNymQ6')
ON CONFLICT (name) DO UPDATE SET role = EXCLUDED.role, password_hash = EXCLUDED.password_hash;
