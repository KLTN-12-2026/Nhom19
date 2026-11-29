-- Keep the original recurrence anchor so Jan 31 -> Feb 28 -> Mar 31 does not drift.
ALTER TABLE maintenance_schedules ADD COLUMN anchor_due_at DATETIME(6) NULL;
UPDATE maintenance_schedules SET anchor_due_at = next_due_at;
ALTER TABLE maintenance_schedules MODIFY COLUMN anchor_due_at DATETIME(6) NOT NULL;
ALTER TABLE maintenance_schedules ADD COLUMN occurrence_index BIGINT NOT NULL DEFAULT 0;
ALTER TABLE maintenance_schedules ADD COLUMN version BIGINT NOT NULL DEFAULT 0;
