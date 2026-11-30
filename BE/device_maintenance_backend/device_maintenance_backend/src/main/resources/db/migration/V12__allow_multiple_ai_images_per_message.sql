-- One user message may contain several photos. Keep the foreign key indexed
-- before removing the old one-photo-per-message constraint from V9.
CREATE INDEX idx_ai_attachment_message ON ai_attachments(message_id);
ALTER TABLE ai_attachments DROP INDEX message_id;
