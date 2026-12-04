-- Preserve sessions and messages while allowing diagnosis before a repair request.
ALTER TABLE ai_sessions ADD COLUMN equipment_id bigint NULL;

UPDATE ai_sessions
SET equipment_id = (SELECT r.equipment_id FROM maintenance_requests r WHERE r.id = ai_sessions.request_id);

ALTER TABLE ai_sessions MODIFY COLUMN equipment_id bigint NOT NULL;
ALTER TABLE ai_sessions MODIFY COLUMN request_id bigint NULL;
ALTER TABLE ai_sessions ADD CONSTRAINT fk_ai_sessions_equipment FOREIGN KEY (equipment_id) REFERENCES equipment (id);
CREATE INDEX idx_ai_sessions_equipment_created ON ai_sessions (equipment_id, created_at);
ALTER TABLE ai_sessions ADD COLUMN self_resolved tinyint(1) NULL;
ALTER TABLE ai_sessions ADD COLUMN resolution text NULL;
ALTER TABLE ai_sessions ADD COLUMN resolved_at datetime(6) NULL;

-- Retain known historical self-repair outcomes on the session itself.
-- NULL means no outcome recorded; CLOSED alone does not imply success.
UPDATE ai_sessions
SET self_resolved = 1,
    resolution = (SELECT r.resolution FROM maintenance_requests r WHERE r.id = ai_sessions.request_id),
    resolved_at = (SELECT r.resolved_at FROM maintenance_requests r WHERE r.id = ai_sessions.request_id)
WHERE request_id IN (SELECT r.id FROM maintenance_requests r WHERE r.status = 'SELF_RESOLVED');
