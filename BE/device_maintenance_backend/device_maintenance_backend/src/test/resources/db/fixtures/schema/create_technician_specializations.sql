CREATE TABLE technician_specializations (
    technician_id BIGINT NOT NULL,
    category_id BIGINT NOT NULL,
    PRIMARY KEY(technician_id, category_id),
    CONSTRAINT fk_specialization_technician FOREIGN KEY(technician_id) REFERENCES `user`(user_id),
    CONSTRAINT fk_specialization_category FOREIGN KEY(category_id) REFERENCES equipment_categories(id)
) ENGINE=InnoDB;

CREATE INDEX idx_specialization_category_technician ON technician_specializations(category_id, technician_id);
