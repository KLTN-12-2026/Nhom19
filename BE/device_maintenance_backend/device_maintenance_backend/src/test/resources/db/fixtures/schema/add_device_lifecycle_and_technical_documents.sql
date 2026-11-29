ALTER TABLE equipment
    ADD COLUMN status ENUM('ACTIVE','UNDER_MAINTENANCE','INACTIVE','RETIRED') NOT NULL DEFAULT 'ACTIVE',
    ADD COLUMN deleted_at DATETIME(6) NULL,
    ADD INDEX idx_equipment_deleted_status_category (deleted_at, status, category_id);

CREATE TABLE technical_documents (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    equipment_id BIGINT NOT NULL,
    uploaded_by BIGINT NOT NULL,
    file_name VARCHAR(255) NOT NULL,
    mime_type VARCHAR(100) NOT NULL,
    size_bytes BIGINT NOT NULL,
    content LONGBLOB NOT NULL,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    CHECK(size_bytes > 0 AND size_bytes <= 10485760),
    FOREIGN KEY(equipment_id) REFERENCES equipment(id),
    FOREIGN KEY(uploaded_by) REFERENCES `user`(user_id),
    INDEX idx_technical_documents_equipment_created (equipment_id, created_at, id)
) ENGINE=InnoDB;
