-- Explicit full business-data reset. Preserve all table/column definitions and Flyway history.
-- Accounts and roles are intentionally emptied; initialization must be performed before use.
SET @system_reset_previous_fk_checks = @@FOREIGN_KEY_CHECKS;
SET FOREIGN_KEY_CHECKS = 0;

TRUNCATE TABLE maintenance_attachment_contents;
TRUNCATE TABLE maintenance_attachments;
TRUNCATE TABLE maintenance_checklist_items;
TRUNCATE TABLE maintenance_comments;
TRUNCATE TABLE maintenance_costs;
TRUNCATE TABLE maintenance_feedback;
TRUNCATE TABLE maintenance_status_history;
TRUNCATE TABLE notifications;
TRUNCATE TABLE ai_messages;
TRUNCATE TABLE ai_sessions;
TRUNCATE TABLE maintenance_requests;
TRUNCATE TABLE maintenance_schedules;
TRUNCATE TABLE checklist_template_items;
TRUNCATE TABLE checklist_templates;
TRUNCATE TABLE technical_documents;
TRUNCATE TABLE technician_specializations;
TRUNCATE TABLE equipment;
TRUNCATE TABLE equipment_categories;
TRUNCATE TABLE locations;
TRUNCATE TABLE revoked_access_tokens;
TRUNCATE TABLE `user`;
TRUNCATE TABLE role;

SET FOREIGN_KEY_CHECKS = @system_reset_previous_fk_checks;
