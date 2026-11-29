CREATE TABLE uploaded_images (
    id VARCHAR(36) NOT NULL PRIMARY KEY,
    content_type VARCHAR(30) NOT NULL,
    content LONGBLOB NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
ALTER TABLE `user` ADD COLUMN avatar_id VARCHAR(36) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL,
    ADD CONSTRAINT fk_user_avatar FOREIGN KEY (avatar_id) REFERENCES uploaded_images(id);
ALTER TABLE equipment ADD COLUMN image_id VARCHAR(36) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL,
    ADD CONSTRAINT fk_equipment_image FOREIGN KEY (image_id) REFERENCES uploaded_images(id);
