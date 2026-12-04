-- Reservations survive process restarts, but expire if a worker cannot release them.
-- No database transaction/row lock is held while waiting for Gemini.
ALTER TABLE ai_sessions ADD COLUMN message_lock_token varchar(36) NULL;
ALTER TABLE ai_sessions ADD COLUMN message_lock_until datetime(6) NULL;
CREATE INDEX idx_ai_messages_session_created ON ai_messages (session_id, created_at, id);
