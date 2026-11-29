-- The users definition was missing from the supplied SQL. These are the
-- minimal proposed account/availability/audit fields for the maintenance module.
-- Keep existing identity, credentials, profile, role association and rows.
-- Defaults also allow the existing create-user API to keep inserting accounts.
-- Validate technician role before setting available = TRUE in the application.
-- active is a stored flag only; existing authentication does not enforce it yet.
ALTER TABLE `user`
    ADD COLUMN active BOOLEAN NOT NULL DEFAULT TRUE,
    ADD COLUMN available BOOLEAN NOT NULL DEFAULT FALSE,
    ADD COLUMN created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    ADD COLUMN updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6)
        ON UPDATE CURRENT_TIMESTAMP(6);

-- Existing rows receive the migration timestamp, not their original creation time.
