-- Apartment examples only. Never infer or replace ownership of existing equipment.
-- Reuse the two resident demo accounts from V15; no real account is modified.
SET @apt_owner_a = (SELECT user_id FROM `user` WHERE user_name = 'nm_user');
SET @apt_owner_b = (SELECT user_id FROM `user` WHERE user_name = 'nm_user_ops');
SET @apt_tech = (SELECT user_id FROM `user` WHERE user_name = 'nm_tech');
SET @apt_hvac = (SELECT user_id FROM `user` WHERE user_name = 'nm_tech_hvac');

INSERT INTO equipment_categories (name, description, active)
VALUES ('[Demo căn hộ] Điện gia dụng', 'Thiết bị điện thuộc sở hữu của cư dân.', TRUE);
SET @apt_electric = LAST_INSERT_ID();
INSERT INTO equipment_categories (name, description, active)
VALUES ('[Demo căn hộ] Điện nước', 'Thiết bị nước nóng và cấp thoát nước trong căn hộ.', TRUE);
SET @apt_water = LAST_INSERT_ID();

INSERT INTO locations (name, description, active)
VALUES ('Căn hộ A101', 'Căn hộ mẫu của tài khoản nm_user.', TRUE);
SET @apt_location_a = LAST_INSERT_ID();
INSERT INTO locations (name, description, active)
VALUES ('Căn hộ B202', 'Căn hộ mẫu của tài khoản nm_user_ops.', TRUE);
SET @apt_location_b = LAST_INSERT_ID();

INSERT INTO equipment (code, name, description, location, location_id, category_id, technician_id, owner_id, status)
VALUES ('APT-A101-AC', 'Điều hòa phòng khách A101', 'Điều hòa thuộc căn hộ A101.', 'Căn hộ A101', @apt_location_a, @apt_electric, @apt_hvac, @apt_owner_a, 'ACTIVE');
INSERT INTO equipment (code, name, description, location, location_id, category_id, technician_id, owner_id, status)
VALUES ('APT-A101-FRIDGE', 'Tủ lạnh căn hộ A101', 'Tủ lạnh đặt tại khu vực bếp căn hộ A101.', 'Căn hộ A101', @apt_location_a, @apt_electric, @apt_tech, @apt_owner_a, 'ACTIVE');
INSERT INTO equipment (code, name, description, location, location_id, category_id, technician_id, owner_id, status)
VALUES ('APT-B202-WASHER', 'Máy giặt căn hộ B202', 'Máy giặt đặt tại khu vực giặt phơi căn hộ B202.', 'Căn hộ B202', @apt_location_b, @apt_electric, @apt_tech, @apt_owner_b, 'ACTIVE');
INSERT INTO equipment (code, name, description, location, location_id, category_id, technician_id, owner_id, status)
VALUES ('APT-B202-HEATER', 'Bình nóng lạnh căn hộ B202', 'Bình nước nóng trong phòng tắm căn hộ B202.', 'Căn hộ B202', @apt_location_b, @apt_water, @apt_tech, @apt_owner_b, 'ACTIVE');
