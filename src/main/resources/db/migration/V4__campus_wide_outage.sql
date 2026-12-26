-- #126: the campus-wide outage flag of a ticket (SR-13, DT-01 R10-R15) had no column yet.
ALTER TABLE tickets ADD COLUMN campus_wide_outage BOOLEAN NOT NULL DEFAULT FALSE;

-- DT-01 R12: only a Critical ticket can be a campus-wide outage.
ALTER TABLE tickets ADD CONSTRAINT tickets_campus_wide_outage_check
    CHECK (NOT campus_wide_outage OR priority = 'CRITICAL');
