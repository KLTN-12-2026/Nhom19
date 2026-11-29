-- Demo dataset for all implemented screens. MySQL 8; UTF-8.
-- Only INSERTs: existing roles, accounts and business records are never updated.
-- Flyway executes this version once. Demo usernames and equipment codes are unique;
-- a conflicting name/code fails normally instead of silently replacing an existing row.
-- Keep this migration in db/demo. The development application already enables that location.
-- All demo accounts use NexMaint@123 (BCrypt cost 12). See DEMO_DATA.md.
-- Dates are relative to execution time in UTC; the UI displays them in Vietnam time.
SET @nm_now = UTC_TIMESTAMP(6);
SET @nm_password = '$2a$12$zI38hen2DutYt/2Y2GzJR.sI2qLfLCfVt5kVqzQRTabomeCUuplPC';

INSERT INTO `user` (user_name, password, email, phone, full_name, role_id, active, available, token_version)
VALUES ('nm_admin', @nm_password, 'nm_admin@nexmaint.example', '0901000000', 'Nguyễn Minh Anh (Demo)', 2, TRUE, FALSE, 0);
SET @nm_admin = LAST_INSERT_ID();

INSERT INTO `user` (user_name, password, email, phone, full_name, role_id, active, available, token_version)
VALUES ('nm_user', @nm_password, 'nm_user@nexmaint.example', '0901000001', 'Lê Thanh Hà (Demo)', 1, TRUE, FALSE, 0);
SET @nm_user = LAST_INSERT_ID();

INSERT INTO `user` (user_name, password, email, phone, full_name, role_id, active, available, token_version)
VALUES ('nm_tech', @nm_password, 'nm_tech@nexmaint.example', '0901000002', 'Trần Quốc Bảo (Demo)', 3, TRUE, TRUE, 0);
SET @nm_tech = LAST_INSERT_ID();

INSERT INTO `user` (user_name, password, email, phone, full_name, role_id, active, available, token_version)
VALUES ('nm_tech_hvac', @nm_password, 'nm_tech_hvac@nexmaint.example', '0901000003', 'Phạm Minh Đức (Demo)', 3, TRUE, TRUE, 0);
SET @nm_hvac = LAST_INSERT_ID();

INSERT INTO `user` (user_name, password, email, phone, full_name, role_id, active, available, token_version)
VALUES ('nm_user_ops', @nm_password, 'nm_user_ops@nexmaint.example', '0901000004', 'Nguyễn Hoàng Nam (Demo)', 1, TRUE, FALSE, 0);
SET @nm_ops = LAST_INSERT_ID();

INSERT INTO `user` (user_name, password, email, phone, full_name, role_id, active, available, token_version)
VALUES ('nm_tech_busy', @nm_password, 'nm_tech_busy@nexmaint.example', '0901000005', 'Võ Thành Long (Demo)', 3, TRUE, FALSE, 0);
SET @nm_busy = LAST_INSERT_ID();

INSERT INTO `user` (user_name, password, email, phone, full_name, role_id, active, available, token_version)
VALUES ('nm_locked', @nm_password, 'nm_locked@nexmaint.example', '0901000006', 'Tài khoản bị khóa (Demo)', 1, FALSE, FALSE, 0);
SET @nm_locked = LAST_INSERT_ID();

-- Categories and locations: active and inactive rows exercise both filters.
INSERT INTO equipment_categories (name, description, active)
VALUES ('[Demo] Máy tính', 'Máy tính để bàn, laptop và máy chủ văn phòng.', TRUE);
SET @nm_cat_pc = LAST_INSERT_ID();

INSERT INTO equipment_categories (name, description, active)
VALUES ('[Demo] Máy in', 'Máy in và thiết bị in ấn.', TRUE);
SET @nm_cat_print = LAST_INSERT_ID();

INSERT INTO equipment_categories (name, description, active)
VALUES ('[Demo] Điều hòa', 'Thiết bị làm mát và hệ thống điều hòa.', TRUE);
SET @nm_cat_hvac = LAST_INSERT_ID();

INSERT INTO equipment_categories (name, description, active)
VALUES ('[Demo] Thiết bị mạng', 'Switch, router và thiết bị kết nối mạng.', TRUE);
SET @nm_cat_network = LAST_INSERT_ID();

INSERT INTO equipment_categories (name, description, active)
VALUES ('[Demo] Máy chiếu', 'Thiết bị trình chiếu phòng họp.', TRUE);
SET @nm_cat_projector = LAST_INSERT_ID();

INSERT INTO equipment_categories (name, description, active)
VALUES ('[Demo] Danh mục cũ', 'Bản ghi ngừng sử dụng để kiểm tra bộ lọc.', FALSE);
SET @nm_cat_old = LAST_INSERT_ID();

INSERT INTO locations (name, description, active)
VALUES ('[Demo] Phòng kế toán - Tầng 1', 'Khu vực làm việc của phòng kế toán.', TRUE);
SET @nm_loc_account = LAST_INSERT_ID();

INSERT INTO locations (name, description, active)
VALUES ('[Demo] Văn phòng - Tầng 2', 'Khu hành chính và vận hành.', TRUE);
SET @nm_loc_office = LAST_INSERT_ID();

INSERT INTO locations (name, description, active)
VALUES ('[Demo] Phòng máy chủ - Tầng 3', 'Khu máy chủ và hạ tầng mạng.', TRUE);
SET @nm_loc_server = LAST_INSERT_ID();

INSERT INTO locations (name, description, active)
VALUES ('[Demo] Phòng họp A', 'Phòng họp và trình chiếu.', TRUE);
SET @nm_loc_meeting = LAST_INSERT_ID();

INSERT INTO locations (name, description, active)
VALUES ('[Demo] Kho thiết bị', 'Thiết bị dự phòng và chờ thanh lý.', TRUE);
SET @nm_loc_store = LAST_INSERT_ID();

INSERT INTO locations (name, description, active)
VALUES ('[Demo] Khu vực cũ', 'Vị trí đã ngừng sử dụng.', FALSE);
SET @nm_loc_old = LAST_INSERT_ID();

INSERT INTO equipment (code, name, description, location, location_id, category_id, technician_id, status)
VALUES ('DEMO-PC-001', 'Máy tính kế toán 01', 'Intel Core i5, RAM 16 GB, SSD 512 GB. Thiết bị dùng để kiểm tra quy trình sửa chữa.', (SELECT name FROM locations WHERE id = @nm_loc_account), @nm_loc_account, @nm_cat_pc, @nm_tech, 'UNDER_MAINTENANCE');
SET @nm_pc = LAST_INSERT_ID();

INSERT INTO equipment (code, name, description, location, location_id, category_id, technician_id, status)
VALUES ('DEMO-PC-002', 'Máy tính văn phòng 02', 'Thiết bị đang hoạt động bình thường. Có yêu cầu hoàn tất và đánh giá mẫu.', (SELECT name FROM locations WHERE id = @nm_loc_office), @nm_loc_office, @nm_cat_pc, @nm_tech, 'ACTIVE');
SET @nm_pc2 = LAST_INSERT_ID();

INSERT INTO equipment (code, name, description, location, location_id, category_id, technician_id, status)
VALUES ('DEMO-PR-001', 'Máy in văn phòng', 'Máy in laser dùng chung tại khu hành chính.', (SELECT name FROM locations WHERE id = @nm_loc_office), @nm_loc_office, @nm_cat_print, @nm_tech, 'ACTIVE');
SET @nm_printer = LAST_INSERT_ID();

INSERT INTO equipment (code, name, description, location, location_id, category_id, technician_id, status)
VALUES ('DEMO-AC-001', 'Điều hòa phòng máy chủ', 'Điều hòa cần kiểm tra định kỳ bộ lọc và nhiệt độ.', (SELECT name FROM locations WHERE id = @nm_loc_server), @nm_loc_server, @nm_cat_hvac, @nm_hvac, 'ACTIVE');
SET @nm_ac = LAST_INSERT_ID();

INSERT INTO equipment (code, name, description, location, location_id, category_id, technician_id, status)
VALUES ('DEMO-AC-002', 'Điều hòa phòng họp', 'Thiết bị tạm ngừng hoạt động để kiểm tra.', (SELECT name FROM locations WHERE id = @nm_loc_meeting), @nm_loc_meeting, @nm_cat_hvac, @nm_hvac, 'INACTIVE');
SET @nm_ac2 = LAST_INSERT_ID();

INSERT INTO equipment (code, name, description, location, location_id, category_id, technician_id, status)
VALUES ('DEMO-NW-001', 'Switch mạng tầng 2', 'Switch quản lý kết nối của văn phòng.', (SELECT name FROM locations WHERE id = @nm_loc_server), @nm_loc_server, @nm_cat_network, @nm_busy, 'UNDER_MAINTENANCE');
SET @nm_network = LAST_INSERT_ID();

INSERT INTO equipment (code, name, description, location, location_id, category_id, technician_id, status)
VALUES ('DEMO-PJ-001', 'Máy chiếu phòng họp A', 'Thiết bị trình chiếu có thể tạo yêu cầu mới.', (SELECT name FROM locations WHERE id = @nm_loc_meeting), @nm_loc_meeting, @nm_cat_projector, NULL, 'ACTIVE');
SET @nm_projector = LAST_INSERT_ID();

INSERT INTO equipment (code, name, description, location, location_id, category_id, technician_id, status)
VALUES ('DEMO-PC-OLD', 'Máy tính đã thanh lý', 'Mẫu kiểm tra trạng thái đã thanh lý: không được tạo yêu cầu hoặc kế hoạch mới.', (SELECT name FROM locations WHERE id = @nm_loc_store), @nm_loc_store, @nm_cat_old, NULL, 'RETIRED');
SET @nm_retired = LAST_INSERT_ID();

INSERT INTO equipment (code, name, description, location, location_id, category_id, technician_id, status)
VALUES ('DEMO-LT-001', 'Laptop bộ phận vận hành', 'Laptop di động dùng để tra cứu QR và báo sự cố.', (SELECT name FROM locations WHERE id = @nm_loc_office), @nm_loc_office, @nm_cat_pc, @nm_tech, 'ACTIVE');
SET @nm_laptop = LAST_INSERT_ID();

INSERT INTO equipment (code, name, description, location, location_id, category_id, technician_id, status)
VALUES ('DEMO-PC-003', 'Máy tính dự phòng', 'Thiết bị chưa có lịch sử để kiểm tra trạng thái danh sách trống.', (SELECT name FROM locations WHERE id = @nm_loc_store), @nm_loc_store, @nm_cat_pc, NULL, 'ACTIVE');
SET @nm_backup = LAST_INSERT_ID();

INSERT INTO equipment (code, name, description, location, location_id, category_id, technician_id, status)
VALUES ('DEMO-PR-002', 'Máy in dự phòng', 'Thiết bị dự phòng tạm ngừng sử dụng.', (SELECT name FROM locations WHERE id = @nm_loc_store), @nm_loc_store, @nm_cat_print, NULL, 'INACTIVE');
SET @nm_print2 = LAST_INSERT_ID();

INSERT INTO equipment (code, name, description, location, location_id, category_id, technician_id, status)
VALUES ('DEMO-NW-002', 'Router văn phòng', 'Thiết bị kết nối Internet tại văn phòng.', (SELECT name FROM locations WHERE id = @nm_loc_server), @nm_loc_server, @nm_cat_network, @nm_busy, 'ACTIVE');
SET @nm_router = LAST_INSERT_ID();

-- Technician specializations: no separate technician profile table.
INSERT INTO technician_specializations (technician_id, category_id)
VALUES (@nm_tech, @nm_cat_pc);

INSERT INTO technician_specializations (technician_id, category_id)
VALUES (@nm_tech, @nm_cat_print);

INSERT INTO technician_specializations (technician_id, category_id)
VALUES (@nm_hvac, @nm_cat_hvac);

INSERT INTO technician_specializations (technician_id, category_id)
VALUES (@nm_busy, @nm_cat_network);

INSERT INTO checklist_templates (category_id, name, active, created_by)
VALUES (@nm_cat_pc, '[Demo] Kiểm tra máy tính', TRUE, @nm_admin);
SET @nm_tpl_pc = LAST_INSERT_ID();

INSERT INTO checklist_template_items (template_id, instruction, sort_order, required)
VALUES (@nm_tpl_pc, 'Kiểm tra nguồn điện và dây kết nối', 1, TRUE);

INSERT INTO checklist_template_items (template_id, instruction, sort_order, required)
VALUES (@nm_tpl_pc, 'Kiểm tra RAM, SSD và khởi động', 2, TRUE);

INSERT INTO checklist_template_items (template_id, instruction, sort_order, required)
VALUES (@nm_tpl_pc, 'Vệ sinh quạt và tản nhiệt', 3, TRUE);

INSERT INTO checklist_template_items (template_id, instruction, sort_order, required)
VALUES (@nm_tpl_pc, 'Kiểm tra phụ kiện ngoại vi', 4, FALSE);

INSERT INTO checklist_templates (category_id, name, active, created_by)
VALUES (@nm_cat_hvac, '[Demo] Kiểm tra điều hòa', TRUE, @nm_admin);
SET @nm_tpl_ac = LAST_INSERT_ID();

INSERT INTO checklist_template_items (template_id, instruction, sort_order, required)
VALUES (@nm_tpl_ac, 'Ngắt điện và kiểm tra an toàn', 1, TRUE);

INSERT INTO checklist_template_items (template_id, instruction, sort_order, required)
VALUES (@nm_tpl_ac, 'Vệ sinh bộ lọc và dàn lạnh', 2, TRUE);

INSERT INTO checklist_template_items (template_id, instruction, sort_order, required)
VALUES (@nm_tpl_ac, 'Kiểm tra nhiệt độ sau bảo trì', 3, TRUE);

INSERT INTO checklist_template_items (template_id, instruction, sort_order, required)
VALUES (@nm_tpl_ac, 'Kiểm tra điều khiển từ xa', 4, FALSE);

INSERT INTO checklist_templates (category_id, name, active, created_by)
VALUES (@nm_cat_print, '[Demo] Kiểm tra máy in', TRUE, @nm_admin);
SET @nm_tpl_print = LAST_INSERT_ID();

INSERT INTO checklist_template_items (template_id, instruction, sort_order, required)
VALUES (@nm_tpl_print, 'Vệ sinh bộ cuốn giấy', 1, TRUE);

INSERT INTO checklist_template_items (template_id, instruction, sort_order, required)
VALUES (@nm_tpl_print, 'Kiểm tra mực và con lăn', 2, TRUE);

INSERT INTO checklist_template_items (template_id, instruction, sort_order, required)
VALUES (@nm_tpl_print, 'In trang thử và xác nhận chất lượng', 3, TRUE);

INSERT INTO checklist_templates (category_id, name, active, created_by)
VALUES (@nm_cat_pc, '[Demo] Mẫu checklist cũ', FALSE, @nm_admin);

-- Schedule anchors and occurrence_index agree with the weekly recurrence.
-- An old open occurrence makes the overdue tab nonempty even after the scheduler advances.
-- The single active due schedule can be picked up normally by the existing scheduler.
INSERT INTO maintenance_schedules (equipment_id, template_id, created_by, preferred_technician_id, name, description, interval_value, interval_unit, next_due_at, anchor_due_at, occurrence_index, status, version, created_at, updated_at)
VALUES (@nm_pc, @nm_tpl_pc, @nm_admin, @nm_tech, '[Demo] Bảo trì máy tính kế toán', 'Kế hoạch mẫu để xem Calendar, chu kỳ và thao tác điều phối.', 1, 'WEEK', TIMESTAMPADD(DAY, 5, @nm_now), TIMESTAMPADD(DAY, -2, @nm_now), 1, 'ACTIVE', 0, TIMESTAMPADD(DAY, -12, @nm_now), @nm_now);
SET @nm_plan_pc = LAST_INSERT_ID();

INSERT INTO maintenance_schedules (equipment_id, template_id, created_by, preferred_technician_id, name, description, interval_value, interval_unit, next_due_at, anchor_due_at, occurrence_index, status, version, created_at, updated_at)
VALUES (@nm_ac, @nm_tpl_ac, @nm_admin, @nm_hvac, '[Demo] Vệ sinh điều hòa phòng máy', 'Kế hoạch mẫu để xem Calendar, chu kỳ và thao tác điều phối.', 1, 'MONTH', TIMESTAMPADD(DAY, 3, @nm_now), TIMESTAMPADD(DAY, 3, @nm_now), 0, 'ACTIVE', 0, TIMESTAMPADD(DAY, -12, @nm_now), @nm_now);
SET @nm_plan_ac = LAST_INSERT_ID();

INSERT INTO maintenance_schedules (equipment_id, template_id, created_by, preferred_technician_id, name, description, interval_value, interval_unit, next_due_at, anchor_due_at, occurrence_index, status, version, created_at, updated_at)
VALUES (@nm_printer, @nm_tpl_print, @nm_admin, @nm_tech, '[Demo] Kiểm tra máy in định kỳ', 'Kế hoạch mẫu để xem Calendar, chu kỳ và thao tác điều phối.', 2, 'WEEK', TIMESTAMPADD(DAY, 11, @nm_now), TIMESTAMPADD(DAY, -3, @nm_now), 1, 'ACTIVE', 0, TIMESTAMPADD(DAY, -12, @nm_now), @nm_now);
SET @nm_plan_print = LAST_INSERT_ID();

INSERT INTO maintenance_schedules (equipment_id, template_id, created_by, preferred_technician_id, name, description, interval_value, interval_unit, next_due_at, anchor_due_at, occurrence_index, status, version, created_at, updated_at)
VALUES (@nm_network, NULL, @nm_admin, @nm_busy, '[Demo] Kiểm tra hạ tầng mạng', 'Kế hoạch mẫu để xem Calendar, chu kỳ và thao tác điều phối.', 1, 'WEEK', TIMESTAMPADD(DAY, -1, @nm_now), TIMESTAMPADD(DAY, -8, @nm_now), 1, 'PAUSED', 0, TIMESTAMPADD(DAY, -12, @nm_now), @nm_now);
SET @nm_plan_network = LAST_INSERT_ID();

INSERT INTO maintenance_schedules (equipment_id, template_id, created_by, preferred_technician_id, name, description, interval_value, interval_unit, next_due_at, anchor_due_at, occurrence_index, status, version, created_at, updated_at)
VALUES (@nm_projector, NULL, @nm_admin, NULL, '[Demo] Kiểm tra máy chiếu phòng họp', 'Kế hoạch mẫu để xem Calendar, chu kỳ và thao tác điều phối.', 1, 'MONTH', TIMESTAMPADD(DAY, 7, @nm_now), TIMESTAMPADD(DAY, 7, @nm_now), 0, 'ACTIVE', 0, TIMESTAMPADD(DAY, -12, @nm_now), @nm_now);
SET @nm_plan_projector = LAST_INSERT_ID();

INSERT INTO maintenance_schedules (equipment_id, template_id, created_by, preferred_technician_id, name, description, interval_value, interval_unit, next_due_at, anchor_due_at, occurrence_index, status, version, created_at, updated_at)
VALUES (@nm_backup, @nm_tpl_pc, @nm_admin, NULL, '[Demo] Kế hoạch đã ngừng', 'Kế hoạch mẫu để xem Calendar, chu kỳ và thao tác điều phối.', 1, 'MONTH', TIMESTAMPADD(DAY, 10, @nm_now), TIMESTAMPADD(DAY, 10, @nm_now), 0, 'INACTIVE', 0, TIMESTAMPADD(DAY, -12, @nm_now), @nm_now);
SET @nm_plan_stop = LAST_INSERT_ID();

INSERT INTO maintenance_schedules (equipment_id, template_id, created_by, preferred_technician_id, name, description, interval_value, interval_unit, next_due_at, anchor_due_at, occurrence_index, status, version, created_at, updated_at)
VALUES (@nm_ac2, @nm_tpl_ac, @nm_admin, @nm_hvac, '[Demo] Bảo trì điều hòa đã đến hạn', 'Kế hoạch mẫu để xem Calendar, chu kỳ và thao tác điều phối.', 1, 'WEEK', TIMESTAMPADD(DAY, -1, @nm_now), TIMESTAMPADD(DAY, -1, @nm_now), 0, 'ACTIVE', 0, TIMESTAMPADD(DAY, -12, @nm_now), @nm_now);
SET @nm_plan_due = LAST_INSERT_ID();

INSERT INTO maintenance_requests (equipment_id, requester_id, technician_id, schedule_id, scheduled_for, request_type, title, description, priority, status, actual_cause, resolution, accepted_at, started_at, resolved_at, completed_at, created_at, updated_at, version)
VALUES (@nm_projector, @nm_user, NULL, NULL, NULL, 'CORRECTIVE', 'Máy chiếu không nhận tín hiệu', 'Đã thử đổi cáp HDMI nhưng máy chiếu chưa nhận tín hiệu từ laptop.', 'MEDIUM', 'CREATED', NULL, NULL, NULL, NULL, NULL, NULL, TIMESTAMPADD(DAY, -1, @nm_now), @nm_now, 0);
SET @nm_req_new = LAST_INSERT_ID();

INSERT INTO maintenance_status_history (request_id, changed_by, old_status, new_status, note, old_technician_id, new_technician_id, created_at)
VALUES (@nm_req_new, @nm_user, NULL, 'CREATED', 'Dữ liệu mẫu: cập nhật tiến trình yêu cầu.', NULL, NULL, TIMESTAMPADD(MINUTE, 0, TIMESTAMPADD(DAY, -1, @nm_now)));

INSERT INTO maintenance_requests (equipment_id, requester_id, technician_id, schedule_id, scheduled_for, request_type, title, description, priority, status, actual_cause, resolution, accepted_at, started_at, resolved_at, completed_at, created_at, updated_at, version)
VALUES (@nm_laptop, @nm_user, NULL, NULL, NULL, 'CORRECTIVE', 'Laptop thường xuyên mất kết nối Wi-Fi', 'Kết nối bị gián đoạn trong lúc họp trực tuyến. Đã khởi động lại laptop.', 'HIGH', 'PENDING', NULL, NULL, NULL, NULL, NULL, NULL, TIMESTAMPADD(DAY, -2, @nm_now), @nm_now, 0);
SET @nm_req_pending = LAST_INSERT_ID();

INSERT INTO maintenance_status_history (request_id, changed_by, old_status, new_status, note, old_technician_id, new_technician_id, created_at)
VALUES (@nm_req_pending, @nm_user, NULL, 'CREATED', 'Dữ liệu mẫu: cập nhật tiến trình yêu cầu.', NULL, NULL, TIMESTAMPADD(MINUTE, 0, TIMESTAMPADD(DAY, -2, @nm_now)));

INSERT INTO maintenance_status_history (request_id, changed_by, old_status, new_status, note, old_technician_id, new_technician_id, created_at)
VALUES (@nm_req_pending, @nm_user, 'CREATED', 'PENDING', 'Dữ liệu mẫu: cập nhật tiến trình yêu cầu.', NULL, NULL, TIMESTAMPADD(MINUTE, 10, TIMESTAMPADD(DAY, -2, @nm_now)));

INSERT INTO maintenance_requests (equipment_id, requester_id, technician_id, schedule_id, scheduled_for, request_type, title, description, priority, status, actual_cause, resolution, accepted_at, started_at, resolved_at, completed_at, created_at, updated_at, version)
VALUES (@nm_printer, @nm_user, @nm_tech, NULL, NULL, 'CORRECTIVE', 'Máy in bị kẹt giấy', 'Giấy bị kẹt tại bộ cuốn sau khi in được vài trang.', 'MEDIUM', 'ASSIGNED', NULL, NULL, NULL, NULL, NULL, NULL, TIMESTAMPADD(DAY, -2, @nm_now), @nm_now, 0);
SET @nm_req_assigned = LAST_INSERT_ID();

INSERT INTO maintenance_status_history (request_id, changed_by, old_status, new_status, note, old_technician_id, new_technician_id, created_at)
VALUES (@nm_req_assigned, @nm_user, NULL, 'CREATED', 'Dữ liệu mẫu: cập nhật tiến trình yêu cầu.', NULL, NULL, TIMESTAMPADD(MINUTE, 0, TIMESTAMPADD(DAY, -2, @nm_now)));

INSERT INTO maintenance_status_history (request_id, changed_by, old_status, new_status, note, old_technician_id, new_technician_id, created_at)
VALUES (@nm_req_assigned, @nm_user, 'CREATED', 'PENDING', 'Dữ liệu mẫu: cập nhật tiến trình yêu cầu.', NULL, NULL, TIMESTAMPADD(MINUTE, 10, TIMESTAMPADD(DAY, -2, @nm_now)));

INSERT INTO maintenance_status_history (request_id, changed_by, old_status, new_status, note, old_technician_id, new_technician_id, created_at)
VALUES (@nm_req_assigned, @nm_admin, 'PENDING', 'ASSIGNED', 'Dữ liệu mẫu: cập nhật tiến trình yêu cầu.', NULL, @nm_tech, TIMESTAMPADD(MINUTE, 20, TIMESTAMPADD(DAY, -2, @nm_now)));

INSERT INTO maintenance_requests (equipment_id, requester_id, technician_id, schedule_id, scheduled_for, request_type, title, description, priority, status, actual_cause, resolution, accepted_at, started_at, resolved_at, completed_at, created_at, updated_at, version)
VALUES (@nm_pc, @nm_user, @nm_tech, NULL, NULL, 'CORRECTIVE', 'Máy tính phát ra tiếng ồn lớn', 'Quạt tản nhiệt có tiếng ồn và máy nóng khi làm việc.', 'MEDIUM', 'ACCEPTED', NULL, NULL, TIMESTAMPADD(HOUR, 1, TIMESTAMPADD(DAY, -2, @nm_now)), NULL, NULL, NULL, TIMESTAMPADD(DAY, -2, @nm_now), @nm_now, 0);
SET @nm_req_accepted = LAST_INSERT_ID();

INSERT INTO maintenance_status_history (request_id, changed_by, old_status, new_status, note, old_technician_id, new_technician_id, created_at)
VALUES (@nm_req_accepted, @nm_user, NULL, 'CREATED', 'Dữ liệu mẫu: cập nhật tiến trình yêu cầu.', NULL, NULL, TIMESTAMPADD(MINUTE, 0, TIMESTAMPADD(DAY, -2, @nm_now)));

INSERT INTO maintenance_status_history (request_id, changed_by, old_status, new_status, note, old_technician_id, new_technician_id, created_at)
VALUES (@nm_req_accepted, @nm_user, 'CREATED', 'PENDING', 'Dữ liệu mẫu: cập nhật tiến trình yêu cầu.', NULL, NULL, TIMESTAMPADD(MINUTE, 10, TIMESTAMPADD(DAY, -2, @nm_now)));

INSERT INTO maintenance_status_history (request_id, changed_by, old_status, new_status, note, old_technician_id, new_technician_id, created_at)
VALUES (@nm_req_accepted, @nm_admin, 'PENDING', 'ASSIGNED', 'Dữ liệu mẫu: cập nhật tiến trình yêu cầu.', NULL, @nm_tech, TIMESTAMPADD(MINUTE, 20, TIMESTAMPADD(DAY, -2, @nm_now)));

INSERT INTO maintenance_status_history (request_id, changed_by, old_status, new_status, note, old_technician_id, new_technician_id, created_at)
VALUES (@nm_req_accepted, @nm_tech, 'ASSIGNED', 'ACCEPTED', 'Dữ liệu mẫu: cập nhật tiến trình yêu cầu.', @nm_tech, @nm_tech, TIMESTAMPADD(MINUTE, 60, TIMESTAMPADD(DAY, -2, @nm_now)));

INSERT INTO maintenance_requests (equipment_id, requester_id, technician_id, schedule_id, scheduled_for, request_type, title, description, priority, status, actual_cause, resolution, accepted_at, started_at, resolved_at, completed_at, created_at, updated_at, version)
VALUES (@nm_pc, @nm_user, @nm_tech, NULL, NULL, 'CORRECTIVE', 'Máy tính không khởi động', 'Đã kiểm tra ổ cắm và dây nguồn. Kỹ thuật viên đang kiểm tra bộ nguồn.', 'CRITICAL', 'IN_PROGRESS', NULL, NULL, TIMESTAMPADD(HOUR, 1, TIMESTAMPADD(DAY, -3, @nm_now)), TIMESTAMPADD(HOUR, 2, TIMESTAMPADD(DAY, -3, @nm_now)), NULL, NULL, TIMESTAMPADD(DAY, -3, @nm_now), @nm_now, 0);
SET @nm_req_progress = LAST_INSERT_ID();

INSERT INTO maintenance_status_history (request_id, changed_by, old_status, new_status, note, old_technician_id, new_technician_id, created_at)
VALUES (@nm_req_progress, @nm_user, NULL, 'CREATED', 'Dữ liệu mẫu: cập nhật tiến trình yêu cầu.', NULL, NULL, TIMESTAMPADD(MINUTE, 0, TIMESTAMPADD(DAY, -3, @nm_now)));

INSERT INTO maintenance_status_history (request_id, changed_by, old_status, new_status, note, old_technician_id, new_technician_id, created_at)
VALUES (@nm_req_progress, @nm_user, 'CREATED', 'PENDING', 'Dữ liệu mẫu: cập nhật tiến trình yêu cầu.', NULL, NULL, TIMESTAMPADD(MINUTE, 10, TIMESTAMPADD(DAY, -3, @nm_now)));

INSERT INTO maintenance_status_history (request_id, changed_by, old_status, new_status, note, old_technician_id, new_technician_id, created_at)
VALUES (@nm_req_progress, @nm_admin, 'PENDING', 'ASSIGNED', 'Dữ liệu mẫu: cập nhật tiến trình yêu cầu.', NULL, @nm_tech, TIMESTAMPADD(MINUTE, 20, TIMESTAMPADD(DAY, -3, @nm_now)));

INSERT INTO maintenance_status_history (request_id, changed_by, old_status, new_status, note, old_technician_id, new_technician_id, created_at)
VALUES (@nm_req_progress, @nm_tech, 'ASSIGNED', 'ACCEPTED', 'Dữ liệu mẫu: cập nhật tiến trình yêu cầu.', @nm_tech, @nm_tech, TIMESTAMPADD(MINUTE, 60, TIMESTAMPADD(DAY, -3, @nm_now)));

INSERT INTO maintenance_status_history (request_id, changed_by, old_status, new_status, note, old_technician_id, new_technician_id, created_at)
VALUES (@nm_req_progress, @nm_tech, 'ACCEPTED', 'IN_PROGRESS', 'Dữ liệu mẫu: cập nhật tiến trình yêu cầu.', @nm_tech, @nm_tech, TIMESTAMPADD(MINUTE, 120, TIMESTAMPADD(DAY, -3, @nm_now)));

INSERT INTO maintenance_requests (equipment_id, requester_id, technician_id, schedule_id, scheduled_for, request_type, title, description, priority, status, actual_cause, resolution, accepted_at, started_at, resolved_at, completed_at, created_at, updated_at, version)
VALUES (@nm_network, @nm_ops, @nm_busy, NULL, NULL, 'CORRECTIVE', 'Switch mất kết nối một số cổng', 'Một số cổng không nhận tín hiệu. Đang chờ thiết bị thay thế để tiếp tục.', 'HIGH', 'ON_HOLD', NULL, NULL, TIMESTAMPADD(HOUR, 1, TIMESTAMPADD(DAY, -4, @nm_now)), TIMESTAMPADD(HOUR, 2, TIMESTAMPADD(DAY, -4, @nm_now)), NULL, NULL, TIMESTAMPADD(DAY, -4, @nm_now), @nm_now, 0);
SET @nm_req_hold = LAST_INSERT_ID();

INSERT INTO maintenance_status_history (request_id, changed_by, old_status, new_status, note, old_technician_id, new_technician_id, created_at)
VALUES (@nm_req_hold, @nm_ops, NULL, 'CREATED', 'Dữ liệu mẫu: cập nhật tiến trình yêu cầu.', NULL, NULL, TIMESTAMPADD(MINUTE, 0, TIMESTAMPADD(DAY, -4, @nm_now)));

INSERT INTO maintenance_status_history (request_id, changed_by, old_status, new_status, note, old_technician_id, new_technician_id, created_at)
VALUES (@nm_req_hold, @nm_ops, 'CREATED', 'PENDING', 'Dữ liệu mẫu: cập nhật tiến trình yêu cầu.', NULL, NULL, TIMESTAMPADD(MINUTE, 10, TIMESTAMPADD(DAY, -4, @nm_now)));

INSERT INTO maintenance_status_history (request_id, changed_by, old_status, new_status, note, old_technician_id, new_technician_id, created_at)
VALUES (@nm_req_hold, @nm_admin, 'PENDING', 'ASSIGNED', 'Dữ liệu mẫu: cập nhật tiến trình yêu cầu.', NULL, @nm_busy, TIMESTAMPADD(MINUTE, 20, TIMESTAMPADD(DAY, -4, @nm_now)));

INSERT INTO maintenance_status_history (request_id, changed_by, old_status, new_status, note, old_technician_id, new_technician_id, created_at)
VALUES (@nm_req_hold, @nm_busy, 'ASSIGNED', 'ACCEPTED', 'Dữ liệu mẫu: cập nhật tiến trình yêu cầu.', @nm_busy, @nm_busy, TIMESTAMPADD(MINUTE, 60, TIMESTAMPADD(DAY, -4, @nm_now)));

INSERT INTO maintenance_status_history (request_id, changed_by, old_status, new_status, note, old_technician_id, new_technician_id, created_at)
VALUES (@nm_req_hold, @nm_busy, 'ACCEPTED', 'IN_PROGRESS', 'Dữ liệu mẫu: cập nhật tiến trình yêu cầu.', @nm_busy, @nm_busy, TIMESTAMPADD(MINUTE, 120, TIMESTAMPADD(DAY, -4, @nm_now)));

INSERT INTO maintenance_status_history (request_id, changed_by, old_status, new_status, note, old_technician_id, new_technician_id, created_at)
VALUES (@nm_req_hold, @nm_busy, 'IN_PROGRESS', 'ON_HOLD', 'Dữ liệu mẫu: cập nhật tiến trình yêu cầu.', @nm_busy, @nm_busy, TIMESTAMPADD(MINUTE, 180, TIMESTAMPADD(DAY, -4, @nm_now)));

INSERT INTO maintenance_requests (equipment_id, requester_id, technician_id, schedule_id, scheduled_for, request_type, title, description, priority, status, actual_cause, resolution, accepted_at, started_at, resolved_at, completed_at, created_at, updated_at, version)
VALUES (@nm_printer, @nm_user, @nm_tech, NULL, NULL, 'CORRECTIVE', 'Bản in có vệt đen', 'Kỹ thuật viên đã thay con lăn, vệ sinh và in thử. Chờ người dùng xác nhận.', 'MEDIUM', 'RESOLVED', 'Linh kiện hoặc kết nối không ổn định.', 'Đã kiểm tra, thay thế/vệ sinh và chạy thử đạt yêu cầu.', TIMESTAMPADD(HOUR, 1, TIMESTAMPADD(DAY, -3, @nm_now)), TIMESTAMPADD(HOUR, 2, TIMESTAMPADD(DAY, -3, @nm_now)), TIMESTAMPADD(HOUR, 4, TIMESTAMPADD(DAY, -3, @nm_now)), NULL, TIMESTAMPADD(DAY, -3, @nm_now), @nm_now, 0);
SET @nm_req_resolved = LAST_INSERT_ID();

INSERT INTO maintenance_status_history (request_id, changed_by, old_status, new_status, note, old_technician_id, new_technician_id, created_at)
VALUES (@nm_req_resolved, @nm_user, NULL, 'CREATED', 'Dữ liệu mẫu: cập nhật tiến trình yêu cầu.', NULL, NULL, TIMESTAMPADD(MINUTE, 0, TIMESTAMPADD(DAY, -3, @nm_now)));

INSERT INTO maintenance_status_history (request_id, changed_by, old_status, new_status, note, old_technician_id, new_technician_id, created_at)
VALUES (@nm_req_resolved, @nm_user, 'CREATED', 'PENDING', 'Dữ liệu mẫu: cập nhật tiến trình yêu cầu.', NULL, NULL, TIMESTAMPADD(MINUTE, 10, TIMESTAMPADD(DAY, -3, @nm_now)));

INSERT INTO maintenance_status_history (request_id, changed_by, old_status, new_status, note, old_technician_id, new_technician_id, created_at)
VALUES (@nm_req_resolved, @nm_admin, 'PENDING', 'ASSIGNED', 'Dữ liệu mẫu: cập nhật tiến trình yêu cầu.', NULL, @nm_tech, TIMESTAMPADD(MINUTE, 20, TIMESTAMPADD(DAY, -3, @nm_now)));

INSERT INTO maintenance_status_history (request_id, changed_by, old_status, new_status, note, old_technician_id, new_technician_id, created_at)
VALUES (@nm_req_resolved, @nm_tech, 'ASSIGNED', 'ACCEPTED', 'Dữ liệu mẫu: cập nhật tiến trình yêu cầu.', @nm_tech, @nm_tech, TIMESTAMPADD(MINUTE, 60, TIMESTAMPADD(DAY, -3, @nm_now)));

INSERT INTO maintenance_status_history (request_id, changed_by, old_status, new_status, note, old_technician_id, new_technician_id, created_at)
VALUES (@nm_req_resolved, @nm_tech, 'ACCEPTED', 'IN_PROGRESS', 'Dữ liệu mẫu: cập nhật tiến trình yêu cầu.', @nm_tech, @nm_tech, TIMESTAMPADD(MINUTE, 120, TIMESTAMPADD(DAY, -3, @nm_now)));

INSERT INTO maintenance_status_history (request_id, changed_by, old_status, new_status, note, old_technician_id, new_technician_id, created_at)
VALUES (@nm_req_resolved, @nm_tech, 'IN_PROGRESS', 'RESOLVED', 'Dữ liệu mẫu: cập nhật tiến trình yêu cầu.', @nm_tech, @nm_tech, TIMESTAMPADD(MINUTE, 240, TIMESTAMPADD(DAY, -3, @nm_now)));

INSERT INTO maintenance_requests (equipment_id, requester_id, technician_id, schedule_id, scheduled_for, request_type, title, description, priority, status, actual_cause, resolution, accepted_at, started_at, resolved_at, completed_at, created_at, updated_at, version)
VALUES (@nm_pc2, @nm_user, @nm_tech, NULL, NULL, 'CORRECTIVE', 'Màn hình nhấp nháy', 'Đã thay cáp kết nối và kiểm tra tín hiệu ổn định.', 'LOW', 'COMPLETED', 'Linh kiện hoặc kết nối không ổn định.', 'Đã kiểm tra, thay thế/vệ sinh và chạy thử đạt yêu cầu.', TIMESTAMPADD(HOUR, 1, TIMESTAMPADD(DAY, -6, @nm_now)), TIMESTAMPADD(HOUR, 2, TIMESTAMPADD(DAY, -6, @nm_now)), TIMESTAMPADD(HOUR, 4, TIMESTAMPADD(DAY, -6, @nm_now)), TIMESTAMPADD(HOUR, 5, TIMESTAMPADD(DAY, -6, @nm_now)), TIMESTAMPADD(DAY, -6, @nm_now), @nm_now, 0);
SET @nm_req_complete = LAST_INSERT_ID();

INSERT INTO maintenance_status_history (request_id, changed_by, old_status, new_status, note, old_technician_id, new_technician_id, created_at)
VALUES (@nm_req_complete, @nm_user, NULL, 'CREATED', 'Dữ liệu mẫu: cập nhật tiến trình yêu cầu.', NULL, NULL, TIMESTAMPADD(MINUTE, 0, TIMESTAMPADD(DAY, -6, @nm_now)));

INSERT INTO maintenance_status_history (request_id, changed_by, old_status, new_status, note, old_technician_id, new_technician_id, created_at)
VALUES (@nm_req_complete, @nm_user, 'CREATED', 'PENDING', 'Dữ liệu mẫu: cập nhật tiến trình yêu cầu.', NULL, NULL, TIMESTAMPADD(MINUTE, 10, TIMESTAMPADD(DAY, -6, @nm_now)));

INSERT INTO maintenance_status_history (request_id, changed_by, old_status, new_status, note, old_technician_id, new_technician_id, created_at)
VALUES (@nm_req_complete, @nm_admin, 'PENDING', 'ASSIGNED', 'Dữ liệu mẫu: cập nhật tiến trình yêu cầu.', NULL, @nm_tech, TIMESTAMPADD(MINUTE, 20, TIMESTAMPADD(DAY, -6, @nm_now)));

INSERT INTO maintenance_status_history (request_id, changed_by, old_status, new_status, note, old_technician_id, new_technician_id, created_at)
VALUES (@nm_req_complete, @nm_tech, 'ASSIGNED', 'ACCEPTED', 'Dữ liệu mẫu: cập nhật tiến trình yêu cầu.', @nm_tech, @nm_tech, TIMESTAMPADD(MINUTE, 60, TIMESTAMPADD(DAY, -6, @nm_now)));

INSERT INTO maintenance_status_history (request_id, changed_by, old_status, new_status, note, old_technician_id, new_technician_id, created_at)
VALUES (@nm_req_complete, @nm_tech, 'ACCEPTED', 'IN_PROGRESS', 'Dữ liệu mẫu: cập nhật tiến trình yêu cầu.', @nm_tech, @nm_tech, TIMESTAMPADD(MINUTE, 120, TIMESTAMPADD(DAY, -6, @nm_now)));

INSERT INTO maintenance_status_history (request_id, changed_by, old_status, new_status, note, old_technician_id, new_technician_id, created_at)
VALUES (@nm_req_complete, @nm_tech, 'IN_PROGRESS', 'RESOLVED', 'Dữ liệu mẫu: cập nhật tiến trình yêu cầu.', @nm_tech, @nm_tech, TIMESTAMPADD(MINUTE, 240, TIMESTAMPADD(DAY, -6, @nm_now)));

INSERT INTO maintenance_status_history (request_id, changed_by, old_status, new_status, note, old_technician_id, new_technician_id, created_at)
VALUES (@nm_req_complete, @nm_user, 'RESOLVED', 'COMPLETED', 'Dữ liệu mẫu: cập nhật tiến trình yêu cầu.', @nm_tech, @nm_tech, TIMESTAMPADD(MINUTE, 300, TIMESTAMPADD(DAY, -6, @nm_now)));

INSERT INTO maintenance_requests (equipment_id, requester_id, technician_id, schedule_id, scheduled_for, request_type, title, description, priority, status, actual_cause, resolution, accepted_at, started_at, resolved_at, completed_at, created_at, updated_at, version)
VALUES (@nm_laptop, @nm_user, @nm_tech, NULL, NULL, 'CORRECTIVE', 'Laptop sạc không vào pin', 'Đã thay bộ sạc và kiểm tra pin; có thể gửi đánh giá mới ở tab Đánh giá.', 'MEDIUM', 'COMPLETED', 'Linh kiện hoặc kết nối không ổn định.', 'Đã kiểm tra, thay thế/vệ sinh và chạy thử đạt yêu cầu.', TIMESTAMPADD(HOUR, 1, TIMESTAMPADD(DAY, -5, @nm_now)), TIMESTAMPADD(HOUR, 2, TIMESTAMPADD(DAY, -5, @nm_now)), TIMESTAMPADD(HOUR, 4, TIMESTAMPADD(DAY, -5, @nm_now)), TIMESTAMPADD(HOUR, 5, TIMESTAMPADD(DAY, -5, @nm_now)), TIMESTAMPADD(DAY, -5, @nm_now), @nm_now, 0);
SET @nm_req_complete_unrated = LAST_INSERT_ID();

INSERT INTO maintenance_status_history (request_id, changed_by, old_status, new_status, note, old_technician_id, new_technician_id, created_at)
VALUES (@nm_req_complete_unrated, @nm_user, NULL, 'CREATED', 'Dữ liệu mẫu: cập nhật tiến trình yêu cầu.', NULL, NULL, TIMESTAMPADD(MINUTE, 0, TIMESTAMPADD(DAY, -5, @nm_now)));

INSERT INTO maintenance_status_history (request_id, changed_by, old_status, new_status, note, old_technician_id, new_technician_id, created_at)
VALUES (@nm_req_complete_unrated, @nm_user, 'CREATED', 'PENDING', 'Dữ liệu mẫu: cập nhật tiến trình yêu cầu.', NULL, NULL, TIMESTAMPADD(MINUTE, 10, TIMESTAMPADD(DAY, -5, @nm_now)));

INSERT INTO maintenance_status_history (request_id, changed_by, old_status, new_status, note, old_technician_id, new_technician_id, created_at)
VALUES (@nm_req_complete_unrated, @nm_admin, 'PENDING', 'ASSIGNED', 'Dữ liệu mẫu: cập nhật tiến trình yêu cầu.', NULL, @nm_tech, TIMESTAMPADD(MINUTE, 20, TIMESTAMPADD(DAY, -5, @nm_now)));

INSERT INTO maintenance_status_history (request_id, changed_by, old_status, new_status, note, old_technician_id, new_technician_id, created_at)
VALUES (@nm_req_complete_unrated, @nm_tech, 'ASSIGNED', 'ACCEPTED', 'Dữ liệu mẫu: cập nhật tiến trình yêu cầu.', @nm_tech, @nm_tech, TIMESTAMPADD(MINUTE, 60, TIMESTAMPADD(DAY, -5, @nm_now)));

INSERT INTO maintenance_status_history (request_id, changed_by, old_status, new_status, note, old_technician_id, new_technician_id, created_at)
VALUES (@nm_req_complete_unrated, @nm_tech, 'ACCEPTED', 'IN_PROGRESS', 'Dữ liệu mẫu: cập nhật tiến trình yêu cầu.', @nm_tech, @nm_tech, TIMESTAMPADD(MINUTE, 120, TIMESTAMPADD(DAY, -5, @nm_now)));

INSERT INTO maintenance_status_history (request_id, changed_by, old_status, new_status, note, old_technician_id, new_technician_id, created_at)
VALUES (@nm_req_complete_unrated, @nm_tech, 'IN_PROGRESS', 'RESOLVED', 'Dữ liệu mẫu: cập nhật tiến trình yêu cầu.', @nm_tech, @nm_tech, TIMESTAMPADD(MINUTE, 240, TIMESTAMPADD(DAY, -5, @nm_now)));

INSERT INTO maintenance_status_history (request_id, changed_by, old_status, new_status, note, old_technician_id, new_technician_id, created_at)
VALUES (@nm_req_complete_unrated, @nm_user, 'RESOLVED', 'COMPLETED', 'Dữ liệu mẫu: cập nhật tiến trình yêu cầu.', @nm_tech, @nm_tech, TIMESTAMPADD(MINUTE, 300, TIMESTAMPADD(DAY, -5, @nm_now)));

INSERT INTO maintenance_requests (equipment_id, requester_id, technician_id, schedule_id, scheduled_for, request_type, title, description, priority, status, actual_cause, resolution, accepted_at, started_at, resolved_at, completed_at, created_at, updated_at, version)
VALUES (@nm_ac, @nm_ops, @nm_hvac, NULL, NULL, 'CORRECTIVE', 'Điều hòa không làm lạnh', 'Đã vệ sinh dàn lạnh và kiểm tra mức gas. Thiết bị hoạt động bình thường.', 'HIGH', 'COMPLETED', 'Linh kiện hoặc kết nối không ổn định.', 'Đã kiểm tra, thay thế/vệ sinh và chạy thử đạt yêu cầu.', TIMESTAMPADD(HOUR, 1, TIMESTAMPADD(DAY, -7, @nm_now)), TIMESTAMPADD(HOUR, 2, TIMESTAMPADD(DAY, -7, @nm_now)), TIMESTAMPADD(HOUR, 4, TIMESTAMPADD(DAY, -7, @nm_now)), TIMESTAMPADD(HOUR, 5, TIMESTAMPADD(DAY, -7, @nm_now)), TIMESTAMPADD(DAY, -7, @nm_now), @nm_now, 0);
SET @nm_req_ac_complete = LAST_INSERT_ID();

INSERT INTO maintenance_status_history (request_id, changed_by, old_status, new_status, note, old_technician_id, new_technician_id, created_at)
VALUES (@nm_req_ac_complete, @nm_ops, NULL, 'CREATED', 'Dữ liệu mẫu: cập nhật tiến trình yêu cầu.', NULL, NULL, TIMESTAMPADD(MINUTE, 0, TIMESTAMPADD(DAY, -7, @nm_now)));

INSERT INTO maintenance_status_history (request_id, changed_by, old_status, new_status, note, old_technician_id, new_technician_id, created_at)
VALUES (@nm_req_ac_complete, @nm_ops, 'CREATED', 'PENDING', 'Dữ liệu mẫu: cập nhật tiến trình yêu cầu.', NULL, NULL, TIMESTAMPADD(MINUTE, 10, TIMESTAMPADD(DAY, -7, @nm_now)));

INSERT INTO maintenance_status_history (request_id, changed_by, old_status, new_status, note, old_technician_id, new_technician_id, created_at)
VALUES (@nm_req_ac_complete, @nm_admin, 'PENDING', 'ASSIGNED', 'Dữ liệu mẫu: cập nhật tiến trình yêu cầu.', NULL, @nm_hvac, TIMESTAMPADD(MINUTE, 20, TIMESTAMPADD(DAY, -7, @nm_now)));

INSERT INTO maintenance_status_history (request_id, changed_by, old_status, new_status, note, old_technician_id, new_technician_id, created_at)
VALUES (@nm_req_ac_complete, @nm_hvac, 'ASSIGNED', 'ACCEPTED', 'Dữ liệu mẫu: cập nhật tiến trình yêu cầu.', @nm_hvac, @nm_hvac, TIMESTAMPADD(MINUTE, 60, TIMESTAMPADD(DAY, -7, @nm_now)));

INSERT INTO maintenance_status_history (request_id, changed_by, old_status, new_status, note, old_technician_id, new_technician_id, created_at)
VALUES (@nm_req_ac_complete, @nm_hvac, 'ACCEPTED', 'IN_PROGRESS', 'Dữ liệu mẫu: cập nhật tiến trình yêu cầu.', @nm_hvac, @nm_hvac, TIMESTAMPADD(MINUTE, 120, TIMESTAMPADD(DAY, -7, @nm_now)));

INSERT INTO maintenance_status_history (request_id, changed_by, old_status, new_status, note, old_technician_id, new_technician_id, created_at)
VALUES (@nm_req_ac_complete, @nm_hvac, 'IN_PROGRESS', 'RESOLVED', 'Dữ liệu mẫu: cập nhật tiến trình yêu cầu.', @nm_hvac, @nm_hvac, TIMESTAMPADD(MINUTE, 240, TIMESTAMPADD(DAY, -7, @nm_now)));

INSERT INTO maintenance_status_history (request_id, changed_by, old_status, new_status, note, old_technician_id, new_technician_id, created_at)
VALUES (@nm_req_ac_complete, @nm_ops, 'RESOLVED', 'COMPLETED', 'Dữ liệu mẫu: cập nhật tiến trình yêu cầu.', @nm_hvac, @nm_hvac, TIMESTAMPADD(MINUTE, 300, TIMESTAMPADD(DAY, -7, @nm_now)));

INSERT INTO maintenance_requests (equipment_id, requester_id, technician_id, schedule_id, scheduled_for, request_type, title, description, priority, status, actual_cause, resolution, accepted_at, started_at, resolved_at, completed_at, created_at, updated_at, version)
VALUES (@nm_pc2, @nm_user, @nm_tech, NULL, NULL, 'CORRECTIVE', 'Máy tính tiếp tục bị treo', 'Người dùng đã mở lại yêu cầu vì thiết bị vẫn lỗi sau khi sửa.', 'HIGH', 'REOPENED', 'Linh kiện hoặc kết nối không ổn định.', 'Đã kiểm tra, thay thế/vệ sinh và chạy thử đạt yêu cầu.', NULL, NULL, NULL, NULL, TIMESTAMPADD(DAY, -4, @nm_now), @nm_now, 0);
SET @nm_req_reopened = LAST_INSERT_ID();

INSERT INTO maintenance_status_history (request_id, changed_by, old_status, new_status, note, old_technician_id, new_technician_id, created_at)
VALUES (@nm_req_reopened, @nm_user, NULL, 'CREATED', 'Dữ liệu mẫu: cập nhật tiến trình yêu cầu.', NULL, NULL, TIMESTAMPADD(MINUTE, 0, TIMESTAMPADD(DAY, -4, @nm_now)));

INSERT INTO maintenance_status_history (request_id, changed_by, old_status, new_status, note, old_technician_id, new_technician_id, created_at)
VALUES (@nm_req_reopened, @nm_user, 'CREATED', 'PENDING', 'Dữ liệu mẫu: cập nhật tiến trình yêu cầu.', NULL, NULL, TIMESTAMPADD(MINUTE, 10, TIMESTAMPADD(DAY, -4, @nm_now)));

INSERT INTO maintenance_status_history (request_id, changed_by, old_status, new_status, note, old_technician_id, new_technician_id, created_at)
VALUES (@nm_req_reopened, @nm_admin, 'PENDING', 'ASSIGNED', 'Dữ liệu mẫu: cập nhật tiến trình yêu cầu.', NULL, @nm_tech, TIMESTAMPADD(MINUTE, 20, TIMESTAMPADD(DAY, -4, @nm_now)));

INSERT INTO maintenance_status_history (request_id, changed_by, old_status, new_status, note, old_technician_id, new_technician_id, created_at)
VALUES (@nm_req_reopened, @nm_tech, 'ASSIGNED', 'ACCEPTED', 'Dữ liệu mẫu: cập nhật tiến trình yêu cầu.', @nm_tech, @nm_tech, TIMESTAMPADD(MINUTE, 60, TIMESTAMPADD(DAY, -4, @nm_now)));

INSERT INTO maintenance_status_history (request_id, changed_by, old_status, new_status, note, old_technician_id, new_technician_id, created_at)
VALUES (@nm_req_reopened, @nm_tech, 'ACCEPTED', 'IN_PROGRESS', 'Dữ liệu mẫu: cập nhật tiến trình yêu cầu.', @nm_tech, @nm_tech, TIMESTAMPADD(MINUTE, 120, TIMESTAMPADD(DAY, -4, @nm_now)));

INSERT INTO maintenance_status_history (request_id, changed_by, old_status, new_status, note, old_technician_id, new_technician_id, created_at)
VALUES (@nm_req_reopened, @nm_tech, 'IN_PROGRESS', 'RESOLVED', 'Dữ liệu mẫu: cập nhật tiến trình yêu cầu.', @nm_tech, @nm_tech, TIMESTAMPADD(MINUTE, 240, TIMESTAMPADD(DAY, -4, @nm_now)));

INSERT INTO maintenance_status_history (request_id, changed_by, old_status, new_status, note, old_technician_id, new_technician_id, created_at)
VALUES (@nm_req_reopened, @nm_user, 'RESOLVED', 'COMPLETED', 'Dữ liệu mẫu: cập nhật tiến trình yêu cầu.', @nm_tech, @nm_tech, TIMESTAMPADD(MINUTE, 300, TIMESTAMPADD(DAY, -4, @nm_now)));

INSERT INTO maintenance_status_history (request_id, changed_by, old_status, new_status, note, old_technician_id, new_technician_id, created_at)
VALUES (@nm_req_reopened, @nm_user, 'COMPLETED', 'REOPENED', 'Dữ liệu mẫu: cập nhật tiến trình yêu cầu.', @nm_tech, @nm_tech, TIMESTAMPADD(MINUTE, 360, TIMESTAMPADD(DAY, -4, @nm_now)));

INSERT INTO maintenance_requests (equipment_id, requester_id, technician_id, schedule_id, scheduled_for, request_type, title, description, priority, status, actual_cause, resolution, accepted_at, started_at, resolved_at, completed_at, created_at, updated_at, version)
VALUES (@nm_projector, @nm_user, NULL, NULL, NULL, 'CORRECTIVE', 'Máy chiếu hiển thị sai màu', 'Yêu cầu được hủy sau khi kiểm tra lại cấu hình đầu vào.', 'LOW', 'CANCELLED', NULL, NULL, NULL, NULL, NULL, NULL, TIMESTAMPADD(DAY, -5, @nm_now), @nm_now, 0);
SET @nm_req_cancelled = LAST_INSERT_ID();

INSERT INTO maintenance_status_history (request_id, changed_by, old_status, new_status, note, old_technician_id, new_technician_id, created_at)
VALUES (@nm_req_cancelled, @nm_user, NULL, 'CREATED', 'Dữ liệu mẫu: cập nhật tiến trình yêu cầu.', NULL, NULL, TIMESTAMPADD(MINUTE, 0, TIMESTAMPADD(DAY, -5, @nm_now)));

INSERT INTO maintenance_status_history (request_id, changed_by, old_status, new_status, note, old_technician_id, new_technician_id, created_at)
VALUES (@nm_req_cancelled, @nm_admin, 'CREATED', 'CANCELLED', 'Dữ liệu mẫu: cập nhật tiến trình yêu cầu.', NULL, NULL, TIMESTAMPADD(MINUTE, 10, TIMESTAMPADD(DAY, -5, @nm_now)));

INSERT INTO maintenance_requests (equipment_id, requester_id, technician_id, schedule_id, scheduled_for, request_type, title, description, priority, status, actual_cause, resolution, accepted_at, started_at, resolved_at, completed_at, created_at, updated_at, version)
VALUES (@nm_backup, @nm_user, NULL, NULL, NULL, 'CORRECTIVE', 'Chuột không hoạt động', 'Người dùng đã thay pin và xác nhận tự xử lý thành công.', 'LOW', 'SELF_RESOLVED', NULL, 'Đã thay pin và kiểm tra hoạt động.', NULL, NULL, NULL, NULL, TIMESTAMPADD(DAY, -3, @nm_now), @nm_now, 0);
SET @nm_req_self = LAST_INSERT_ID();

INSERT INTO maintenance_status_history (request_id, changed_by, old_status, new_status, note, old_technician_id, new_technician_id, created_at)
VALUES (@nm_req_self, @nm_user, NULL, 'CREATED', 'Dữ liệu mẫu: cập nhật tiến trình yêu cầu.', NULL, NULL, TIMESTAMPADD(MINUTE, 0, TIMESTAMPADD(DAY, -3, @nm_now)));

INSERT INTO maintenance_status_history (request_id, changed_by, old_status, new_status, note, old_technician_id, new_technician_id, created_at)
VALUES (@nm_req_self, @nm_user, 'CREATED', 'SELF_RESOLVED', 'Dữ liệu mẫu: cập nhật tiến trình yêu cầu.', NULL, NULL, TIMESTAMPADD(MINUTE, 10, TIMESTAMPADD(DAY, -3, @nm_now)));

INSERT INTO maintenance_requests (equipment_id, requester_id, technician_id, schedule_id, scheduled_for, request_type, title, description, priority, status, actual_cause, resolution, accepted_at, started_at, resolved_at, completed_at, created_at, updated_at, version)
VALUES (@nm_pc, NULL, @nm_tech, @nm_plan_pc, TIMESTAMPADD(DAY, -2, @nm_now), 'PREVENTIVE', 'Bảo trì máy tính kế toán định kỳ', 'Công việc mẫu đã đến hạn và đang xử lý. Hãy cập nhật checklist trước khi báo sửa xong.', 'MEDIUM', 'IN_PROGRESS', NULL, NULL, TIMESTAMPADD(HOUR, 1, TIMESTAMPADD(DAY, -2, @nm_now)), TIMESTAMPADD(HOUR, 2, TIMESTAMPADD(DAY, -2, @nm_now)), NULL, NULL, TIMESTAMPADD(DAY, -2, @nm_now), @nm_now, 0);
SET @nm_req_preventive = LAST_INSERT_ID();

INSERT INTO maintenance_status_history (request_id, changed_by, old_status, new_status, note, old_technician_id, new_technician_id, created_at)
VALUES (@nm_req_preventive, @nm_admin, NULL, 'PENDING', 'Dữ liệu mẫu: cập nhật tiến trình yêu cầu.', NULL, NULL, TIMESTAMPADD(MINUTE, 0, TIMESTAMPADD(DAY, -2, @nm_now)));

INSERT INTO maintenance_status_history (request_id, changed_by, old_status, new_status, note, old_technician_id, new_technician_id, created_at)
VALUES (@nm_req_preventive, @nm_admin, 'PENDING', 'ASSIGNED', 'Dữ liệu mẫu: cập nhật tiến trình yêu cầu.', NULL, @nm_tech, TIMESTAMPADD(MINUTE, 10, TIMESTAMPADD(DAY, -2, @nm_now)));

INSERT INTO maintenance_status_history (request_id, changed_by, old_status, new_status, note, old_technician_id, new_technician_id, created_at)
VALUES (@nm_req_preventive, @nm_tech, 'ASSIGNED', 'ACCEPTED', 'Dữ liệu mẫu: cập nhật tiến trình yêu cầu.', @nm_tech, @nm_tech, TIMESTAMPADD(MINUTE, 60, TIMESTAMPADD(DAY, -2, @nm_now)));

INSERT INTO maintenance_status_history (request_id, changed_by, old_status, new_status, note, old_technician_id, new_technician_id, created_at)
VALUES (@nm_req_preventive, @nm_tech, 'ACCEPTED', 'IN_PROGRESS', 'Dữ liệu mẫu: cập nhật tiến trình yêu cầu.', @nm_tech, @nm_tech, TIMESTAMPADD(MINUTE, 120, TIMESTAMPADD(DAY, -2, @nm_now)));

INSERT INTO maintenance_requests (equipment_id, requester_id, technician_id, schedule_id, scheduled_for, request_type, title, description, priority, status, actual_cause, resolution, accepted_at, started_at, resolved_at, completed_at, created_at, updated_at, version)
VALUES (@nm_printer, NULL, @nm_tech, @nm_plan_print, TIMESTAMPADD(DAY, -3, @nm_now), 'PREVENTIVE', 'Kiểm tra máy in đã hoàn tất', 'Công việc bảo trì định kỳ hoàn tất để hiển thị màu xanh trong Calendar.', 'MEDIUM', 'COMPLETED', 'Linh kiện hoặc kết nối không ổn định.', 'Đã kiểm tra, thay thế/vệ sinh và chạy thử đạt yêu cầu.', TIMESTAMPADD(HOUR, 1, TIMESTAMPADD(DAY, -3, @nm_now)), TIMESTAMPADD(HOUR, 2, TIMESTAMPADD(DAY, -3, @nm_now)), TIMESTAMPADD(HOUR, 4, TIMESTAMPADD(DAY, -3, @nm_now)), TIMESTAMPADD(HOUR, 5, TIMESTAMPADD(DAY, -3, @nm_now)), TIMESTAMPADD(DAY, -3, @nm_now), @nm_now, 0);
SET @nm_req_preventive_done = LAST_INSERT_ID();

INSERT INTO maintenance_status_history (request_id, changed_by, old_status, new_status, note, old_technician_id, new_technician_id, created_at)
VALUES (@nm_req_preventive_done, @nm_admin, NULL, 'PENDING', 'Dữ liệu mẫu: cập nhật tiến trình yêu cầu.', NULL, NULL, TIMESTAMPADD(MINUTE, 0, TIMESTAMPADD(DAY, -3, @nm_now)));

INSERT INTO maintenance_status_history (request_id, changed_by, old_status, new_status, note, old_technician_id, new_technician_id, created_at)
VALUES (@nm_req_preventive_done, @nm_admin, 'PENDING', 'ASSIGNED', 'Dữ liệu mẫu: cập nhật tiến trình yêu cầu.', NULL, @nm_tech, TIMESTAMPADD(MINUTE, 10, TIMESTAMPADD(DAY, -3, @nm_now)));

INSERT INTO maintenance_status_history (request_id, changed_by, old_status, new_status, note, old_technician_id, new_technician_id, created_at)
VALUES (@nm_req_preventive_done, @nm_tech, 'ASSIGNED', 'ACCEPTED', 'Dữ liệu mẫu: cập nhật tiến trình yêu cầu.', @nm_tech, @nm_tech, TIMESTAMPADD(MINUTE, 60, TIMESTAMPADD(DAY, -3, @nm_now)));

INSERT INTO maintenance_status_history (request_id, changed_by, old_status, new_status, note, old_technician_id, new_technician_id, created_at)
VALUES (@nm_req_preventive_done, @nm_tech, 'ACCEPTED', 'IN_PROGRESS', 'Dữ liệu mẫu: cập nhật tiến trình yêu cầu.', @nm_tech, @nm_tech, TIMESTAMPADD(MINUTE, 120, TIMESTAMPADD(DAY, -3, @nm_now)));

INSERT INTO maintenance_status_history (request_id, changed_by, old_status, new_status, note, old_technician_id, new_technician_id, created_at)
VALUES (@nm_req_preventive_done, @nm_tech, 'IN_PROGRESS', 'RESOLVED', 'Dữ liệu mẫu: cập nhật tiến trình yêu cầu.', @nm_tech, @nm_tech, TIMESTAMPADD(MINUTE, 240, TIMESTAMPADD(DAY, -3, @nm_now)));

INSERT INTO maintenance_status_history (request_id, changed_by, old_status, new_status, note, old_technician_id, new_technician_id, created_at)
VALUES (@nm_req_preventive_done, @nm_admin, 'RESOLVED', 'COMPLETED', 'Dữ liệu mẫu: cập nhật tiến trình yêu cầu.', @nm_tech, @nm_tech, TIMESTAMPADD(MINUTE, 300, TIMESTAMPADD(DAY, -3, @nm_now)));

INSERT INTO maintenance_requests (equipment_id, requester_id, technician_id, schedule_id, scheduled_for, request_type, title, description, priority, status, actual_cause, resolution, accepted_at, started_at, resolved_at, completed_at, created_at, updated_at, version)
VALUES (@nm_network, NULL, @nm_busy, @nm_plan_network, TIMESTAMPADD(DAY, -8, @nm_now), 'PREVENTIVE', 'Kiểm tra mạng đang tạm dừng', 'Công việc cũ chưa hoàn tất, giúp xem kế hoạch quá hạn dù đã tạm dừng sinh việc.', 'HIGH', 'ON_HOLD', NULL, NULL, TIMESTAMPADD(HOUR, 1, TIMESTAMPADD(DAY, -8, @nm_now)), TIMESTAMPADD(HOUR, 2, TIMESTAMPADD(DAY, -8, @nm_now)), NULL, NULL, TIMESTAMPADD(DAY, -8, @nm_now), @nm_now, 0);
SET @nm_req_preventive_hold = LAST_INSERT_ID();

INSERT INTO maintenance_status_history (request_id, changed_by, old_status, new_status, note, old_technician_id, new_technician_id, created_at)
VALUES (@nm_req_preventive_hold, @nm_admin, NULL, 'PENDING', 'Dữ liệu mẫu: cập nhật tiến trình yêu cầu.', NULL, NULL, TIMESTAMPADD(MINUTE, 0, TIMESTAMPADD(DAY, -8, @nm_now)));

INSERT INTO maintenance_status_history (request_id, changed_by, old_status, new_status, note, old_technician_id, new_technician_id, created_at)
VALUES (@nm_req_preventive_hold, @nm_admin, 'PENDING', 'ASSIGNED', 'Dữ liệu mẫu: cập nhật tiến trình yêu cầu.', NULL, @nm_busy, TIMESTAMPADD(MINUTE, 10, TIMESTAMPADD(DAY, -8, @nm_now)));

INSERT INTO maintenance_status_history (request_id, changed_by, old_status, new_status, note, old_technician_id, new_technician_id, created_at)
VALUES (@nm_req_preventive_hold, @nm_busy, 'ASSIGNED', 'ACCEPTED', 'Dữ liệu mẫu: cập nhật tiến trình yêu cầu.', @nm_busy, @nm_busy, TIMESTAMPADD(MINUTE, 60, TIMESTAMPADD(DAY, -8, @nm_now)));

INSERT INTO maintenance_status_history (request_id, changed_by, old_status, new_status, note, old_technician_id, new_technician_id, created_at)
VALUES (@nm_req_preventive_hold, @nm_busy, 'ACCEPTED', 'IN_PROGRESS', 'Dữ liệu mẫu: cập nhật tiến trình yêu cầu.', @nm_busy, @nm_busy, TIMESTAMPADD(MINUTE, 120, TIMESTAMPADD(DAY, -8, @nm_now)));

INSERT INTO maintenance_status_history (request_id, changed_by, old_status, new_status, note, old_technician_id, new_technician_id, created_at)
VALUES (@nm_req_preventive_hold, @nm_busy, 'IN_PROGRESS', 'ON_HOLD', 'Dữ liệu mẫu: cập nhật tiến trình yêu cầu.', @nm_busy, @nm_busy, TIMESTAMPADD(MINUTE, 180, TIMESTAMPADD(DAY, -8, @nm_now)));

-- Snapshot checklist instructions just like the preventive generation API.
INSERT INTO maintenance_checklist_items
    (request_id, source_item_id, instruction, sort_order, required, result, note, checked_by, checked_at)
SELECT @nm_req_preventive, id, instruction, sort_order, required,
       CASE WHEN sort_order=1 THEN 'PASS' ELSE 'PENDING' END,
       CASE WHEN sort_order=1 THEN 'Đã kiểm tra nguồn điện an toàn.' ELSE NULL END,
       CASE WHEN sort_order=1 THEN @nm_tech ELSE NULL END,
       CASE WHEN sort_order=1 THEN @nm_now ELSE NULL END
FROM checklist_template_items WHERE template_id = @nm_tpl_pc;

INSERT INTO maintenance_checklist_items
    (request_id, source_item_id, instruction, sort_order, required, result, note, checked_by, checked_at)
SELECT @nm_req_preventive_done, id, instruction, sort_order, required,
       'PASS',
       'Đã kiểm tra và xác nhận đạt.',
       @nm_tech,
       @nm_now
FROM checklist_template_items WHERE template_id = @nm_tpl_print;

INSERT INTO maintenance_checklist_items
    (request_id, source_item_id, instruction, sort_order, required, result, note, checked_by, checked_at)
SELECT @nm_req_progress, id, instruction, sort_order, required,
       CASE WHEN sort_order=1 THEN 'PASS' ELSE 'PENDING' END,
       CASE WHEN sort_order=1 THEN 'Đã kiểm tra nguồn điện an toàn.' ELSE NULL END,
       CASE WHEN sort_order=1 THEN @nm_tech ELSE NULL END,
       CASE WHEN sort_order=1 THEN @nm_now ELSE NULL END
FROM checklist_template_items WHERE template_id = @nm_tpl_pc;

INSERT INTO maintenance_costs (request_id, created_by, cost_type, description, amount, status, reviewed_by, reviewed_at, review_note, created_at)
VALUES (@nm_req_progress, @nm_tech, 'LABOR', 'Công kiểm tra và vệ sinh thiết bị', 150000, 'PENDING', NULL, NULL, NULL, TIMESTAMPADD(HOUR, -4, @nm_now));

INSERT INTO maintenance_costs (request_id, created_by, cost_type, description, amount, status, reviewed_by, reviewed_at, review_note, created_at)
VALUES (@nm_req_progress, @nm_tech, 'MATERIAL', 'Thay bộ nguồn máy tính', 850000, 'APPROVED', @nm_admin, TIMESTAMPADD(HOUR, -2, @nm_now), 'Chi phí hợp lý, đã duyệt.', TIMESTAMPADD(HOUR, -4, @nm_now));

INSERT INTO maintenance_costs (request_id, created_by, cost_type, description, amount, status, reviewed_by, reviewed_at, review_note, created_at)
VALUES (@nm_req_resolved, @nm_tech, 'MATERIAL', 'Thay con lăn máy in', 320000, 'PENDING', NULL, NULL, NULL, TIMESTAMPADD(HOUR, -4, @nm_now));

INSERT INTO maintenance_costs (request_id, created_by, cost_type, description, amount, status, reviewed_by, reviewed_at, review_note, created_at)
VALUES (@nm_req_complete, @nm_tech, 'LABOR', 'Công kiểm tra và thay cáp kết nối', 120000, 'APPROVED', @nm_admin, TIMESTAMPADD(HOUR, -2, @nm_now), 'Chi phí hợp lý, đã duyệt.', TIMESTAMPADD(HOUR, -4, @nm_now));

INSERT INTO maintenance_costs (request_id, created_by, cost_type, description, amount, status, reviewed_by, reviewed_at, review_note, created_at)
VALUES (@nm_req_complete, @nm_tech, 'EXTERNAL_SERVICE', 'Phương án kiểm tra dịch vụ ngoài không cần thiết', 500000, 'REJECTED', @nm_admin, TIMESTAMPADD(HOUR, -2, @nm_now), 'Không phát sinh dịch vụ này.', TIMESTAMPADD(HOUR, -4, @nm_now));

INSERT INTO maintenance_costs (request_id, created_by, cost_type, description, amount, status, reviewed_by, reviewed_at, review_note, created_at)
VALUES (@nm_req_ac_complete, @nm_hvac, 'LABOR', 'Vệ sinh và kiểm tra điều hòa', 350000, 'APPROVED', @nm_admin, TIMESTAMPADD(HOUR, -2, @nm_now), 'Chi phí hợp lý, đã duyệt.', TIMESTAMPADD(HOUR, -4, @nm_now));

INSERT INTO maintenance_costs (request_id, created_by, cost_type, description, amount, status, reviewed_by, reviewed_at, review_note, created_at)
VALUES (@nm_req_preventive, @nm_tech, 'LABOR', 'Bảo trì máy tính theo checklist', 180000, 'PENDING', NULL, NULL, NULL, TIMESTAMPADD(HOUR, -4, @nm_now));

INSERT INTO maintenance_feedback (request_id, user_id, technician_id, rating, comment, created_at, updated_at)
VALUES (@nm_req_complete, @nm_user, @nm_tech, 5, 'Kỹ thuật viên xử lý nhanh, thiết bị hoạt động ổn định.', TIMESTAMPADD(DAY, -1, @nm_now), TIMESTAMPADD(DAY, -1, @nm_now));

INSERT INTO maintenance_feedback (request_id, user_id, technician_id, rating, comment, created_at, updated_at)
VALUES (@nm_req_ac_complete, @nm_ops, @nm_hvac, 4, 'Điều hòa hoạt động tốt sau khi vệ sinh, cảm ơn kỹ thuật viên.', TIMESTAMPADD(DAY, -1, @nm_now), TIMESTAMPADD(DAY, -1, @nm_now));

INSERT INTO maintenance_comments (request_id, user_id, content, created_at, updated_at)
VALUES (@nm_req_progress, @nm_user, 'Máy tính không lên nguồn từ sáng nay, nhờ anh kiểm tra giúp.', TIMESTAMPADD(HOUR, -8, @nm_now), TIMESTAMPADD(HOUR, -8, @nm_now));

INSERT INTO maintenance_comments (request_id, user_id, content, created_at, updated_at)
VALUES (@nm_req_progress, @nm_tech, 'Tôi đã tiếp nhận và đang kiểm tra bộ nguồn.', TIMESTAMPADD(HOUR, -7, @nm_now), TIMESTAMPADD(HOUR, -7, @nm_now));

INSERT INTO maintenance_comments (request_id, user_id, content, created_at, updated_at)
VALUES (@nm_req_progress, @nm_admin, 'Ưu tiên xử lý thiết bị của phòng kế toán trong hôm nay.', TIMESTAMPADD(HOUR, -6, @nm_now), TIMESTAMPADD(HOUR, -6, @nm_now));

INSERT INTO maintenance_comments (request_id, user_id, content, created_at, updated_at)
VALUES (@nm_req_progress, @nm_user, 'Tôi có mặt tại phòng kế toán để hỗ trợ kiểm tra.', TIMESTAMPADD(HOUR, -5, @nm_now), TIMESTAMPADD(HOUR, -5, @nm_now));

INSERT INTO maintenance_comments (request_id, user_id, content, created_at, updated_at)
VALUES (@nm_req_pending, @nm_user, 'Wi-Fi bị ngắt nhiều lần trong lúc họp.', TIMESTAMPADD(HOUR, -4, @nm_now), TIMESTAMPADD(HOUR, -4, @nm_now));

INSERT INTO maintenance_comments (request_id, user_id, content, created_at, updated_at)
VALUES (@nm_req_resolved, @nm_tech, 'Đã sửa xong. Nhờ bạn in thử và xác nhận kết quả.', TIMESTAMPADD(HOUR, -3, @nm_now), TIMESTAMPADD(HOUR, -3, @nm_now));

INSERT INTO maintenance_comments (request_id, user_id, content, created_at, updated_at)
VALUES (@nm_req_resolved, @nm_user, 'Tôi sẽ kiểm tra và phản hồi lại.', TIMESTAMPADD(HOUR, -2, @nm_now), TIMESTAMPADD(HOUR, -2, @nm_now));

INSERT INTO maintenance_comments (request_id, user_id, content, created_at, updated_at)
VALUES (@nm_req_preventive, @nm_tech, 'Đã kiểm tra nguồn, đang tiếp tục các hạng mục còn lại.', TIMESTAMPADD(HOUR, -1, @nm_now), TIMESTAMPADD(HOUR, -1, @nm_now));

-- Real UTF-8 text bytes: size_bytes matches content, and downloads are usable.
SET @nm_manual_bytes = X'48554f4e472044414e2042414f20545249205448494554204249202d204e45584d41494e542044454d4f0a312e20546174206e67756f6e20766120727574206469656e207472756f63206b68692076652073696e682e0a322e204b69656d2074726120646179206e67756f6e2c20717561742074616e206e686965742c2052414d207661205353442e0a332e204b686f6920646f6e6720766120786163206e68616e20686f617420646f6e67206f6e2064696e682e0a';
SET @nm_report_bytes = X'4249454e2042414e204b49454d2054524120535520434f202d204455204c494555204d41550a4869656e2074756f6e673a206d61792074696e68206b686f6e67206b686f6920646f6e672e0a4461206b69656d20747261206f2063616d20766120646179206e67756f6e2e2043616e206b69656d2074726120626f206e67756f6e2e0a';

INSERT INTO technical_documents (equipment_id, uploaded_by, file_name, mime_type, size_bytes, content, created_at)
VALUES (@nm_pc, @nm_admin, 'huong-dan-may-tinh-demo.txt', 'text/plain', OCTET_LENGTH(@nm_manual_bytes), @nm_manual_bytes, TIMESTAMPADD(HOUR, -6, @nm_now));

INSERT INTO technical_documents (equipment_id, uploaded_by, file_name, mime_type, size_bytes, content, created_at)
VALUES (@nm_printer, @nm_admin, 'huong-dan-may-in-demo.txt', 'text/plain', OCTET_LENGTH(@nm_manual_bytes), @nm_manual_bytes, TIMESTAMPADD(HOUR, -6, @nm_now));

INSERT INTO technical_documents (equipment_id, uploaded_by, file_name, mime_type, size_bytes, content, created_at)
VALUES (@nm_ac, @nm_admin, 'luu-y-an-toan-bao-tri-demo.txt', 'text/plain', OCTET_LENGTH(@nm_manual_bytes), @nm_manual_bytes, TIMESTAMPADD(HOUR, -6, @nm_now));

INSERT INTO maintenance_attachments (request_id, uploaded_by, file_name, storage_key, mime_type, size_bytes, created_at)
VALUES (@nm_req_progress, @nm_user, 'mo-ta-su-co-demo.txt', CONCAT('nm-demo/', @nm_req_progress, '/', 'mo-ta-su-co-demo.txt'), 'text/plain', OCTET_LENGTH(@nm_report_bytes), TIMESTAMPADD(HOUR, -5, @nm_now));
SET @nm_attachment = LAST_INSERT_ID();

INSERT INTO maintenance_attachment_contents (attachment_id, content)
VALUES (@nm_attachment, @nm_report_bytes);

INSERT INTO maintenance_attachments (request_id, uploaded_by, file_name, storage_key, mime_type, size_bytes, created_at)
VALUES (@nm_req_preventive, @nm_tech, 'bien-ban-kiem-tra-demo.txt', CONCAT('nm-demo/', @nm_req_preventive, '/', 'bien-ban-kiem-tra-demo.txt'), 'text/plain', OCTET_LENGTH(@nm_report_bytes), TIMESTAMPADD(HOUR, -5, @nm_now));
SET @nm_attachment = LAST_INSERT_ID();

INSERT INTO maintenance_attachment_contents (attachment_id, content)
VALUES (@nm_attachment, @nm_report_bytes);

INSERT INTO notifications (user_id, request_id, event_type, title, content, read_at, created_at)
VALUES (@nm_admin, @nm_req_pending, 'REQUEST_ESCALATED', 'Yêu cầu mới chờ tiếp nhận', 'Có yêu cầu Wi-Fi cần phân công kỹ thuật viên.', NULL, TIMESTAMPADD(HOUR, -2, @nm_now));

INSERT INTO notifications (user_id, request_id, event_type, title, content, read_at, created_at)
VALUES (@nm_admin, @nm_req_progress, 'COST_SUBMITTED', 'Chi phí sửa chữa chờ duyệt', 'Kỹ thuật viên đã khai báo chi phí cho yêu cầu sửa máy tính.', NULL, TIMESTAMPADD(HOUR, -2, @nm_now));

INSERT INTO notifications (user_id, request_id, event_type, title, content, read_at, created_at)
VALUES (@nm_user, @nm_req_assigned, 'REQUEST_ASSIGNED', 'Đã phân công kỹ thuật viên', 'Yêu cầu máy in của bạn đã được phân công xử lý.', TIMESTAMPADD(HOUR, -1, @nm_now), TIMESTAMPADD(HOUR, -2, @nm_now));

INSERT INTO notifications (user_id, request_id, event_type, title, content, read_at, created_at)
VALUES (@nm_user, @nm_req_resolved, 'REQUEST_RESOLVED', 'Thiết bị đã sửa xong', 'Hãy kiểm tra máy in và xác nhận kết quả sửa chữa.', NULL, TIMESTAMPADD(HOUR, -2, @nm_now));

INSERT INTO notifications (user_id, request_id, event_type, title, content, read_at, created_at)
VALUES (@nm_user, @nm_req_complete, 'REQUEST_COMPLETED', 'Yêu cầu đã hoàn tất', 'Yêu cầu màn hình nhấp nháy đã được xác nhận hoàn tất.', TIMESTAMPADD(HOUR, -1, @nm_now), TIMESTAMPADD(HOUR, -2, @nm_now));

INSERT INTO notifications (user_id, request_id, event_type, title, content, read_at, created_at)
VALUES (@nm_tech, @nm_req_assigned, 'REQUEST_ASSIGNED', 'Bạn có công việc được giao', 'Mở yêu cầu máy in để tiếp nhận công việc.', NULL, TIMESTAMPADD(HOUR, -2, @nm_now));

INSERT INTO notifications (user_id, request_id, event_type, title, content, read_at, created_at)
VALUES (@nm_tech, @nm_req_complete, 'FEEDBACK_CREATED', 'Có đánh giá sửa chữa mới', 'Người dùng đã gửi đánh giá về yêu cầu sửa chữa.', NULL, TIMESTAMPADD(HOUR, -2, @nm_now));

INSERT INTO notifications (user_id, request_id, event_type, title, content, read_at, created_at)
VALUES (@nm_hvac, @nm_req_ac_complete, 'FEEDBACK_CREATED', 'Có đánh giá sửa chữa mới', 'Người dùng đã đánh giá kết quả sửa điều hòa.', NULL, TIMESTAMPADD(HOUR, -2, @nm_now));

INSERT INTO notifications (user_id, request_id, event_type, title, content, read_at, created_at)
VALUES (@nm_ops, @nm_req_hold, 'REQUEST_ON_HOLD', 'Yêu cầu đang tạm dừng', 'Kỹ thuật viên đang chờ thiết bị thay thế.', NULL, TIMESTAMPADD(HOUR, -2, @nm_now));

-- Dashboard cards remain frontend mock data as requested; these inserts power real API screens.
