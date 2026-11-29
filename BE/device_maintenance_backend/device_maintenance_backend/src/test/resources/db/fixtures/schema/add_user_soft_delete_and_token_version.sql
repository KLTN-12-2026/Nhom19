ALTER TABLE `user`
    ADD COLUMN deleted_at DATETIME(6) NULL,
    ADD COLUMN token_version BIGINT NOT NULL DEFAULT 0,
    ADD INDEX idx_user_deleted_active_role (deleted_at, active, role_id);
