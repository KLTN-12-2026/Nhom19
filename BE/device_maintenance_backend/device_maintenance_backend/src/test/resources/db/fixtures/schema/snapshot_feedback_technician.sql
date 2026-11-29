-- Preserve the reviewed technician when a maintenance request is reassigned later.
ALTER TABLE maintenance_feedback ADD COLUMN technician_id BIGINT NULL;
UPDATE maintenance_feedback
SET technician_id = (SELECT r.technician_id FROM maintenance_requests r WHERE r.id = maintenance_feedback.request_id);
ALTER TABLE maintenance_feedback ADD CONSTRAINT fk_feedback_technician
    FOREIGN KEY (technician_id) REFERENCES `user`(user_id);
CREATE INDEX idx_feedback_technician_created ON maintenance_feedback (technician_id, created_at, id);
