-- Metadata remains in the existing maintenance_attachments table from V5.
CREATE TABLE maintenance_attachment_contents (
    attachment_id BIGINT PRIMARY KEY,
    content LONGBLOB NOT NULL,
    CONSTRAINT fk_maintenance_attachment_content
        FOREIGN KEY(attachment_id) REFERENCES maintenance_attachments(id)
) ENGINE=InnoDB;
