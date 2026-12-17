-- Demo data: 10 accounts; 50 categories, locations, equipment, corrective requests and schedules each.
-- Demo accounts only: demo15_resident01..06, demo15_tech01..04; password: Demo@123456.
-- Reserved demo15/V15-DEMO prefixes fail on collision rather than reusing unrelated business records.
-- IDs are captured from AUTO_INCREMENT; existing rows are never changed.
-- DATETIME values are UTC; work dates and appointments follow Asia/Ho_Chi_Minh (UTC+7).
SET @v15_now = UTC_TIMESTAMP(6);
SET @v15_today = DATE(DATE_ADD(@v15_now, INTERVAL 7 HOUR));
SET @v15_admin = (SELECT MIN(user_id) FROM `user` WHERE role_id=2 AND active=TRUE AND deleted_at IS NULL);

INSERT INTO locations (name,description,active,is_apartment) VALUES ('Căn hộ C601','Dữ liệu mở rộng V15 · Căn hộ cư dân tòa C',TRUE,TRUE);
SET @v15_location_1 = LAST_INSERT_ID();
INSERT INTO locations (name,description,active,is_apartment) VALUES ('Căn hộ C602','Dữ liệu mở rộng V15 · Căn hộ cư dân tòa C',TRUE,TRUE);
SET @v15_location_2 = LAST_INSERT_ID();
INSERT INTO locations (name,description,active,is_apartment) VALUES ('Căn hộ C603','Dữ liệu mở rộng V15 · Căn hộ cư dân tòa C',TRUE,TRUE);
SET @v15_location_3 = LAST_INSERT_ID();
INSERT INTO locations (name,description,active,is_apartment) VALUES ('Căn hộ C604','Dữ liệu mở rộng V15 · Căn hộ cư dân tòa C',TRUE,TRUE);
SET @v15_location_4 = LAST_INSERT_ID();
INSERT INTO locations (name,description,active,is_apartment) VALUES ('Căn hộ C605','Dữ liệu mở rộng V15 · Căn hộ cư dân tòa C',TRUE,TRUE);
SET @v15_location_5 = LAST_INSERT_ID();
INSERT INTO locations (name,description,active,is_apartment) VALUES ('Căn hộ C606','Dữ liệu mở rộng V15 · Căn hộ cư dân tòa C',TRUE,TRUE);
SET @v15_location_6 = LAST_INSERT_ID();
INSERT INTO locations (name,description,active,is_apartment) VALUES ('Sảnh đón khách C1','Dữ liệu mở rộng V15 · Khu vực dùng chung tòa C',TRUE,FALSE);
SET @v15_location_7 = LAST_INSERT_ID();
INSERT INTO locations (name,description,active,is_apartment) VALUES ('Phòng sinh hoạt cộng đồng C1','Dữ liệu mở rộng V15 · Khu vực dùng chung tòa C',TRUE,FALSE);
SET @v15_location_8 = LAST_INSERT_ID();
INSERT INTO locations (name,description,active,is_apartment) VALUES ('Phòng kỹ thuật điện C1','Dữ liệu mở rộng V15 · Khu vực dùng chung tòa C',TRUE,FALSE);
SET @v15_location_9 = LAST_INSERT_ID();
INSERT INTO locations (name,description,active,is_apartment) VALUES ('Phòng bơm nước C1','Dữ liệu mở rộng V15 · Khu vực dùng chung tòa C',TRUE,FALSE);
SET @v15_location_10 = LAST_INSERT_ID();
INSERT INTO locations (name,description,active,is_apartment) VALUES ('Hành lang C1','Dữ liệu mở rộng V15 · Khu vực dùng chung tòa C',TRUE,FALSE);
SET @v15_location_11 = LAST_INSERT_ID();
INSERT INTO locations (name,description,active,is_apartment) VALUES ('Khu thang máy C1','Dữ liệu mở rộng V15 · Khu vực dùng chung tòa C',TRUE,FALSE);
SET @v15_location_12 = LAST_INSERT_ID();
INSERT INTO locations (name,description,active,is_apartment) VALUES ('Phòng bảo vệ C1','Dữ liệu mở rộng V15 · Khu vực dùng chung tòa C',TRUE,FALSE);
SET @v15_location_13 = LAST_INSERT_ID();
INSERT INTO locations (name,description,active,is_apartment) VALUES ('Khu để xe C1','Dữ liệu mở rộng V15 · Khu vực dùng chung tòa C',TRUE,FALSE);
SET @v15_location_14 = LAST_INSERT_ID();
INSERT INTO locations (name,description,active,is_apartment) VALUES ('Phòng xử lý nước C1','Dữ liệu mở rộng V15 · Khu vực dùng chung tòa C',TRUE,FALSE);
SET @v15_location_15 = LAST_INSERT_ID();
INSERT INTO locations (name,description,active,is_apartment) VALUES ('Kho vật tư C1','Dữ liệu mở rộng V15 · Khu vực dùng chung tòa C',TRUE,FALSE);
SET @v15_location_16 = LAST_INSERT_ID();
INSERT INTO locations (name,description,active,is_apartment) VALUES ('Phòng quản lý C1','Dữ liệu mở rộng V15 · Khu vực dùng chung tòa C',TRUE,FALSE);
SET @v15_location_17 = LAST_INSERT_ID();
INSERT INTO locations (name,description,active,is_apartment) VALUES ('Sảnh đón khách C2','Dữ liệu mở rộng V15 · Khu vực dùng chung tòa C',TRUE,FALSE);
SET @v15_location_18 = LAST_INSERT_ID();
INSERT INTO locations (name,description,active,is_apartment) VALUES ('Phòng sinh hoạt cộng đồng C2','Dữ liệu mở rộng V15 · Khu vực dùng chung tòa C',TRUE,FALSE);
SET @v15_location_19 = LAST_INSERT_ID();
INSERT INTO locations (name,description,active,is_apartment) VALUES ('Phòng kỹ thuật điện C2','Dữ liệu mở rộng V15 · Khu vực dùng chung tòa C',TRUE,FALSE);
SET @v15_location_20 = LAST_INSERT_ID();
INSERT INTO locations (name,description,active,is_apartment) VALUES ('Phòng bơm nước C2','Dữ liệu mở rộng V15 · Khu vực dùng chung tòa C',TRUE,FALSE);
SET @v15_location_21 = LAST_INSERT_ID();
INSERT INTO locations (name,description,active,is_apartment) VALUES ('Hành lang C2','Dữ liệu mở rộng V15 · Khu vực dùng chung tòa C',TRUE,FALSE);
SET @v15_location_22 = LAST_INSERT_ID();
INSERT INTO locations (name,description,active,is_apartment) VALUES ('Khu thang máy C2','Dữ liệu mở rộng V15 · Khu vực dùng chung tòa C',TRUE,FALSE);
SET @v15_location_23 = LAST_INSERT_ID();
INSERT INTO locations (name,description,active,is_apartment) VALUES ('Phòng bảo vệ C2','Dữ liệu mở rộng V15 · Khu vực dùng chung tòa C',TRUE,FALSE);
SET @v15_location_24 = LAST_INSERT_ID();
INSERT INTO locations (name,description,active,is_apartment) VALUES ('Khu để xe C2','Dữ liệu mở rộng V15 · Khu vực dùng chung tòa C',TRUE,FALSE);
SET @v15_location_25 = LAST_INSERT_ID();
INSERT INTO locations (name,description,active,is_apartment) VALUES ('Phòng xử lý nước C2','Dữ liệu mở rộng V15 · Khu vực dùng chung tòa C',TRUE,FALSE);
SET @v15_location_26 = LAST_INSERT_ID();
INSERT INTO locations (name,description,active,is_apartment) VALUES ('Kho vật tư C2','Dữ liệu mở rộng V15 · Khu vực dùng chung tòa C',TRUE,FALSE);
SET @v15_location_27 = LAST_INSERT_ID();
INSERT INTO locations (name,description,active,is_apartment) VALUES ('Phòng quản lý C2','Dữ liệu mở rộng V15 · Khu vực dùng chung tòa C',TRUE,FALSE);
SET @v15_location_28 = LAST_INSERT_ID();
INSERT INTO locations (name,description,active,is_apartment) VALUES ('Sảnh đón khách C3','Dữ liệu mở rộng V15 · Khu vực dùng chung tòa C',TRUE,FALSE);
SET @v15_location_29 = LAST_INSERT_ID();
INSERT INTO locations (name,description,active,is_apartment) VALUES ('Phòng sinh hoạt cộng đồng C3','Dữ liệu mở rộng V15 · Khu vực dùng chung tòa C',TRUE,FALSE);
SET @v15_location_30 = LAST_INSERT_ID();
INSERT INTO locations (name,description,active,is_apartment) VALUES ('Phòng kỹ thuật điện C3','Dữ liệu mở rộng V15 · Khu vực dùng chung tòa C',TRUE,FALSE);
SET @v15_location_31 = LAST_INSERT_ID();
INSERT INTO locations (name,description,active,is_apartment) VALUES ('Phòng bơm nước C3','Dữ liệu mở rộng V15 · Khu vực dùng chung tòa C',TRUE,FALSE);
SET @v15_location_32 = LAST_INSERT_ID();
INSERT INTO locations (name,description,active,is_apartment) VALUES ('Hành lang C3','Dữ liệu mở rộng V15 · Khu vực dùng chung tòa C',TRUE,FALSE);
SET @v15_location_33 = LAST_INSERT_ID();
INSERT INTO locations (name,description,active,is_apartment) VALUES ('Khu thang máy C3','Dữ liệu mở rộng V15 · Khu vực dùng chung tòa C',TRUE,FALSE);
SET @v15_location_34 = LAST_INSERT_ID();
INSERT INTO locations (name,description,active,is_apartment) VALUES ('Phòng bảo vệ C3','Dữ liệu mở rộng V15 · Khu vực dùng chung tòa C',TRUE,FALSE);
SET @v15_location_35 = LAST_INSERT_ID();
INSERT INTO locations (name,description,active,is_apartment) VALUES ('Khu để xe C3','Dữ liệu mở rộng V15 · Khu vực dùng chung tòa C',TRUE,FALSE);
SET @v15_location_36 = LAST_INSERT_ID();
INSERT INTO locations (name,description,active,is_apartment) VALUES ('Phòng xử lý nước C3','Dữ liệu mở rộng V15 · Khu vực dùng chung tòa C',TRUE,FALSE);
SET @v15_location_37 = LAST_INSERT_ID();
INSERT INTO locations (name,description,active,is_apartment) VALUES ('Kho vật tư C3','Dữ liệu mở rộng V15 · Khu vực dùng chung tòa C',TRUE,FALSE);
SET @v15_location_38 = LAST_INSERT_ID();
INSERT INTO locations (name,description,active,is_apartment) VALUES ('Phòng quản lý C3','Dữ liệu mở rộng V15 · Khu vực dùng chung tòa C',TRUE,FALSE);
SET @v15_location_39 = LAST_INSERT_ID();
INSERT INTO locations (name,description,active,is_apartment) VALUES ('Sảnh đón khách C4','Dữ liệu mở rộng V15 · Khu vực dùng chung tòa C',TRUE,FALSE);
SET @v15_location_40 = LAST_INSERT_ID();
INSERT INTO locations (name,description,active,is_apartment) VALUES ('Phòng sinh hoạt cộng đồng C4','Dữ liệu mở rộng V15 · Khu vực dùng chung tòa C',TRUE,FALSE);
SET @v15_location_41 = LAST_INSERT_ID();
INSERT INTO locations (name,description,active,is_apartment) VALUES ('Phòng kỹ thuật điện C4','Dữ liệu mở rộng V15 · Khu vực dùng chung tòa C',TRUE,FALSE);
SET @v15_location_42 = LAST_INSERT_ID();
INSERT INTO locations (name,description,active,is_apartment) VALUES ('Phòng bơm nước C4','Dữ liệu mở rộng V15 · Khu vực dùng chung tòa C',TRUE,FALSE);
SET @v15_location_43 = LAST_INSERT_ID();
INSERT INTO locations (name,description,active,is_apartment) VALUES ('Hành lang C4','Dữ liệu mở rộng V15 · Khu vực dùng chung tòa C',TRUE,FALSE);
SET @v15_location_44 = LAST_INSERT_ID();
INSERT INTO locations (name,description,active,is_apartment) VALUES ('Khu thang máy C4','Dữ liệu mở rộng V15 · Khu vực dùng chung tòa C',TRUE,FALSE);
SET @v15_location_45 = LAST_INSERT_ID();
INSERT INTO locations (name,description,active,is_apartment) VALUES ('Phòng bảo vệ C4','Dữ liệu mở rộng V15 · Khu vực dùng chung tòa C',TRUE,FALSE);
SET @v15_location_46 = LAST_INSERT_ID();
INSERT INTO locations (name,description,active,is_apartment) VALUES ('Khu để xe C4','Dữ liệu mở rộng V15 · Khu vực dùng chung tòa C',TRUE,FALSE);
SET @v15_location_47 = LAST_INSERT_ID();
INSERT INTO locations (name,description,active,is_apartment) VALUES ('Phòng xử lý nước C4','Dữ liệu mở rộng V15 · Khu vực dùng chung tòa C',TRUE,FALSE);
SET @v15_location_48 = LAST_INSERT_ID();
INSERT INTO locations (name,description,active,is_apartment) VALUES ('Kho vật tư C4','Dữ liệu mở rộng V15 · Khu vực dùng chung tòa C',TRUE,FALSE);
SET @v15_location_49 = LAST_INSERT_ID();
INSERT INTO locations (name,description,active,is_apartment) VALUES ('Phòng quản lý C4','Dữ liệu mở rộng V15 · Khu vực dùng chung tòa C',TRUE,FALSE);
SET @v15_location_50 = LAST_INSERT_ID();

INSERT INTO `user` (user_name,password,email,phone,full_name,role_id,active,available,created_at,updated_at,token_version,apartment_id) VALUES ('demo15_resident01','$2a$12$oCmt2NexXzyqJea4aVP4g.Q0ihDKrnOrueMbAy2IzUzUapzAKjc3C','demo15_resident01@example.com',NULL,'Nguyễn Minh An',1,TRUE,FALSE,DATE_SUB(@v15_now,INTERVAL 60 DAY),DATE_SUB(@v15_now,INTERVAL 60 DAY),0,@v15_location_1);
SET @v15_resident_1 = LAST_INSERT_ID();
INSERT INTO `user` (user_name,password,email,phone,full_name,role_id,active,available,created_at,updated_at,token_version,apartment_id) VALUES ('demo15_resident02','$2a$12$oCmt2NexXzyqJea4aVP4g.Q0ihDKrnOrueMbAy2IzUzUapzAKjc3C','demo15_resident02@example.com',NULL,'Trần Hoàng Bình',1,TRUE,FALSE,DATE_SUB(@v15_now,INTERVAL 60 DAY),DATE_SUB(@v15_now,INTERVAL 60 DAY),0,@v15_location_2);
SET @v15_resident_2 = LAST_INSERT_ID();
INSERT INTO `user` (user_name,password,email,phone,full_name,role_id,active,available,created_at,updated_at,token_version,apartment_id) VALUES ('demo15_resident03','$2a$12$oCmt2NexXzyqJea4aVP4g.Q0ihDKrnOrueMbAy2IzUzUapzAKjc3C','demo15_resident03@example.com',NULL,'Lê Ngọc Châu',1,TRUE,FALSE,DATE_SUB(@v15_now,INTERVAL 60 DAY),DATE_SUB(@v15_now,INTERVAL 60 DAY),0,@v15_location_3);
SET @v15_resident_3 = LAST_INSERT_ID();
INSERT INTO `user` (user_name,password,email,phone,full_name,role_id,active,available,created_at,updated_at,token_version,apartment_id) VALUES ('demo15_resident04','$2a$12$oCmt2NexXzyqJea4aVP4g.Q0ihDKrnOrueMbAy2IzUzUapzAKjc3C','demo15_resident04@example.com',NULL,'Phạm Thùy Dung',1,TRUE,FALSE,DATE_SUB(@v15_now,INTERVAL 60 DAY),DATE_SUB(@v15_now,INTERVAL 60 DAY),0,@v15_location_4);
SET @v15_resident_4 = LAST_INSERT_ID();
INSERT INTO `user` (user_name,password,email,phone,full_name,role_id,active,available,created_at,updated_at,token_version,apartment_id) VALUES ('demo15_resident05','$2a$12$oCmt2NexXzyqJea4aVP4g.Q0ihDKrnOrueMbAy2IzUzUapzAKjc3C','demo15_resident05@example.com',NULL,'Hoàng Quốc Huy',1,TRUE,FALSE,DATE_SUB(@v15_now,INTERVAL 60 DAY),DATE_SUB(@v15_now,INTERVAL 60 DAY),0,@v15_location_5);
SET @v15_resident_5 = LAST_INSERT_ID();
INSERT INTO `user` (user_name,password,email,phone,full_name,role_id,active,available,created_at,updated_at,token_version,apartment_id) VALUES ('demo15_resident06','$2a$12$oCmt2NexXzyqJea4aVP4g.Q0ihDKrnOrueMbAy2IzUzUapzAKjc3C','demo15_resident06@example.com',NULL,'Đỗ Thanh Lan',1,TRUE,FALSE,DATE_SUB(@v15_now,INTERVAL 60 DAY),DATE_SUB(@v15_now,INTERVAL 60 DAY),0,@v15_location_6);
SET @v15_resident_6 = LAST_INSERT_ID();
INSERT INTO `user` (user_name,password,email,phone,full_name,role_id,active,available,created_at,updated_at,token_version,apartment_id) VALUES ('demo15_tech01','$2a$12$oCmt2NexXzyqJea4aVP4g.Q0ihDKrnOrueMbAy2IzUzUapzAKjc3C','demo15_tech01@example.com',NULL,'Vũ Anh Tuấn',3,TRUE,TRUE,DATE_SUB(@v15_now,INTERVAL 60 DAY),DATE_SUB(@v15_now,INTERVAL 60 DAY),0,NULL);
SET @v15_tech_1 = LAST_INSERT_ID();
INSERT INTO `user` (user_name,password,email,phone,full_name,role_id,active,available,created_at,updated_at,token_version,apartment_id) VALUES ('demo15_tech02','$2a$12$oCmt2NexXzyqJea4aVP4g.Q0ihDKrnOrueMbAy2IzUzUapzAKjc3C','demo15_tech02@example.com',NULL,'Bùi Đức Long',3,TRUE,TRUE,DATE_SUB(@v15_now,INTERVAL 60 DAY),DATE_SUB(@v15_now,INTERVAL 60 DAY),0,NULL);
SET @v15_tech_2 = LAST_INSERT_ID();
INSERT INTO `user` (user_name,password,email,phone,full_name,role_id,active,available,created_at,updated_at,token_version,apartment_id) VALUES ('demo15_tech03','$2a$12$oCmt2NexXzyqJea4aVP4g.Q0ihDKrnOrueMbAy2IzUzUapzAKjc3C','demo15_tech03@example.com',NULL,'Đặng Văn Phúc',3,TRUE,TRUE,DATE_SUB(@v15_now,INTERVAL 60 DAY),DATE_SUB(@v15_now,INTERVAL 60 DAY),0,NULL);
SET @v15_tech_3 = LAST_INSERT_ID();
INSERT INTO `user` (user_name,password,email,phone,full_name,role_id,active,available,created_at,updated_at,token_version,apartment_id) VALUES ('demo15_tech04','$2a$12$oCmt2NexXzyqJea4aVP4g.Q0ihDKrnOrueMbAy2IzUzUapzAKjc3C','demo15_tech04@example.com',NULL,'Ngô Minh Quân',3,TRUE,TRUE,DATE_SUB(@v15_now,INTERVAL 60 DAY),DATE_SUB(@v15_now,INTERVAL 60 DAY),0,NULL);
SET @v15_tech_4 = LAST_INSERT_ID();

-- 01: Tủ lạnh ngăn đá trên / CREATED
INSERT INTO equipment_categories (name,description,active) VALUES ('Tủ lạnh ngăn đá trên','V15 · Quản lý kiểm tra, sửa chữa và bảo trì tủ lạnh ngăn đá trên',TRUE);
SET @v15_category_1 = LAST_INSERT_ID();
INSERT INTO technician_specializations (technician_id,category_id) VALUES (@v15_tech_1,@v15_category_1);
INSERT INTO equipment (code,name,description,location,technician_id,category_id,created_at,updated_at,status,location_id,owner_id) SELECT 'V15-DEMO-001','Tủ lạnh Panasonic Inverter','Thiết bị căn hộ · Tủ lạnh ngăn đá trên',name,@v15_tech_1,@v15_category_1,DATE_SUB(@v15_now,INTERVAL 60 DAY),@v15_now,'ACTIVE',id,@v15_resident_1 FROM locations WHERE id=@v15_location_1;
SET @v15_equipment_1 = LAST_INSERT_ID();
SET @v15_due_1 = TIMESTAMP(DATE_ADD(@v15_today,INTERVAL 7 DAY),'02:00:00');
INSERT INTO maintenance_schedules (equipment_id,created_by,preferred_technician_id,name,description,interval_value,interval_unit,next_due_at,anchor_due_at,occurrence_index,status,created_at,updated_at,version) VALUES (@v15_equipment_1,@v15_admin,@v15_tech_1,'Bảo trì định kỳ · V15-DEMO-001','Bảo trì 6 tháng/lần: vệ sinh dàn tản nhiệt, kiểm tra cảm biến.',6,'MONTH',@v15_due_1,@v15_due_1,0,'ACTIVE',DATE_SUB(@v15_now,INTERVAL 60 DAY),@v15_now,0);
INSERT INTO maintenance_requests (equipment_id,requester_id,technician_id,request_type,title,description,status,actual_cause,resolution,accepted_at,started_at,resolved_at,completed_at,created_at,updated_at,work_date,version) VALUES (@v15_equipment_1,@v15_resident_1,NULL,'CORRECTIVE','Ngăn mát không đạt nhiệt độ · V15-DEMO-001','Tủ lạnh Panasonic Inverter tại căn hộ có hiện tượng: ngăn mát không đạt nhiệt độ. Nhờ kiểm tra và hỗ trợ xử lý.','CREATED',NULL,NULL,NULL,NULL,NULL,NULL,DATE_SUB(@v15_now,INTERVAL 8 HOUR),DATE_SUB(@v15_now,INTERVAL 8 HOUR),NULL,0);
SET @v15_request_1 = LAST_INSERT_ID();
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_1,@v15_resident_1,NULL,'CREATED','V15 · CREATED',NULL,NULL,DATE_SUB(@v15_now,INTERVAL 8 HOUR));

-- 02: Tủ lạnh side by side / CREATED
INSERT INTO equipment_categories (name,description,active) VALUES ('Tủ lạnh side by side','V15 · Quản lý kiểm tra, sửa chữa và bảo trì tủ lạnh side by side',TRUE);
SET @v15_category_2 = LAST_INSERT_ID();
INSERT INTO technician_specializations (technician_id,category_id) VALUES (@v15_tech_2,@v15_category_2);
INSERT INTO equipment (code,name,description,location,technician_id,category_id,created_at,updated_at,status,location_id,owner_id) SELECT 'V15-DEMO-002','Tủ lạnh LG Side by Side','Thiết bị căn hộ · Tủ lạnh side by side',name,@v15_tech_2,@v15_category_2,DATE_SUB(@v15_now,INTERVAL 60 DAY),@v15_now,'ACTIVE',id,@v15_resident_2 FROM locations WHERE id=@v15_location_2;
SET @v15_equipment_2 = LAST_INSERT_ID();
SET @v15_due_2 = TIMESTAMP(DATE_ADD(@v15_today,INTERVAL 8 DAY),'02:00:00');
INSERT INTO maintenance_schedules (equipment_id,created_by,preferred_technician_id,name,description,interval_value,interval_unit,next_due_at,anchor_due_at,occurrence_index,status,created_at,updated_at,version) VALUES (@v15_equipment_2,@v15_admin,@v15_tech_2,'Bảo trì định kỳ · V15-DEMO-002','Bảo trì 6 tháng/lần: căn chỉnh gioăng cửa và kiểm tra độ kín.',6,'MONTH',@v15_due_2,@v15_due_2,0,'ACTIVE',DATE_SUB(@v15_now,INTERVAL 60 DAY),@v15_now,0);
INSERT INTO maintenance_requests (equipment_id,requester_id,technician_id,request_type,title,description,status,actual_cause,resolution,accepted_at,started_at,resolved_at,completed_at,created_at,updated_at,work_date,version) VALUES (@v15_equipment_2,@v15_resident_2,NULL,'CORRECTIVE','Cửa tủ đóng không kín · V15-DEMO-002','Tủ lạnh LG Side by Side tại căn hộ có hiện tượng: cửa tủ đóng không kín. Nhờ kiểm tra và hỗ trợ xử lý.','CREATED',NULL,NULL,NULL,NULL,NULL,NULL,DATE_SUB(@v15_now,INTERVAL 8 HOUR),DATE_SUB(@v15_now,INTERVAL 8 HOUR),NULL,0);
SET @v15_request_2 = LAST_INSERT_ID();
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_2,@v15_resident_2,NULL,'CREATED','V15 · CREATED',NULL,NULL,DATE_SUB(@v15_now,INTERVAL 8 HOUR));

-- 03: Tủ đông đứng / CREATED
INSERT INTO equipment_categories (name,description,active) VALUES ('Tủ đông đứng','V15 · Quản lý kiểm tra, sửa chữa và bảo trì tủ đông đứng',TRUE);
SET @v15_category_3 = LAST_INSERT_ID();
INSERT INTO technician_specializations (technician_id,category_id) VALUES (@v15_tech_3,@v15_category_3);
INSERT INTO equipment (code,name,description,location,technician_id,category_id,created_at,updated_at,status,location_id,owner_id) SELECT 'V15-DEMO-003','Tủ đông Sanaky','Thiết bị căn hộ · Tủ đông đứng',name,@v15_tech_3,@v15_category_3,DATE_SUB(@v15_now,INTERVAL 60 DAY),@v15_now,'ACTIVE',id,@v15_resident_3 FROM locations WHERE id=@v15_location_3;
SET @v15_equipment_3 = LAST_INSERT_ID();
SET @v15_due_3 = TIMESTAMP(DATE_ADD(@v15_today,INTERVAL 9 DAY),'02:00:00');
INSERT INTO maintenance_schedules (equipment_id,created_by,preferred_technician_id,name,description,interval_value,interval_unit,next_due_at,anchor_due_at,occurrence_index,status,created_at,updated_at,version) VALUES (@v15_equipment_3,@v15_admin,@v15_tech_3,'Bảo trì định kỳ · V15-DEMO-003','Bảo trì 6 tháng/lần: thông thoáng cửa gió và xả tuyết.',6,'MONTH',@v15_due_3,@v15_due_3,0,'ACTIVE',DATE_SUB(@v15_now,INTERVAL 60 DAY),@v15_now,0);
INSERT INTO maintenance_requests (equipment_id,requester_id,technician_id,request_type,title,description,status,actual_cause,resolution,accepted_at,started_at,resolved_at,completed_at,created_at,updated_at,work_date,version) VALUES (@v15_equipment_3,@v15_resident_3,NULL,'CORRECTIVE','Tủ đóng tuyết nhiều · V15-DEMO-003','Tủ đông Sanaky tại căn hộ có hiện tượng: tủ đóng tuyết nhiều. Nhờ kiểm tra và hỗ trợ xử lý.','CREATED',NULL,NULL,NULL,NULL,NULL,NULL,DATE_SUB(@v15_now,INTERVAL 8 HOUR),DATE_SUB(@v15_now,INTERVAL 8 HOUR),NULL,0);
SET @v15_request_3 = LAST_INSERT_ID();
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_3,@v15_resident_3,NULL,'CREATED','V15 · CREATED',NULL,NULL,DATE_SUB(@v15_now,INTERVAL 8 HOUR));

-- 04: Tủ mát mini / CREATED
INSERT INTO equipment_categories (name,description,active) VALUES ('Tủ mát mini','V15 · Quản lý kiểm tra, sửa chữa và bảo trì tủ mát mini',TRUE);
SET @v15_category_4 = LAST_INSERT_ID();
INSERT INTO technician_specializations (technician_id,category_id) VALUES (@v15_tech_4,@v15_category_4);
INSERT INTO equipment (code,name,description,location,technician_id,category_id,created_at,updated_at,status,location_id,owner_id) SELECT 'V15-DEMO-004','Tủ mát Aqua','Thiết bị căn hộ · Tủ mát mini',name,@v15_tech_4,@v15_category_4,DATE_SUB(@v15_now,INTERVAL 60 DAY),@v15_now,'ACTIVE',id,@v15_resident_4 FROM locations WHERE id=@v15_location_4;
SET @v15_equipment_4 = LAST_INSERT_ID();
SET @v15_due_4 = TIMESTAMP(DATE_ADD(@v15_today,INTERVAL 10 DAY),'02:00:00');
INSERT INTO maintenance_schedules (equipment_id,created_by,preferred_technician_id,name,description,interval_value,interval_unit,next_due_at,anchor_due_at,occurrence_index,status,created_at,updated_at,version) VALUES (@v15_equipment_4,@v15_admin,@v15_tech_4,'Bảo trì định kỳ · V15-DEMO-004','Bảo trì 6 tháng/lần: cân chỉnh chân đế và siết vít.',6,'MONTH',@v15_due_4,@v15_due_4,0,'ACTIVE',DATE_SUB(@v15_now,INTERVAL 60 DAY),@v15_now,0);
INSERT INTO maintenance_requests (equipment_id,requester_id,technician_id,request_type,title,description,status,actual_cause,resolution,accepted_at,started_at,resolved_at,completed_at,created_at,updated_at,work_date,version) VALUES (@v15_equipment_4,@v15_resident_4,NULL,'CORRECTIVE','Tủ phát tiếng rung · V15-DEMO-004','Tủ mát Aqua tại căn hộ có hiện tượng: tủ phát tiếng rung. Nhờ kiểm tra và hỗ trợ xử lý.','CREATED',NULL,NULL,NULL,NULL,NULL,NULL,DATE_SUB(@v15_now,INTERVAL 8 HOUR),DATE_SUB(@v15_now,INTERVAL 8 HOUR),NULL,0);
SET @v15_request_4 = LAST_INSERT_ID();
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_4,@v15_resident_4,NULL,'CREATED','V15 · CREATED',NULL,NULL,DATE_SUB(@v15_now,INTERVAL 8 HOUR));

-- 05: Bếp từ đơn / CREATED
INSERT INTO equipment_categories (name,description,active) VALUES ('Bếp từ đơn','V15 · Quản lý kiểm tra, sửa chữa và bảo trì bếp từ đơn',TRUE);
SET @v15_category_5 = LAST_INSERT_ID();
INSERT INTO technician_specializations (technician_id,category_id) VALUES (@v15_tech_1,@v15_category_5);
INSERT INTO equipment (code,name,description,location,technician_id,category_id,created_at,updated_at,status,location_id,owner_id) SELECT 'V15-DEMO-005','Bếp từ Philips','Thiết bị căn hộ · Bếp từ đơn',name,@v15_tech_1,@v15_category_5,DATE_SUB(@v15_now,INTERVAL 60 DAY),@v15_now,'ACTIVE',id,@v15_resident_5 FROM locations WHERE id=@v15_location_5;
SET @v15_equipment_5 = LAST_INSERT_ID();
SET @v15_due_5 = TIMESTAMP(DATE_ADD(@v15_today,INTERVAL 11 DAY),'02:00:00');
INSERT INTO maintenance_schedules (equipment_id,created_by,preferred_technician_id,name,description,interval_value,interval_unit,next_due_at,anchor_due_at,occurrence_index,status,created_at,updated_at,version) VALUES (@v15_equipment_5,@v15_admin,@v15_tech_1,'Bảo trì định kỳ · V15-DEMO-005','Bảo trì 6 tháng/lần: kiểm tra bằng nồi đáy từ đạt chuẩn.',6,'MONTH',@v15_due_5,@v15_due_5,0,'ACTIVE',DATE_SUB(@v15_now,INTERVAL 60 DAY),@v15_now,0);
INSERT INTO maintenance_requests (equipment_id,requester_id,technician_id,request_type,title,description,status,actual_cause,resolution,accepted_at,started_at,resolved_at,completed_at,created_at,updated_at,work_date,version) VALUES (@v15_equipment_5,@v15_resident_5,NULL,'CORRECTIVE','Bếp không nhận nồi · V15-DEMO-005','Bếp từ Philips tại căn hộ có hiện tượng: bếp không nhận nồi. Nhờ kiểm tra và hỗ trợ xử lý.','CREATED',NULL,NULL,NULL,NULL,NULL,NULL,DATE_SUB(@v15_now,INTERVAL 8 HOUR),DATE_SUB(@v15_now,INTERVAL 8 HOUR),NULL,0);
SET @v15_request_5 = LAST_INSERT_ID();
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_5,@v15_resident_5,NULL,'CREATED','V15 · CREATED',NULL,NULL,DATE_SUB(@v15_now,INTERVAL 8 HOUR));

-- 06: Bếp từ đôi / PENDING
INSERT INTO equipment_categories (name,description,active) VALUES ('Bếp từ đôi','V15 · Quản lý kiểm tra, sửa chữa và bảo trì bếp từ đôi',TRUE);
SET @v15_category_6 = LAST_INSERT_ID();
INSERT INTO technician_specializations (technician_id,category_id) VALUES (@v15_tech_2,@v15_category_6);
INSERT INTO equipment (code,name,description,location,technician_id,category_id,created_at,updated_at,status,location_id,owner_id) SELECT 'V15-DEMO-006','Bếp từ Bosch','Thiết bị căn hộ · Bếp từ đôi',name,@v15_tech_2,@v15_category_6,DATE_SUB(@v15_now,INTERVAL 60 DAY),@v15_now,'ACTIVE',id,@v15_resident_6 FROM locations WHERE id=@v15_location_6;
SET @v15_equipment_6 = LAST_INSERT_ID();
SET @v15_due_6 = TIMESTAMP(DATE_ADD(@v15_today,INTERVAL 12 DAY),'02:00:00');
INSERT INTO maintenance_schedules (equipment_id,created_by,preferred_technician_id,name,description,interval_value,interval_unit,next_due_at,anchor_due_at,occurrence_index,status,created_at,updated_at,version) VALUES (@v15_equipment_6,@v15_admin,@v15_tech_2,'Bảo trì định kỳ · V15-DEMO-006','Bảo trì 6 tháng/lần: vệ sinh khe tản nhiệt và kiểm tra quạt.',6,'MONTH',@v15_due_6,@v15_due_6,0,'ACTIVE',DATE_SUB(@v15_now,INTERVAL 60 DAY),@v15_now,0);
INSERT INTO maintenance_requests (equipment_id,requester_id,technician_id,request_type,title,description,status,actual_cause,resolution,accepted_at,started_at,resolved_at,completed_at,created_at,updated_at,work_date,version) VALUES (@v15_equipment_6,@v15_resident_6,NULL,'CORRECTIVE','Bếp ngắt khi nấu · V15-DEMO-006','Bếp từ Bosch tại căn hộ có hiện tượng: bếp ngắt khi nấu. Nhờ kiểm tra và hỗ trợ xử lý.','PENDING',NULL,NULL,NULL,NULL,NULL,NULL,DATE_SUB(@v15_now,INTERVAL 8 HOUR),DATE_SUB(@v15_now,INTERVAL 7 HOUR),NULL,0);
SET @v15_request_6 = LAST_INSERT_ID();
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_6,@v15_resident_6,NULL,'CREATED','V15 · CREATED',NULL,NULL,DATE_SUB(@v15_now,INTERVAL 8 HOUR));
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_6,@v15_resident_6,'CREATED','PENDING','V15 · PENDING',NULL,NULL,DATE_SUB(@v15_now,INTERVAL 7 HOUR));

-- 07: Bếp hồng ngoại / PENDING
INSERT INTO equipment_categories (name,description,active) VALUES ('Bếp hồng ngoại','V15 · Quản lý kiểm tra, sửa chữa và bảo trì bếp hồng ngoại',TRUE);
SET @v15_category_7 = LAST_INSERT_ID();
INSERT INTO technician_specializations (technician_id,category_id) VALUES (@v15_tech_3,@v15_category_7);
INSERT INTO equipment (code,name,description,location,technician_id,category_id,created_at,updated_at,status,location_id,owner_id) SELECT 'V15-DEMO-007','Bếp hồng ngoại Sunhouse','Thiết bị căn hộ · Bếp hồng ngoại',name,@v15_tech_3,@v15_category_7,DATE_SUB(@v15_now,INTERVAL 60 DAY),@v15_now,'ACTIVE',id,@v15_resident_1 FROM locations WHERE id=@v15_location_1;
SET @v15_equipment_7 = LAST_INSERT_ID();
SET @v15_due_7 = TIMESTAMP(DATE_ADD(@v15_today,INTERVAL 13 DAY),'02:00:00');
INSERT INTO maintenance_schedules (equipment_id,created_by,preferred_technician_id,name,description,interval_value,interval_unit,next_due_at,anchor_due_at,occurrence_index,status,created_at,updated_at,version) VALUES (@v15_equipment_7,@v15_admin,@v15_tech_3,'Bảo trì định kỳ · V15-DEMO-007','Bảo trì 6 tháng/lần: vệ sinh mặt bếp và kiểm tra cảm biến.',6,'MONTH',@v15_due_7,@v15_due_7,0,'ACTIVE',DATE_SUB(@v15_now,INTERVAL 60 DAY),@v15_now,0);
INSERT INTO maintenance_requests (equipment_id,requester_id,technician_id,request_type,title,description,status,actual_cause,resolution,accepted_at,started_at,resolved_at,completed_at,created_at,updated_at,work_date,version) VALUES (@v15_equipment_7,@v15_resident_1,NULL,'CORRECTIVE','Nhiệt tăng không đều · V15-DEMO-007','Bếp hồng ngoại Sunhouse tại căn hộ có hiện tượng: nhiệt tăng không đều. Nhờ kiểm tra và hỗ trợ xử lý.','PENDING',NULL,NULL,NULL,NULL,NULL,NULL,DATE_SUB(@v15_now,INTERVAL 8 HOUR),DATE_SUB(@v15_now,INTERVAL 7 HOUR),NULL,0);
SET @v15_request_7 = LAST_INSERT_ID();
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_7,@v15_resident_1,NULL,'CREATED','V15 · CREATED',NULL,NULL,DATE_SUB(@v15_now,INTERVAL 8 HOUR));
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_7,@v15_resident_1,'CREATED','PENDING','V15 · PENDING',NULL,NULL,DATE_SUB(@v15_now,INTERVAL 7 HOUR));

-- 08: Lò vi sóng cơ / PENDING
INSERT INTO equipment_categories (name,description,active) VALUES ('Lò vi sóng cơ','V15 · Quản lý kiểm tra, sửa chữa và bảo trì lò vi sóng cơ',TRUE);
SET @v15_category_8 = LAST_INSERT_ID();
INSERT INTO technician_specializations (technician_id,category_id) VALUES (@v15_tech_4,@v15_category_8);
INSERT INTO equipment (code,name,description,location,technician_id,category_id,created_at,updated_at,status,location_id,owner_id) SELECT 'V15-DEMO-008','Lò vi sóng Sharp','Thiết bị căn hộ · Lò vi sóng cơ',name,@v15_tech_4,@v15_category_8,DATE_SUB(@v15_now,INTERVAL 60 DAY),@v15_now,'ACTIVE',id,@v15_resident_2 FROM locations WHERE id=@v15_location_2;
SET @v15_equipment_8 = LAST_INSERT_ID();
SET @v15_due_8 = TIMESTAMP(DATE_ADD(@v15_today,INTERVAL 14 DAY),'02:00:00');
INSERT INTO maintenance_schedules (equipment_id,created_by,preferred_technician_id,name,description,interval_value,interval_unit,next_due_at,anchor_due_at,occurrence_index,status,created_at,updated_at,version) VALUES (@v15_equipment_8,@v15_admin,@v15_tech_4,'Bảo trì định kỳ · V15-DEMO-008','Bảo trì 6 tháng/lần: lắp lại vòng đỡ và kiểm tra đĩa xoay.',6,'MONTH',@v15_due_8,@v15_due_8,0,'ACTIVE',DATE_SUB(@v15_now,INTERVAL 60 DAY),@v15_now,0);
INSERT INTO maintenance_requests (equipment_id,requester_id,technician_id,request_type,title,description,status,actual_cause,resolution,accepted_at,started_at,resolved_at,completed_at,created_at,updated_at,work_date,version) VALUES (@v15_equipment_8,@v15_resident_2,NULL,'CORRECTIVE','Đĩa xoay bị kẹt · V15-DEMO-008','Lò vi sóng Sharp tại căn hộ có hiện tượng: đĩa xoay bị kẹt. Nhờ kiểm tra và hỗ trợ xử lý.','PENDING',NULL,NULL,NULL,NULL,NULL,NULL,DATE_SUB(@v15_now,INTERVAL 8 HOUR),DATE_SUB(@v15_now,INTERVAL 7 HOUR),NULL,0);
SET @v15_request_8 = LAST_INSERT_ID();
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_8,@v15_resident_2,NULL,'CREATED','V15 · CREATED',NULL,NULL,DATE_SUB(@v15_now,INTERVAL 8 HOUR));
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_8,@v15_resident_2,'CREATED','PENDING','V15 · PENDING',NULL,NULL,DATE_SUB(@v15_now,INTERVAL 7 HOUR));

-- 09: Lò nướng điện / PENDING
INSERT INTO equipment_categories (name,description,active) VALUES ('Lò nướng điện','V15 · Quản lý kiểm tra, sửa chữa và bảo trì lò nướng điện',TRUE);
SET @v15_category_9 = LAST_INSERT_ID();
INSERT INTO technician_specializations (technician_id,category_id) VALUES (@v15_tech_1,@v15_category_9);
INSERT INTO equipment (code,name,description,location,technician_id,category_id,created_at,updated_at,status,location_id,owner_id) SELECT 'V15-DEMO-009','Lò nướng Electrolux','Thiết bị căn hộ · Lò nướng điện',name,@v15_tech_1,@v15_category_9,DATE_SUB(@v15_now,INTERVAL 60 DAY),@v15_now,'ACTIVE',id,@v15_resident_3 FROM locations WHERE id=@v15_location_3;
SET @v15_equipment_9 = LAST_INSERT_ID();
SET @v15_due_9 = TIMESTAMP(DATE_ADD(@v15_today,INTERVAL 15 DAY),'02:00:00');
INSERT INTO maintenance_schedules (equipment_id,created_by,preferred_technician_id,name,description,interval_value,interval_unit,next_due_at,anchor_due_at,occurrence_index,status,created_at,updated_at,version) VALUES (@v15_equipment_9,@v15_admin,@v15_tech_1,'Bảo trì định kỳ · V15-DEMO-009','Bảo trì 6 tháng/lần: làm sạch cảm biến và hiệu chỉnh nhiệt.',6,'MONTH',@v15_due_9,@v15_due_9,0,'ACTIVE',DATE_SUB(@v15_now,INTERVAL 60 DAY),@v15_now,0);
INSERT INTO maintenance_requests (equipment_id,requester_id,technician_id,request_type,title,description,status,actual_cause,resolution,accepted_at,started_at,resolved_at,completed_at,created_at,updated_at,work_date,version) VALUES (@v15_equipment_9,@v15_resident_3,NULL,'CORRECTIVE','Nhiệt độ chưa ổn định · V15-DEMO-009','Lò nướng Electrolux tại căn hộ có hiện tượng: nhiệt độ chưa ổn định. Nhờ kiểm tra và hỗ trợ xử lý.','PENDING',NULL,NULL,NULL,NULL,NULL,NULL,DATE_SUB(@v15_now,INTERVAL 8 HOUR),DATE_SUB(@v15_now,INTERVAL 7 HOUR),NULL,0);
SET @v15_request_9 = LAST_INSERT_ID();
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_9,@v15_resident_3,NULL,'CREATED','V15 · CREATED',NULL,NULL,DATE_SUB(@v15_now,INTERVAL 8 HOUR));
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_9,@v15_resident_3,'CREATED','PENDING','V15 · PENDING',NULL,NULL,DATE_SUB(@v15_now,INTERVAL 7 HOUR));

-- 10: Máy hút mùi / PENDING
INSERT INTO equipment_categories (name,description,active) VALUES ('Máy hút mùi','V15 · Quản lý kiểm tra, sửa chữa và bảo trì máy hút mùi',TRUE);
SET @v15_category_10 = LAST_INSERT_ID();
INSERT INTO technician_specializations (technician_id,category_id) VALUES (@v15_tech_2,@v15_category_10);
INSERT INTO equipment (code,name,description,location,technician_id,category_id,created_at,updated_at,status,location_id,owner_id) SELECT 'V15-DEMO-010','Máy hút mùi Hafele','Thiết bị căn hộ · Máy hút mùi',name,@v15_tech_2,@v15_category_10,DATE_SUB(@v15_now,INTERVAL 60 DAY),@v15_now,'ACTIVE',id,@v15_resident_4 FROM locations WHERE id=@v15_location_4;
SET @v15_equipment_10 = LAST_INSERT_ID();
SET @v15_due_10 = TIMESTAMP(DATE_ADD(@v15_today,INTERVAL 16 DAY),'02:00:00');
INSERT INTO maintenance_schedules (equipment_id,created_by,preferred_technician_id,name,description,interval_value,interval_unit,next_due_at,anchor_due_at,occurrence_index,status,created_at,updated_at,version) VALUES (@v15_equipment_10,@v15_admin,@v15_tech_2,'Bảo trì định kỳ · V15-DEMO-010','Bảo trì 6 tháng/lần: vệ sinh lưới lọc và đường hút.',6,'MONTH',@v15_due_10,@v15_due_10,0,'ACTIVE',DATE_SUB(@v15_now,INTERVAL 60 DAY),@v15_now,0);
INSERT INTO maintenance_requests (equipment_id,requester_id,technician_id,request_type,title,description,status,actual_cause,resolution,accepted_at,started_at,resolved_at,completed_at,created_at,updated_at,work_date,version) VALUES (@v15_equipment_10,@v15_resident_4,NULL,'CORRECTIVE','Hút mùi yếu · V15-DEMO-010','Máy hút mùi Hafele tại căn hộ có hiện tượng: hút mùi yếu. Nhờ kiểm tra và hỗ trợ xử lý.','PENDING',NULL,NULL,NULL,NULL,NULL,NULL,DATE_SUB(@v15_now,INTERVAL 8 HOUR),DATE_SUB(@v15_now,INTERVAL 7 HOUR),NULL,0);
SET @v15_request_10 = LAST_INSERT_ID();
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_10,@v15_resident_4,NULL,'CREATED','V15 · CREATED',NULL,NULL,DATE_SUB(@v15_now,INTERVAL 8 HOUR));
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_10,@v15_resident_4,'CREATED','PENDING','V15 · PENDING',NULL,NULL,DATE_SUB(@v15_now,INTERVAL 7 HOUR));

-- 11: Máy rửa bát / ASSIGNED
INSERT INTO equipment_categories (name,description,active) VALUES ('Máy rửa bát','V15 · Quản lý kiểm tra, sửa chữa và bảo trì máy rửa bát',TRUE);
SET @v15_category_11 = LAST_INSERT_ID();
INSERT INTO technician_specializations (technician_id,category_id) VALUES (@v15_tech_3,@v15_category_11);
INSERT INTO equipment (code,name,description,location,technician_id,category_id,created_at,updated_at,status,location_id,owner_id) SELECT 'V15-DEMO-011','Máy rửa bát Bosch','Thiết bị căn hộ · Máy rửa bát',name,@v15_tech_3,@v15_category_11,DATE_SUB(@v15_now,INTERVAL 60 DAY),@v15_now,'ACTIVE',id,@v15_resident_5 FROM locations WHERE id=@v15_location_5;
SET @v15_equipment_11 = LAST_INSERT_ID();
SET @v15_due_11 = TIMESTAMP(DATE_ADD(@v15_today,INTERVAL 17 DAY),'02:00:00');
INSERT INTO maintenance_schedules (equipment_id,created_by,preferred_technician_id,name,description,interval_value,interval_unit,next_due_at,anchor_due_at,occurrence_index,status,created_at,updated_at,version) VALUES (@v15_equipment_11,@v15_admin,@v15_tech_3,'Bảo trì định kỳ · V15-DEMO-011','Bảo trì 6 tháng/lần: vệ sinh bộ lọc và kiểm tra ống xả.',6,'MONTH',@v15_due_11,@v15_due_11,0,'ACTIVE',DATE_SUB(@v15_now,INTERVAL 60 DAY),@v15_now,0);
INSERT INTO maintenance_requests (equipment_id,requester_id,technician_id,request_type,title,description,status,actual_cause,resolution,accepted_at,started_at,resolved_at,completed_at,created_at,updated_at,work_date,version) VALUES (@v15_equipment_11,@v15_resident_5,@v15_tech_3,'CORRECTIVE','Nước thoát chậm · V15-DEMO-011','Máy rửa bát Bosch tại căn hộ có hiện tượng: nước thoát chậm. Nhờ kiểm tra và hỗ trợ xử lý.','ASSIGNED',NULL,NULL,NULL,NULL,NULL,NULL,DATE_SUB(@v15_now,INTERVAL 8 HOUR),DATE_SUB(@v15_now,INTERVAL 6 HOUR),DATE_ADD(@v15_today,INTERVAL 1 DAY),0);
SET @v15_request_11 = LAST_INSERT_ID();
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_11,@v15_resident_5,NULL,'CREATED','V15 · CREATED',NULL,NULL,DATE_SUB(@v15_now,INTERVAL 8 HOUR));
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_11,@v15_resident_5,'CREATED','PENDING','V15 · PENDING',NULL,NULL,DATE_SUB(@v15_now,INTERVAL 7 HOUR));
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_11,@v15_admin,'PENDING','ASSIGNED','V15 · ASSIGNED',NULL,@v15_tech_3,DATE_SUB(@v15_now,INTERVAL 6 HOUR));

-- 12: Máy lọc nước RO / ASSIGNED
INSERT INTO equipment_categories (name,description,active) VALUES ('Máy lọc nước RO','V15 · Quản lý kiểm tra, sửa chữa và bảo trì máy lọc nước ro',TRUE);
SET @v15_category_12 = LAST_INSERT_ID();
INSERT INTO technician_specializations (technician_id,category_id) VALUES (@v15_tech_4,@v15_category_12);
INSERT INTO equipment (code,name,description,location,technician_id,category_id,created_at,updated_at,status,location_id,owner_id) SELECT 'V15-DEMO-012','Máy lọc nước Karofi','Thiết bị căn hộ · Máy lọc nước RO',name,@v15_tech_4,@v15_category_12,DATE_SUB(@v15_now,INTERVAL 60 DAY),@v15_now,'ACTIVE',id,@v15_resident_6 FROM locations WHERE id=@v15_location_6;
SET @v15_equipment_12 = LAST_INSERT_ID();
SET @v15_due_12 = TIMESTAMP(DATE_ADD(@v15_today,INTERVAL 18 DAY),'02:00:00');
INSERT INTO maintenance_schedules (equipment_id,created_by,preferred_technician_id,name,description,interval_value,interval_unit,next_due_at,anchor_due_at,occurrence_index,status,created_at,updated_at,version) VALUES (@v15_equipment_12,@v15_admin,@v15_tech_4,'Bảo trì định kỳ · V15-DEMO-012','Bảo trì 6 tháng/lần: thay lõi lọc thô và kiểm tra độ kín.',6,'MONTH',@v15_due_12,@v15_due_12,0,'ACTIVE',DATE_SUB(@v15_now,INTERVAL 60 DAY),@v15_now,0);
INSERT INTO maintenance_requests (equipment_id,requester_id,technician_id,request_type,title,description,status,actual_cause,resolution,accepted_at,started_at,resolved_at,completed_at,created_at,updated_at,work_date,version) VALUES (@v15_equipment_12,@v15_resident_6,@v15_tech_4,'CORRECTIVE','Lưu lượng nước giảm · V15-DEMO-012','Máy lọc nước Karofi tại căn hộ có hiện tượng: lưu lượng nước giảm. Nhờ kiểm tra và hỗ trợ xử lý.','ASSIGNED',NULL,NULL,NULL,NULL,NULL,NULL,DATE_SUB(@v15_now,INTERVAL 8 HOUR),DATE_SUB(@v15_now,INTERVAL 6 HOUR),DATE_ADD(@v15_today,INTERVAL 1 DAY),0);
SET @v15_request_12 = LAST_INSERT_ID();
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_12,@v15_resident_6,NULL,'CREATED','V15 · CREATED',NULL,NULL,DATE_SUB(@v15_now,INTERVAL 8 HOUR));
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_12,@v15_resident_6,'CREATED','PENDING','V15 · PENDING',NULL,NULL,DATE_SUB(@v15_now,INTERVAL 7 HOUR));
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_12,@v15_admin,'PENDING','ASSIGNED','V15 · ASSIGNED',NULL,@v15_tech_4,DATE_SUB(@v15_now,INTERVAL 6 HOUR));

-- 13: Máy lọc nước UF / ASSIGNED
INSERT INTO equipment_categories (name,description,active) VALUES ('Máy lọc nước UF','V15 · Quản lý kiểm tra, sửa chữa và bảo trì máy lọc nước uf',TRUE);
SET @v15_category_13 = LAST_INSERT_ID();
INSERT INTO technician_specializations (technician_id,category_id) VALUES (@v15_tech_1,@v15_category_13);
INSERT INTO equipment (code,name,description,location,technician_id,category_id,created_at,updated_at,status,location_id,owner_id) SELECT 'V15-DEMO-013','Máy lọc nước Kangaroo','Thiết bị căn hộ · Máy lọc nước UF',name,@v15_tech_1,@v15_category_13,DATE_SUB(@v15_now,INTERVAL 60 DAY),@v15_now,'ACTIVE',id,@v15_resident_1 FROM locations WHERE id=@v15_location_1;
SET @v15_equipment_13 = LAST_INSERT_ID();
SET @v15_due_13 = TIMESTAMP(DATE_ADD(@v15_today,INTERVAL 19 DAY),'02:00:00');
INSERT INTO maintenance_schedules (equipment_id,created_by,preferred_technician_id,name,description,interval_value,interval_unit,next_due_at,anchor_due_at,occurrence_index,status,created_at,updated_at,version) VALUES (@v15_equipment_13,@v15_admin,@v15_tech_1,'Bảo trì định kỳ · V15-DEMO-013','Bảo trì 6 tháng/lần: vệ sinh và thay lõi lọc phù hợp.',6,'MONTH',@v15_due_13,@v15_due_13,0,'ACTIVE',DATE_SUB(@v15_now,INTERVAL 60 DAY),@v15_now,0);
INSERT INTO maintenance_requests (equipment_id,requester_id,technician_id,request_type,title,description,status,actual_cause,resolution,accepted_at,started_at,resolved_at,completed_at,created_at,updated_at,work_date,version) VALUES (@v15_equipment_13,@v15_resident_1,@v15_tech_1,'CORRECTIVE','Nước ra yếu · V15-DEMO-013','Máy lọc nước Kangaroo tại căn hộ có hiện tượng: nước ra yếu. Nhờ kiểm tra và hỗ trợ xử lý.','ASSIGNED',NULL,NULL,NULL,NULL,NULL,NULL,DATE_SUB(@v15_now,INTERVAL 8 HOUR),DATE_SUB(@v15_now,INTERVAL 6 HOUR),DATE_ADD(@v15_today,INTERVAL 1 DAY),0);
SET @v15_request_13 = LAST_INSERT_ID();
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_13,@v15_resident_1,NULL,'CREATED','V15 · CREATED',NULL,NULL,DATE_SUB(@v15_now,INTERVAL 8 HOUR));
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_13,@v15_resident_1,'CREATED','PENDING','V15 · PENDING',NULL,NULL,DATE_SUB(@v15_now,INTERVAL 7 HOUR));
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_13,@v15_admin,'PENDING','ASSIGNED','V15 · ASSIGNED',NULL,@v15_tech_1,DATE_SUB(@v15_now,INTERVAL 6 HOUR));

-- 14: Cây nước nóng lạnh / ASSIGNED
INSERT INTO equipment_categories (name,description,active) VALUES ('Cây nước nóng lạnh','V15 · Quản lý kiểm tra, sửa chữa và bảo trì cây nước nóng lạnh',TRUE);
SET @v15_category_14 = LAST_INSERT_ID();
INSERT INTO technician_specializations (technician_id,category_id) VALUES (@v15_tech_2,@v15_category_14);
INSERT INTO equipment (code,name,description,location,technician_id,category_id,created_at,updated_at,status,location_id,owner_id) SELECT 'V15-DEMO-014','Cây nước Toshiba','Thiết bị căn hộ · Cây nước nóng lạnh',name,@v15_tech_2,@v15_category_14,DATE_SUB(@v15_now,INTERVAL 60 DAY),@v15_now,'ACTIVE',id,@v15_resident_2 FROM locations WHERE id=@v15_location_2;
SET @v15_equipment_14 = LAST_INSERT_ID();
SET @v15_due_14 = TIMESTAMP(DATE_ADD(@v15_today,INTERVAL 20 DAY),'02:00:00');
INSERT INTO maintenance_schedules (equipment_id,created_by,preferred_technician_id,name,description,interval_value,interval_unit,next_due_at,anchor_due_at,occurrence_index,status,created_at,updated_at,version) VALUES (@v15_equipment_14,@v15_admin,@v15_tech_2,'Bảo trì định kỳ · V15-DEMO-014','Bảo trì 6 tháng/lần: thông thoáng khe gió và kiểm tra nhiệt.',6,'MONTH',@v15_due_14,@v15_due_14,0,'ACTIVE',DATE_SUB(@v15_now,INTERVAL 60 DAY),@v15_now,0);
INSERT INTO maintenance_requests (equipment_id,requester_id,technician_id,request_type,title,description,status,actual_cause,resolution,accepted_at,started_at,resolved_at,completed_at,created_at,updated_at,work_date,version) VALUES (@v15_equipment_14,@v15_resident_2,@v15_tech_2,'CORRECTIVE','Nước lạnh chưa đủ mát · V15-DEMO-014','Cây nước Toshiba tại căn hộ có hiện tượng: nước lạnh chưa đủ mát. Nhờ kiểm tra và hỗ trợ xử lý.','ASSIGNED',NULL,NULL,NULL,NULL,NULL,NULL,DATE_SUB(@v15_now,INTERVAL 8 HOUR),DATE_SUB(@v15_now,INTERVAL 6 HOUR),DATE_ADD(@v15_today,INTERVAL 1 DAY),0);
SET @v15_request_14 = LAST_INSERT_ID();
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_14,@v15_resident_2,NULL,'CREATED','V15 · CREATED',NULL,NULL,DATE_SUB(@v15_now,INTERVAL 8 HOUR));
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_14,@v15_resident_2,'CREATED','PENDING','V15 · PENDING',NULL,NULL,DATE_SUB(@v15_now,INTERVAL 7 HOUR));
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_14,@v15_admin,'PENDING','ASSIGNED','V15 · ASSIGNED',NULL,@v15_tech_2,DATE_SUB(@v15_now,INTERVAL 6 HOUR));

-- 15: Bình đun siêu tốc / ASSIGNED
INSERT INTO equipment_categories (name,description,active) VALUES ('Bình đun siêu tốc','V15 · Quản lý kiểm tra, sửa chữa và bảo trì bình đun siêu tốc',TRUE);
SET @v15_category_15 = LAST_INSERT_ID();
INSERT INTO technician_specializations (technician_id,category_id) VALUES (@v15_tech_3,@v15_category_15);
INSERT INTO equipment (code,name,description,location,technician_id,category_id,created_at,updated_at,status,location_id,owner_id) SELECT 'V15-DEMO-015','Bình đun Philips','Thiết bị căn hộ · Bình đun siêu tốc',name,@v15_tech_3,@v15_category_15,DATE_SUB(@v15_now,INTERVAL 60 DAY),@v15_now,'ACTIVE',id,@v15_resident_3 FROM locations WHERE id=@v15_location_3;
SET @v15_equipment_15 = LAST_INSERT_ID();
SET @v15_due_15 = TIMESTAMP(DATE_ADD(@v15_today,INTERVAL 21 DAY),'02:00:00');
INSERT INTO maintenance_schedules (equipment_id,created_by,preferred_technician_id,name,description,interval_value,interval_unit,next_due_at,anchor_due_at,occurrence_index,status,created_at,updated_at,version) VALUES (@v15_equipment_15,@v15_admin,@v15_tech_3,'Bảo trì định kỳ · V15-DEMO-015','Bảo trì 6 tháng/lần: tẩy cặn và kiểm tra tiếp điểm.',6,'MONTH',@v15_due_15,@v15_due_15,0,'ACTIVE',DATE_SUB(@v15_now,INTERVAL 60 DAY),@v15_now,0);
INSERT INTO maintenance_requests (equipment_id,requester_id,technician_id,request_type,title,description,status,actual_cause,resolution,accepted_at,started_at,resolved_at,completed_at,created_at,updated_at,work_date,version) VALUES (@v15_equipment_15,@v15_resident_3,@v15_tech_3,'CORRECTIVE','Ấm tự ngắt sớm · V15-DEMO-015','Bình đun Philips tại căn hộ có hiện tượng: ấm tự ngắt sớm. Nhờ kiểm tra và hỗ trợ xử lý.','ASSIGNED',NULL,NULL,NULL,NULL,NULL,NULL,DATE_SUB(@v15_now,INTERVAL 8 HOUR),DATE_SUB(@v15_now,INTERVAL 6 HOUR),DATE_ADD(@v15_today,INTERVAL 1 DAY),0);
SET @v15_request_15 = LAST_INSERT_ID();
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_15,@v15_resident_3,NULL,'CREATED','V15 · CREATED',NULL,NULL,DATE_SUB(@v15_now,INTERVAL 8 HOUR));
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_15,@v15_resident_3,'CREATED','PENDING','V15 · PENDING',NULL,NULL,DATE_SUB(@v15_now,INTERVAL 7 HOUR));
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_15,@v15_admin,'PENDING','ASSIGNED','V15 · ASSIGNED',NULL,@v15_tech_3,DATE_SUB(@v15_now,INTERVAL 6 HOUR));

-- 16: Nồi cơm điện tử / ACCEPTED
INSERT INTO equipment_categories (name,description,active) VALUES ('Nồi cơm điện tử','V15 · Quản lý kiểm tra, sửa chữa và bảo trì nồi cơm điện tử',TRUE);
SET @v15_category_16 = LAST_INSERT_ID();
INSERT INTO technician_specializations (technician_id,category_id) VALUES (@v15_tech_4,@v15_category_16);
INSERT INTO equipment (code,name,description,location,technician_id,category_id,created_at,updated_at,status,location_id,owner_id) SELECT 'V15-DEMO-016','Nồi cơm Toshiba','Thiết bị căn hộ · Nồi cơm điện tử',name,@v15_tech_4,@v15_category_16,DATE_SUB(@v15_now,INTERVAL 60 DAY),@v15_now,'ACTIVE',id,@v15_resident_4 FROM locations WHERE id=@v15_location_4;
SET @v15_equipment_16 = LAST_INSERT_ID();
SET @v15_due_16 = TIMESTAMP(DATE_ADD(@v15_today,INTERVAL 22 DAY),'02:00:00');
INSERT INTO maintenance_schedules (equipment_id,created_by,preferred_technician_id,name,description,interval_value,interval_unit,next_due_at,anchor_due_at,occurrence_index,status,created_at,updated_at,version) VALUES (@v15_equipment_16,@v15_admin,@v15_tech_4,'Bảo trì định kỳ · V15-DEMO-016','Bảo trì 6 tháng/lần: vệ sinh mâm nhiệt và kiểm tra cảm biến.',6,'MONTH',@v15_due_16,@v15_due_16,0,'ACTIVE',DATE_SUB(@v15_now,INTERVAL 60 DAY),@v15_now,0);
INSERT INTO maintenance_requests (equipment_id,requester_id,technician_id,request_type,title,description,status,actual_cause,resolution,accepted_at,started_at,resolved_at,completed_at,created_at,updated_at,work_date,version) VALUES (@v15_equipment_16,@v15_resident_4,@v15_tech_4,'CORRECTIVE','Nấu cơm không đều · V15-DEMO-016','Nồi cơm Toshiba tại căn hộ có hiện tượng: nấu cơm không đều. Nhờ kiểm tra và hỗ trợ xử lý.','ACCEPTED',NULL,NULL,DATE_SUB(@v15_now,INTERVAL 5 HOUR),NULL,NULL,NULL,DATE_SUB(@v15_now,INTERVAL 8 HOUR),DATE_SUB(@v15_now,INTERVAL 5 HOUR),DATE_ADD(@v15_today,INTERVAL 2 DAY),0);
SET @v15_request_16 = LAST_INSERT_ID();
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_16,@v15_resident_4,NULL,'CREATED','V15 · CREATED',NULL,NULL,DATE_SUB(@v15_now,INTERVAL 8 HOUR));
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_16,@v15_resident_4,'CREATED','PENDING','V15 · PENDING',NULL,NULL,DATE_SUB(@v15_now,INTERVAL 7 HOUR));
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_16,@v15_admin,'PENDING','ASSIGNED','V15 · ASSIGNED',NULL,@v15_tech_4,DATE_SUB(@v15_now,INTERVAL 6 HOUR));
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_16,@v15_tech_4,'ASSIGNED','ACCEPTED','V15 · ACCEPTED',@v15_tech_4,@v15_tech_4,DATE_SUB(@v15_now,INTERVAL 5 HOUR));

-- 17: Máy giặt cửa trước / ACCEPTED
INSERT INTO equipment_categories (name,description,active) VALUES ('Máy giặt cửa trước','V15 · Quản lý kiểm tra, sửa chữa và bảo trì máy giặt cửa trước',TRUE);
SET @v15_category_17 = LAST_INSERT_ID();
INSERT INTO technician_specializations (technician_id,category_id) VALUES (@v15_tech_1,@v15_category_17);
INSERT INTO equipment (code,name,description,location,technician_id,category_id,created_at,updated_at,status,location_id,owner_id) SELECT 'V15-DEMO-017','Máy giặt LG Inverter','Thiết bị căn hộ · Máy giặt cửa trước',name,@v15_tech_1,@v15_category_17,DATE_SUB(@v15_now,INTERVAL 60 DAY),@v15_now,'ACTIVE',id,@v15_resident_5 FROM locations WHERE id=@v15_location_5;
SET @v15_equipment_17 = LAST_INSERT_ID();
SET @v15_due_17 = TIMESTAMP(DATE_ADD(@v15_today,INTERVAL 23 DAY),'02:00:00');
INSERT INTO maintenance_schedules (equipment_id,created_by,preferred_technician_id,name,description,interval_value,interval_unit,next_due_at,anchor_due_at,occurrence_index,status,created_at,updated_at,version) VALUES (@v15_equipment_17,@v15_admin,@v15_tech_1,'Bảo trì định kỳ · V15-DEMO-017','Bảo trì 6 tháng/lần: cân chỉnh chân máy và chạy thử.',6,'MONTH',@v15_due_17,@v15_due_17,0,'ACTIVE',DATE_SUB(@v15_now,INTERVAL 60 DAY),@v15_now,0);
INSERT INTO maintenance_requests (equipment_id,requester_id,technician_id,request_type,title,description,status,actual_cause,resolution,accepted_at,started_at,resolved_at,completed_at,created_at,updated_at,work_date,version) VALUES (@v15_equipment_17,@v15_resident_5,@v15_tech_1,'CORRECTIVE','Máy rung khi vắt · V15-DEMO-017','Máy giặt LG Inverter tại căn hộ có hiện tượng: máy rung khi vắt. Nhờ kiểm tra và hỗ trợ xử lý.','ACCEPTED',NULL,NULL,DATE_SUB(@v15_now,INTERVAL 5 HOUR),NULL,NULL,NULL,DATE_SUB(@v15_now,INTERVAL 8 HOUR),DATE_SUB(@v15_now,INTERVAL 5 HOUR),DATE_ADD(@v15_today,INTERVAL 2 DAY),0);
SET @v15_request_17 = LAST_INSERT_ID();
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_17,@v15_resident_5,NULL,'CREATED','V15 · CREATED',NULL,NULL,DATE_SUB(@v15_now,INTERVAL 8 HOUR));
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_17,@v15_resident_5,'CREATED','PENDING','V15 · PENDING',NULL,NULL,DATE_SUB(@v15_now,INTERVAL 7 HOUR));
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_17,@v15_admin,'PENDING','ASSIGNED','V15 · ASSIGNED',NULL,@v15_tech_1,DATE_SUB(@v15_now,INTERVAL 6 HOUR));
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_17,@v15_tech_1,'ASSIGNED','ACCEPTED','V15 · ACCEPTED',@v15_tech_1,@v15_tech_1,DATE_SUB(@v15_now,INTERVAL 5 HOUR));

-- 18: Máy giặt cửa trên / ACCEPTED
INSERT INTO equipment_categories (name,description,active) VALUES ('Máy giặt cửa trên','V15 · Quản lý kiểm tra, sửa chữa và bảo trì máy giặt cửa trên',TRUE);
SET @v15_category_18 = LAST_INSERT_ID();
INSERT INTO technician_specializations (technician_id,category_id) VALUES (@v15_tech_2,@v15_category_18);
INSERT INTO equipment (code,name,description,location,technician_id,category_id,created_at,updated_at,status,location_id,owner_id) SELECT 'V15-DEMO-018','Máy giặt Panasonic','Thiết bị căn hộ · Máy giặt cửa trên',name,@v15_tech_2,@v15_category_18,DATE_SUB(@v15_now,INTERVAL 60 DAY),@v15_now,'ACTIVE',id,@v15_resident_6 FROM locations WHERE id=@v15_location_6;
SET @v15_equipment_18 = LAST_INSERT_ID();
SET @v15_due_18 = TIMESTAMP(DATE_ADD(@v15_today,INTERVAL 24 DAY),'02:00:00');
INSERT INTO maintenance_schedules (equipment_id,created_by,preferred_technician_id,name,description,interval_value,interval_unit,next_due_at,anchor_due_at,occurrence_index,status,created_at,updated_at,version) VALUES (@v15_equipment_18,@v15_admin,@v15_tech_2,'Bảo trì định kỳ · V15-DEMO-018','Bảo trì 6 tháng/lần: vệ sinh lưới lọc đầu vào.',6,'MONTH',@v15_due_18,@v15_due_18,0,'ACTIVE',DATE_SUB(@v15_now,INTERVAL 60 DAY),@v15_now,0);
INSERT INTO maintenance_requests (equipment_id,requester_id,technician_id,request_type,title,description,status,actual_cause,resolution,accepted_at,started_at,resolved_at,completed_at,created_at,updated_at,work_date,version) VALUES (@v15_equipment_18,@v15_resident_6,@v15_tech_2,'CORRECTIVE','Máy cấp nước chậm · V15-DEMO-018','Máy giặt Panasonic tại căn hộ có hiện tượng: máy cấp nước chậm. Nhờ kiểm tra và hỗ trợ xử lý.','ACCEPTED',NULL,NULL,DATE_SUB(@v15_now,INTERVAL 5 HOUR),NULL,NULL,NULL,DATE_SUB(@v15_now,INTERVAL 8 HOUR),DATE_SUB(@v15_now,INTERVAL 5 HOUR),DATE_ADD(@v15_today,INTERVAL 2 DAY),0);
SET @v15_request_18 = LAST_INSERT_ID();
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_18,@v15_resident_6,NULL,'CREATED','V15 · CREATED',NULL,NULL,DATE_SUB(@v15_now,INTERVAL 8 HOUR));
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_18,@v15_resident_6,'CREATED','PENDING','V15 · PENDING',NULL,NULL,DATE_SUB(@v15_now,INTERVAL 7 HOUR));
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_18,@v15_admin,'PENDING','ASSIGNED','V15 · ASSIGNED',NULL,@v15_tech_2,DATE_SUB(@v15_now,INTERVAL 6 HOUR));
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_18,@v15_tech_2,'ASSIGNED','ACCEPTED','V15 · ACCEPTED',@v15_tech_2,@v15_tech_2,DATE_SUB(@v15_now,INTERVAL 5 HOUR));

-- 19: Máy sấy quần áo / ACCEPTED
INSERT INTO equipment_categories (name,description,active) VALUES ('Máy sấy quần áo','V15 · Quản lý kiểm tra, sửa chữa và bảo trì máy sấy quần áo',TRUE);
SET @v15_category_19 = LAST_INSERT_ID();
INSERT INTO technician_specializations (technician_id,category_id) VALUES (@v15_tech_3,@v15_category_19);
INSERT INTO equipment (code,name,description,location,technician_id,category_id,created_at,updated_at,status,location_id,owner_id) SELECT 'V15-DEMO-019','Máy sấy Electrolux','Thiết bị căn hộ · Máy sấy quần áo',name,@v15_tech_3,@v15_category_19,DATE_SUB(@v15_now,INTERVAL 60 DAY),@v15_now,'ACTIVE',id,@v15_resident_1 FROM locations WHERE id=@v15_location_1;
SET @v15_equipment_19 = LAST_INSERT_ID();
SET @v15_due_19 = TIMESTAMP(DATE_ADD(@v15_today,INTERVAL 25 DAY),'02:00:00');
INSERT INTO maintenance_schedules (equipment_id,created_by,preferred_technician_id,name,description,interval_value,interval_unit,next_due_at,anchor_due_at,occurrence_index,status,created_at,updated_at,version) VALUES (@v15_equipment_19,@v15_admin,@v15_tech_3,'Bảo trì định kỳ · V15-DEMO-019','Bảo trì 6 tháng/lần: vệ sinh bộ lọc và đường thoát khí.',6,'MONTH',@v15_due_19,@v15_due_19,0,'ACTIVE',DATE_SUB(@v15_now,INTERVAL 60 DAY),@v15_now,0);
INSERT INTO maintenance_requests (equipment_id,requester_id,technician_id,request_type,title,description,status,actual_cause,resolution,accepted_at,started_at,resolved_at,completed_at,created_at,updated_at,work_date,version) VALUES (@v15_equipment_19,@v15_resident_1,@v15_tech_3,'CORRECTIVE','Sấy lâu khô · V15-DEMO-019','Máy sấy Electrolux tại căn hộ có hiện tượng: sấy lâu khô. Nhờ kiểm tra và hỗ trợ xử lý.','ACCEPTED',NULL,NULL,DATE_SUB(@v15_now,INTERVAL 5 HOUR),NULL,NULL,NULL,DATE_SUB(@v15_now,INTERVAL 8 HOUR),DATE_SUB(@v15_now,INTERVAL 5 HOUR),DATE_ADD(@v15_today,INTERVAL 2 DAY),0);
SET @v15_request_19 = LAST_INSERT_ID();
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_19,@v15_resident_1,NULL,'CREATED','V15 · CREATED',NULL,NULL,DATE_SUB(@v15_now,INTERVAL 8 HOUR));
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_19,@v15_resident_1,'CREATED','PENDING','V15 · PENDING',NULL,NULL,DATE_SUB(@v15_now,INTERVAL 7 HOUR));
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_19,@v15_admin,'PENDING','ASSIGNED','V15 · ASSIGNED',NULL,@v15_tech_3,DATE_SUB(@v15_now,INTERVAL 6 HOUR));
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_19,@v15_tech_3,'ASSIGNED','ACCEPTED','V15 · ACCEPTED',@v15_tech_3,@v15_tech_3,DATE_SUB(@v15_now,INTERVAL 5 HOUR));

-- 20: Tủ sấy quần áo / ACCEPTED
INSERT INTO equipment_categories (name,description,active) VALUES ('Tủ sấy quần áo','V15 · Quản lý kiểm tra, sửa chữa và bảo trì tủ sấy quần áo',TRUE);
SET @v15_category_20 = LAST_INSERT_ID();
INSERT INTO technician_specializations (technician_id,category_id) VALUES (@v15_tech_4,@v15_category_20);
INSERT INTO equipment (code,name,description,location,technician_id,category_id,created_at,updated_at,status,location_id,owner_id) SELECT 'V15-DEMO-020','Tủ sấy Sunhouse','Thiết bị căn hộ · Tủ sấy quần áo',name,@v15_tech_4,@v15_category_20,DATE_SUB(@v15_now,INTERVAL 60 DAY),@v15_now,'ACTIVE',id,@v15_resident_2 FROM locations WHERE id=@v15_location_2;
SET @v15_equipment_20 = LAST_INSERT_ID();
SET @v15_due_20 = TIMESTAMP(DATE_ADD(@v15_today,INTERVAL 26 DAY),'02:00:00');
INSERT INTO maintenance_schedules (equipment_id,created_by,preferred_technician_id,name,description,interval_value,interval_unit,next_due_at,anchor_due_at,occurrence_index,status,created_at,updated_at,version) VALUES (@v15_equipment_20,@v15_admin,@v15_tech_4,'Bảo trì định kỳ · V15-DEMO-020','Bảo trì 6 tháng/lần: vệ sinh cửa hút và kiểm tra quạt.',6,'MONTH',@v15_due_20,@v15_due_20,0,'ACTIVE',DATE_SUB(@v15_now,INTERVAL 60 DAY),@v15_now,0);
INSERT INTO maintenance_requests (equipment_id,requester_id,technician_id,request_type,title,description,status,actual_cause,resolution,accepted_at,started_at,resolved_at,completed_at,created_at,updated_at,work_date,version) VALUES (@v15_equipment_20,@v15_resident_2,@v15_tech_4,'CORRECTIVE','Luồng gió sấy yếu · V15-DEMO-020','Tủ sấy Sunhouse tại căn hộ có hiện tượng: luồng gió sấy yếu. Nhờ kiểm tra và hỗ trợ xử lý.','ACCEPTED',NULL,NULL,DATE_SUB(@v15_now,INTERVAL 5 HOUR),NULL,NULL,NULL,DATE_SUB(@v15_now,INTERVAL 8 HOUR),DATE_SUB(@v15_now,INTERVAL 5 HOUR),DATE_ADD(@v15_today,INTERVAL 2 DAY),0);
SET @v15_request_20 = LAST_INSERT_ID();
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_20,@v15_resident_2,NULL,'CREATED','V15 · CREATED',NULL,NULL,DATE_SUB(@v15_now,INTERVAL 8 HOUR));
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_20,@v15_resident_2,'CREATED','PENDING','V15 · PENDING',NULL,NULL,DATE_SUB(@v15_now,INTERVAL 7 HOUR));
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_20,@v15_admin,'PENDING','ASSIGNED','V15 · ASSIGNED',NULL,@v15_tech_4,DATE_SUB(@v15_now,INTERVAL 6 HOUR));
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_20,@v15_tech_4,'ASSIGNED','ACCEPTED','V15 · ACCEPTED',@v15_tech_4,@v15_tech_4,DATE_SUB(@v15_now,INTERVAL 5 HOUR));

-- 21: Điều hòa treo tường / IN_PROGRESS
INSERT INTO equipment_categories (name,description,active) VALUES ('Điều hòa treo tường','V15 · Quản lý kiểm tra, sửa chữa và bảo trì điều hòa treo tường',TRUE);
SET @v15_category_21 = LAST_INSERT_ID();
INSERT INTO technician_specializations (technician_id,category_id) VALUES (@v15_tech_1,@v15_category_21);
INSERT INTO equipment (code,name,description,location,technician_id,category_id,created_at,updated_at,status,location_id,owner_id) SELECT 'V15-DEMO-021','Điều hòa Daikin','Thiết bị căn hộ · Điều hòa treo tường',name,@v15_tech_1,@v15_category_21,DATE_SUB(@v15_now,INTERVAL 60 DAY),@v15_now,'ACTIVE',id,@v15_resident_3 FROM locations WHERE id=@v15_location_3;
SET @v15_equipment_21 = LAST_INSERT_ID();
SET @v15_due_21 = TIMESTAMP(DATE_ADD(@v15_today,INTERVAL 27 DAY),'02:00:00');
INSERT INTO maintenance_schedules (equipment_id,created_by,preferred_technician_id,name,description,interval_value,interval_unit,next_due_at,anchor_due_at,occurrence_index,status,created_at,updated_at,version) VALUES (@v15_equipment_21,@v15_admin,@v15_tech_1,'Bảo trì định kỳ · V15-DEMO-021','Bảo trì 6 tháng/lần: vệ sinh lưới lọc và kiểm tra nhiệt độ.',6,'MONTH',@v15_due_21,@v15_due_21,0,'ACTIVE',DATE_SUB(@v15_now,INTERVAL 60 DAY),@v15_now,0);
INSERT INTO maintenance_requests (equipment_id,requester_id,technician_id,request_type,title,description,status,actual_cause,resolution,accepted_at,started_at,resolved_at,completed_at,created_at,updated_at,work_date,version) VALUES (@v15_equipment_21,@v15_resident_3,@v15_tech_1,'CORRECTIVE','Phòng làm mát chậm · V15-DEMO-021','Điều hòa Daikin tại căn hộ có hiện tượng: phòng làm mát chậm. Nhờ kiểm tra và hỗ trợ xử lý.','IN_PROGRESS',NULL,NULL,DATE_SUB(@v15_now,INTERVAL 5 HOUR),DATE_SUB(@v15_now,INTERVAL 2 HOUR),NULL,NULL,DATE_SUB(@v15_now,INTERVAL 8 HOUR),DATE_SUB(@v15_now,INTERVAL 2 HOUR),DATE(DATE_ADD(DATE_SUB(@v15_now,INTERVAL 2 HOUR),INTERVAL 7 HOUR)),0);
SET @v15_request_21 = LAST_INSERT_ID();
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_21,@v15_resident_3,NULL,'CREATED','V15 · CREATED',NULL,NULL,DATE_SUB(@v15_now,INTERVAL 8 HOUR));
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_21,@v15_resident_3,'CREATED','PENDING','V15 · PENDING',NULL,NULL,DATE_SUB(@v15_now,INTERVAL 7 HOUR));
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_21,@v15_admin,'PENDING','ASSIGNED','V15 · ASSIGNED',NULL,@v15_tech_1,DATE_SUB(@v15_now,INTERVAL 6 HOUR));
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_21,@v15_tech_1,'ASSIGNED','ACCEPTED','V15 · ACCEPTED',@v15_tech_1,@v15_tech_1,DATE_SUB(@v15_now,INTERVAL 5 HOUR));
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_21,@v15_tech_1,'ACCEPTED','IN_PROGRESS','V15 · IN_PROGRESS',@v15_tech_1,@v15_tech_1,DATE_SUB(@v15_now,INTERVAL 2 HOUR));

-- 22: Điều hòa di động / IN_PROGRESS
INSERT INTO equipment_categories (name,description,active) VALUES ('Điều hòa di động','V15 · Quản lý kiểm tra, sửa chữa và bảo trì điều hòa di động',TRUE);
SET @v15_category_22 = LAST_INSERT_ID();
INSERT INTO technician_specializations (technician_id,category_id) VALUES (@v15_tech_2,@v15_category_22);
INSERT INTO equipment (code,name,description,location,technician_id,category_id,created_at,updated_at,status,location_id,owner_id) SELECT 'V15-DEMO-022','Điều hòa Casper','Thiết bị căn hộ · Điều hòa di động',name,@v15_tech_2,@v15_category_22,DATE_SUB(@v15_now,INTERVAL 60 DAY),@v15_now,'ACTIVE',id,@v15_resident_4 FROM locations WHERE id=@v15_location_4;
SET @v15_equipment_22 = LAST_INSERT_ID();
SET @v15_due_22 = TIMESTAMP(DATE_ADD(@v15_today,INTERVAL 28 DAY),'02:00:00');
INSERT INTO maintenance_schedules (equipment_id,created_by,preferred_technician_id,name,description,interval_value,interval_unit,next_due_at,anchor_due_at,occurrence_index,status,created_at,updated_at,version) VALUES (@v15_equipment_22,@v15_admin,@v15_tech_2,'Bảo trì định kỳ · V15-DEMO-022','Bảo trì 6 tháng/lần: lắp lại ống thoát khí và cân chỉnh máy.',6,'MONTH',@v15_due_22,@v15_due_22,0,'ACTIVE',DATE_SUB(@v15_now,INTERVAL 60 DAY),@v15_now,0);
INSERT INTO maintenance_requests (equipment_id,requester_id,technician_id,request_type,title,description,status,actual_cause,resolution,accepted_at,started_at,resolved_at,completed_at,created_at,updated_at,work_date,version) VALUES (@v15_equipment_22,@v15_resident_4,@v15_tech_2,'CORRECTIVE','Có tiếng rung khi chạy · V15-DEMO-022','Điều hòa Casper tại căn hộ có hiện tượng: có tiếng rung khi chạy. Nhờ kiểm tra và hỗ trợ xử lý.','IN_PROGRESS',NULL,NULL,DATE_SUB(@v15_now,INTERVAL 5 HOUR),DATE_SUB(@v15_now,INTERVAL 2 HOUR),NULL,NULL,DATE_SUB(@v15_now,INTERVAL 8 HOUR),DATE_SUB(@v15_now,INTERVAL 2 HOUR),DATE(DATE_ADD(DATE_SUB(@v15_now,INTERVAL 2 HOUR),INTERVAL 7 HOUR)),0);
SET @v15_request_22 = LAST_INSERT_ID();
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_22,@v15_resident_4,NULL,'CREATED','V15 · CREATED',NULL,NULL,DATE_SUB(@v15_now,INTERVAL 8 HOUR));
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_22,@v15_resident_4,'CREATED','PENDING','V15 · PENDING',NULL,NULL,DATE_SUB(@v15_now,INTERVAL 7 HOUR));
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_22,@v15_admin,'PENDING','ASSIGNED','V15 · ASSIGNED',NULL,@v15_tech_2,DATE_SUB(@v15_now,INTERVAL 6 HOUR));
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_22,@v15_tech_2,'ASSIGNED','ACCEPTED','V15 · ACCEPTED',@v15_tech_2,@v15_tech_2,DATE_SUB(@v15_now,INTERVAL 5 HOUR));
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_22,@v15_tech_2,'ACCEPTED','IN_PROGRESS','V15 · IN_PROGRESS',@v15_tech_2,@v15_tech_2,DATE_SUB(@v15_now,INTERVAL 2 HOUR));

-- 23: Quạt trần / IN_PROGRESS
INSERT INTO equipment_categories (name,description,active) VALUES ('Quạt trần','V15 · Quản lý kiểm tra, sửa chữa và bảo trì quạt trần',TRUE);
SET @v15_category_23 = LAST_INSERT_ID();
INSERT INTO technician_specializations (technician_id,category_id) VALUES (@v15_tech_3,@v15_category_23);
INSERT INTO equipment (code,name,description,location,technician_id,category_id,created_at,updated_at,status,location_id,owner_id) SELECT 'V15-DEMO-023','Quạt trần Panasonic','Thiết bị căn hộ · Quạt trần',name,@v15_tech_3,@v15_category_23,DATE_SUB(@v15_now,INTERVAL 60 DAY),@v15_now,'ACTIVE',id,@v15_resident_5 FROM locations WHERE id=@v15_location_5;
SET @v15_equipment_23 = LAST_INSERT_ID();
SET @v15_due_23 = TIMESTAMP(DATE_ADD(@v15_today,INTERVAL 29 DAY),'02:00:00');
INSERT INTO maintenance_schedules (equipment_id,created_by,preferred_technician_id,name,description,interval_value,interval_unit,next_due_at,anchor_due_at,occurrence_index,status,created_at,updated_at,version) VALUES (@v15_equipment_23,@v15_admin,@v15_tech_3,'Bảo trì định kỳ · V15-DEMO-023','Bảo trì 6 tháng/lần: siết vít và kiểm tra cân bằng cánh.',6,'MONTH',@v15_due_23,@v15_due_23,0,'ACTIVE',DATE_SUB(@v15_now,INTERVAL 60 DAY),@v15_now,0);
INSERT INTO maintenance_requests (equipment_id,requester_id,technician_id,request_type,title,description,status,actual_cause,resolution,accepted_at,started_at,resolved_at,completed_at,created_at,updated_at,work_date,version) VALUES (@v15_equipment_23,@v15_resident_5,@v15_tech_3,'CORRECTIVE','Quạt rung nhẹ · V15-DEMO-023','Quạt trần Panasonic tại căn hộ có hiện tượng: quạt rung nhẹ. Nhờ kiểm tra và hỗ trợ xử lý.','IN_PROGRESS',NULL,NULL,DATE_SUB(@v15_now,INTERVAL 5 HOUR),DATE_SUB(@v15_now,INTERVAL 2 HOUR),NULL,NULL,DATE_SUB(@v15_now,INTERVAL 8 HOUR),DATE_SUB(@v15_now,INTERVAL 2 HOUR),DATE(DATE_ADD(DATE_SUB(@v15_now,INTERVAL 2 HOUR),INTERVAL 7 HOUR)),0);
SET @v15_request_23 = LAST_INSERT_ID();
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_23,@v15_resident_5,NULL,'CREATED','V15 · CREATED',NULL,NULL,DATE_SUB(@v15_now,INTERVAL 8 HOUR));
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_23,@v15_resident_5,'CREATED','PENDING','V15 · PENDING',NULL,NULL,DATE_SUB(@v15_now,INTERVAL 7 HOUR));
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_23,@v15_admin,'PENDING','ASSIGNED','V15 · ASSIGNED',NULL,@v15_tech_3,DATE_SUB(@v15_now,INTERVAL 6 HOUR));
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_23,@v15_tech_3,'ASSIGNED','ACCEPTED','V15 · ACCEPTED',@v15_tech_3,@v15_tech_3,DATE_SUB(@v15_now,INTERVAL 5 HOUR));
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_23,@v15_tech_3,'ACCEPTED','IN_PROGRESS','V15 · IN_PROGRESS',@v15_tech_3,@v15_tech_3,DATE_SUB(@v15_now,INTERVAL 2 HOUR));

-- 24: Quạt đứng / IN_PROGRESS
INSERT INTO equipment_categories (name,description,active) VALUES ('Quạt đứng','V15 · Quản lý kiểm tra, sửa chữa và bảo trì quạt đứng',TRUE);
SET @v15_category_24 = LAST_INSERT_ID();
INSERT INTO technician_specializations (technician_id,category_id) VALUES (@v15_tech_4,@v15_category_24);
INSERT INTO equipment (code,name,description,location,technician_id,category_id,created_at,updated_at,status,location_id,owner_id) SELECT 'V15-DEMO-024','Quạt đứng Senko','Thiết bị căn hộ · Quạt đứng',name,@v15_tech_4,@v15_category_24,DATE_SUB(@v15_now,INTERVAL 60 DAY),@v15_now,'ACTIVE',id,@v15_resident_6 FROM locations WHERE id=@v15_location_6;
SET @v15_equipment_24 = LAST_INSERT_ID();
SET @v15_due_24 = TIMESTAMP(DATE_ADD(@v15_today,INTERVAL 30 DAY),'02:00:00');
INSERT INTO maintenance_schedules (equipment_id,created_by,preferred_technician_id,name,description,interval_value,interval_unit,next_due_at,anchor_due_at,occurrence_index,status,created_at,updated_at,version) VALUES (@v15_equipment_24,@v15_admin,@v15_tech_4,'Bảo trì định kỳ · V15-DEMO-024','Bảo trì 6 tháng/lần: vệ sinh lồng và kiểm tra trục quay.',6,'MONTH',@v15_due_24,@v15_due_24,0,'ACTIVE',DATE_SUB(@v15_now,INTERVAL 60 DAY),@v15_now,0);
INSERT INTO maintenance_requests (equipment_id,requester_id,technician_id,request_type,title,description,status,actual_cause,resolution,accepted_at,started_at,resolved_at,completed_at,created_at,updated_at,work_date,version) VALUES (@v15_equipment_24,@v15_resident_6,@v15_tech_4,'CORRECTIVE','Quạt quay chậm · V15-DEMO-024','Quạt đứng Senko tại căn hộ có hiện tượng: quạt quay chậm. Nhờ kiểm tra và hỗ trợ xử lý.','IN_PROGRESS',NULL,NULL,DATE_SUB(@v15_now,INTERVAL 5 HOUR),DATE_SUB(@v15_now,INTERVAL 2 HOUR),NULL,NULL,DATE_SUB(@v15_now,INTERVAL 8 HOUR),DATE_SUB(@v15_now,INTERVAL 2 HOUR),DATE(DATE_ADD(DATE_SUB(@v15_now,INTERVAL 2 HOUR),INTERVAL 7 HOUR)),0);
SET @v15_request_24 = LAST_INSERT_ID();
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_24,@v15_resident_6,NULL,'CREATED','V15 · CREATED',NULL,NULL,DATE_SUB(@v15_now,INTERVAL 8 HOUR));
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_24,@v15_resident_6,'CREATED','PENDING','V15 · PENDING',NULL,NULL,DATE_SUB(@v15_now,INTERVAL 7 HOUR));
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_24,@v15_admin,'PENDING','ASSIGNED','V15 · ASSIGNED',NULL,@v15_tech_4,DATE_SUB(@v15_now,INTERVAL 6 HOUR));
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_24,@v15_tech_4,'ASSIGNED','ACCEPTED','V15 · ACCEPTED',@v15_tech_4,@v15_tech_4,DATE_SUB(@v15_now,INTERVAL 5 HOUR));
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_24,@v15_tech_4,'ACCEPTED','IN_PROGRESS','V15 · IN_PROGRESS',@v15_tech_4,@v15_tech_4,DATE_SUB(@v15_now,INTERVAL 2 HOUR));

-- 25: Quạt thông gió / IN_PROGRESS
INSERT INTO equipment_categories (name,description,active) VALUES ('Quạt thông gió','V15 · Quản lý kiểm tra, sửa chữa và bảo trì quạt thông gió',TRUE);
SET @v15_category_25 = LAST_INSERT_ID();
INSERT INTO technician_specializations (technician_id,category_id) VALUES (@v15_tech_1,@v15_category_25);
INSERT INTO equipment (code,name,description,location,technician_id,category_id,created_at,updated_at,status,location_id,owner_id) SELECT 'V15-DEMO-025','Quạt thông gió Mitsubishi','Thiết bị căn hộ · Quạt thông gió',name,@v15_tech_1,@v15_category_25,DATE_SUB(@v15_now,INTERVAL 60 DAY),@v15_now,'ACTIVE',id,@v15_resident_1 FROM locations WHERE id=@v15_location_1;
SET @v15_equipment_25 = LAST_INSERT_ID();
SET @v15_due_25 = TIMESTAMP(DATE_ADD(@v15_today,INTERVAL 31 DAY),'02:00:00');
INSERT INTO maintenance_schedules (equipment_id,created_by,preferred_technician_id,name,description,interval_value,interval_unit,next_due_at,anchor_due_at,occurrence_index,status,created_at,updated_at,version) VALUES (@v15_equipment_25,@v15_admin,@v15_tech_1,'Bảo trì định kỳ · V15-DEMO-025','Bảo trì 6 tháng/lần: vệ sinh lưới chắn và cánh quạt.',6,'MONTH',@v15_due_25,@v15_due_25,0,'ACTIVE',DATE_SUB(@v15_now,INTERVAL 60 DAY),@v15_now,0);
INSERT INTO maintenance_requests (equipment_id,requester_id,technician_id,request_type,title,description,status,actual_cause,resolution,accepted_at,started_at,resolved_at,completed_at,created_at,updated_at,work_date,version) VALUES (@v15_equipment_25,@v15_resident_1,@v15_tech_1,'CORRECTIVE','Lưu lượng gió giảm · V15-DEMO-025','Quạt thông gió Mitsubishi tại căn hộ có hiện tượng: lưu lượng gió giảm. Nhờ kiểm tra và hỗ trợ xử lý.','IN_PROGRESS',NULL,NULL,DATE_SUB(@v15_now,INTERVAL 5 HOUR),DATE_SUB(@v15_now,INTERVAL 2 HOUR),NULL,NULL,DATE_SUB(@v15_now,INTERVAL 8 HOUR),DATE_SUB(@v15_now,INTERVAL 2 HOUR),DATE(DATE_ADD(DATE_SUB(@v15_now,INTERVAL 2 HOUR),INTERVAL 7 HOUR)),0);
SET @v15_request_25 = LAST_INSERT_ID();
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_25,@v15_resident_1,NULL,'CREATED','V15 · CREATED',NULL,NULL,DATE_SUB(@v15_now,INTERVAL 8 HOUR));
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_25,@v15_resident_1,'CREATED','PENDING','V15 · PENDING',NULL,NULL,DATE_SUB(@v15_now,INTERVAL 7 HOUR));
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_25,@v15_admin,'PENDING','ASSIGNED','V15 · ASSIGNED',NULL,@v15_tech_1,DATE_SUB(@v15_now,INTERVAL 6 HOUR));
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_25,@v15_tech_1,'ASSIGNED','ACCEPTED','V15 · ACCEPTED',@v15_tech_1,@v15_tech_1,DATE_SUB(@v15_now,INTERVAL 5 HOUR));
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_25,@v15_tech_1,'ACCEPTED','IN_PROGRESS','V15 · IN_PROGRESS',@v15_tech_1,@v15_tech_1,DATE_SUB(@v15_now,INTERVAL 2 HOUR));

-- 26: Máy lọc không khí / ON_HOLD
INSERT INTO equipment_categories (name,description,active) VALUES ('Máy lọc không khí','V15 · Quản lý kiểm tra, sửa chữa và bảo trì máy lọc không khí',TRUE);
SET @v15_category_26 = LAST_INSERT_ID();
INSERT INTO technician_specializations (technician_id,category_id) VALUES (@v15_tech_2,@v15_category_26);
INSERT INTO equipment (code,name,description,location,technician_id,category_id,created_at,updated_at,status,location_id,owner_id) SELECT 'V15-DEMO-026','Máy lọc không khí Xiaomi','Thiết bị căn hộ · Máy lọc không khí',name,@v15_tech_2,@v15_category_26,DATE_SUB(@v15_now,INTERVAL 60 DAY),@v15_now,'ACTIVE',id,@v15_resident_2 FROM locations WHERE id=@v15_location_2;
SET @v15_equipment_26 = LAST_INSERT_ID();
SET @v15_due_26 = TIMESTAMP(DATE_ADD(@v15_today,INTERVAL 32 DAY),'02:00:00');
INSERT INTO maintenance_schedules (equipment_id,created_by,preferred_technician_id,name,description,interval_value,interval_unit,next_due_at,anchor_due_at,occurrence_index,status,created_at,updated_at,version) VALUES (@v15_equipment_26,@v15_admin,@v15_tech_2,'Bảo trì định kỳ · V15-DEMO-026','Bảo trì 6 tháng/lần: thay bộ lọc và đặt lại bộ đếm.',6,'MONTH',@v15_due_26,@v15_due_26,0,'ACTIVE',DATE_SUB(@v15_now,INTERVAL 60 DAY),@v15_now,0);
INSERT INTO maintenance_requests (equipment_id,requester_id,technician_id,request_type,title,description,status,actual_cause,resolution,accepted_at,started_at,resolved_at,completed_at,created_at,updated_at,work_date,version) VALUES (@v15_equipment_26,@v15_resident_2,@v15_tech_2,'CORRECTIVE','Máy báo thay bộ lọc · V15-DEMO-026','Máy lọc không khí Xiaomi tại căn hộ có hiện tượng: máy báo thay bộ lọc. Nhờ kiểm tra và hỗ trợ xử lý.','ON_HOLD',NULL,NULL,DATE_SUB(@v15_now,INTERVAL 5 HOUR),DATE_SUB(@v15_now,INTERVAL 2 HOUR),NULL,NULL,DATE_SUB(@v15_now,INTERVAL 8 HOUR),DATE_SUB(@v15_now,INTERVAL 1 HOUR),DATE(DATE_ADD(DATE_SUB(@v15_now,INTERVAL 2 HOUR),INTERVAL 7 HOUR)),0);
SET @v15_request_26 = LAST_INSERT_ID();
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_26,@v15_resident_2,NULL,'CREATED','V15 · CREATED',NULL,NULL,DATE_SUB(@v15_now,INTERVAL 8 HOUR));
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_26,@v15_resident_2,'CREATED','PENDING','V15 · PENDING',NULL,NULL,DATE_SUB(@v15_now,INTERVAL 7 HOUR));
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_26,@v15_admin,'PENDING','ASSIGNED','V15 · ASSIGNED',NULL,@v15_tech_2,DATE_SUB(@v15_now,INTERVAL 6 HOUR));
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_26,@v15_tech_2,'ASSIGNED','ACCEPTED','V15 · ACCEPTED',@v15_tech_2,@v15_tech_2,DATE_SUB(@v15_now,INTERVAL 5 HOUR));
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_26,@v15_tech_2,'ACCEPTED','IN_PROGRESS','V15 · IN_PROGRESS',@v15_tech_2,@v15_tech_2,DATE_SUB(@v15_now,INTERVAL 2 HOUR));
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_26,@v15_tech_2,'IN_PROGRESS','ON_HOLD','Đang chờ vật tư thay thế, đã thông báo cư dân.',@v15_tech_2,@v15_tech_2,DATE_SUB(@v15_now,INTERVAL 1 HOUR));
INSERT INTO maintenance_comments (request_id,user_id,content,created_at,updated_at) VALUES (@v15_request_26,@v15_tech_2,'Đang chờ vật tư phù hợp để tiếp tục xử lý.',DATE_SUB(@v15_now,INTERVAL 1 HOUR),DATE_SUB(@v15_now,INTERVAL 1 HOUR));

-- 27: Máy hút ẩm / ON_HOLD
INSERT INTO equipment_categories (name,description,active) VALUES ('Máy hút ẩm','V15 · Quản lý kiểm tra, sửa chữa và bảo trì máy hút ẩm',TRUE);
SET @v15_category_27 = LAST_INSERT_ID();
INSERT INTO technician_specializations (technician_id,category_id) VALUES (@v15_tech_3,@v15_category_27);
INSERT INTO equipment (code,name,description,location,technician_id,category_id,created_at,updated_at,status,location_id,owner_id) SELECT 'V15-DEMO-027','Máy hút ẩm Sharp','Thiết bị căn hộ · Máy hút ẩm',name,@v15_tech_3,@v15_category_27,DATE_SUB(@v15_now,INTERVAL 60 DAY),@v15_now,'ACTIVE',id,@v15_resident_3 FROM locations WHERE id=@v15_location_3;
SET @v15_equipment_27 = LAST_INSERT_ID();
SET @v15_due_27 = TIMESTAMP(DATE_ADD(@v15_today,INTERVAL 33 DAY),'02:00:00');
INSERT INTO maintenance_schedules (equipment_id,created_by,preferred_technician_id,name,description,interval_value,interval_unit,next_due_at,anchor_due_at,occurrence_index,status,created_at,updated_at,version) VALUES (@v15_equipment_27,@v15_admin,@v15_tech_3,'Bảo trì định kỳ · V15-DEMO-027','Bảo trì 6 tháng/lần: vệ sinh bộ lọc và kiểm tra bình nước.',6,'MONTH',@v15_due_27,@v15_due_27,0,'ACTIVE',DATE_SUB(@v15_now,INTERVAL 60 DAY),@v15_now,0);
INSERT INTO maintenance_requests (equipment_id,requester_id,technician_id,request_type,title,description,status,actual_cause,resolution,accepted_at,started_at,resolved_at,completed_at,created_at,updated_at,work_date,version) VALUES (@v15_equipment_27,@v15_resident_3,@v15_tech_3,'CORRECTIVE','Hiệu quả hút ẩm giảm · V15-DEMO-027','Máy hút ẩm Sharp tại căn hộ có hiện tượng: hiệu quả hút ẩm giảm. Nhờ kiểm tra và hỗ trợ xử lý.','ON_HOLD',NULL,NULL,DATE_SUB(@v15_now,INTERVAL 5 HOUR),DATE_SUB(@v15_now,INTERVAL 2 HOUR),NULL,NULL,DATE_SUB(@v15_now,INTERVAL 8 HOUR),DATE_SUB(@v15_now,INTERVAL 1 HOUR),DATE(DATE_ADD(DATE_SUB(@v15_now,INTERVAL 2 HOUR),INTERVAL 7 HOUR)),0);
SET @v15_request_27 = LAST_INSERT_ID();
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_27,@v15_resident_3,NULL,'CREATED','V15 · CREATED',NULL,NULL,DATE_SUB(@v15_now,INTERVAL 8 HOUR));
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_27,@v15_resident_3,'CREATED','PENDING','V15 · PENDING',NULL,NULL,DATE_SUB(@v15_now,INTERVAL 7 HOUR));
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_27,@v15_admin,'PENDING','ASSIGNED','V15 · ASSIGNED',NULL,@v15_tech_3,DATE_SUB(@v15_now,INTERVAL 6 HOUR));
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_27,@v15_tech_3,'ASSIGNED','ACCEPTED','V15 · ACCEPTED',@v15_tech_3,@v15_tech_3,DATE_SUB(@v15_now,INTERVAL 5 HOUR));
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_27,@v15_tech_3,'ACCEPTED','IN_PROGRESS','V15 · IN_PROGRESS',@v15_tech_3,@v15_tech_3,DATE_SUB(@v15_now,INTERVAL 2 HOUR));
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_27,@v15_tech_3,'IN_PROGRESS','ON_HOLD','Đang chờ vật tư thay thế, đã thông báo cư dân.',@v15_tech_3,@v15_tech_3,DATE_SUB(@v15_now,INTERVAL 1 HOUR));
INSERT INTO maintenance_comments (request_id,user_id,content,created_at,updated_at) VALUES (@v15_request_27,@v15_tech_3,'Đang chờ vật tư phù hợp để tiếp tục xử lý.',DATE_SUB(@v15_now,INTERVAL 1 HOUR),DATE_SUB(@v15_now,INTERVAL 1 HOUR));

-- 28: Máy tạo ẩm / ON_HOLD
INSERT INTO equipment_categories (name,description,active) VALUES ('Máy tạo ẩm','V15 · Quản lý kiểm tra, sửa chữa và bảo trì máy tạo ẩm',TRUE);
SET @v15_category_28 = LAST_INSERT_ID();
INSERT INTO technician_specializations (technician_id,category_id) VALUES (@v15_tech_4,@v15_category_28);
INSERT INTO equipment (code,name,description,location,technician_id,category_id,created_at,updated_at,status,location_id,owner_id) SELECT 'V15-DEMO-028','Máy tạo ẩm Beurer','Thiết bị căn hộ · Máy tạo ẩm',name,@v15_tech_4,@v15_category_28,DATE_SUB(@v15_now,INTERVAL 60 DAY),@v15_now,'ACTIVE',id,@v15_resident_4 FROM locations WHERE id=@v15_location_4;
SET @v15_equipment_28 = LAST_INSERT_ID();
SET @v15_due_28 = TIMESTAMP(DATE_ADD(@v15_today,INTERVAL 34 DAY),'02:00:00');
INSERT INTO maintenance_schedules (equipment_id,created_by,preferred_technician_id,name,description,interval_value,interval_unit,next_due_at,anchor_due_at,occurrence_index,status,created_at,updated_at,version) VALUES (@v15_equipment_28,@v15_admin,@v15_tech_4,'Bảo trì định kỳ · V15-DEMO-028','Bảo trì 6 tháng/lần: tẩy cặn đầu phun và chạy thử.',6,'MONTH',@v15_due_28,@v15_due_28,0,'ACTIVE',DATE_SUB(@v15_now,INTERVAL 60 DAY),@v15_now,0);
INSERT INTO maintenance_requests (equipment_id,requester_id,technician_id,request_type,title,description,status,actual_cause,resolution,accepted_at,started_at,resolved_at,completed_at,created_at,updated_at,work_date,version) VALUES (@v15_equipment_28,@v15_resident_4,@v15_tech_4,'CORRECTIVE','Lượng sương phun yếu · V15-DEMO-028','Máy tạo ẩm Beurer tại căn hộ có hiện tượng: lượng sương phun yếu. Nhờ kiểm tra và hỗ trợ xử lý.','ON_HOLD',NULL,NULL,DATE_SUB(@v15_now,INTERVAL 5 HOUR),DATE_SUB(@v15_now,INTERVAL 2 HOUR),NULL,NULL,DATE_SUB(@v15_now,INTERVAL 8 HOUR),DATE_SUB(@v15_now,INTERVAL 1 HOUR),DATE(DATE_ADD(DATE_SUB(@v15_now,INTERVAL 2 HOUR),INTERVAL 7 HOUR)),0);
SET @v15_request_28 = LAST_INSERT_ID();
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_28,@v15_resident_4,NULL,'CREATED','V15 · CREATED',NULL,NULL,DATE_SUB(@v15_now,INTERVAL 8 HOUR));
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_28,@v15_resident_4,'CREATED','PENDING','V15 · PENDING',NULL,NULL,DATE_SUB(@v15_now,INTERVAL 7 HOUR));
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_28,@v15_admin,'PENDING','ASSIGNED','V15 · ASSIGNED',NULL,@v15_tech_4,DATE_SUB(@v15_now,INTERVAL 6 HOUR));
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_28,@v15_tech_4,'ASSIGNED','ACCEPTED','V15 · ACCEPTED',@v15_tech_4,@v15_tech_4,DATE_SUB(@v15_now,INTERVAL 5 HOUR));
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_28,@v15_tech_4,'ACCEPTED','IN_PROGRESS','V15 · IN_PROGRESS',@v15_tech_4,@v15_tech_4,DATE_SUB(@v15_now,INTERVAL 2 HOUR));
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_28,@v15_tech_4,'IN_PROGRESS','ON_HOLD','Đang chờ vật tư thay thế, đã thông báo cư dân.',@v15_tech_4,@v15_tech_4,DATE_SUB(@v15_now,INTERVAL 1 HOUR));
INSERT INTO maintenance_comments (request_id,user_id,content,created_at,updated_at) VALUES (@v15_request_28,@v15_tech_4,'Đang chờ vật tư phù hợp để tiếp tục xử lý.',DATE_SUB(@v15_now,INTERVAL 1 HOUR),DATE_SUB(@v15_now,INTERVAL 1 HOUR));

-- 29: Bình nóng lạnh gián tiếp / ON_HOLD
INSERT INTO equipment_categories (name,description,active) VALUES ('Bình nóng lạnh gián tiếp','V15 · Quản lý kiểm tra, sửa chữa và bảo trì bình nóng lạnh gián tiếp',TRUE);
SET @v15_category_29 = LAST_INSERT_ID();
INSERT INTO technician_specializations (technician_id,category_id) VALUES (@v15_tech_1,@v15_category_29);
INSERT INTO equipment (code,name,description,location,technician_id,category_id,created_at,updated_at,status,location_id,owner_id) SELECT 'V15-DEMO-029','Bình nóng lạnh Ariston','Thiết bị căn hộ · Bình nóng lạnh gián tiếp',name,@v15_tech_1,@v15_category_29,DATE_SUB(@v15_now,INTERVAL 60 DAY),@v15_now,'ACTIVE',id,@v15_resident_5 FROM locations WHERE id=@v15_location_5;
SET @v15_equipment_29 = LAST_INSERT_ID();
SET @v15_due_29 = TIMESTAMP(DATE_ADD(@v15_today,INTERVAL 35 DAY),'02:00:00');
INSERT INTO maintenance_schedules (equipment_id,created_by,preferred_technician_id,name,description,interval_value,interval_unit,next_due_at,anchor_due_at,occurrence_index,status,created_at,updated_at,version) VALUES (@v15_equipment_29,@v15_admin,@v15_tech_1,'Bảo trì định kỳ · V15-DEMO-029','Bảo trì 6 tháng/lần: ngắt nguồn, vệ sinh thanh nhiệt và kiểm tra chống rò.',6,'MONTH',@v15_due_29,@v15_due_29,0,'ACTIVE',DATE_SUB(@v15_now,INTERVAL 60 DAY),@v15_now,0);
INSERT INTO maintenance_requests (equipment_id,requester_id,technician_id,request_type,title,description,status,actual_cause,resolution,accepted_at,started_at,resolved_at,completed_at,created_at,updated_at,work_date,version) VALUES (@v15_equipment_29,@v15_resident_5,@v15_tech_1,'CORRECTIVE','Nước nóng chậm · V15-DEMO-029','Bình nóng lạnh Ariston tại căn hộ có hiện tượng: nước nóng chậm. Nhờ kiểm tra và hỗ trợ xử lý.','ON_HOLD',NULL,NULL,DATE_SUB(@v15_now,INTERVAL 5 HOUR),DATE_SUB(@v15_now,INTERVAL 2 HOUR),NULL,NULL,DATE_SUB(@v15_now,INTERVAL 8 HOUR),DATE_SUB(@v15_now,INTERVAL 1 HOUR),DATE(DATE_ADD(DATE_SUB(@v15_now,INTERVAL 2 HOUR),INTERVAL 7 HOUR)),0);
SET @v15_request_29 = LAST_INSERT_ID();
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_29,@v15_resident_5,NULL,'CREATED','V15 · CREATED',NULL,NULL,DATE_SUB(@v15_now,INTERVAL 8 HOUR));
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_29,@v15_resident_5,'CREATED','PENDING','V15 · PENDING',NULL,NULL,DATE_SUB(@v15_now,INTERVAL 7 HOUR));
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_29,@v15_admin,'PENDING','ASSIGNED','V15 · ASSIGNED',NULL,@v15_tech_1,DATE_SUB(@v15_now,INTERVAL 6 HOUR));
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_29,@v15_tech_1,'ASSIGNED','ACCEPTED','V15 · ACCEPTED',@v15_tech_1,@v15_tech_1,DATE_SUB(@v15_now,INTERVAL 5 HOUR));
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_29,@v15_tech_1,'ACCEPTED','IN_PROGRESS','V15 · IN_PROGRESS',@v15_tech_1,@v15_tech_1,DATE_SUB(@v15_now,INTERVAL 2 HOUR));
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_29,@v15_tech_1,'IN_PROGRESS','ON_HOLD','Đang chờ vật tư thay thế, đã thông báo cư dân.',@v15_tech_1,@v15_tech_1,DATE_SUB(@v15_now,INTERVAL 1 HOUR));
INSERT INTO maintenance_comments (request_id,user_id,content,created_at,updated_at) VALUES (@v15_request_29,@v15_tech_1,'Đang chờ vật tư phù hợp để tiếp tục xử lý.',DATE_SUB(@v15_now,INTERVAL 1 HOUR),DATE_SUB(@v15_now,INTERVAL 1 HOUR));

-- 30: Máy nước nóng trực tiếp / ON_HOLD
INSERT INTO equipment_categories (name,description,active) VALUES ('Máy nước nóng trực tiếp','V15 · Quản lý kiểm tra, sửa chữa và bảo trì máy nước nóng trực tiếp',TRUE);
SET @v15_category_30 = LAST_INSERT_ID();
INSERT INTO technician_specializations (technician_id,category_id) VALUES (@v15_tech_2,@v15_category_30);
INSERT INTO equipment (code,name,description,location,technician_id,category_id,created_at,updated_at,status,location_id,owner_id) SELECT 'V15-DEMO-030','Máy nước nóng Panasonic','Thiết bị căn hộ · Máy nước nóng trực tiếp',name,@v15_tech_2,@v15_category_30,DATE_SUB(@v15_now,INTERVAL 60 DAY),@v15_now,'ACTIVE',id,@v15_resident_6 FROM locations WHERE id=@v15_location_6;
SET @v15_equipment_30 = LAST_INSERT_ID();
SET @v15_due_30 = TIMESTAMP(DATE_ADD(@v15_today,INTERVAL 36 DAY),'02:00:00');
INSERT INTO maintenance_schedules (equipment_id,created_by,preferred_technician_id,name,description,interval_value,interval_unit,next_due_at,anchor_due_at,occurrence_index,status,created_at,updated_at,version) VALUES (@v15_equipment_30,@v15_admin,@v15_tech_2,'Bảo trì định kỳ · V15-DEMO-030','Bảo trì 6 tháng/lần: vệ sinh lọc và kiểm tra chống rò điện.',6,'MONTH',@v15_due_30,@v15_due_30,0,'ACTIVE',DATE_SUB(@v15_now,INTERVAL 60 DAY),@v15_now,0);
INSERT INTO maintenance_requests (equipment_id,requester_id,technician_id,request_type,title,description,status,actual_cause,resolution,accepted_at,started_at,resolved_at,completed_at,created_at,updated_at,work_date,version) VALUES (@v15_equipment_30,@v15_resident_6,@v15_tech_2,'CORRECTIVE','Lưu lượng nước giảm · V15-DEMO-030','Máy nước nóng Panasonic tại căn hộ có hiện tượng: lưu lượng nước giảm. Nhờ kiểm tra và hỗ trợ xử lý.','ON_HOLD',NULL,NULL,DATE_SUB(@v15_now,INTERVAL 5 HOUR),DATE_SUB(@v15_now,INTERVAL 2 HOUR),NULL,NULL,DATE_SUB(@v15_now,INTERVAL 8 HOUR),DATE_SUB(@v15_now,INTERVAL 1 HOUR),DATE(DATE_ADD(DATE_SUB(@v15_now,INTERVAL 2 HOUR),INTERVAL 7 HOUR)),0);
SET @v15_request_30 = LAST_INSERT_ID();
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_30,@v15_resident_6,NULL,'CREATED','V15 · CREATED',NULL,NULL,DATE_SUB(@v15_now,INTERVAL 8 HOUR));
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_30,@v15_resident_6,'CREATED','PENDING','V15 · PENDING',NULL,NULL,DATE_SUB(@v15_now,INTERVAL 7 HOUR));
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_30,@v15_admin,'PENDING','ASSIGNED','V15 · ASSIGNED',NULL,@v15_tech_2,DATE_SUB(@v15_now,INTERVAL 6 HOUR));
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_30,@v15_tech_2,'ASSIGNED','ACCEPTED','V15 · ACCEPTED',@v15_tech_2,@v15_tech_2,DATE_SUB(@v15_now,INTERVAL 5 HOUR));
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_30,@v15_tech_2,'ACCEPTED','IN_PROGRESS','V15 · IN_PROGRESS',@v15_tech_2,@v15_tech_2,DATE_SUB(@v15_now,INTERVAL 2 HOUR));
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_30,@v15_tech_2,'IN_PROGRESS','ON_HOLD','Đang chờ vật tư thay thế, đã thông báo cư dân.',@v15_tech_2,@v15_tech_2,DATE_SUB(@v15_now,INTERVAL 1 HOUR));
INSERT INTO maintenance_comments (request_id,user_id,content,created_at,updated_at) VALUES (@v15_request_30,@v15_tech_2,'Đang chờ vật tư phù hợp để tiếp tục xử lý.',DATE_SUB(@v15_now,INTERVAL 1 HOUR),DATE_SUB(@v15_now,INTERVAL 1 HOUR));

-- 31: Bơm tăng áp gia đình / RESOLVED
INSERT INTO equipment_categories (name,description,active) VALUES ('Bơm tăng áp gia đình','V15 · Quản lý kiểm tra, sửa chữa và bảo trì bơm tăng áp gia đình',TRUE);
SET @v15_category_31 = LAST_INSERT_ID();
INSERT INTO technician_specializations (technician_id,category_id) VALUES (@v15_tech_3,@v15_category_31);
INSERT INTO equipment (code,name,description,location,technician_id,category_id,created_at,updated_at,status,location_id,owner_id) SELECT 'V15-DEMO-031','Bơm tăng áp Panasonic','Thiết bị căn hộ · Bơm tăng áp gia đình',name,@v15_tech_3,@v15_category_31,DATE_SUB(@v15_now,INTERVAL 60 DAY),@v15_now,'ACTIVE',id,@v15_resident_1 FROM locations WHERE id=@v15_location_1;
SET @v15_equipment_31 = LAST_INSERT_ID();
SET @v15_due_31 = TIMESTAMP(DATE_ADD(@v15_today,INTERVAL 37 DAY),'02:00:00');
INSERT INTO maintenance_schedules (equipment_id,created_by,preferred_technician_id,name,description,interval_value,interval_unit,next_due_at,anchor_due_at,occurrence_index,status,created_at,updated_at,version) VALUES (@v15_equipment_31,@v15_admin,@v15_tech_3,'Bảo trì định kỳ · V15-DEMO-031','Bảo trì 6 tháng/lần: kiểm tra rơ le và hiệu chỉnh áp suất.',6,'MONTH',@v15_due_31,@v15_due_31,0,'ACTIVE',DATE_SUB(@v15_now,INTERVAL 60 DAY),@v15_now,0);
INSERT INTO maintenance_requests (equipment_id,requester_id,technician_id,request_type,title,description,status,actual_cause,resolution,accepted_at,started_at,resolved_at,completed_at,created_at,updated_at,work_date,version) VALUES (@v15_equipment_31,@v15_resident_1,@v15_tech_3,'CORRECTIVE','Áp lực nước không đều · V15-DEMO-031','Bơm tăng áp Panasonic tại căn hộ có hiện tượng: áp lực nước không đều. Nhờ kiểm tra và hỗ trợ xử lý.','RESOLVED','Rơ le áp suất sai lệch','Kiểm tra rơ le và hiệu chỉnh áp suất',DATE_SUB(@v15_now,INTERVAL 5 HOUR),DATE_SUB(@v15_now,INTERVAL 2 HOUR),DATE_SUB(@v15_now,INTERVAL 1 HOUR),NULL,DATE_SUB(@v15_now,INTERVAL 8 HOUR),DATE_SUB(@v15_now,INTERVAL 1 HOUR),DATE(DATE_ADD(DATE_SUB(@v15_now,INTERVAL 2 HOUR),INTERVAL 7 HOUR)),0);
SET @v15_request_31 = LAST_INSERT_ID();
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_31,@v15_resident_1,NULL,'CREATED','V15 · CREATED',NULL,NULL,DATE_SUB(@v15_now,INTERVAL 8 HOUR));
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_31,@v15_resident_1,'CREATED','PENDING','V15 · PENDING',NULL,NULL,DATE_SUB(@v15_now,INTERVAL 7 HOUR));
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_31,@v15_admin,'PENDING','ASSIGNED','V15 · ASSIGNED',NULL,@v15_tech_3,DATE_SUB(@v15_now,INTERVAL 6 HOUR));
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_31,@v15_tech_3,'ASSIGNED','ACCEPTED','V15 · ACCEPTED',@v15_tech_3,@v15_tech_3,DATE_SUB(@v15_now,INTERVAL 5 HOUR));
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_31,@v15_tech_3,'ACCEPTED','IN_PROGRESS','V15 · IN_PROGRESS',@v15_tech_3,@v15_tech_3,DATE_SUB(@v15_now,INTERVAL 2 HOUR));
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_31,@v15_tech_3,'IN_PROGRESS','RESOLVED','Kiểm tra rơ le và hiệu chỉnh áp suất',@v15_tech_3,@v15_tech_3,DATE_SUB(@v15_now,INTERVAL 1 HOUR));
INSERT INTO maintenance_comments (request_id,user_id,content,created_at,updated_at) VALUES (@v15_request_31,@v15_tech_3,'Kiểm tra rơ le và hiệu chỉnh áp suất. Đã chạy thử và kiểm tra lại hoạt động.',DATE_SUB(@v15_now,INTERVAL 1 HOUR),DATE_SUB(@v15_now,INTERVAL 1 HOUR));

-- 32: Bơm tuần hoàn nước / RESOLVED
INSERT INTO equipment_categories (name,description,active) VALUES ('Bơm tuần hoàn nước','V15 · Quản lý kiểm tra, sửa chữa và bảo trì bơm tuần hoàn nước',TRUE);
SET @v15_category_32 = LAST_INSERT_ID();
INSERT INTO technician_specializations (technician_id,category_id) VALUES (@v15_tech_4,@v15_category_32);
INSERT INTO equipment (code,name,description,location,technician_id,category_id,created_at,updated_at,status,location_id,owner_id) SELECT 'V15-DEMO-032','Bơm tuần hoàn Wilo','Thiết bị căn hộ · Bơm tuần hoàn nước',name,@v15_tech_4,@v15_category_32,DATE_SUB(@v15_now,INTERVAL 60 DAY),@v15_now,'ACTIVE',id,@v15_resident_2 FROM locations WHERE id=@v15_location_2;
SET @v15_equipment_32 = LAST_INSERT_ID();
SET @v15_due_32 = TIMESTAMP(DATE_ADD(@v15_today,INTERVAL 38 DAY),'02:00:00');
INSERT INTO maintenance_schedules (equipment_id,created_by,preferred_technician_id,name,description,interval_value,interval_unit,next_due_at,anchor_due_at,occurrence_index,status,created_at,updated_at,version) VALUES (@v15_equipment_32,@v15_admin,@v15_tech_4,'Bảo trì định kỳ · V15-DEMO-032','Bảo trì 6 tháng/lần: xả khí đường ống và kiểm tra bơm.',6,'MONTH',@v15_due_32,@v15_due_32,0,'ACTIVE',DATE_SUB(@v15_now,INTERVAL 60 DAY),@v15_now,0);
INSERT INTO maintenance_requests (equipment_id,requester_id,technician_id,request_type,title,description,status,actual_cause,resolution,accepted_at,started_at,resolved_at,completed_at,created_at,updated_at,work_date,version) VALUES (@v15_equipment_32,@v15_resident_2,@v15_tech_4,'CORRECTIVE','Bơm có tiếng ồn · V15-DEMO-032','Bơm tuần hoàn Wilo tại căn hộ có hiện tượng: bơm có tiếng ồn. Nhờ kiểm tra và hỗ trợ xử lý.','RESOLVED','Khí còn trong đường ống','Xả khí đường ống và kiểm tra bơm',DATE_SUB(@v15_now,INTERVAL 5 HOUR),DATE_SUB(@v15_now,INTERVAL 2 HOUR),DATE_SUB(@v15_now,INTERVAL 1 HOUR),NULL,DATE_SUB(@v15_now,INTERVAL 8 HOUR),DATE_SUB(@v15_now,INTERVAL 1 HOUR),DATE(DATE_ADD(DATE_SUB(@v15_now,INTERVAL 2 HOUR),INTERVAL 7 HOUR)),0);
SET @v15_request_32 = LAST_INSERT_ID();
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_32,@v15_resident_2,NULL,'CREATED','V15 · CREATED',NULL,NULL,DATE_SUB(@v15_now,INTERVAL 8 HOUR));
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_32,@v15_resident_2,'CREATED','PENDING','V15 · PENDING',NULL,NULL,DATE_SUB(@v15_now,INTERVAL 7 HOUR));
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_32,@v15_admin,'PENDING','ASSIGNED','V15 · ASSIGNED',NULL,@v15_tech_4,DATE_SUB(@v15_now,INTERVAL 6 HOUR));
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_32,@v15_tech_4,'ASSIGNED','ACCEPTED','V15 · ACCEPTED',@v15_tech_4,@v15_tech_4,DATE_SUB(@v15_now,INTERVAL 5 HOUR));
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_32,@v15_tech_4,'ACCEPTED','IN_PROGRESS','V15 · IN_PROGRESS',@v15_tech_4,@v15_tech_4,DATE_SUB(@v15_now,INTERVAL 2 HOUR));
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_32,@v15_tech_4,'IN_PROGRESS','RESOLVED','Xả khí đường ống và kiểm tra bơm',@v15_tech_4,@v15_tech_4,DATE_SUB(@v15_now,INTERVAL 1 HOUR));
INSERT INTO maintenance_comments (request_id,user_id,content,created_at,updated_at) VALUES (@v15_request_32,@v15_tech_4,'Xả khí đường ống và kiểm tra bơm. Đã chạy thử và kiểm tra lại hoạt động.',DATE_SUB(@v15_now,INTERVAL 1 HOUR),DATE_SUB(@v15_now,INTERVAL 1 HOUR));

-- 33: Khóa cửa thông minh / RESOLVED
INSERT INTO equipment_categories (name,description,active) VALUES ('Khóa cửa thông minh','V15 · Quản lý kiểm tra, sửa chữa và bảo trì khóa cửa thông minh',TRUE);
SET @v15_category_33 = LAST_INSERT_ID();
INSERT INTO technician_specializations (technician_id,category_id) VALUES (@v15_tech_1,@v15_category_33);
INSERT INTO equipment (code,name,description,location,technician_id,category_id,created_at,updated_at,status,location_id,owner_id) SELECT 'V15-DEMO-033','Khóa cửa Yale','Thiết bị căn hộ · Khóa cửa thông minh',name,@v15_tech_1,@v15_category_33,DATE_SUB(@v15_now,INTERVAL 60 DAY),@v15_now,'ACTIVE',id,@v15_resident_3 FROM locations WHERE id=@v15_location_3;
SET @v15_equipment_33 = LAST_INSERT_ID();
SET @v15_due_33 = TIMESTAMP(DATE_ADD(@v15_today,INTERVAL 39 DAY),'02:00:00');
INSERT INTO maintenance_schedules (equipment_id,created_by,preferred_technician_id,name,description,interval_value,interval_unit,next_due_at,anchor_due_at,occurrence_index,status,created_at,updated_at,version) VALUES (@v15_equipment_33,@v15_admin,@v15_tech_1,'Bảo trì định kỳ · V15-DEMO-033','Bảo trì 6 tháng/lần: thay pin và kiểm tra chức năng mở khóa.',6,'MONTH',@v15_due_33,@v15_due_33,0,'ACTIVE',DATE_SUB(@v15_now,INTERVAL 60 DAY),@v15_now,0);
INSERT INTO maintenance_requests (equipment_id,requester_id,technician_id,request_type,title,description,status,actual_cause,resolution,accepted_at,started_at,resolved_at,completed_at,created_at,updated_at,work_date,version) VALUES (@v15_equipment_33,@v15_resident_3,@v15_tech_1,'CORRECTIVE','Khóa báo pin yếu · V15-DEMO-033','Khóa cửa Yale tại căn hộ có hiện tượng: khóa báo pin yếu. Nhờ kiểm tra và hỗ trợ xử lý.','RESOLVED','Pin đến hạn thay','Thay pin và kiểm tra chức năng mở khóa',DATE_SUB(@v15_now,INTERVAL 5 HOUR),DATE_SUB(@v15_now,INTERVAL 2 HOUR),DATE_SUB(@v15_now,INTERVAL 1 HOUR),NULL,DATE_SUB(@v15_now,INTERVAL 8 HOUR),DATE_SUB(@v15_now,INTERVAL 1 HOUR),DATE(DATE_ADD(DATE_SUB(@v15_now,INTERVAL 2 HOUR),INTERVAL 7 HOUR)),0);
SET @v15_request_33 = LAST_INSERT_ID();
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_33,@v15_resident_3,NULL,'CREATED','V15 · CREATED',NULL,NULL,DATE_SUB(@v15_now,INTERVAL 8 HOUR));
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_33,@v15_resident_3,'CREATED','PENDING','V15 · PENDING',NULL,NULL,DATE_SUB(@v15_now,INTERVAL 7 HOUR));
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_33,@v15_admin,'PENDING','ASSIGNED','V15 · ASSIGNED',NULL,@v15_tech_1,DATE_SUB(@v15_now,INTERVAL 6 HOUR));
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_33,@v15_tech_1,'ASSIGNED','ACCEPTED','V15 · ACCEPTED',@v15_tech_1,@v15_tech_1,DATE_SUB(@v15_now,INTERVAL 5 HOUR));
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_33,@v15_tech_1,'ACCEPTED','IN_PROGRESS','V15 · IN_PROGRESS',@v15_tech_1,@v15_tech_1,DATE_SUB(@v15_now,INTERVAL 2 HOUR));
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_33,@v15_tech_1,'IN_PROGRESS','RESOLVED','Thay pin và kiểm tra chức năng mở khóa',@v15_tech_1,@v15_tech_1,DATE_SUB(@v15_now,INTERVAL 1 HOUR));
INSERT INTO maintenance_comments (request_id,user_id,content,created_at,updated_at) VALUES (@v15_request_33,@v15_tech_1,'Thay pin và kiểm tra chức năng mở khóa. Đã chạy thử và kiểm tra lại hoạt động.',DATE_SUB(@v15_now,INTERVAL 1 HOUR),DATE_SUB(@v15_now,INTERVAL 1 HOUR));

-- 34: Chuông cửa có hình / RESOLVED
INSERT INTO equipment_categories (name,description,active) VALUES ('Chuông cửa có hình','V15 · Quản lý kiểm tra, sửa chữa và bảo trì chuông cửa có hình',TRUE);
SET @v15_category_34 = LAST_INSERT_ID();
INSERT INTO technician_specializations (technician_id,category_id) VALUES (@v15_tech_2,@v15_category_34);
INSERT INTO equipment (code,name,description,location,technician_id,category_id,created_at,updated_at,status,location_id,owner_id) SELECT 'V15-DEMO-034','Chuông cửa Hikvision','Thiết bị căn hộ · Chuông cửa có hình',name,@v15_tech_2,@v15_category_34,DATE_SUB(@v15_now,INTERVAL 60 DAY),@v15_now,'ACTIVE',id,@v15_resident_4 FROM locations WHERE id=@v15_location_4;
SET @v15_equipment_34 = LAST_INSERT_ID();
SET @v15_due_34 = TIMESTAMP(DATE_ADD(@v15_today,INTERVAL 40 DAY),'02:00:00');
INSERT INTO maintenance_schedules (equipment_id,created_by,preferred_technician_id,name,description,interval_value,interval_unit,next_due_at,anchor_due_at,occurrence_index,status,created_at,updated_at,version) VALUES (@v15_equipment_34,@v15_admin,@v15_tech_2,'Bảo trì định kỳ · V15-DEMO-034','Bảo trì 6 tháng/lần: hiệu chỉnh âm lượng và kiểm tra đàm thoại.',6,'MONTH',@v15_due_34,@v15_due_34,0,'ACTIVE',DATE_SUB(@v15_now,INTERVAL 60 DAY),@v15_now,0);
INSERT INTO maintenance_requests (equipment_id,requester_id,technician_id,request_type,title,description,status,actual_cause,resolution,accepted_at,started_at,resolved_at,completed_at,created_at,updated_at,work_date,version) VALUES (@v15_equipment_34,@v15_resident_4,@v15_tech_2,'CORRECTIVE','Âm thanh nhỏ · V15-DEMO-034','Chuông cửa Hikvision tại căn hộ có hiện tượng: âm thanh nhỏ. Nhờ kiểm tra và hỗ trợ xử lý.','RESOLVED','Âm lượng cấu hình thấp','Hiệu chỉnh âm lượng và kiểm tra đàm thoại',DATE_SUB(@v15_now,INTERVAL 5 HOUR),DATE_SUB(@v15_now,INTERVAL 2 HOUR),DATE_SUB(@v15_now,INTERVAL 1 HOUR),NULL,DATE_SUB(@v15_now,INTERVAL 8 HOUR),DATE_SUB(@v15_now,INTERVAL 1 HOUR),DATE(DATE_ADD(DATE_SUB(@v15_now,INTERVAL 2 HOUR),INTERVAL 7 HOUR)),0);
SET @v15_request_34 = LAST_INSERT_ID();
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_34,@v15_resident_4,NULL,'CREATED','V15 · CREATED',NULL,NULL,DATE_SUB(@v15_now,INTERVAL 8 HOUR));
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_34,@v15_resident_4,'CREATED','PENDING','V15 · PENDING',NULL,NULL,DATE_SUB(@v15_now,INTERVAL 7 HOUR));
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_34,@v15_admin,'PENDING','ASSIGNED','V15 · ASSIGNED',NULL,@v15_tech_2,DATE_SUB(@v15_now,INTERVAL 6 HOUR));
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_34,@v15_tech_2,'ASSIGNED','ACCEPTED','V15 · ACCEPTED',@v15_tech_2,@v15_tech_2,DATE_SUB(@v15_now,INTERVAL 5 HOUR));
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_34,@v15_tech_2,'ACCEPTED','IN_PROGRESS','V15 · IN_PROGRESS',@v15_tech_2,@v15_tech_2,DATE_SUB(@v15_now,INTERVAL 2 HOUR));
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_34,@v15_tech_2,'IN_PROGRESS','RESOLVED','Hiệu chỉnh âm lượng và kiểm tra đàm thoại',@v15_tech_2,@v15_tech_2,DATE_SUB(@v15_now,INTERVAL 1 HOUR));
INSERT INTO maintenance_comments (request_id,user_id,content,created_at,updated_at) VALUES (@v15_request_34,@v15_tech_2,'Hiệu chỉnh âm lượng và kiểm tra đàm thoại. Đã chạy thử và kiểm tra lại hoạt động.',DATE_SUB(@v15_now,INTERVAL 1 HOUR),DATE_SUB(@v15_now,INTERVAL 1 HOUR));

-- 35: Camera trong nhà / RESOLVED
INSERT INTO equipment_categories (name,description,active) VALUES ('Camera trong nhà','V15 · Quản lý kiểm tra, sửa chữa và bảo trì camera trong nhà',TRUE);
SET @v15_category_35 = LAST_INSERT_ID();
INSERT INTO technician_specializations (technician_id,category_id) VALUES (@v15_tech_3,@v15_category_35);
INSERT INTO equipment (code,name,description,location,technician_id,category_id,created_at,updated_at,status,location_id,owner_id) SELECT 'V15-DEMO-035','Camera TP-Link Tapo','Thiết bị căn hộ · Camera trong nhà',name,@v15_tech_3,@v15_category_35,DATE_SUB(@v15_now,INTERVAL 60 DAY),@v15_now,'ACTIVE',id,@v15_resident_5 FROM locations WHERE id=@v15_location_5;
SET @v15_equipment_35 = LAST_INSERT_ID();
SET @v15_due_35 = TIMESTAMP(DATE_ADD(@v15_today,INTERVAL 41 DAY),'02:00:00');
INSERT INTO maintenance_schedules (equipment_id,created_by,preferred_technician_id,name,description,interval_value,interval_unit,next_due_at,anchor_due_at,occurrence_index,status,created_at,updated_at,version) VALUES (@v15_equipment_35,@v15_admin,@v15_tech_3,'Bảo trì định kỳ · V15-DEMO-035','Bảo trì 6 tháng/lần: làm sạch ống kính và kiểm tra hình ảnh.',6,'MONTH',@v15_due_35,@v15_due_35,0,'ACTIVE',DATE_SUB(@v15_now,INTERVAL 60 DAY),@v15_now,0);
INSERT INTO maintenance_requests (equipment_id,requester_id,technician_id,request_type,title,description,status,actual_cause,resolution,accepted_at,started_at,resolved_at,completed_at,created_at,updated_at,work_date,version) VALUES (@v15_equipment_35,@v15_resident_5,@v15_tech_3,'CORRECTIVE','Hình ảnh bị mờ · V15-DEMO-035','Camera TP-Link Tapo tại căn hộ có hiện tượng: hình ảnh bị mờ. Nhờ kiểm tra và hỗ trợ xử lý.','RESOLVED','Ống kính bám bụi','Làm sạch ống kính và kiểm tra hình ảnh',DATE_SUB(@v15_now,INTERVAL 5 HOUR),DATE_SUB(@v15_now,INTERVAL 2 HOUR),DATE_SUB(@v15_now,INTERVAL 1 HOUR),NULL,DATE_SUB(@v15_now,INTERVAL 8 HOUR),DATE_SUB(@v15_now,INTERVAL 1 HOUR),DATE(DATE_ADD(DATE_SUB(@v15_now,INTERVAL 2 HOUR),INTERVAL 7 HOUR)),0);
SET @v15_request_35 = LAST_INSERT_ID();
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_35,@v15_resident_5,NULL,'CREATED','V15 · CREATED',NULL,NULL,DATE_SUB(@v15_now,INTERVAL 8 HOUR));
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_35,@v15_resident_5,'CREATED','PENDING','V15 · PENDING',NULL,NULL,DATE_SUB(@v15_now,INTERVAL 7 HOUR));
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_35,@v15_admin,'PENDING','ASSIGNED','V15 · ASSIGNED',NULL,@v15_tech_3,DATE_SUB(@v15_now,INTERVAL 6 HOUR));
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_35,@v15_tech_3,'ASSIGNED','ACCEPTED','V15 · ACCEPTED',@v15_tech_3,@v15_tech_3,DATE_SUB(@v15_now,INTERVAL 5 HOUR));
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_35,@v15_tech_3,'ACCEPTED','IN_PROGRESS','V15 · IN_PROGRESS',@v15_tech_3,@v15_tech_3,DATE_SUB(@v15_now,INTERVAL 2 HOUR));
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_35,@v15_tech_3,'IN_PROGRESS','RESOLVED','Làm sạch ống kính và kiểm tra hình ảnh',@v15_tech_3,@v15_tech_3,DATE_SUB(@v15_now,INTERVAL 1 HOUR));
INSERT INTO maintenance_comments (request_id,user_id,content,created_at,updated_at) VALUES (@v15_request_35,@v15_tech_3,'Làm sạch ống kính và kiểm tra hình ảnh. Đã chạy thử và kiểm tra lại hoạt động.',DATE_SUB(@v15_now,INTERVAL 1 HOUR),DATE_SUB(@v15_now,INTERVAL 1 HOUR));

-- 36: Camera cửa ra vào / COMPLETED
INSERT INTO equipment_categories (name,description,active) VALUES ('Camera cửa ra vào','V15 · Quản lý kiểm tra, sửa chữa và bảo trì camera cửa ra vào',TRUE);
SET @v15_category_36 = LAST_INSERT_ID();
INSERT INTO technician_specializations (technician_id,category_id) VALUES (@v15_tech_4,@v15_category_36);
INSERT INTO equipment (code,name,description,location,technician_id,category_id,created_at,updated_at,status,location_id,owner_id) SELECT 'V15-DEMO-036','Camera Ezviz','Thiết bị căn hộ · Camera cửa ra vào',name,@v15_tech_4,@v15_category_36,DATE_SUB(@v15_now,INTERVAL 60 DAY),@v15_now,'ACTIVE',id,@v15_resident_6 FROM locations WHERE id=@v15_location_6;
SET @v15_equipment_36 = LAST_INSERT_ID();
SET @v15_due_36 = TIMESTAMP(DATE_ADD(@v15_today,INTERVAL 42 DAY),'02:00:00');
INSERT INTO maintenance_schedules (equipment_id,created_by,preferred_technician_id,name,description,interval_value,interval_unit,next_due_at,anchor_due_at,occurrence_index,status,created_at,updated_at,version) VALUES (@v15_equipment_36,@v15_admin,@v15_tech_4,'Bảo trì định kỳ · V15-DEMO-036','Bảo trì 6 tháng/lần: điều chỉnh vị trí và kiểm tra tín hiệu.',6,'MONTH',@v15_due_36,@v15_due_36,0,'ACTIVE',DATE_SUB(@v15_now,INTERVAL 60 DAY),@v15_now,0);
INSERT INTO maintenance_requests (equipment_id,requester_id,technician_id,request_type,title,description,status,actual_cause,resolution,accepted_at,started_at,resolved_at,completed_at,created_at,updated_at,work_date,version) VALUES (@v15_equipment_36,@v15_resident_6,@v15_tech_4,'CORRECTIVE','Kết nối chập chờn · V15-DEMO-036','Camera Ezviz tại căn hộ có hiện tượng: kết nối chập chờn. Nhờ kiểm tra và hỗ trợ xử lý.','COMPLETED','Tín hiệu wifi yếu','Điều chỉnh vị trí và kiểm tra tín hiệu',DATE_SUB(@v15_now,INTERVAL 77 HOUR),DATE_SUB(@v15_now,INTERVAL 74 HOUR),DATE_SUB(@v15_now,INTERVAL 73 HOUR),DATE_SUB(@v15_now,INTERVAL 72 HOUR),DATE_SUB(@v15_now,INTERVAL 80 HOUR),DATE_SUB(@v15_now,INTERVAL 72 HOUR),DATE(DATE_ADD(DATE_SUB(@v15_now,INTERVAL 74 HOUR),INTERVAL 7 HOUR)),0);
SET @v15_request_36 = LAST_INSERT_ID();
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_36,@v15_resident_6,NULL,'CREATED','V15 · CREATED',NULL,NULL,DATE_SUB(@v15_now,INTERVAL 80 HOUR));
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_36,@v15_resident_6,'CREATED','PENDING','V15 · PENDING',NULL,NULL,DATE_SUB(@v15_now,INTERVAL 79 HOUR));
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_36,@v15_admin,'PENDING','ASSIGNED','V15 · ASSIGNED',NULL,@v15_tech_4,DATE_SUB(@v15_now,INTERVAL 78 HOUR));
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_36,@v15_tech_4,'ASSIGNED','ACCEPTED','V15 · ACCEPTED',@v15_tech_4,@v15_tech_4,DATE_SUB(@v15_now,INTERVAL 77 HOUR));
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_36,@v15_tech_4,'ACCEPTED','IN_PROGRESS','V15 · IN_PROGRESS',@v15_tech_4,@v15_tech_4,DATE_SUB(@v15_now,INTERVAL 74 HOUR));
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_36,@v15_tech_4,'IN_PROGRESS','RESOLVED','Điều chỉnh vị trí và kiểm tra tín hiệu',@v15_tech_4,@v15_tech_4,DATE_SUB(@v15_now,INTERVAL 73 HOUR));
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_36,@v15_resident_6,'RESOLVED','COMPLETED','V15 · COMPLETED',@v15_tech_4,@v15_tech_4,DATE_SUB(@v15_now,INTERVAL 72 HOUR));
INSERT INTO maintenance_comments (request_id,user_id,content,created_at,updated_at) VALUES (@v15_request_36,@v15_tech_4,'Điều chỉnh vị trí và kiểm tra tín hiệu. Đã chạy thử và kiểm tra lại hoạt động.',DATE_SUB(@v15_now,INTERVAL 72 HOUR),DATE_SUB(@v15_now,INTERVAL 72 HOUR));
INSERT INTO maintenance_costs (request_id,created_by,cost_type,description,amount,status,reviewed_by,reviewed_at,review_note,created_at) VALUES (@v15_request_36,@v15_tech_4,'LABOR','Công kiểm tra và xử lý: Camera Ezviz',150000,'APPROVED',@v15_admin,DATE_SUB(@v15_now,INTERVAL 72 HOUR),'Quản trị viên đã duyệt chi phí.',DATE_SUB(@v15_now,INTERVAL 73 HOUR));
INSERT INTO maintenance_feedback (request_id,user_id,technician_id,rating,quality_rating,timeliness_rating,attitude_rating,expertise_rating,comment,created_at,updated_at) VALUES (@v15_request_36,@v15_resident_6,@v15_tech_4,5,5,5,5,5,'Thiết bị hoạt động ổn định, kỹ thuật viên hướng dẫn rõ ràng.',DATE_SUB(@v15_now,INTERVAL 72 HOUR),DATE_SUB(@v15_now,INTERVAL 72 HOUR));

-- 37: Bộ định tuyến wifi / COMPLETED
INSERT INTO equipment_categories (name,description,active) VALUES ('Bộ định tuyến wifi','V15 · Quản lý kiểm tra, sửa chữa và bảo trì bộ định tuyến wifi',TRUE);
SET @v15_category_37 = LAST_INSERT_ID();
INSERT INTO technician_specializations (technician_id,category_id) VALUES (@v15_tech_1,@v15_category_37);
INSERT INTO equipment (code,name,description,location,technician_id,category_id,created_at,updated_at,status,location_id,owner_id) SELECT 'V15-DEMO-037','Router TP-Link','Thiết bị căn hộ · Bộ định tuyến wifi',name,@v15_tech_1,@v15_category_37,DATE_SUB(@v15_now,INTERVAL 60 DAY),@v15_now,'ACTIVE',id,@v15_resident_1 FROM locations WHERE id=@v15_location_1;
SET @v15_equipment_37 = LAST_INSERT_ID();
SET @v15_due_37 = TIMESTAMP(DATE_ADD(@v15_today,INTERVAL 43 DAY),'02:00:00');
INSERT INTO maintenance_schedules (equipment_id,created_by,preferred_technician_id,name,description,interval_value,interval_unit,next_due_at,anchor_due_at,occurrence_index,status,created_at,updated_at,version) VALUES (@v15_equipment_37,@v15_admin,@v15_tech_1,'Bảo trì định kỳ · V15-DEMO-037','Bảo trì 6 tháng/lần: đổi kênh wifi và cập nhật cấu hình.',6,'MONTH',@v15_due_37,@v15_due_37,0,'ACTIVE',DATE_SUB(@v15_now,INTERVAL 60 DAY),@v15_now,0);
INSERT INTO maintenance_requests (equipment_id,requester_id,technician_id,request_type,title,description,status,actual_cause,resolution,accepted_at,started_at,resolved_at,completed_at,created_at,updated_at,work_date,version) VALUES (@v15_equipment_37,@v15_resident_1,@v15_tech_1,'CORRECTIVE','Tốc độ mạng giảm · V15-DEMO-037','Router TP-Link tại căn hộ có hiện tượng: tốc độ mạng giảm. Nhờ kiểm tra và hỗ trợ xử lý.','COMPLETED','Kênh wifi bị nhiễu','Đổi kênh wifi và cập nhật cấu hình',DATE_SUB(@v15_now,INTERVAL 77 HOUR),DATE_SUB(@v15_now,INTERVAL 74 HOUR),DATE_SUB(@v15_now,INTERVAL 73 HOUR),DATE_SUB(@v15_now,INTERVAL 72 HOUR),DATE_SUB(@v15_now,INTERVAL 80 HOUR),DATE_SUB(@v15_now,INTERVAL 72 HOUR),DATE(DATE_ADD(DATE_SUB(@v15_now,INTERVAL 74 HOUR),INTERVAL 7 HOUR)),0);
SET @v15_request_37 = LAST_INSERT_ID();
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_37,@v15_resident_1,NULL,'CREATED','V15 · CREATED',NULL,NULL,DATE_SUB(@v15_now,INTERVAL 80 HOUR));
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_37,@v15_resident_1,'CREATED','PENDING','V15 · PENDING',NULL,NULL,DATE_SUB(@v15_now,INTERVAL 79 HOUR));
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_37,@v15_admin,'PENDING','ASSIGNED','V15 · ASSIGNED',NULL,@v15_tech_1,DATE_SUB(@v15_now,INTERVAL 78 HOUR));
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_37,@v15_tech_1,'ASSIGNED','ACCEPTED','V15 · ACCEPTED',@v15_tech_1,@v15_tech_1,DATE_SUB(@v15_now,INTERVAL 77 HOUR));
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_37,@v15_tech_1,'ACCEPTED','IN_PROGRESS','V15 · IN_PROGRESS',@v15_tech_1,@v15_tech_1,DATE_SUB(@v15_now,INTERVAL 74 HOUR));
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_37,@v15_tech_1,'IN_PROGRESS','RESOLVED','Đổi kênh wifi và cập nhật cấu hình',@v15_tech_1,@v15_tech_1,DATE_SUB(@v15_now,INTERVAL 73 HOUR));
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_37,@v15_resident_1,'RESOLVED','COMPLETED','V15 · COMPLETED',@v15_tech_1,@v15_tech_1,DATE_SUB(@v15_now,INTERVAL 72 HOUR));
INSERT INTO maintenance_comments (request_id,user_id,content,created_at,updated_at) VALUES (@v15_request_37,@v15_tech_1,'Đổi kênh wifi và cập nhật cấu hình. Đã chạy thử và kiểm tra lại hoạt động.',DATE_SUB(@v15_now,INTERVAL 72 HOUR),DATE_SUB(@v15_now,INTERVAL 72 HOUR));
INSERT INTO maintenance_costs (request_id,created_by,cost_type,description,amount,status,reviewed_by,reviewed_at,review_note,created_at) VALUES (@v15_request_37,@v15_tech_1,'LABOR','Công kiểm tra và xử lý: Router TP-Link',150000,'APPROVED',@v15_admin,DATE_SUB(@v15_now,INTERVAL 72 HOUR),'Quản trị viên đã duyệt chi phí.',DATE_SUB(@v15_now,INTERVAL 73 HOUR));
INSERT INTO maintenance_feedback (request_id,user_id,technician_id,rating,quality_rating,timeliness_rating,attitude_rating,expertise_rating,comment,created_at,updated_at) VALUES (@v15_request_37,@v15_resident_1,@v15_tech_1,5,5,5,5,5,'Thiết bị hoạt động ổn định, kỹ thuật viên hướng dẫn rõ ràng.',DATE_SUB(@v15_now,INTERVAL 72 HOUR),DATE_SUB(@v15_now,INTERVAL 72 HOUR));

-- 38: Bộ mở rộng wifi / COMPLETED
INSERT INTO equipment_categories (name,description,active) VALUES ('Bộ mở rộng wifi','V15 · Quản lý kiểm tra, sửa chữa và bảo trì bộ mở rộng wifi',TRUE);
SET @v15_category_38 = LAST_INSERT_ID();
INSERT INTO technician_specializations (technician_id,category_id) VALUES (@v15_tech_2,@v15_category_38);
INSERT INTO equipment (code,name,description,location,technician_id,category_id,created_at,updated_at,status,location_id,owner_id) SELECT 'V15-DEMO-038','Wifi Mesh Deco','Thiết bị căn hộ · Bộ mở rộng wifi',name,@v15_tech_2,@v15_category_38,DATE_SUB(@v15_now,INTERVAL 60 DAY),@v15_now,'ACTIVE',id,@v15_resident_2 FROM locations WHERE id=@v15_location_2;
SET @v15_equipment_38 = LAST_INSERT_ID();
SET @v15_due_38 = TIMESTAMP(DATE_ADD(@v15_today,INTERVAL 44 DAY),'02:00:00');
INSERT INTO maintenance_schedules (equipment_id,created_by,preferred_technician_id,name,description,interval_value,interval_unit,next_due_at,anchor_due_at,occurrence_index,status,created_at,updated_at,version) VALUES (@v15_equipment_38,@v15_admin,@v15_tech_2,'Bảo trì định kỳ · V15-DEMO-038','Bảo trì 6 tháng/lần: điều chỉnh vị trí và kiểm tra đường truyền.',6,'MONTH',@v15_due_38,@v15_due_38,0,'ACTIVE',DATE_SUB(@v15_now,INTERVAL 60 DAY),@v15_now,0);
INSERT INTO maintenance_requests (equipment_id,requester_id,technician_id,request_type,title,description,status,actual_cause,resolution,accepted_at,started_at,resolved_at,completed_at,created_at,updated_at,work_date,version) VALUES (@v15_equipment_38,@v15_resident_2,@v15_tech_2,'CORRECTIVE','Vùng phủ sóng yếu · V15-DEMO-038','Wifi Mesh Deco tại căn hộ có hiện tượng: vùng phủ sóng yếu. Nhờ kiểm tra và hỗ trợ xử lý.','COMPLETED','Vị trí nút mesh chưa phù hợp','Điều chỉnh vị trí và kiểm tra đường truyền',DATE_SUB(@v15_now,INTERVAL 77 HOUR),DATE_SUB(@v15_now,INTERVAL 74 HOUR),DATE_SUB(@v15_now,INTERVAL 73 HOUR),DATE_SUB(@v15_now,INTERVAL 72 HOUR),DATE_SUB(@v15_now,INTERVAL 80 HOUR),DATE_SUB(@v15_now,INTERVAL 72 HOUR),DATE(DATE_ADD(DATE_SUB(@v15_now,INTERVAL 74 HOUR),INTERVAL 7 HOUR)),0);
SET @v15_request_38 = LAST_INSERT_ID();
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_38,@v15_resident_2,NULL,'CREATED','V15 · CREATED',NULL,NULL,DATE_SUB(@v15_now,INTERVAL 80 HOUR));
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_38,@v15_resident_2,'CREATED','PENDING','V15 · PENDING',NULL,NULL,DATE_SUB(@v15_now,INTERVAL 79 HOUR));
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_38,@v15_admin,'PENDING','ASSIGNED','V15 · ASSIGNED',NULL,@v15_tech_2,DATE_SUB(@v15_now,INTERVAL 78 HOUR));
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_38,@v15_tech_2,'ASSIGNED','ACCEPTED','V15 · ACCEPTED',@v15_tech_2,@v15_tech_2,DATE_SUB(@v15_now,INTERVAL 77 HOUR));
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_38,@v15_tech_2,'ACCEPTED','IN_PROGRESS','V15 · IN_PROGRESS',@v15_tech_2,@v15_tech_2,DATE_SUB(@v15_now,INTERVAL 74 HOUR));
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_38,@v15_tech_2,'IN_PROGRESS','RESOLVED','Điều chỉnh vị trí và kiểm tra đường truyền',@v15_tech_2,@v15_tech_2,DATE_SUB(@v15_now,INTERVAL 73 HOUR));
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_38,@v15_resident_2,'RESOLVED','COMPLETED','V15 · COMPLETED',@v15_tech_2,@v15_tech_2,DATE_SUB(@v15_now,INTERVAL 72 HOUR));
INSERT INTO maintenance_comments (request_id,user_id,content,created_at,updated_at) VALUES (@v15_request_38,@v15_tech_2,'Điều chỉnh vị trí và kiểm tra đường truyền. Đã chạy thử và kiểm tra lại hoạt động.',DATE_SUB(@v15_now,INTERVAL 72 HOUR),DATE_SUB(@v15_now,INTERVAL 72 HOUR));
INSERT INTO maintenance_costs (request_id,created_by,cost_type,description,amount,status,reviewed_by,reviewed_at,review_note,created_at) VALUES (@v15_request_38,@v15_tech_2,'LABOR','Công kiểm tra và xử lý: Wifi Mesh Deco',150000,'APPROVED',@v15_admin,DATE_SUB(@v15_now,INTERVAL 72 HOUR),'Quản trị viên đã duyệt chi phí.',DATE_SUB(@v15_now,INTERVAL 73 HOUR));
INSERT INTO maintenance_feedback (request_id,user_id,technician_id,rating,quality_rating,timeliness_rating,attitude_rating,expertise_rating,comment,created_at,updated_at) VALUES (@v15_request_38,@v15_resident_2,@v15_tech_2,5,5,5,5,5,'Thiết bị hoạt động ổn định, kỹ thuật viên hướng dẫn rõ ràng.',DATE_SUB(@v15_now,INTERVAL 72 HOUR),DATE_SUB(@v15_now,INTERVAL 72 HOUR));

-- 39: Tivi phòng khách / COMPLETED
INSERT INTO equipment_categories (name,description,active) VALUES ('Tivi phòng khách','V15 · Quản lý kiểm tra, sửa chữa và bảo trì tivi phòng khách',TRUE);
SET @v15_category_39 = LAST_INSERT_ID();
INSERT INTO technician_specializations (technician_id,category_id) VALUES (@v15_tech_3,@v15_category_39);
INSERT INTO equipment (code,name,description,location,technician_id,category_id,created_at,updated_at,status,location_id,owner_id) SELECT 'V15-DEMO-039','Tivi Samsung','Thiết bị căn hộ · Tivi phòng khách',name,@v15_tech_3,@v15_category_39,DATE_SUB(@v15_now,INTERVAL 60 DAY),@v15_now,'ACTIVE',id,@v15_resident_3 FROM locations WHERE id=@v15_location_3;
SET @v15_equipment_39 = LAST_INSERT_ID();
SET @v15_due_39 = TIMESTAMP(DATE_ADD(@v15_today,INTERVAL 45 DAY),'02:00:00');
INSERT INTO maintenance_schedules (equipment_id,created_by,preferred_technician_id,name,description,interval_value,interval_unit,next_due_at,anchor_due_at,occurrence_index,status,created_at,updated_at,version) VALUES (@v15_equipment_39,@v15_admin,@v15_tech_3,'Bảo trì định kỳ · V15-DEMO-039','Bảo trì 6 tháng/lần: hiệu chỉnh độ sáng và kiểm tra hình ảnh.',6,'MONTH',@v15_due_39,@v15_due_39,0,'ACTIVE',DATE_SUB(@v15_now,INTERVAL 60 DAY),@v15_now,0);
INSERT INTO maintenance_requests (equipment_id,requester_id,technician_id,request_type,title,description,status,actual_cause,resolution,accepted_at,started_at,resolved_at,completed_at,created_at,updated_at,work_date,version) VALUES (@v15_equipment_39,@v15_resident_3,@v15_tech_3,'CORRECTIVE','Hình ảnh quá tối · V15-DEMO-039','Tivi Samsung tại căn hộ có hiện tượng: hình ảnh quá tối. Nhờ kiểm tra và hỗ trợ xử lý.','COMPLETED','Chế độ tiết kiệm điện đang bật','Hiệu chỉnh độ sáng và kiểm tra hình ảnh',DATE_SUB(@v15_now,INTERVAL 77 HOUR),DATE_SUB(@v15_now,INTERVAL 74 HOUR),DATE_SUB(@v15_now,INTERVAL 73 HOUR),DATE_SUB(@v15_now,INTERVAL 72 HOUR),DATE_SUB(@v15_now,INTERVAL 80 HOUR),DATE_SUB(@v15_now,INTERVAL 72 HOUR),DATE(DATE_ADD(DATE_SUB(@v15_now,INTERVAL 74 HOUR),INTERVAL 7 HOUR)),0);
SET @v15_request_39 = LAST_INSERT_ID();
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_39,@v15_resident_3,NULL,'CREATED','V15 · CREATED',NULL,NULL,DATE_SUB(@v15_now,INTERVAL 80 HOUR));
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_39,@v15_resident_3,'CREATED','PENDING','V15 · PENDING',NULL,NULL,DATE_SUB(@v15_now,INTERVAL 79 HOUR));
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_39,@v15_admin,'PENDING','ASSIGNED','V15 · ASSIGNED',NULL,@v15_tech_3,DATE_SUB(@v15_now,INTERVAL 78 HOUR));
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_39,@v15_tech_3,'ASSIGNED','ACCEPTED','V15 · ACCEPTED',@v15_tech_3,@v15_tech_3,DATE_SUB(@v15_now,INTERVAL 77 HOUR));
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_39,@v15_tech_3,'ACCEPTED','IN_PROGRESS','V15 · IN_PROGRESS',@v15_tech_3,@v15_tech_3,DATE_SUB(@v15_now,INTERVAL 74 HOUR));
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_39,@v15_tech_3,'IN_PROGRESS','RESOLVED','Hiệu chỉnh độ sáng và kiểm tra hình ảnh',@v15_tech_3,@v15_tech_3,DATE_SUB(@v15_now,INTERVAL 73 HOUR));
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_39,@v15_resident_3,'RESOLVED','COMPLETED','V15 · COMPLETED',@v15_tech_3,@v15_tech_3,DATE_SUB(@v15_now,INTERVAL 72 HOUR));
INSERT INTO maintenance_comments (request_id,user_id,content,created_at,updated_at) VALUES (@v15_request_39,@v15_tech_3,'Hiệu chỉnh độ sáng và kiểm tra hình ảnh. Đã chạy thử và kiểm tra lại hoạt động.',DATE_SUB(@v15_now,INTERVAL 72 HOUR),DATE_SUB(@v15_now,INTERVAL 72 HOUR));
INSERT INTO maintenance_costs (request_id,created_by,cost_type,description,amount,status,reviewed_by,reviewed_at,review_note,created_at) VALUES (@v15_request_39,@v15_tech_3,'LABOR','Công kiểm tra và xử lý: Tivi Samsung',150000,'APPROVED',@v15_admin,DATE_SUB(@v15_now,INTERVAL 72 HOUR),'Quản trị viên đã duyệt chi phí.',DATE_SUB(@v15_now,INTERVAL 73 HOUR));
INSERT INTO maintenance_feedback (request_id,user_id,technician_id,rating,quality_rating,timeliness_rating,attitude_rating,expertise_rating,comment,created_at,updated_at) VALUES (@v15_request_39,@v15_resident_3,@v15_tech_3,5,5,5,5,5,'Thiết bị hoạt động ổn định, kỹ thuật viên hướng dẫn rõ ràng.',DATE_SUB(@v15_now,INTERVAL 72 HOUR),DATE_SUB(@v15_now,INTERVAL 72 HOUR));

-- 40: Loa thanh / COMPLETED
INSERT INTO equipment_categories (name,description,active) VALUES ('Loa thanh','V15 · Quản lý kiểm tra, sửa chữa và bảo trì loa thanh',TRUE);
SET @v15_category_40 = LAST_INSERT_ID();
INSERT INTO technician_specializations (technician_id,category_id) VALUES (@v15_tech_4,@v15_category_40);
INSERT INTO equipment (code,name,description,location,technician_id,category_id,created_at,updated_at,status,location_id,owner_id) SELECT 'V15-DEMO-040','Loa thanh Sony','Thiết bị căn hộ · Loa thanh',name,@v15_tech_4,@v15_category_40,DATE_SUB(@v15_now,INTERVAL 60 DAY),@v15_now,'ACTIVE',id,@v15_resident_4 FROM locations WHERE id=@v15_location_4;
SET @v15_equipment_40 = LAST_INSERT_ID();
SET @v15_due_40 = TIMESTAMP(DATE_ADD(@v15_today,INTERVAL 46 DAY),'02:00:00');
INSERT INTO maintenance_schedules (equipment_id,created_by,preferred_technician_id,name,description,interval_value,interval_unit,next_due_at,anchor_due_at,occurrence_index,status,created_at,updated_at,version) VALUES (@v15_equipment_40,@v15_admin,@v15_tech_4,'Bảo trì định kỳ · V15-DEMO-040','Bảo trì 6 tháng/lần: chọn đầu vào hdmi arc và kiểm tra âm thanh.',6,'MONTH',@v15_due_40,@v15_due_40,0,'ACTIVE',DATE_SUB(@v15_now,INTERVAL 60 DAY),@v15_now,0);
INSERT INTO maintenance_requests (equipment_id,requester_id,technician_id,request_type,title,description,status,actual_cause,resolution,accepted_at,started_at,resolved_at,completed_at,created_at,updated_at,work_date,version) VALUES (@v15_equipment_40,@v15_resident_4,@v15_tech_4,'CORRECTIVE','Không nghe âm thanh tivi · V15-DEMO-040','Loa thanh Sony tại căn hộ có hiện tượng: không nghe âm thanh tivi. Nhờ kiểm tra và hỗ trợ xử lý.','COMPLETED','Cấu hình đầu vào chưa đúng','Chọn đầu vào HDMI ARC và kiểm tra âm thanh',DATE_SUB(@v15_now,INTERVAL 77 HOUR),DATE_SUB(@v15_now,INTERVAL 74 HOUR),DATE_SUB(@v15_now,INTERVAL 73 HOUR),DATE_SUB(@v15_now,INTERVAL 72 HOUR),DATE_SUB(@v15_now,INTERVAL 80 HOUR),DATE_SUB(@v15_now,INTERVAL 72 HOUR),DATE(DATE_ADD(DATE_SUB(@v15_now,INTERVAL 74 HOUR),INTERVAL 7 HOUR)),0);
SET @v15_request_40 = LAST_INSERT_ID();
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_40,@v15_resident_4,NULL,'CREATED','V15 · CREATED',NULL,NULL,DATE_SUB(@v15_now,INTERVAL 80 HOUR));
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_40,@v15_resident_4,'CREATED','PENDING','V15 · PENDING',NULL,NULL,DATE_SUB(@v15_now,INTERVAL 79 HOUR));
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_40,@v15_admin,'PENDING','ASSIGNED','V15 · ASSIGNED',NULL,@v15_tech_4,DATE_SUB(@v15_now,INTERVAL 78 HOUR));
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_40,@v15_tech_4,'ASSIGNED','ACCEPTED','V15 · ACCEPTED',@v15_tech_4,@v15_tech_4,DATE_SUB(@v15_now,INTERVAL 77 HOUR));
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_40,@v15_tech_4,'ACCEPTED','IN_PROGRESS','V15 · IN_PROGRESS',@v15_tech_4,@v15_tech_4,DATE_SUB(@v15_now,INTERVAL 74 HOUR));
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_40,@v15_tech_4,'IN_PROGRESS','RESOLVED','Chọn đầu vào HDMI ARC và kiểm tra âm thanh',@v15_tech_4,@v15_tech_4,DATE_SUB(@v15_now,INTERVAL 73 HOUR));
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_40,@v15_resident_4,'RESOLVED','COMPLETED','V15 · COMPLETED',@v15_tech_4,@v15_tech_4,DATE_SUB(@v15_now,INTERVAL 72 HOUR));
INSERT INTO maintenance_comments (request_id,user_id,content,created_at,updated_at) VALUES (@v15_request_40,@v15_tech_4,'Chọn đầu vào HDMI ARC và kiểm tra âm thanh. Đã chạy thử và kiểm tra lại hoạt động.',DATE_SUB(@v15_now,INTERVAL 72 HOUR),DATE_SUB(@v15_now,INTERVAL 72 HOUR));
INSERT INTO maintenance_costs (request_id,created_by,cost_type,description,amount,status,reviewed_by,reviewed_at,review_note,created_at) VALUES (@v15_request_40,@v15_tech_4,'LABOR','Công kiểm tra và xử lý: Loa thanh Sony',150000,'APPROVED',@v15_admin,DATE_SUB(@v15_now,INTERVAL 72 HOUR),'Quản trị viên đã duyệt chi phí.',DATE_SUB(@v15_now,INTERVAL 73 HOUR));
INSERT INTO maintenance_feedback (request_id,user_id,technician_id,rating,quality_rating,timeliness_rating,attitude_rating,expertise_rating,comment,created_at,updated_at) VALUES (@v15_request_40,@v15_resident_4,@v15_tech_4,5,5,5,5,5,'Thiết bị hoạt động ổn định, kỹ thuật viên hướng dẫn rõ ràng.',DATE_SUB(@v15_now,INTERVAL 72 HOUR),DATE_SUB(@v15_now,INTERVAL 72 HOUR));

-- 41: Ổ cắm thông minh / CANCELLED
INSERT INTO equipment_categories (name,description,active) VALUES ('Ổ cắm thông minh','V15 · Quản lý kiểm tra, sửa chữa và bảo trì ổ cắm thông minh',TRUE);
SET @v15_category_41 = LAST_INSERT_ID();
INSERT INTO technician_specializations (technician_id,category_id) VALUES (@v15_tech_1,@v15_category_41);
INSERT INTO equipment (code,name,description,location,technician_id,category_id,created_at,updated_at,status,location_id,owner_id) SELECT 'V15-DEMO-041','Ổ cắm Xiaomi','Thiết bị căn hộ · Ổ cắm thông minh',name,@v15_tech_1,@v15_category_41,DATE_SUB(@v15_now,INTERVAL 60 DAY),@v15_now,'ACTIVE',id,@v15_resident_5 FROM locations WHERE id=@v15_location_5;
SET @v15_equipment_41 = LAST_INSERT_ID();
SET @v15_due_41 = TIMESTAMP(DATE_ADD(@v15_today,INTERVAL 47 DAY),'02:00:00');
INSERT INTO maintenance_schedules (equipment_id,created_by,preferred_technician_id,name,description,interval_value,interval_unit,next_due_at,anchor_due_at,occurrence_index,status,created_at,updated_at,version) VALUES (@v15_equipment_41,@v15_admin,@v15_tech_1,'Bảo trì định kỳ · V15-DEMO-041','Bảo trì 6 tháng/lần: kết nối lại wifi và thử bật tắt.',6,'MONTH',@v15_due_41,@v15_due_41,0,'ACTIVE',DATE_SUB(@v15_now,INTERVAL 60 DAY),@v15_now,0);
INSERT INTO maintenance_requests (equipment_id,requester_id,technician_id,request_type,title,description,status,actual_cause,resolution,accepted_at,started_at,resolved_at,completed_at,created_at,updated_at,work_date,version) VALUES (@v15_equipment_41,@v15_resident_5,NULL,'CORRECTIVE','Không điều khiển từ ứng dụng · V15-DEMO-041','Ổ cắm Xiaomi tại căn hộ có hiện tượng: không điều khiển từ ứng dụng. Nhờ kiểm tra và hỗ trợ xử lý.','CANCELLED',NULL,NULL,NULL,NULL,NULL,NULL,DATE_SUB(@v15_now,INTERVAL 8 HOUR),DATE_SUB(@v15_now,INTERVAL 1 HOUR),NULL,0);
SET @v15_request_41 = LAST_INSERT_ID();
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_41,@v15_resident_5,NULL,'CREATED','V15 · CREATED',NULL,NULL,DATE_SUB(@v15_now,INTERVAL 8 HOUR));
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_41,@v15_resident_5,'CREATED','CANCELLED','Cư dân hủy do không còn nhu cầu xử lý.',NULL,NULL,DATE_SUB(@v15_now,INTERVAL 1 HOUR));

-- 42: Công tắc thông minh / CANCELLED
INSERT INTO equipment_categories (name,description,active) VALUES ('Công tắc thông minh','V15 · Quản lý kiểm tra, sửa chữa và bảo trì công tắc thông minh',TRUE);
SET @v15_category_42 = LAST_INSERT_ID();
INSERT INTO technician_specializations (technician_id,category_id) VALUES (@v15_tech_2,@v15_category_42);
INSERT INTO equipment (code,name,description,location,technician_id,category_id,created_at,updated_at,status,location_id,owner_id) SELECT 'V15-DEMO-042','Công tắc Lumi','Thiết bị căn hộ · Công tắc thông minh',name,@v15_tech_2,@v15_category_42,DATE_SUB(@v15_now,INTERVAL 60 DAY),@v15_now,'ACTIVE',id,@v15_resident_6 FROM locations WHERE id=@v15_location_6;
SET @v15_equipment_42 = LAST_INSERT_ID();
SET @v15_due_42 = TIMESTAMP(DATE_ADD(@v15_today,INTERVAL 48 DAY),'02:00:00');
INSERT INTO maintenance_schedules (equipment_id,created_by,preferred_technician_id,name,description,interval_value,interval_unit,next_due_at,anchor_due_at,occurrence_index,status,created_at,updated_at,version) VALUES (@v15_equipment_42,@v15_admin,@v15_tech_2,'Bảo trì định kỳ · V15-DEMO-042','Bảo trì 6 tháng/lần: cập nhật múi giờ và kiểm tra lịch hẹn.',6,'MONTH',@v15_due_42,@v15_due_42,0,'ACTIVE',DATE_SUB(@v15_now,INTERVAL 60 DAY),@v15_now,0);
INSERT INTO maintenance_requests (equipment_id,requester_id,technician_id,request_type,title,description,status,actual_cause,resolution,accepted_at,started_at,resolved_at,completed_at,created_at,updated_at,work_date,version) VALUES (@v15_equipment_42,@v15_resident_6,NULL,'CORRECTIVE','Lịch hẹn chưa hoạt động · V15-DEMO-042','Công tắc Lumi tại căn hộ có hiện tượng: lịch hẹn chưa hoạt động. Nhờ kiểm tra và hỗ trợ xử lý.','CANCELLED',NULL,NULL,NULL,NULL,NULL,NULL,DATE_SUB(@v15_now,INTERVAL 8 HOUR),DATE_SUB(@v15_now,INTERVAL 1 HOUR),NULL,0);
SET @v15_request_42 = LAST_INSERT_ID();
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_42,@v15_resident_6,NULL,'CREATED','V15 · CREATED',NULL,NULL,DATE_SUB(@v15_now,INTERVAL 8 HOUR));
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_42,@v15_resident_6,'CREATED','CANCELLED','Cư dân hủy do không còn nhu cầu xử lý.',NULL,NULL,DATE_SUB(@v15_now,INTERVAL 1 HOUR));

-- 43: Đèn trần LED / CANCELLED
INSERT INTO equipment_categories (name,description,active) VALUES ('Đèn trần LED','V15 · Quản lý kiểm tra, sửa chữa và bảo trì đèn trần led',TRUE);
SET @v15_category_43 = LAST_INSERT_ID();
INSERT INTO technician_specializations (technician_id,category_id) VALUES (@v15_tech_3,@v15_category_43);
INSERT INTO equipment (code,name,description,location,technician_id,category_id,created_at,updated_at,status,location_id,owner_id) SELECT 'V15-DEMO-043','Đèn trần Rạng Đông','Thiết bị căn hộ · Đèn trần LED',name,@v15_tech_3,@v15_category_43,DATE_SUB(@v15_now,INTERVAL 60 DAY),@v15_now,'ACTIVE',id,@v15_resident_1 FROM locations WHERE id=@v15_location_1;
SET @v15_equipment_43 = LAST_INSERT_ID();
SET @v15_due_43 = TIMESTAMP(DATE_ADD(@v15_today,INTERVAL 49 DAY),'02:00:00');
INSERT INTO maintenance_schedules (equipment_id,created_by,preferred_technician_id,name,description,interval_value,interval_unit,next_due_at,anchor_due_at,occurrence_index,status,created_at,updated_at,version) VALUES (@v15_equipment_43,@v15_admin,@v15_tech_3,'Bảo trì định kỳ · V15-DEMO-043','Bảo trì 6 tháng/lần: ngắt điện, siết lại đầu nối và chạy thử.',6,'MONTH',@v15_due_43,@v15_due_43,0,'ACTIVE',DATE_SUB(@v15_now,INTERVAL 60 DAY),@v15_now,0);
INSERT INTO maintenance_requests (equipment_id,requester_id,technician_id,request_type,title,description,status,actual_cause,resolution,accepted_at,started_at,resolved_at,completed_at,created_at,updated_at,work_date,version) VALUES (@v15_equipment_43,@v15_resident_1,NULL,'CORRECTIVE','Độ sáng không ổn định · V15-DEMO-043','Đèn trần Rạng Đông tại căn hộ có hiện tượng: độ sáng không ổn định. Nhờ kiểm tra và hỗ trợ xử lý.','CANCELLED',NULL,NULL,NULL,NULL,NULL,NULL,DATE_SUB(@v15_now,INTERVAL 8 HOUR),DATE_SUB(@v15_now,INTERVAL 1 HOUR),NULL,0);
SET @v15_request_43 = LAST_INSERT_ID();
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_43,@v15_resident_1,NULL,'CREATED','V15 · CREATED',NULL,NULL,DATE_SUB(@v15_now,INTERVAL 8 HOUR));
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_43,@v15_resident_1,'CREATED','CANCELLED','Cư dân hủy do không còn nhu cầu xử lý.',NULL,NULL,DATE_SUB(@v15_now,INTERVAL 1 HOUR));

-- 44: Đèn bàn LED / CANCELLED
INSERT INTO equipment_categories (name,description,active) VALUES ('Đèn bàn LED','V15 · Quản lý kiểm tra, sửa chữa và bảo trì đèn bàn led',TRUE);
SET @v15_category_44 = LAST_INSERT_ID();
INSERT INTO technician_specializations (technician_id,category_id) VALUES (@v15_tech_4,@v15_category_44);
INSERT INTO equipment (code,name,description,location,technician_id,category_id,created_at,updated_at,status,location_id,owner_id) SELECT 'V15-DEMO-044','Đèn bàn Điện Quang','Thiết bị căn hộ · Đèn bàn LED',name,@v15_tech_4,@v15_category_44,DATE_SUB(@v15_now,INTERVAL 60 DAY),@v15_now,'ACTIVE',id,@v15_resident_2 FROM locations WHERE id=@v15_location_2;
SET @v15_equipment_44 = LAST_INSERT_ID();
SET @v15_due_44 = TIMESTAMP(DATE_ADD(@v15_today,INTERVAL 50 DAY),'02:00:00');
INSERT INTO maintenance_schedules (equipment_id,created_by,preferred_technician_id,name,description,interval_value,interval_unit,next_due_at,anchor_due_at,occurrence_index,status,created_at,updated_at,version) VALUES (@v15_equipment_44,@v15_admin,@v15_tech_4,'Bảo trì định kỳ · V15-DEMO-044','Bảo trì 6 tháng/lần: kiểm tra giắc nguồn và thử các mức sáng.',6,'MONTH',@v15_due_44,@v15_due_44,0,'ACTIVE',DATE_SUB(@v15_now,INTERVAL 60 DAY),@v15_now,0);
INSERT INTO maintenance_requests (equipment_id,requester_id,technician_id,request_type,title,description,status,actual_cause,resolution,accepted_at,started_at,resolved_at,completed_at,created_at,updated_at,work_date,version) VALUES (@v15_equipment_44,@v15_resident_2,NULL,'CORRECTIVE','Đèn không sáng · V15-DEMO-044','Đèn bàn Điện Quang tại căn hộ có hiện tượng: đèn không sáng. Nhờ kiểm tra và hỗ trợ xử lý.','CANCELLED',NULL,NULL,NULL,NULL,NULL,NULL,DATE_SUB(@v15_now,INTERVAL 8 HOUR),DATE_SUB(@v15_now,INTERVAL 1 HOUR),NULL,0);
SET @v15_request_44 = LAST_INSERT_ID();
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_44,@v15_resident_2,NULL,'CREATED','V15 · CREATED',NULL,NULL,DATE_SUB(@v15_now,INTERVAL 8 HOUR));
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_44,@v15_resident_2,'CREATED','CANCELLED','Cư dân hủy do không còn nhu cầu xử lý.',NULL,NULL,DATE_SUB(@v15_now,INTERVAL 1 HOUR));

-- 45: Cảm biến khói gia đình / CANCELLED
INSERT INTO equipment_categories (name,description,active) VALUES ('Cảm biến khói gia đình','V15 · Quản lý kiểm tra, sửa chữa và bảo trì cảm biến khói gia đình',TRUE);
SET @v15_category_45 = LAST_INSERT_ID();
INSERT INTO technician_specializations (technician_id,category_id) VALUES (@v15_tech_1,@v15_category_45);
INSERT INTO equipment (code,name,description,location,technician_id,category_id,created_at,updated_at,status,location_id,owner_id) SELECT 'V15-DEMO-045','Cảm biến khói Kidde','Thiết bị căn hộ · Cảm biến khói gia đình',name,@v15_tech_1,@v15_category_45,DATE_SUB(@v15_now,INTERVAL 60 DAY),@v15_now,'ACTIVE',id,@v15_resident_3 FROM locations WHERE id=@v15_location_3;
SET @v15_equipment_45 = LAST_INSERT_ID();
SET @v15_due_45 = TIMESTAMP(DATE_ADD(@v15_today,INTERVAL 51 DAY),'02:00:00');
INSERT INTO maintenance_schedules (equipment_id,created_by,preferred_technician_id,name,description,interval_value,interval_unit,next_due_at,anchor_due_at,occurrence_index,status,created_at,updated_at,version) VALUES (@v15_equipment_45,@v15_admin,@v15_tech_1,'Bảo trì định kỳ · V15-DEMO-045','Bảo trì 6 tháng/lần: thay pin và chạy chức năng tự kiểm tra.',6,'MONTH',@v15_due_45,@v15_due_45,0,'ACTIVE',DATE_SUB(@v15_now,INTERVAL 60 DAY),@v15_now,0);
INSERT INTO maintenance_requests (equipment_id,requester_id,technician_id,request_type,title,description,status,actual_cause,resolution,accepted_at,started_at,resolved_at,completed_at,created_at,updated_at,work_date,version) VALUES (@v15_equipment_45,@v15_resident_3,NULL,'CORRECTIVE','Thiết bị báo pin yếu · V15-DEMO-045','Cảm biến khói Kidde tại căn hộ có hiện tượng: thiết bị báo pin yếu. Nhờ kiểm tra và hỗ trợ xử lý.','CANCELLED',NULL,NULL,NULL,NULL,NULL,NULL,DATE_SUB(@v15_now,INTERVAL 8 HOUR),DATE_SUB(@v15_now,INTERVAL 1 HOUR),NULL,0);
SET @v15_request_45 = LAST_INSERT_ID();
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_45,@v15_resident_3,NULL,'CREATED','V15 · CREATED',NULL,NULL,DATE_SUB(@v15_now,INTERVAL 8 HOUR));
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_45,@v15_resident_3,'CREATED','CANCELLED','Cư dân hủy do không còn nhu cầu xử lý.',NULL,NULL,DATE_SUB(@v15_now,INTERVAL 1 HOUR));

-- 46: Cảm biến rò nước / SELF_RESOLVED
INSERT INTO equipment_categories (name,description,active) VALUES ('Cảm biến rò nước','V15 · Quản lý kiểm tra, sửa chữa và bảo trì cảm biến rò nước',TRUE);
SET @v15_category_46 = LAST_INSERT_ID();
INSERT INTO technician_specializations (technician_id,category_id) VALUES (@v15_tech_2,@v15_category_46);
INSERT INTO equipment (code,name,description,location,technician_id,category_id,created_at,updated_at,status,location_id,owner_id) SELECT 'V15-DEMO-046','Cảm biến nước Aqara','Thiết bị căn hộ · Cảm biến rò nước',name,@v15_tech_2,@v15_category_46,DATE_SUB(@v15_now,INTERVAL 60 DAY),@v15_now,'ACTIVE',id,@v15_resident_4 FROM locations WHERE id=@v15_location_4;
SET @v15_equipment_46 = LAST_INSERT_ID();
SET @v15_due_46 = TIMESTAMP(DATE_ADD(@v15_today,INTERVAL 52 DAY),'02:00:00');
INSERT INTO maintenance_schedules (equipment_id,created_by,preferred_technician_id,name,description,interval_value,interval_unit,next_due_at,anchor_due_at,occurrence_index,status,created_at,updated_at,version) VALUES (@v15_equipment_46,@v15_admin,@v15_tech_2,'Bảo trì định kỳ · V15-DEMO-046','Bảo trì 6 tháng/lần: thay pin và kiểm tra kết nối.',6,'MONTH',@v15_due_46,@v15_due_46,0,'ACTIVE',DATE_SUB(@v15_now,INTERVAL 60 DAY),@v15_now,0);
INSERT INTO maintenance_requests (equipment_id,requester_id,technician_id,request_type,title,description,status,actual_cause,resolution,accepted_at,started_at,resolved_at,completed_at,created_at,updated_at,work_date,version) VALUES (@v15_equipment_46,@v15_resident_4,NULL,'CORRECTIVE','Ứng dụng không nhận trạng thái · V15-DEMO-046','Cảm biến nước Aqara tại căn hộ có hiện tượng: ứng dụng không nhận trạng thái. Nhờ kiểm tra và hỗ trợ xử lý.','SELF_RESOLVED',NULL,'Thay pin và kiểm tra kết nối',NULL,NULL,DATE_SUB(@v15_now,INTERVAL 1 HOUR),DATE_SUB(@v15_now,INTERVAL 1 HOUR),DATE_SUB(@v15_now,INTERVAL 8 HOUR),DATE_SUB(@v15_now,INTERVAL 1 HOUR),NULL,0);
SET @v15_request_46 = LAST_INSERT_ID();
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_46,@v15_resident_4,NULL,'CREATED','V15 · CREATED',NULL,NULL,DATE_SUB(@v15_now,INTERVAL 8 HOUR));
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_46,@v15_resident_4,'CREATED','SELF_RESOLVED','Thay pin và kiểm tra kết nối',NULL,NULL,DATE_SUB(@v15_now,INTERVAL 1 HOUR));

-- 47: Robot hút bụi / SELF_RESOLVED
INSERT INTO equipment_categories (name,description,active) VALUES ('Robot hút bụi','V15 · Quản lý kiểm tra, sửa chữa và bảo trì robot hút bụi',TRUE);
SET @v15_category_47 = LAST_INSERT_ID();
INSERT INTO technician_specializations (technician_id,category_id) VALUES (@v15_tech_3,@v15_category_47);
INSERT INTO equipment (code,name,description,location,technician_id,category_id,created_at,updated_at,status,location_id,owner_id) SELECT 'V15-DEMO-047','Robot Roborock','Thiết bị căn hộ · Robot hút bụi',name,@v15_tech_3,@v15_category_47,DATE_SUB(@v15_now,INTERVAL 60 DAY),@v15_now,'ACTIVE',id,@v15_resident_5 FROM locations WHERE id=@v15_location_5;
SET @v15_equipment_47 = LAST_INSERT_ID();
SET @v15_due_47 = TIMESTAMP(DATE_ADD(@v15_today,INTERVAL 53 DAY),'02:00:00');
INSERT INTO maintenance_schedules (equipment_id,created_by,preferred_technician_id,name,description,interval_value,interval_unit,next_due_at,anchor_due_at,occurrence_index,status,created_at,updated_at,version) VALUES (@v15_equipment_47,@v15_admin,@v15_tech_3,'Bảo trì định kỳ · V15-DEMO-047','Bảo trì 6 tháng/lần: vệ sinh hộp bụi và bộ lọc.',6,'MONTH',@v15_due_47,@v15_due_47,0,'ACTIVE',DATE_SUB(@v15_now,INTERVAL 60 DAY),@v15_now,0);
INSERT INTO maintenance_requests (equipment_id,requester_id,technician_id,request_type,title,description,status,actual_cause,resolution,accepted_at,started_at,resolved_at,completed_at,created_at,updated_at,work_date,version) VALUES (@v15_equipment_47,@v15_resident_5,NULL,'CORRECTIVE','Lực hút giảm · V15-DEMO-047','Robot Roborock tại căn hộ có hiện tượng: lực hút giảm. Nhờ kiểm tra và hỗ trợ xử lý.','SELF_RESOLVED',NULL,'Vệ sinh hộp bụi và bộ lọc',NULL,NULL,DATE_SUB(@v15_now,INTERVAL 1 HOUR),DATE_SUB(@v15_now,INTERVAL 1 HOUR),DATE_SUB(@v15_now,INTERVAL 8 HOUR),DATE_SUB(@v15_now,INTERVAL 1 HOUR),NULL,0);
SET @v15_request_47 = LAST_INSERT_ID();
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_47,@v15_resident_5,NULL,'CREATED','V15 · CREATED',NULL,NULL,DATE_SUB(@v15_now,INTERVAL 8 HOUR));
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_47,@v15_resident_5,'CREATED','SELF_RESOLVED','Vệ sinh hộp bụi và bộ lọc',NULL,NULL,DATE_SUB(@v15_now,INTERVAL 1 HOUR));

-- 48: Máy hút bụi cầm tay / SELF_RESOLVED
INSERT INTO equipment_categories (name,description,active) VALUES ('Máy hút bụi cầm tay','V15 · Quản lý kiểm tra, sửa chữa và bảo trì máy hút bụi cầm tay',TRUE);
SET @v15_category_48 = LAST_INSERT_ID();
INSERT INTO technician_specializations (technician_id,category_id) VALUES (@v15_tech_4,@v15_category_48);
INSERT INTO equipment (code,name,description,location,technician_id,category_id,created_at,updated_at,status,location_id,owner_id) SELECT 'V15-DEMO-048','Máy hút bụi Dyson','Thiết bị căn hộ · Máy hút bụi cầm tay',name,@v15_tech_4,@v15_category_48,DATE_SUB(@v15_now,INTERVAL 60 DAY),@v15_now,'ACTIVE',id,@v15_resident_6 FROM locations WHERE id=@v15_location_6;
SET @v15_equipment_48 = LAST_INSERT_ID();
SET @v15_due_48 = TIMESTAMP(DATE_ADD(@v15_today,INTERVAL 54 DAY),'02:00:00');
INSERT INTO maintenance_schedules (equipment_id,created_by,preferred_technician_id,name,description,interval_value,interval_unit,next_due_at,anchor_due_at,occurrence_index,status,created_at,updated_at,version) VALUES (@v15_equipment_48,@v15_admin,@v15_tech_4,'Bảo trì định kỳ · V15-DEMO-048','Bảo trì 6 tháng/lần: thông đường hút và vệ sinh bộ lọc.',6,'MONTH',@v15_due_48,@v15_due_48,0,'ACTIVE',DATE_SUB(@v15_now,INTERVAL 60 DAY),@v15_now,0);
INSERT INTO maintenance_requests (equipment_id,requester_id,technician_id,request_type,title,description,status,actual_cause,resolution,accepted_at,started_at,resolved_at,completed_at,created_at,updated_at,work_date,version) VALUES (@v15_equipment_48,@v15_resident_6,NULL,'CORRECTIVE','Máy tự ngắt khi hút · V15-DEMO-048','Máy hút bụi Dyson tại căn hộ có hiện tượng: máy tự ngắt khi hút. Nhờ kiểm tra và hỗ trợ xử lý.','SELF_RESOLVED',NULL,'Thông đường hút và vệ sinh bộ lọc',NULL,NULL,DATE_SUB(@v15_now,INTERVAL 1 HOUR),DATE_SUB(@v15_now,INTERVAL 1 HOUR),DATE_SUB(@v15_now,INTERVAL 8 HOUR),DATE_SUB(@v15_now,INTERVAL 1 HOUR),NULL,0);
SET @v15_request_48 = LAST_INSERT_ID();
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_48,@v15_resident_6,NULL,'CREATED','V15 · CREATED',NULL,NULL,DATE_SUB(@v15_now,INTERVAL 8 HOUR));
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_48,@v15_resident_6,'CREATED','SELF_RESOLVED','Thông đường hút và vệ sinh bộ lọc',NULL,NULL,DATE_SUB(@v15_now,INTERVAL 1 HOUR));

-- 49: Máy lau sàn / SELF_RESOLVED
INSERT INTO equipment_categories (name,description,active) VALUES ('Máy lau sàn','V15 · Quản lý kiểm tra, sửa chữa và bảo trì máy lau sàn',TRUE);
SET @v15_category_49 = LAST_INSERT_ID();
INSERT INTO technician_specializations (technician_id,category_id) VALUES (@v15_tech_1,@v15_category_49);
INSERT INTO equipment (code,name,description,location,technician_id,category_id,created_at,updated_at,status,location_id,owner_id) SELECT 'V15-DEMO-049','Máy lau sàn Tineco','Thiết bị căn hộ · Máy lau sàn',name,@v15_tech_1,@v15_category_49,DATE_SUB(@v15_now,INTERVAL 60 DAY),@v15_now,'ACTIVE',id,@v15_resident_1 FROM locations WHERE id=@v15_location_1;
SET @v15_equipment_49 = LAST_INSERT_ID();
SET @v15_due_49 = TIMESTAMP(DATE_ADD(@v15_today,INTERVAL 55 DAY),'02:00:00');
INSERT INTO maintenance_schedules (equipment_id,created_by,preferred_technician_id,name,description,interval_value,interval_unit,next_due_at,anchor_due_at,occurrence_index,status,created_at,updated_at,version) VALUES (@v15_equipment_49,@v15_admin,@v15_tech_1,'Bảo trì định kỳ · V15-DEMO-049','Bảo trì 6 tháng/lần: vệ sinh con lăn và kiểm tra bình nước.',6,'MONTH',@v15_due_49,@v15_due_49,0,'ACTIVE',DATE_SUB(@v15_now,INTERVAL 60 DAY),@v15_now,0);
INSERT INTO maintenance_requests (equipment_id,requester_id,technician_id,request_type,title,description,status,actual_cause,resolution,accepted_at,started_at,resolved_at,completed_at,created_at,updated_at,work_date,version) VALUES (@v15_equipment_49,@v15_resident_1,NULL,'CORRECTIVE','Máy để lại vệt nước · V15-DEMO-049','Máy lau sàn Tineco tại căn hộ có hiện tượng: máy để lại vệt nước. Nhờ kiểm tra và hỗ trợ xử lý.','SELF_RESOLVED',NULL,'Vệ sinh con lăn và kiểm tra bình nước',NULL,NULL,DATE_SUB(@v15_now,INTERVAL 1 HOUR),DATE_SUB(@v15_now,INTERVAL 1 HOUR),DATE_SUB(@v15_now,INTERVAL 8 HOUR),DATE_SUB(@v15_now,INTERVAL 1 HOUR),NULL,0);
SET @v15_request_49 = LAST_INSERT_ID();
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_49,@v15_resident_1,NULL,'CREATED','V15 · CREATED',NULL,NULL,DATE_SUB(@v15_now,INTERVAL 8 HOUR));
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_49,@v15_resident_1,'CREATED','SELF_RESOLVED','Vệ sinh con lăn và kiểm tra bình nước',NULL,NULL,DATE_SUB(@v15_now,INTERVAL 1 HOUR));

-- 50: Giàn phơi điện / SELF_RESOLVED
INSERT INTO equipment_categories (name,description,active) VALUES ('Giàn phơi điện','V15 · Quản lý kiểm tra, sửa chữa và bảo trì giàn phơi điện',TRUE);
SET @v15_category_50 = LAST_INSERT_ID();
INSERT INTO technician_specializations (technician_id,category_id) VALUES (@v15_tech_2,@v15_category_50);
INSERT INTO equipment (code,name,description,location,technician_id,category_id,created_at,updated_at,status,location_id,owner_id) SELECT 'V15-DEMO-050','Giàn phơi Hòa Phát','Thiết bị căn hộ · Giàn phơi điện',name,@v15_tech_2,@v15_category_50,DATE_SUB(@v15_now,INTERVAL 60 DAY),@v15_now,'ACTIVE',id,@v15_resident_2 FROM locations WHERE id=@v15_location_2;
SET @v15_equipment_50 = LAST_INSERT_ID();
SET @v15_due_50 = TIMESTAMP(DATE_ADD(@v15_today,INTERVAL 56 DAY),'02:00:00');
INSERT INTO maintenance_schedules (equipment_id,created_by,preferred_technician_id,name,description,interval_value,interval_unit,next_due_at,anchor_due_at,occurrence_index,status,created_at,updated_at,version) VALUES (@v15_equipment_50,@v15_admin,@v15_tech_2,'Bảo trì định kỳ · V15-DEMO-050','Bảo trì 6 tháng/lần: vệ sinh ray và kiểm tra cơ cấu nâng hạ.',6,'MONTH',@v15_due_50,@v15_due_50,0,'ACTIVE',DATE_SUB(@v15_now,INTERVAL 60 DAY),@v15_now,0);
INSERT INTO maintenance_requests (equipment_id,requester_id,technician_id,request_type,title,description,status,actual_cause,resolution,accepted_at,started_at,resolved_at,completed_at,created_at,updated_at,work_date,version) VALUES (@v15_equipment_50,@v15_resident_2,NULL,'CORRECTIVE','Nâng hạ có tiếng kêu · V15-DEMO-050','Giàn phơi Hòa Phát tại căn hộ có hiện tượng: nâng hạ có tiếng kêu. Nhờ kiểm tra và hỗ trợ xử lý.','SELF_RESOLVED',NULL,'Vệ sinh ray và kiểm tra cơ cấu nâng hạ',NULL,NULL,DATE_SUB(@v15_now,INTERVAL 1 HOUR),DATE_SUB(@v15_now,INTERVAL 1 HOUR),DATE_SUB(@v15_now,INTERVAL 8 HOUR),DATE_SUB(@v15_now,INTERVAL 1 HOUR),NULL,0);
SET @v15_request_50 = LAST_INSERT_ID();
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_50,@v15_resident_2,NULL,'CREATED','V15 · CREATED',NULL,NULL,DATE_SUB(@v15_now,INTERVAL 8 HOUR));
INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,note,old_technician_id,new_technician_id,created_at) VALUES (@v15_request_50,@v15_resident_2,'CREATED','SELF_RESOLVED','Vệ sinh ray và kiểm tra cơ cấu nâng hạ',NULL,NULL,DATE_SUB(@v15_now,INTERVAL 1 HOUR));
