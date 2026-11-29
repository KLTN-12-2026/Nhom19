CREATE TABLE locations (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(255) NOT NULL,
    description TEXT,
    active BOOLEAN NOT NULL DEFAULT TRUE
) ENGINE=InnoDB;

ALTER TABLE equipment
    ADD COLUMN location_id BIGINT NULL;

ALTER TABLE equipment
    ADD CONSTRAINT fk_equipment_location FOREIGN KEY(location_id) REFERENCES locations(id);

-- Existing equipment.location values remain unchanged. No locations are inserted automatically.
