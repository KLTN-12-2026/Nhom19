-- General conversations have no equipment; preserve all equipment-linked sessions and foreign keys.
ALTER TABLE ai_sessions MODIFY COLUMN equipment_id bigint NULL;
