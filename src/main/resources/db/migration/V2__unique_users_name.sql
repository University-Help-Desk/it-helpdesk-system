-- BL-23 (#23) / interim guard until #108:
-- Ensure login usernames map to at most one row in users so concurrent first-time
-- ticket submissions cannot create duplicate user rows.
ALTER TABLE users
    ADD CONSTRAINT users_name_unique UNIQUE (name);
