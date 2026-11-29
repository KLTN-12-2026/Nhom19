-- Existing equipment remains unassigned until an administrator identifies its owner.
ALTER TABLE equipment ADD COLUMN owner_id BIGINT NULL;
ALTER TABLE equipment ADD CONSTRAINT fk_equipment_owner FOREIGN KEY (owner_id) REFERENCES `user`(user_id);
CREATE INDEX idx_equipment_owner ON equipment(owner_id);
