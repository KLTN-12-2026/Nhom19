-- Reuse private UUID-keyed image storage. No existing conversation data is changed.
CREATE TABLE ai_attachments (
 id bigint NOT NULL AUTO_INCREMENT PRIMARY KEY,
 session_id bigint NOT NULL,
 message_id bigint NOT NULL UNIQUE,
 image_id varchar(36) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL UNIQUE,
 original_file_name varchar(255) NOT NULL,
 content_type varchar(30) NOT NULL,
 file_size bigint NOT NULL,
 created_at datetime(6) NOT NULL,
 CONSTRAINT fk_ai_attachment_session FOREIGN KEY(session_id) REFERENCES ai_sessions(id),
 CONSTRAINT fk_ai_attachment_message FOREIGN KEY(message_id) REFERENCES ai_messages(id),
 CONSTRAINT fk_ai_attachment_image FOREIGN KEY(image_id) REFERENCES uploaded_images(id),
 INDEX idx_ai_attachment_session(session_id,created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
