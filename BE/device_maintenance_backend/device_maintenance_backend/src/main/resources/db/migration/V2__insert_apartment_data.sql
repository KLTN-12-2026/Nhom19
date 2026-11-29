-- Initial apartment maintenance data. Authentication accounts retain their existing password hashes.
INSERT INTO role (role_id,description) VALUES (1,'Chủ sở hữu'),(2,'Quản trị viên'),(3,'Kỹ thuật viên');

INSERT INTO `user` (`user_id`,`user_name`,`password`,`email`,`phone`,`full_name`,`role_id`,`active`,`available`,`created_at`,`updated_at`,`deleted_at`,`token_version`) VALUES (2,'admin','$2a$12$o41UA4WT9KVDQjw4DhGyjuzJBHmc20v8qWM1mXoDb3fNA41vyMi6G','admin@example.com','0123456799','Administrator',2,1,0,'2026-11-25 09:57:09.346766','2026-11-25 14:21:57.615538',NULL,2);

INSERT INTO `user` (`user_id`,`user_name`,`password`,`email`,`phone`,`full_name`,`role_id`,`active`,`available`,`created_at`,`updated_at`,`deleted_at`,`token_version`) VALUES (3,'trungml','$2a$12$b6Qwgophel.RwodEGWtyduIPbLKqPwPmm7DDXr0Fsp3fEwh7COvkS','trungml123@gmail.com','0123456789','trung',3,1,1,'2026-11-25 14:31:05.205339','2026-11-27 19:09:39.622347',NULL,3);

INSERT INTO `user` (`user_id`,`user_name`,`password`,`email`,`phone`,`full_name`,`role_id`,`active`,`available`,`created_at`,`updated_at`,`deleted_at`,`token_version`) VALUES (4,'trung123','$2a$12$C4dC0uq6JgVC/ueuxU5lo.Od7RCPZVog7khs7Cj7yxnuuwhjDW8ki','trung123@gmail.com',NULL,'trung123',1,1,0,'2026-11-25 14:32:57.492229','2026-11-25 14:32:57.492229',NULL,2);

INSERT INTO `user` (`user_id`,`user_name`,`password`,`email`,`phone`,`full_name`,`role_id`,`active`,`available`,`created_at`,`updated_at`,`deleted_at`,`token_version`) VALUES (12,'vandiep','$2a$12$6QIJQplHRSiYpYyjv6TWBOwcHCwYiRr6Vab4KvYMhSuueAwZXyUu2','vandiep@gmail.com',NULL,'dieplientu',1,1,0,'2026-11-27 18:24:13.093896','2026-11-27 18:24:35.174396',NULL,2);

-- Apartment equipment and related maintenance records. Existing resident accounts are required.

-- Authentication identities are imported separately; no passwords or personal contact details are stored in this migration.

SET @seed_now = UTC_TIMESTAMP(6);

SET @seed_admin = (SELECT user_id FROM `user` WHERE user_name='admin' AND role_id=2 AND active=TRUE AND deleted_at IS NULL);

SET @seed_tech = (SELECT user_id FROM `user` WHERE user_name='trungml' AND role_id=3 AND active=TRUE AND deleted_at IS NULL);

SET @seed_owner_a = (SELECT user_id FROM `user` WHERE user_name='trung123' AND role_id=1 AND active=TRUE AND deleted_at IS NULL);

SET @seed_owner_b = (SELECT user_id FROM `user` WHERE user_name='vandiep' AND role_id=1 AND active=TRUE AND deleted_at IS NULL);

INSERT INTO equipment_categories (name,description,active) VALUES ('Tủ lạnh','Quản lý bảo trì tủ lạnh trong căn hộ.',TRUE);

SET @seed_category_0=LAST_INSERT_ID();

INSERT INTO checklist_templates (category_id,name,active,created_by) VALUES (@seed_category_0,'Kiểm tra và bảo trì tủ lạnh',TRUE,@seed_admin);

SET @seed_template_0=LAST_INSERT_ID();

INSERT INTO checklist_template_items (template_id,instruction,sort_order,required) VALUES (@seed_template_0,'Kiểm tra độ lạnh các ngăn',1,TRUE);

INSERT INTO checklist_template_items (template_id,instruction,sort_order,required) VALUES (@seed_template_0,'Kiểm tra gioăng cửa và khả năng đóng kín',2,TRUE);

INSERT INTO checklist_template_items (template_id,instruction,sort_order,required) VALUES (@seed_template_0,'Kiểm tra tiếng ồn và thoát nước',3,TRUE);

INSERT INTO technician_specializations (technician_id,category_id) VALUES (@seed_tech,@seed_category_0);

INSERT INTO equipment_categories (name,description,active) VALUES ('Bếp','Quản lý bảo trì bếp trong căn hộ.',TRUE);

SET @seed_category_1=LAST_INSERT_ID();

INSERT INTO checklist_templates (category_id,name,active,created_by) VALUES (@seed_category_1,'Kiểm tra và bảo trì bếp',TRUE,@seed_admin);

SET @seed_template_1=LAST_INSERT_ID();

INSERT INTO checklist_template_items (template_id,instruction,sort_order,required) VALUES (@seed_template_1,'Kiểm tra nguồn cấp và bảng điều khiển',1,TRUE);

INSERT INTO checklist_template_items (template_id,instruction,sort_order,required) VALUES (@seed_template_1,'Kiểm tra hoạt động từng vùng nấu',2,TRUE);

INSERT INTO checklist_template_items (template_id,instruction,sort_order,required) VALUES (@seed_template_1,'Kiểm tra cảm biến và thông báo lỗi',3,TRUE);

INSERT INTO technician_specializations (technician_id,category_id) VALUES (@seed_tech,@seed_category_1);

INSERT INTO equipment_categories (name,description,active) VALUES ('Máy điều hòa','Quản lý bảo trì máy điều hòa trong căn hộ.',TRUE);

SET @seed_category_2=LAST_INSERT_ID();

INSERT INTO checklist_templates (category_id,name,active,created_by) VALUES (@seed_category_2,'Kiểm tra và bảo trì máy điều hòa',TRUE,@seed_admin);

SET @seed_template_2=LAST_INSERT_ID();

INSERT INTO checklist_template_items (template_id,instruction,sort_order,required) VALUES (@seed_template_2,'Kiểm tra khả năng làm lạnh',1,TRUE);

INSERT INTO checklist_template_items (template_id,instruction,sort_order,required) VALUES (@seed_template_2,'Kiểm tra bộ lọc và lưu lượng gió',2,TRUE);

INSERT INTO checklist_template_items (template_id,instruction,sort_order,required) VALUES (@seed_template_2,'Kiểm tra đường thoát nước ngưng',3,TRUE);

INSERT INTO technician_specializations (technician_id,category_id) VALUES (@seed_tech,@seed_category_2);

INSERT INTO equipment_categories (name,description,active) VALUES ('Máy giặt','Quản lý bảo trì máy giặt trong căn hộ.',TRUE);

SET @seed_category_3=LAST_INSERT_ID();

INSERT INTO checklist_templates (category_id,name,active,created_by) VALUES (@seed_category_3,'Kiểm tra và bảo trì máy giặt',TRUE,@seed_admin);

SET @seed_template_3=LAST_INSERT_ID();

INSERT INTO checklist_template_items (template_id,instruction,sort_order,required) VALUES (@seed_template_3,'Kiểm tra chu trình cấp và xả nước',1,TRUE);

INSERT INTO checklist_template_items (template_id,instruction,sort_order,required) VALUES (@seed_template_3,'Kiểm tra lồng giặt và độ rung',2,TRUE);

INSERT INTO checklist_template_items (template_id,instruction,sort_order,required) VALUES (@seed_template_3,'Kiểm tra gioăng cửa và rò rỉ',3,TRUE);

INSERT INTO technician_specializations (technician_id,category_id) VALUES (@seed_tech,@seed_category_3);

INSERT INTO equipment_categories (name,description,active) VALUES ('Máy sấy quần áo','Quản lý bảo trì máy sấy quần áo trong căn hộ.',TRUE);

SET @seed_category_4=LAST_INSERT_ID();

INSERT INTO checklist_templates (category_id,name,active,created_by) VALUES (@seed_category_4,'Kiểm tra và bảo trì máy sấy quần áo',TRUE,@seed_admin);

SET @seed_template_4=LAST_INSERT_ID();

INSERT INTO checklist_template_items (template_id,instruction,sort_order,required) VALUES (@seed_template_4,'Kiểm tra khả năng sấy khô',1,TRUE);

INSERT INTO checklist_template_items (template_id,instruction,sort_order,required) VALUES (@seed_template_4,'Kiểm tra bộ lọc xơ vải',2,TRUE);

INSERT INTO checklist_template_items (template_id,instruction,sort_order,required) VALUES (@seed_template_4,'Kiểm tra khay chứa nước và thông gió',3,TRUE);

INSERT INTO technician_specializations (technician_id,category_id) VALUES (@seed_tech,@seed_category_4);

INSERT INTO equipment_categories (name,description,active) VALUES ('Bình nóng lạnh','Quản lý bảo trì bình nóng lạnh trong căn hộ.',TRUE);

SET @seed_category_5=LAST_INSERT_ID();

INSERT INTO checklist_templates (category_id,name,active,created_by) VALUES (@seed_category_5,'Kiểm tra và bảo trì bình nóng lạnh',TRUE,@seed_admin);

SET @seed_template_5=LAST_INSERT_ID();

INSERT INTO checklist_template_items (template_id,instruction,sort_order,required) VALUES (@seed_template_5,'Kiểm tra chức năng gia nhiệt',1,TRUE);

INSERT INTO checklist_template_items (template_id,instruction,sort_order,required) VALUES (@seed_template_5,'Kiểm tra bảo vệ điện theo quy trình kỹ thuật',2,TRUE);

INSERT INTO checklist_template_items (template_id,instruction,sort_order,required) VALUES (@seed_template_5,'Kiểm tra van và các đầu nối nước',3,TRUE);

INSERT INTO technician_specializations (technician_id,category_id) VALUES (@seed_tech,@seed_category_5);

INSERT INTO equipment_categories (name,description,active) VALUES ('Máy hút mùi','Quản lý bảo trì máy hút mùi trong căn hộ.',TRUE);

SET @seed_category_6=LAST_INSERT_ID();

INSERT INTO checklist_templates (category_id,name,active,created_by) VALUES (@seed_category_6,'Kiểm tra và bảo trì máy hút mùi',TRUE,@seed_admin);

SET @seed_template_6=LAST_INSERT_ID();

INSERT INTO checklist_template_items (template_id,instruction,sort_order,required) VALUES (@seed_template_6,'Kiểm tra các tốc độ hút',1,TRUE);

INSERT INTO checklist_template_items (template_id,instruction,sort_order,required) VALUES (@seed_template_6,'Kiểm tra bộ lọc và độ rung',2,TRUE);

INSERT INTO checklist_template_items (template_id,instruction,sort_order,required) VALUES (@seed_template_6,'Kiểm tra đèn và bảng điều khiển',3,TRUE);

INSERT INTO technician_specializations (technician_id,category_id) VALUES (@seed_tech,@seed_category_6);

INSERT INTO equipment_categories (name,description,active) VALUES ('Lò vi sóng','Quản lý bảo trì lò vi sóng trong căn hộ.',TRUE);

SET @seed_category_7=LAST_INSERT_ID();

INSERT INTO checklist_templates (category_id,name,active,created_by) VALUES (@seed_category_7,'Kiểm tra và bảo trì lò vi sóng',TRUE,@seed_admin);

SET @seed_template_7=LAST_INSERT_ID();

INSERT INTO checklist_template_items (template_id,instruction,sort_order,required) VALUES (@seed_template_7,'Kiểm tra chức năng vận hành',1,TRUE);

INSERT INTO checklist_template_items (template_id,instruction,sort_order,required) VALUES (@seed_template_7,'Kiểm tra cửa và khóa liên động',2,TRUE);

INSERT INTO checklist_template_items (template_id,instruction,sort_order,required) VALUES (@seed_template_7,'Kiểm tra đĩa xoay và bảng điều khiển',3,TRUE);

INSERT INTO technician_specializations (technician_id,category_id) VALUES (@seed_tech,@seed_category_7);

INSERT INTO equipment_categories (name,description,active) VALUES ('Lò nướng','Quản lý bảo trì lò nướng trong căn hộ.',TRUE);

SET @seed_category_8=LAST_INSERT_ID();

INSERT INTO checklist_templates (category_id,name,active,created_by) VALUES (@seed_category_8,'Kiểm tra và bảo trì lò nướng',TRUE,@seed_admin);

SET @seed_template_8=LAST_INSERT_ID();

INSERT INTO checklist_template_items (template_id,instruction,sort_order,required) VALUES (@seed_template_8,'Kiểm tra các chế độ nướng',1,TRUE);

INSERT INTO checklist_template_items (template_id,instruction,sort_order,required) VALUES (@seed_template_8,'Kiểm tra bộ điều khiển nhiệt độ',2,TRUE);

INSERT INTO checklist_template_items (template_id,instruction,sort_order,required) VALUES (@seed_template_8,'Kiểm tra gioăng cửa và quạt đối lưu',3,TRUE);

INSERT INTO technician_specializations (technician_id,category_id) VALUES (@seed_tech,@seed_category_8);

INSERT INTO equipment_categories (name,description,active) VALUES ('Máy lọc nước','Quản lý bảo trì máy lọc nước trong căn hộ.',TRUE);

SET @seed_category_9=LAST_INSERT_ID();

INSERT INTO checklist_templates (category_id,name,active,created_by) VALUES (@seed_category_9,'Kiểm tra và bảo trì máy lọc nước',TRUE,@seed_admin);

SET @seed_template_9=LAST_INSERT_ID();

INSERT INTO checklist_template_items (template_id,instruction,sort_order,required) VALUES (@seed_template_9,'Kiểm tra lưu lượng nước đầu ra',1,TRUE);

INSERT INTO checklist_template_items (template_id,instruction,sort_order,required) VALUES (@seed_template_9,'Kiểm tra tình trạng lõi lọc',2,TRUE);

INSERT INTO checklist_template_items (template_id,instruction,sort_order,required) VALUES (@seed_template_9,'Kiểm tra bơm và các đầu nối',3,TRUE);

INSERT INTO technician_specializations (technician_id,category_id) VALUES (@seed_tech,@seed_category_9);

INSERT INTO equipment_categories (name,description,active) VALUES ('Quạt thông gió','Quản lý bảo trì quạt thông gió trong căn hộ.',TRUE);

SET @seed_category_10=LAST_INSERT_ID();

INSERT INTO checklist_templates (category_id,name,active,created_by) VALUES (@seed_category_10,'Kiểm tra và bảo trì quạt thông gió',TRUE,@seed_admin);

SET @seed_template_10=LAST_INSERT_ID();

INSERT INTO checklist_template_items (template_id,instruction,sort_order,required) VALUES (@seed_template_10,'Kiểm tra lưu lượng hút gió',1,TRUE);

INSERT INTO checklist_template_items (template_id,instruction,sort_order,required) VALUES (@seed_template_10,'Kiểm tra tiếng ồn và độ rung',2,TRUE);

INSERT INTO checklist_template_items (template_id,instruction,sort_order,required) VALUES (@seed_template_10,'Kiểm tra lưới bảo vệ và công tắc',3,TRUE);

INSERT INTO technician_specializations (technician_id,category_id) VALUES (@seed_tech,@seed_category_10);

INSERT INTO equipment_categories (name,description,active) VALUES ('Thiết bị chiếu sáng','Quản lý bảo trì thiết bị chiếu sáng trong căn hộ.',TRUE);

SET @seed_category_11=LAST_INSERT_ID();

INSERT INTO checklist_templates (category_id,name,active,created_by) VALUES (@seed_category_11,'Kiểm tra và bảo trì thiết bị chiếu sáng',TRUE,@seed_admin);

SET @seed_template_11=LAST_INSERT_ID();

INSERT INTO checklist_template_items (template_id,instruction,sort_order,required) VALUES (@seed_template_11,'Kiểm tra khả năng chiếu sáng',1,TRUE);

INSERT INTO checklist_template_items (template_id,instruction,sort_order,required) VALUES (@seed_template_11,'Kiểm tra công tắc và bộ điều khiển',2,TRUE);

INSERT INTO checklist_template_items (template_id,instruction,sort_order,required) VALUES (@seed_template_11,'Kiểm tra độ ổn định khi vận hành',3,TRUE);

INSERT INTO technician_specializations (technician_id,category_id) VALUES (@seed_tech,@seed_category_11);

INSERT INTO locations (name,description,active) VALUES ('Căn hộ A101 - Phòng khách','Vị trí lắp đặt thiết bị trong căn hộ A101',TRUE);

SET @seed_location_a_0=LAST_INSERT_ID();

INSERT INTO locations (name,description,active) VALUES ('Căn hộ A101 - Bếp','Vị trí lắp đặt thiết bị trong căn hộ A101',TRUE);

SET @seed_location_a_1=LAST_INSERT_ID();

INSERT INTO locations (name,description,active) VALUES ('Căn hộ A101 - Phòng tắm','Vị trí lắp đặt thiết bị trong căn hộ A101',TRUE);

SET @seed_location_a_2=LAST_INSERT_ID();

INSERT INTO locations (name,description,active) VALUES ('Căn hộ A101 - Khu giặt phơi','Vị trí lắp đặt thiết bị trong căn hộ A101',TRUE);

SET @seed_location_a_3=LAST_INSERT_ID();

INSERT INTO equipment (code,name,description,location,location_id,category_id,technician_id,owner_id,status) VALUES ('TB-FD10B926D65D4950BAA6323512BB63D3',CASE WHEN @seed_owner_a IS NULL THEN NULL ELSE 'Tủ lạnh hai cánh' END,'Tủ lạnh hai cánh đặt tại bếp căn hộ A101. Chủ sở hữu được quản lý bằng tài khoản cư dân.','Căn hộ A101 - Bếp',@seed_location_a_1,@seed_category_0,NULL,@seed_owner_a,'ACTIVE');

SET @seed_equipment_a_0=LAST_INSERT_ID();

INSERT INTO technical_documents (equipment_id,uploaded_by,file_name,mime_type,size_bytes,content,created_at) VALUES (@seed_equipment_a_0,@seed_admin,'thong-tin-thiet-bi-A101-1.txt','text/plain',343,0x546869e1babf742062e1bb8b3a2054e1bba7206ce1baa16e68206861692063c3a16e680a43c4836e2068e1bb993a20413130310a56e1bb8b207472c3ad3a2042e1babf700a4dc3a320746869e1babf742062e1bb8b3a2054422d46443130423932364436354434393530424141363332333531324242363344330a5175c3a97420515220c491e1bb83207472612063e1bba975207468c3b46e672074696e2076c3a02067e1bbad692079c3aa752063e1baa7752073e1bbad61206368e1bbaf612062e1bab16e672074c3a069206b686fe1baa36e206368e1bba72073e1bb9f2068e1bbaf752e0a4b68692063c3b32062e1baa574207468c6b0e1bb9d6e672c206768692072c3b5206869e1bb876e2074c6b0e1bba36e672076c3a0206c69c3aa6e2068e1bb87206be1bbb920746875e1baad74207669c3aa6e207175612079c3aa752063e1baa7752073e1bbad61206368e1bbaf612e0a,@seed_now);

INSERT INTO equipment (code,name,description,location,location_id,category_id,technician_id,owner_id,status) VALUES ('TB-ADF40D4D01774FA3A9CA7B6D32F75B6E',CASE WHEN @seed_owner_a IS NULL THEN NULL ELSE 'Bếp từ đôi' END,'Bếp từ đôi đặt tại bếp căn hộ A101. Chủ sở hữu được quản lý bằng tài khoản cư dân.','Căn hộ A101 - Bếp',@seed_location_a_1,@seed_category_1,NULL,@seed_owner_a,'ACTIVE');

SET @seed_equipment_a_1=LAST_INSERT_ID();

INSERT INTO technical_documents (equipment_id,uploaded_by,file_name,mime_type,size_bytes,content,created_at) VALUES (@seed_equipment_a_1,@seed_admin,'thong-tin-thiet-bi-A101-2.txt','text/plain',338,0x546869e1babf742062e1bb8b3a2042e1babf702074e1bbab20c491c3b4690a43c4836e2068e1bb993a20413130310a56e1bb8b207472c3ad3a2042e1babf700a4dc3a320746869e1babf742062e1bb8b3a2054422d41444634304434443031373734464133413943413742364433324637354236450a5175c3a97420515220c491e1bb83207472612063e1bba975207468c3b46e672074696e2076c3a02067e1bbad692079c3aa752063e1baa7752073e1bbad61206368e1bbaf612062e1bab16e672074c3a069206b686fe1baa36e206368e1bba72073e1bb9f2068e1bbaf752e0a4b68692063c3b32062e1baa574207468c6b0e1bb9d6e672c206768692072c3b5206869e1bb876e2074c6b0e1bba36e672076c3a0206c69c3aa6e2068e1bb87206be1bbb920746875e1baad74207669c3aa6e207175612079c3aa752063e1baa7752073e1bbad61206368e1bbaf612e0a,@seed_now);

INSERT INTO equipment (code,name,description,location,location_id,category_id,technician_id,owner_id,status) VALUES ('TB-0C29A12256BA42CC81BDCFEAED3BDC2B',CASE WHEN @seed_owner_a IS NULL THEN NULL ELSE 'Máy điều hòa treo tường' END,'Máy điều hòa treo tường đặt tại phòng khách căn hộ A101. Chủ sở hữu được quản lý bằng tài khoản cư dân.','Căn hộ A101 - Phòng khách',@seed_location_a_0,@seed_category_2,NULL,@seed_owner_a,'ACTIVE');

SET @seed_equipment_a_2=LAST_INSERT_ID();

INSERT INTO technical_documents (equipment_id,uploaded_by,file_name,mime_type,size_bytes,content,created_at) VALUES (@seed_equipment_a_2,@seed_admin,'thong-tin-thiet-bi-A101-3.txt','text/plain',361,0x546869e1babf742062e1bb8b3a204dc3a17920c49169e1bb81752068c3b261207472656f2074c6b0e1bb9d6e670a43c4836e2068e1bb993a20413130310a56e1bb8b207472c3ad3a205068c3b26e67206b68c3a163680a4dc3a320746869e1babf742062e1bb8b3a2054422d30433239413132323536424134324343383142444346454145443342444332420a5175c3a97420515220c491e1bb83207472612063e1bba975207468c3b46e672074696e2076c3a02067e1bbad692079c3aa752063e1baa7752073e1bbad61206368e1bbaf612062e1bab16e672074c3a069206b686fe1baa36e206368e1bba72073e1bb9f2068e1bbaf752e0a4b68692063c3b32062e1baa574207468c6b0e1bb9d6e672c206768692072c3b5206869e1bb876e2074c6b0e1bba36e672076c3a0206c69c3aa6e2068e1bb87206be1bbb920746875e1baad74207669c3aa6e207175612079c3aa752063e1baa7752073e1bbad61206368e1bbaf612e0a,@seed_now);

INSERT INTO equipment (code,name,description,location,location_id,category_id,technician_id,owner_id,status) VALUES ('TB-815E2C3939FB4B5B88141EC3249B6466',CASE WHEN @seed_owner_a IS NULL THEN NULL ELSE 'Máy giặt cửa trước' END,'Máy giặt cửa trước đặt tại khu giặt phơi căn hộ A101. Chủ sở hữu được quản lý bằng tài khoản cư dân.','Căn hộ A101 - Khu giặt phơi',@seed_location_a_3,@seed_category_3,NULL,@seed_owner_a,'UNDER_MAINTENANCE');

SET @seed_equipment_a_3=LAST_INSERT_ID();

INSERT INTO technical_documents (equipment_id,uploaded_by,file_name,mime_type,size_bytes,content,created_at) VALUES (@seed_equipment_a_3,@seed_admin,'thong-tin-thiet-bi-A101-4.txt','text/plain',359,0x546869e1babf742062e1bb8b3a204dc3a179206769e1bab7742063e1bbad61207472c6b0e1bb9b630a43c4836e2068e1bb993a20413130310a56e1bb8b207472c3ad3a204b6875206769e1bab774207068c6a1690a4dc3a320746869e1babf742062e1bb8b3a2054422d38313545324333393339464234423542383831343145433332343942363436360a5175c3a97420515220c491e1bb83207472612063e1bba975207468c3b46e672074696e2076c3a02067e1bbad692079c3aa752063e1baa7752073e1bbad61206368e1bbaf612062e1bab16e672074c3a069206b686fe1baa36e206368e1bba72073e1bb9f2068e1bbaf752e0a4b68692063c3b32062e1baa574207468c6b0e1bb9d6e672c206768692072c3b5206869e1bb876e2074c6b0e1bba36e672076c3a0206c69c3aa6e2068e1bb87206be1bbb920746875e1baad74207669c3aa6e207175612079c3aa752063e1baa7752073e1bbad61206368e1bbaf612e0a,@seed_now);

INSERT INTO equipment (code,name,description,location,location_id,category_id,technician_id,owner_id,status) VALUES ('TB-70D4A087EBE74ED7BD60E7EBCCD27620',CASE WHEN @seed_owner_a IS NULL THEN NULL ELSE 'Máy sấy quần áo ngưng tụ' END,'Máy sấy quần áo ngưng tụ đặt tại khu giặt phơi căn hộ A101. Chủ sở hữu được quản lý bằng tài khoản cư dân.','Căn hộ A101 - Khu giặt phơi',@seed_location_a_3,@seed_category_4,NULL,@seed_owner_a,'ACTIVE');

SET @seed_equipment_a_4=LAST_INSERT_ID();

INSERT INTO technical_documents (equipment_id,uploaded_by,file_name,mime_type,size_bytes,content,created_at) VALUES (@seed_equipment_a_4,@seed_admin,'thong-tin-thiet-bi-A101-5.txt','text/plain',366,0x546869e1babf742062e1bb8b3a204dc3a1792073e1baa579207175e1baa76e20c3a16f206e67c6b06e672074e1bba50a43c4836e2068e1bb993a20413130310a56e1bb8b207472c3ad3a204b6875206769e1bab774207068c6a1690a4dc3a320746869e1babf742062e1bb8b3a2054422d37304434413038374542453734454437424436304537454243434432373632300a5175c3a97420515220c491e1bb83207472612063e1bba975207468c3b46e672074696e2076c3a02067e1bbad692079c3aa752063e1baa7752073e1bbad61206368e1bbaf612062e1bab16e672074c3a069206b686fe1baa36e206368e1bba72073e1bb9f2068e1bbaf752e0a4b68692063c3b32062e1baa574207468c6b0e1bb9d6e672c206768692072c3b5206869e1bb876e2074c6b0e1bba36e672076c3a0206c69c3aa6e2068e1bb87206be1bbb920746875e1baad74207669c3aa6e207175612079c3aa752063e1baa7752073e1bbad61206368e1bbaf612e0a,@seed_now);

INSERT INTO equipment (code,name,description,location,location_id,category_id,technician_id,owner_id,status) VALUES ('TB-EF3A2C19B0894AE29F669129A17487A9',CASE WHEN @seed_owner_a IS NULL THEN NULL ELSE 'Bình nóng lạnh gián tiếp' END,'Bình nóng lạnh gián tiếp đặt tại phòng tắm căn hộ A101. Chủ sở hữu được quản lý bằng tài khoản cư dân.','Căn hộ A101 - Phòng tắm',@seed_location_a_2,@seed_category_5,NULL,@seed_owner_a,'ACTIVE');

SET @seed_equipment_a_5=LAST_INSERT_ID();

INSERT INTO technical_documents (equipment_id,uploaded_by,file_name,mime_type,size_bytes,content,created_at) VALUES (@seed_equipment_a_5,@seed_admin,'thong-tin-thiet-bi-A101-6.txt','text/plain',360,0x546869e1babf742062e1bb8b3a2042c3ac6e68206ec3b36e67206ce1baa16e68206769c3a16e207469e1babf700a43c4836e2068e1bb993a20413130310a56e1bb8b207472c3ad3a205068c3b26e672074e1baaf6d0a4dc3a320746869e1babf742062e1bb8b3a2054422d45463341324331394230383934414532394636363931323941313734383741390a5175c3a97420515220c491e1bb83207472612063e1bba975207468c3b46e672074696e2076c3a02067e1bbad692079c3aa752063e1baa7752073e1bbad61206368e1bbaf612062e1bab16e672074c3a069206b686fe1baa36e206368e1bba72073e1bb9f2068e1bbaf752e0a4b68692063c3b32062e1baa574207468c6b0e1bb9d6e672c206768692072c3b5206869e1bb876e2074c6b0e1bba36e672076c3a0206c69c3aa6e2068e1bb87206be1bbb920746875e1baad74207669c3aa6e207175612079c3aa752063e1baa7752073e1bbad61206368e1bbaf612e0a,@seed_now);

INSERT INTO equipment (code,name,description,location,location_id,category_id,technician_id,owner_id,status) VALUES ('TB-EDCBCA6EF64247F791138E9E87A6C7F2',CASE WHEN @seed_owner_a IS NULL THEN NULL ELSE 'Máy hút mùi gắn tường' END,'Máy hút mùi gắn tường đặt tại bếp căn hộ A101. Chủ sở hữu được quản lý bằng tài khoản cư dân.','Căn hộ A101 - Bếp',@seed_location_a_1,@seed_category_6,NULL,@seed_owner_a,'ACTIVE');

SET @seed_equipment_a_6=LAST_INSERT_ID();

INSERT INTO technical_documents (equipment_id,uploaded_by,file_name,mime_type,size_bytes,content,created_at) VALUES (@seed_equipment_a_6,@seed_admin,'thong-tin-thiet-bi-A101-7.txt','text/plain',351,0x546869e1babf742062e1bb8b3a204dc3a1792068c3ba74206dc3b9692067e1baaf6e2074c6b0e1bb9d6e670a43c4836e2068e1bb993a20413130310a56e1bb8b207472c3ad3a2042e1babf700a4dc3a320746869e1babf742062e1bb8b3a2054422d45444342434136454636343234374637393131333845394538374136433746320a5175c3a97420515220c491e1bb83207472612063e1bba975207468c3b46e672074696e2076c3a02067e1bbad692079c3aa752063e1baa7752073e1bbad61206368e1bbaf612062e1bab16e672074c3a069206b686fe1baa36e206368e1bba72073e1bb9f2068e1bbaf752e0a4b68692063c3b32062e1baa574207468c6b0e1bb9d6e672c206768692072c3b5206869e1bb876e2074c6b0e1bba36e672076c3a0206c69c3aa6e2068e1bb87206be1bbb920746875e1baad74207669c3aa6e207175612079c3aa752063e1baa7752073e1bbad61206368e1bbaf612e0a,@seed_now);

INSERT INTO equipment (code,name,description,location,location_id,category_id,technician_id,owner_id,status) VALUES ('TB-E0BDFE03677D4665A7FC4EF4BDD26DE6',CASE WHEN @seed_owner_a IS NULL THEN NULL ELSE 'Lò vi sóng để bàn' END,'Lò vi sóng để bàn đặt tại bếp căn hộ A101. Chủ sở hữu được quản lý bằng tài khoản cư dân.','Căn hộ A101 - Bếp',@seed_location_a_1,@seed_category_7,NULL,@seed_owner_a,'ACTIVE');

SET @seed_equipment_a_7=LAST_INSERT_ID();

INSERT INTO technical_documents (equipment_id,uploaded_by,file_name,mime_type,size_bytes,content,created_at) VALUES (@seed_equipment_a_7,@seed_admin,'thong-tin-thiet-bi-A101-8.txt','text/plain',345,0x546869e1babf742062e1bb8b3a204cc3b22076692073c3b36e6720c491e1bb832062c3a06e0a43c4836e2068e1bb993a20413130310a56e1bb8b207472c3ad3a2042e1babf700a4dc3a320746869e1babf742062e1bb8b3a2054422d45304244464530333637374434363635413746433445463442444432364445360a5175c3a97420515220c491e1bb83207472612063e1bba975207468c3b46e672074696e2076c3a02067e1bbad692079c3aa752063e1baa7752073e1bbad61206368e1bbaf612062e1bab16e672074c3a069206b686fe1baa36e206368e1bba72073e1bb9f2068e1bbaf752e0a4b68692063c3b32062e1baa574207468c6b0e1bb9d6e672c206768692072c3b5206869e1bb876e2074c6b0e1bba36e672076c3a0206c69c3aa6e2068e1bb87206be1bbb920746875e1baad74207669c3aa6e207175612079c3aa752063e1baa7752073e1bbad61206368e1bbaf612e0a,@seed_now);

INSERT INTO equipment (code,name,description,location,location_id,category_id,technician_id,owner_id,status) VALUES ('TB-F29B47467B65442591597CF00E5F4562',CASE WHEN @seed_owner_a IS NULL THEN NULL ELSE 'Lò nướng âm tủ' END,'Lò nướng âm tủ đặt tại bếp căn hộ A101. Chủ sở hữu được quản lý bằng tài khoản cư dân.','Căn hộ A101 - Bếp',@seed_location_a_1,@seed_category_8,NULL,@seed_owner_a,'ACTIVE');

SET @seed_equipment_a_8=LAST_INSERT_ID();

INSERT INTO technical_documents (equipment_id,uploaded_by,file_name,mime_type,size_bytes,content,created_at) VALUES (@seed_equipment_a_8,@seed_admin,'thong-tin-thiet-bi-A101-9.txt','text/plain',343,0x546869e1babf742062e1bb8b3a204cc3b2206ec6b0e1bb9b6e6720c3a26d2074e1bba70a43c4836e2068e1bb993a20413130310a56e1bb8b207472c3ad3a2042e1babf700a4dc3a320746869e1babf742062e1bb8b3a2054422d46323942343734363742363534343235393135393743463030453546343536320a5175c3a97420515220c491e1bb83207472612063e1bba975207468c3b46e672074696e2076c3a02067e1bbad692079c3aa752063e1baa7752073e1bbad61206368e1bbaf612062e1bab16e672074c3a069206b686fe1baa36e206368e1bba72073e1bb9f2068e1bbaf752e0a4b68692063c3b32062e1baa574207468c6b0e1bb9d6e672c206768692072c3b5206869e1bb876e2074c6b0e1bba36e672076c3a0206c69c3aa6e2068e1bb87206be1bbb920746875e1baad74207669c3aa6e207175612079c3aa752063e1baa7752073e1bbad61206368e1bbaf612e0a,@seed_now);

INSERT INTO equipment (code,name,description,location,location_id,category_id,technician_id,owner_id,status) VALUES ('TB-65C6FF9603554AACA01AAAA3C38F1077',CASE WHEN @seed_owner_a IS NULL THEN NULL ELSE 'Máy lọc nước RO' END,'Máy lọc nước RO đặt tại bếp căn hộ A101. Chủ sở hữu được quản lý bằng tài khoản cư dân.','Căn hộ A101 - Bếp',@seed_location_a_1,@seed_category_9,NULL,@seed_owner_a,'ACTIVE');

SET @seed_equipment_a_9=LAST_INSERT_ID();

INSERT INTO technical_documents (equipment_id,uploaded_by,file_name,mime_type,size_bytes,content,created_at) VALUES (@seed_equipment_a_9,@seed_admin,'thong-tin-thiet-bi-A101-10.txt','text/plain',343,0x546869e1babf742062e1bb8b3a204dc3a179206ce1bb8d63206ec6b0e1bb9b6320524f0a43c4836e2068e1bb993a20413130310a56e1bb8b207472c3ad3a2042e1babf700a4dc3a320746869e1babf742062e1bb8b3a2054422d36354336464639363033353534414143413031414141413343333846313037370a5175c3a97420515220c491e1bb83207472612063e1bba975207468c3b46e672074696e2076c3a02067e1bbad692079c3aa752063e1baa7752073e1bbad61206368e1bbaf612062e1bab16e672074c3a069206b686fe1baa36e206368e1bba72073e1bb9f2068e1bbaf752e0a4b68692063c3b32062e1baa574207468c6b0e1bb9d6e672c206768692072c3b5206869e1bb876e2074c6b0e1bba36e672076c3a0206c69c3aa6e2068e1bb87206be1bbb920746875e1baad74207669c3aa6e207175612079c3aa752063e1baa7752073e1bbad61206368e1bbaf612e0a,@seed_now);

INSERT INTO equipment (code,name,description,location,location_id,category_id,technician_id,owner_id,status) VALUES ('TB-2E95B39208384616A807E9122A67E931',CASE WHEN @seed_owner_a IS NULL THEN NULL ELSE 'Quạt thông gió phòng tắm' END,'Quạt thông gió phòng tắm đặt tại phòng tắm căn hộ A101. Chủ sở hữu được quản lý bằng tài khoản cư dân.','Căn hộ A101 - Phòng tắm',@seed_location_a_2,@seed_category_10,NULL,@seed_owner_a,'ACTIVE');

SET @seed_equipment_a_10=LAST_INSERT_ID();

INSERT INTO technical_documents (equipment_id,uploaded_by,file_name,mime_type,size_bytes,content,created_at) VALUES (@seed_equipment_a_10,@seed_admin,'thong-tin-thiet-bi-A101-11.txt','text/plain',360,0x546869e1babf742062e1bb8b3a205175e1baa174207468c3b46e67206769c3b3207068c3b26e672074e1baaf6d0a43c4836e2068e1bb993a20413130310a56e1bb8b207472c3ad3a205068c3b26e672074e1baaf6d0a4dc3a320746869e1babf742062e1bb8b3a2054422d32453935423339323038333834363136413830374539313232413637453933310a5175c3a97420515220c491e1bb83207472612063e1bba975207468c3b46e672074696e2076c3a02067e1bbad692079c3aa752063e1baa7752073e1bbad61206368e1bbaf612062e1bab16e672074c3a069206b686fe1baa36e206368e1bba72073e1bb9f2068e1bbaf752e0a4b68692063c3b32062e1baa574207468c6b0e1bb9d6e672c206768692072c3b5206869e1bb876e2074c6b0e1bba36e672076c3a0206c69c3aa6e2068e1bb87206be1bbb920746875e1baad74207669c3aa6e207175612079c3aa752063e1baa7752073e1bbad61206368e1bbaf612e0a,@seed_now);

INSERT INTO equipment (code,name,description,location,location_id,category_id,technician_id,owner_id,status) VALUES ('TB-71D5FC7FC5FB4C73B5544AE2FEAB6141',CASE WHEN @seed_owner_a IS NULL THEN NULL ELSE 'Đèn LED phòng khách' END,'Đèn LED phòng khách đặt tại phòng khách căn hộ A101. Chủ sở hữu được quản lý bằng tài khoản cư dân.','Căn hộ A101 - Phòng khách',@seed_location_a_0,@seed_category_11,NULL,@seed_owner_a,'ACTIVE');

SET @seed_equipment_a_11=LAST_INSERT_ID();

INSERT INTO technical_documents (equipment_id,uploaded_by,file_name,mime_type,size_bytes,content,created_at) VALUES (@seed_equipment_a_11,@seed_admin,'thong-tin-thiet-bi-A101-12.txt','text/plain',353,0x546869e1babf742062e1bb8b3a20c490c3a86e204c4544207068c3b26e67206b68c3a163680a43c4836e2068e1bb993a20413130310a56e1bb8b207472c3ad3a205068c3b26e67206b68c3a163680a4dc3a320746869e1babf742062e1bb8b3a2054422d37314435464337464335464234433733423535343441453246454142363134310a5175c3a97420515220c491e1bb83207472612063e1bba975207468c3b46e672074696e2076c3a02067e1bbad692079c3aa752063e1baa7752073e1bbad61206368e1bbaf612062e1bab16e672074c3a069206b686fe1baa36e206368e1bba72073e1bb9f2068e1bbaf752e0a4b68692063c3b32062e1baa574207468c6b0e1bb9d6e672c206768692072c3b5206869e1bb876e2074c6b0e1bba36e672076c3a0206c69c3aa6e2068e1bb87206be1bbb920746875e1baad74207669c3aa6e207175612079c3aa752063e1baa7752073e1bbad61206368e1bbaf612e0a,@seed_now);

INSERT INTO locations (name,description,active) VALUES ('Căn hộ B202 - Phòng khách','Vị trí lắp đặt thiết bị trong căn hộ B202',TRUE);

SET @seed_location_b_0=LAST_INSERT_ID();

INSERT INTO locations (name,description,active) VALUES ('Căn hộ B202 - Bếp','Vị trí lắp đặt thiết bị trong căn hộ B202',TRUE);

SET @seed_location_b_1=LAST_INSERT_ID();

INSERT INTO locations (name,description,active) VALUES ('Căn hộ B202 - Phòng tắm','Vị trí lắp đặt thiết bị trong căn hộ B202',TRUE);

SET @seed_location_b_2=LAST_INSERT_ID();

INSERT INTO locations (name,description,active) VALUES ('Căn hộ B202 - Khu giặt phơi','Vị trí lắp đặt thiết bị trong căn hộ B202',TRUE);

SET @seed_location_b_3=LAST_INSERT_ID();

INSERT INTO equipment (code,name,description,location,location_id,category_id,technician_id,owner_id,status) VALUES ('TB-E999A00FC2684C75B1271655775A0E07',CASE WHEN @seed_owner_b IS NULL THEN NULL ELSE 'Tủ lạnh hai cánh' END,'Tủ lạnh hai cánh đặt tại bếp căn hộ B202. Chủ sở hữu được quản lý bằng tài khoản cư dân.','Căn hộ B202 - Bếp',@seed_location_b_1,@seed_category_0,NULL,@seed_owner_b,'ACTIVE');

SET @seed_equipment_b_0=LAST_INSERT_ID();

INSERT INTO technical_documents (equipment_id,uploaded_by,file_name,mime_type,size_bytes,content,created_at) VALUES (@seed_equipment_b_0,@seed_admin,'thong-tin-thiet-bi-B202-1.txt','text/plain',343,0x546869e1babf742062e1bb8b3a2054e1bba7206ce1baa16e68206861692063c3a16e680a43c4836e2068e1bb993a20423230320a56e1bb8b207472c3ad3a2042e1babf700a4dc3a320746869e1babf742062e1bb8b3a2054422d45393939413030464332363834433735423132373136353537373541304530370a5175c3a97420515220c491e1bb83207472612063e1bba975207468c3b46e672074696e2076c3a02067e1bbad692079c3aa752063e1baa7752073e1bbad61206368e1bbaf612062e1bab16e672074c3a069206b686fe1baa36e206368e1bba72073e1bb9f2068e1bbaf752e0a4b68692063c3b32062e1baa574207468c6b0e1bb9d6e672c206768692072c3b5206869e1bb876e2074c6b0e1bba36e672076c3a0206c69c3aa6e2068e1bb87206be1bbb920746875e1baad74207669c3aa6e207175612079c3aa752063e1baa7752073e1bbad61206368e1bbaf612e0a,@seed_now);

INSERT INTO equipment (code,name,description,location,location_id,category_id,technician_id,owner_id,status) VALUES ('TB-86BDFB298642461F843D5400D21E2A31',CASE WHEN @seed_owner_b IS NULL THEN NULL ELSE 'Bếp từ đôi' END,'Bếp từ đôi đặt tại bếp căn hộ B202. Chủ sở hữu được quản lý bằng tài khoản cư dân.','Căn hộ B202 - Bếp',@seed_location_b_1,@seed_category_1,NULL,@seed_owner_b,'ACTIVE');

SET @seed_equipment_b_1=LAST_INSERT_ID();

INSERT INTO technical_documents (equipment_id,uploaded_by,file_name,mime_type,size_bytes,content,created_at) VALUES (@seed_equipment_b_1,@seed_admin,'thong-tin-thiet-bi-B202-2.txt','text/plain',338,0x546869e1babf742062e1bb8b3a2042e1babf702074e1bbab20c491c3b4690a43c4836e2068e1bb993a20423230320a56e1bb8b207472c3ad3a2042e1babf700a4dc3a320746869e1babf742062e1bb8b3a2054422d38364244464232393836343234363146383433443534303044323145324133310a5175c3a97420515220c491e1bb83207472612063e1bba975207468c3b46e672074696e2076c3a02067e1bbad692079c3aa752063e1baa7752073e1bbad61206368e1bbaf612062e1bab16e672074c3a069206b686fe1baa36e206368e1bba72073e1bb9f2068e1bbaf752e0a4b68692063c3b32062e1baa574207468c6b0e1bb9d6e672c206768692072c3b5206869e1bb876e2074c6b0e1bba36e672076c3a0206c69c3aa6e2068e1bb87206be1bbb920746875e1baad74207669c3aa6e207175612079c3aa752063e1baa7752073e1bbad61206368e1bbaf612e0a,@seed_now);

INSERT INTO equipment (code,name,description,location,location_id,category_id,technician_id,owner_id,status) VALUES ('TB-3F8C90E2E3A64B9583B47B49D0F2DE74',CASE WHEN @seed_owner_b IS NULL THEN NULL ELSE 'Máy điều hòa treo tường' END,'Máy điều hòa treo tường đặt tại phòng khách căn hộ B202. Chủ sở hữu được quản lý bằng tài khoản cư dân.','Căn hộ B202 - Phòng khách',@seed_location_b_0,@seed_category_2,NULL,@seed_owner_b,'ACTIVE');

SET @seed_equipment_b_2=LAST_INSERT_ID();

INSERT INTO technical_documents (equipment_id,uploaded_by,file_name,mime_type,size_bytes,content,created_at) VALUES (@seed_equipment_b_2,@seed_admin,'thong-tin-thiet-bi-B202-3.txt','text/plain',361,0x546869e1babf742062e1bb8b3a204dc3a17920c49169e1bb81752068c3b261207472656f2074c6b0e1bb9d6e670a43c4836e2068e1bb993a20423230320a56e1bb8b207472c3ad3a205068c3b26e67206b68c3a163680a4dc3a320746869e1babf742062e1bb8b3a2054422d33463843393045324533413634423935383342343742343944304632444537340a5175c3a97420515220c491e1bb83207472612063e1bba975207468c3b46e672074696e2076c3a02067e1bbad692079c3aa752063e1baa7752073e1bbad61206368e1bbaf612062e1bab16e672074c3a069206b686fe1baa36e206368e1bba72073e1bb9f2068e1bbaf752e0a4b68692063c3b32062e1baa574207468c6b0e1bb9d6e672c206768692072c3b5206869e1bb876e2074c6b0e1bba36e672076c3a0206c69c3aa6e2068e1bb87206be1bbb920746875e1baad74207669c3aa6e207175612079c3aa752063e1baa7752073e1bbad61206368e1bbaf612e0a,@seed_now);

INSERT INTO equipment (code,name,description,location,location_id,category_id,technician_id,owner_id,status) VALUES ('TB-F5F9F07072824C2ABB10895D7C33E330',CASE WHEN @seed_owner_b IS NULL THEN NULL ELSE 'Máy giặt cửa trước' END,'Máy giặt cửa trước đặt tại khu giặt phơi căn hộ B202. Chủ sở hữu được quản lý bằng tài khoản cư dân.','Căn hộ B202 - Khu giặt phơi',@seed_location_b_3,@seed_category_3,NULL,@seed_owner_b,'UNDER_MAINTENANCE');

SET @seed_equipment_b_3=LAST_INSERT_ID();

INSERT INTO technical_documents (equipment_id,uploaded_by,file_name,mime_type,size_bytes,content,created_at) VALUES (@seed_equipment_b_3,@seed_admin,'thong-tin-thiet-bi-B202-4.txt','text/plain',359,0x546869e1babf742062e1bb8b3a204dc3a179206769e1bab7742063e1bbad61207472c6b0e1bb9b630a43c4836e2068e1bb993a20423230320a56e1bb8b207472c3ad3a204b6875206769e1bab774207068c6a1690a4dc3a320746869e1babf742062e1bb8b3a2054422d46354639463037303732383234433241424231303839354437433333453333300a5175c3a97420515220c491e1bb83207472612063e1bba975207468c3b46e672074696e2076c3a02067e1bbad692079c3aa752063e1baa7752073e1bbad61206368e1bbaf612062e1bab16e672074c3a069206b686fe1baa36e206368e1bba72073e1bb9f2068e1bbaf752e0a4b68692063c3b32062e1baa574207468c6b0e1bb9d6e672c206768692072c3b5206869e1bb876e2074c6b0e1bba36e672076c3a0206c69c3aa6e2068e1bb87206be1bbb920746875e1baad74207669c3aa6e207175612079c3aa752063e1baa7752073e1bbad61206368e1bbaf612e0a,@seed_now);

INSERT INTO equipment (code,name,description,location,location_id,category_id,technician_id,owner_id,status) VALUES ('TB-647CBCF6E35049189CBC74C64855440C',CASE WHEN @seed_owner_b IS NULL THEN NULL ELSE 'Máy sấy quần áo ngưng tụ' END,'Máy sấy quần áo ngưng tụ đặt tại khu giặt phơi căn hộ B202. Chủ sở hữu được quản lý bằng tài khoản cư dân.','Căn hộ B202 - Khu giặt phơi',@seed_location_b_3,@seed_category_4,NULL,@seed_owner_b,'ACTIVE');

SET @seed_equipment_b_4=LAST_INSERT_ID();

INSERT INTO technical_documents (equipment_id,uploaded_by,file_name,mime_type,size_bytes,content,created_at) VALUES (@seed_equipment_b_4,@seed_admin,'thong-tin-thiet-bi-B202-5.txt','text/plain',366,0x546869e1babf742062e1bb8b3a204dc3a1792073e1baa579207175e1baa76e20c3a16f206e67c6b06e672074e1bba50a43c4836e2068e1bb993a20423230320a56e1bb8b207472c3ad3a204b6875206769e1bab774207068c6a1690a4dc3a320746869e1babf742062e1bb8b3a2054422d36343743424346364533353034393138394342433734433634383535343430430a5175c3a97420515220c491e1bb83207472612063e1bba975207468c3b46e672074696e2076c3a02067e1bbad692079c3aa752063e1baa7752073e1bbad61206368e1bbaf612062e1bab16e672074c3a069206b686fe1baa36e206368e1bba72073e1bb9f2068e1bbaf752e0a4b68692063c3b32062e1baa574207468c6b0e1bb9d6e672c206768692072c3b5206869e1bb876e2074c6b0e1bba36e672076c3a0206c69c3aa6e2068e1bb87206be1bbb920746875e1baad74207669c3aa6e207175612079c3aa752063e1baa7752073e1bbad61206368e1bbaf612e0a,@seed_now);

INSERT INTO equipment (code,name,description,location,location_id,category_id,technician_id,owner_id,status) VALUES ('TB-F044B1775CD54995881AB7A6D1E77465',CASE WHEN @seed_owner_b IS NULL THEN NULL ELSE 'Bình nóng lạnh gián tiếp' END,'Bình nóng lạnh gián tiếp đặt tại phòng tắm căn hộ B202. Chủ sở hữu được quản lý bằng tài khoản cư dân.','Căn hộ B202 - Phòng tắm',@seed_location_b_2,@seed_category_5,NULL,@seed_owner_b,'ACTIVE');

SET @seed_equipment_b_5=LAST_INSERT_ID();

INSERT INTO technical_documents (equipment_id,uploaded_by,file_name,mime_type,size_bytes,content,created_at) VALUES (@seed_equipment_b_5,@seed_admin,'thong-tin-thiet-bi-B202-6.txt','text/plain',360,0x546869e1babf742062e1bb8b3a2042c3ac6e68206ec3b36e67206ce1baa16e68206769c3a16e207469e1babf700a43c4836e2068e1bb993a20423230320a56e1bb8b207472c3ad3a205068c3b26e672074e1baaf6d0a4dc3a320746869e1babf742062e1bb8b3a2054422d46303434423137373543443534393935383831414237413644314537373436350a5175c3a97420515220c491e1bb83207472612063e1bba975207468c3b46e672074696e2076c3a02067e1bbad692079c3aa752063e1baa7752073e1bbad61206368e1bbaf612062e1bab16e672074c3a069206b686fe1baa36e206368e1bba72073e1bb9f2068e1bbaf752e0a4b68692063c3b32062e1baa574207468c6b0e1bb9d6e672c206768692072c3b5206869e1bb876e2074c6b0e1bba36e672076c3a0206c69c3aa6e2068e1bb87206be1bbb920746875e1baad74207669c3aa6e207175612079c3aa752063e1baa7752073e1bbad61206368e1bbaf612e0a,@seed_now);

INSERT INTO equipment (code,name,description,location,location_id,category_id,technician_id,owner_id,status) VALUES ('TB-67680AFB60554706A67F3C7008C37274',CASE WHEN @seed_owner_b IS NULL THEN NULL ELSE 'Máy hút mùi gắn tường' END,'Máy hút mùi gắn tường đặt tại bếp căn hộ B202. Chủ sở hữu được quản lý bằng tài khoản cư dân.','Căn hộ B202 - Bếp',@seed_location_b_1,@seed_category_6,NULL,@seed_owner_b,'ACTIVE');

SET @seed_equipment_b_6=LAST_INSERT_ID();

INSERT INTO technical_documents (equipment_id,uploaded_by,file_name,mime_type,size_bytes,content,created_at) VALUES (@seed_equipment_b_6,@seed_admin,'thong-tin-thiet-bi-B202-7.txt','text/plain',351,0x546869e1babf742062e1bb8b3a204dc3a1792068c3ba74206dc3b9692067e1baaf6e2074c6b0e1bb9d6e670a43c4836e2068e1bb993a20423230320a56e1bb8b207472c3ad3a2042e1babf700a4dc3a320746869e1babf742062e1bb8b3a2054422d36373638304146423630353534373036413637463343373030384333373237340a5175c3a97420515220c491e1bb83207472612063e1bba975207468c3b46e672074696e2076c3a02067e1bbad692079c3aa752063e1baa7752073e1bbad61206368e1bbaf612062e1bab16e672074c3a069206b686fe1baa36e206368e1bba72073e1bb9f2068e1bbaf752e0a4b68692063c3b32062e1baa574207468c6b0e1bb9d6e672c206768692072c3b5206869e1bb876e2074c6b0e1bba36e672076c3a0206c69c3aa6e2068e1bb87206be1bbb920746875e1baad74207669c3aa6e207175612079c3aa752063e1baa7752073e1bbad61206368e1bbaf612e0a,@seed_now);

INSERT INTO equipment (code,name,description,location,location_id,category_id,technician_id,owner_id,status) VALUES ('TB-716BF3F561BC4BD1B5D77FBA55B4CBC7',CASE WHEN @seed_owner_b IS NULL THEN NULL ELSE 'Lò vi sóng để bàn' END,'Lò vi sóng để bàn đặt tại bếp căn hộ B202. Chủ sở hữu được quản lý bằng tài khoản cư dân.','Căn hộ B202 - Bếp',@seed_location_b_1,@seed_category_7,NULL,@seed_owner_b,'ACTIVE');

SET @seed_equipment_b_7=LAST_INSERT_ID();

INSERT INTO technical_documents (equipment_id,uploaded_by,file_name,mime_type,size_bytes,content,created_at) VALUES (@seed_equipment_b_7,@seed_admin,'thong-tin-thiet-bi-B202-8.txt','text/plain',345,0x546869e1babf742062e1bb8b3a204cc3b22076692073c3b36e6720c491e1bb832062c3a06e0a43c4836e2068e1bb993a20423230320a56e1bb8b207472c3ad3a2042e1babf700a4dc3a320746869e1babf742062e1bb8b3a2054422d37313642463346353631424334424431423544373746424135354234434243370a5175c3a97420515220c491e1bb83207472612063e1bba975207468c3b46e672074696e2076c3a02067e1bbad692079c3aa752063e1baa7752073e1bbad61206368e1bbaf612062e1bab16e672074c3a069206b686fe1baa36e206368e1bba72073e1bb9f2068e1bbaf752e0a4b68692063c3b32062e1baa574207468c6b0e1bb9d6e672c206768692072c3b5206869e1bb876e2074c6b0e1bba36e672076c3a0206c69c3aa6e2068e1bb87206be1bbb920746875e1baad74207669c3aa6e207175612079c3aa752063e1baa7752073e1bbad61206368e1bbaf612e0a,@seed_now);

INSERT INTO equipment (code,name,description,location,location_id,category_id,technician_id,owner_id,status) VALUES ('TB-CB05222CE0614A48883F4EE3871233CF',CASE WHEN @seed_owner_b IS NULL THEN NULL ELSE 'Lò nướng âm tủ' END,'Lò nướng âm tủ đặt tại bếp căn hộ B202. Chủ sở hữu được quản lý bằng tài khoản cư dân.','Căn hộ B202 - Bếp',@seed_location_b_1,@seed_category_8,NULL,@seed_owner_b,'ACTIVE');

SET @seed_equipment_b_8=LAST_INSERT_ID();

INSERT INTO technical_documents (equipment_id,uploaded_by,file_name,mime_type,size_bytes,content,created_at) VALUES (@seed_equipment_b_8,@seed_admin,'thong-tin-thiet-bi-B202-9.txt','text/plain',343,0x546869e1babf742062e1bb8b3a204cc3b2206ec6b0e1bb9b6e6720c3a26d2074e1bba70a43c4836e2068e1bb993a20423230320a56e1bb8b207472c3ad3a2042e1babf700a4dc3a320746869e1babf742062e1bb8b3a2054422d43423035323232434530363134413438383833463445453338373132333343460a5175c3a97420515220c491e1bb83207472612063e1bba975207468c3b46e672074696e2076c3a02067e1bbad692079c3aa752063e1baa7752073e1bbad61206368e1bbaf612062e1bab16e672074c3a069206b686fe1baa36e206368e1bba72073e1bb9f2068e1bbaf752e0a4b68692063c3b32062e1baa574207468c6b0e1bb9d6e672c206768692072c3b5206869e1bb876e2074c6b0e1bba36e672076c3a0206c69c3aa6e2068e1bb87206be1bbb920746875e1baad74207669c3aa6e207175612079c3aa752063e1baa7752073e1bbad61206368e1bbaf612e0a,@seed_now);

INSERT INTO equipment (code,name,description,location,location_id,category_id,technician_id,owner_id,status) VALUES ('TB-F1FD95D125F74B58BD67BD36B89D5013',CASE WHEN @seed_owner_b IS NULL THEN NULL ELSE 'Máy lọc nước RO' END,'Máy lọc nước RO đặt tại bếp căn hộ B202. Chủ sở hữu được quản lý bằng tài khoản cư dân.','Căn hộ B202 - Bếp',@seed_location_b_1,@seed_category_9,NULL,@seed_owner_b,'ACTIVE');

SET @seed_equipment_b_9=LAST_INSERT_ID();

INSERT INTO technical_documents (equipment_id,uploaded_by,file_name,mime_type,size_bytes,content,created_at) VALUES (@seed_equipment_b_9,@seed_admin,'thong-tin-thiet-bi-B202-10.txt','text/plain',343,0x546869e1babf742062e1bb8b3a204dc3a179206ce1bb8d63206ec6b0e1bb9b6320524f0a43c4836e2068e1bb993a20423230320a56e1bb8b207472c3ad3a2042e1babf700a4dc3a320746869e1babf742062e1bb8b3a2054422d46314644393544313235463734423538424436374244333642383944353031330a5175c3a97420515220c491e1bb83207472612063e1bba975207468c3b46e672074696e2076c3a02067e1bbad692079c3aa752063e1baa7752073e1bbad61206368e1bbaf612062e1bab16e672074c3a069206b686fe1baa36e206368e1bba72073e1bb9f2068e1bbaf752e0a4b68692063c3b32062e1baa574207468c6b0e1bb9d6e672c206768692072c3b5206869e1bb876e2074c6b0e1bba36e672076c3a0206c69c3aa6e2068e1bb87206be1bbb920746875e1baad74207669c3aa6e207175612079c3aa752063e1baa7752073e1bbad61206368e1bbaf612e0a,@seed_now);

INSERT INTO equipment (code,name,description,location,location_id,category_id,technician_id,owner_id,status) VALUES ('TB-DBB4DEF24D8547D9B9387AA165820270',CASE WHEN @seed_owner_b IS NULL THEN NULL ELSE 'Quạt thông gió phòng tắm' END,'Quạt thông gió phòng tắm đặt tại phòng tắm căn hộ B202. Chủ sở hữu được quản lý bằng tài khoản cư dân.','Căn hộ B202 - Phòng tắm',@seed_location_b_2,@seed_category_10,NULL,@seed_owner_b,'ACTIVE');

SET @seed_equipment_b_10=LAST_INSERT_ID();

INSERT INTO technical_documents (equipment_id,uploaded_by,file_name,mime_type,size_bytes,content,created_at) VALUES (@seed_equipment_b_10,@seed_admin,'thong-tin-thiet-bi-B202-11.txt','text/plain',360,0x546869e1babf742062e1bb8b3a205175e1baa174207468c3b46e67206769c3b3207068c3b26e672074e1baaf6d0a43c4836e2068e1bb993a20423230320a56e1bb8b207472c3ad3a205068c3b26e672074e1baaf6d0a4dc3a320746869e1babf742062e1bb8b3a2054422d44424234444546323444383534374439423933383741413136353832303237300a5175c3a97420515220c491e1bb83207472612063e1bba975207468c3b46e672074696e2076c3a02067e1bbad692079c3aa752063e1baa7752073e1bbad61206368e1bbaf612062e1bab16e672074c3a069206b686fe1baa36e206368e1bba72073e1bb9f2068e1bbaf752e0a4b68692063c3b32062e1baa574207468c6b0e1bb9d6e672c206768692072c3b5206869e1bb876e2074c6b0e1bba36e672076c3a0206c69c3aa6e2068e1bb87206be1bbb920746875e1baad74207669c3aa6e207175612079c3aa752063e1baa7752073e1bbad61206368e1bbaf612e0a,@seed_now);

INSERT INTO equipment (code,name,description,location,location_id,category_id,technician_id,owner_id,status) VALUES ('TB-6AB0DC55592F411FB75713442D2FEEB9',CASE WHEN @seed_owner_b IS NULL THEN NULL ELSE 'Đèn LED phòng khách' END,'Đèn LED phòng khách đặt tại phòng khách căn hộ B202. Chủ sở hữu được quản lý bằng tài khoản cư dân.','Căn hộ B202 - Phòng khách',@seed_location_b_0,@seed_category_11,NULL,@seed_owner_b,'ACTIVE');

SET @seed_equipment_b_11=LAST_INSERT_ID();

INSERT INTO technical_documents (equipment_id,uploaded_by,file_name,mime_type,size_bytes,content,created_at) VALUES (@seed_equipment_b_11,@seed_admin,'thong-tin-thiet-bi-B202-12.txt','text/plain',353,0x546869e1babf742062e1bb8b3a20c490c3a86e204c4544207068c3b26e67206b68c3a163680a43c4836e2068e1bb993a20423230320a56e1bb8b207472c3ad3a205068c3b26e67206b68c3a163680a4dc3a320746869e1babf742062e1bb8b3a2054422d36414230444335353539324634313146423735373133343432443246454542390a5175c3a97420515220c491e1bb83207472612063e1bba975207468c3b46e672074696e2076c3a02067e1bbad692079c3aa752063e1baa7752073e1bbad61206368e1bbaf612062e1bab16e672074c3a069206b686fe1baa36e206368e1bba72073e1bb9f2068e1bbaf752e0a4b68692063c3b32062e1baa574207468c6b0e1bb9d6e672c206768692072c3b5206869e1bb876e2074c6b0e1bba36e672076c3a0206c69c3aa6e2068e1bb87206be1bbb920746875e1baad74207669c3aa6e207175612079c3aa752063e1baa7752073e1bbad61206368e1bbaf612e0a,@seed_now);

INSERT INTO maintenance_requests (equipment_id,requester_id,technician_id,request_type,title,description,status,actual_cause,resolution,accepted_at,started_at,resolved_at,completed_at,created_at,updated_at,version) VALUES (@seed_equipment_a_0,@seed_owner_a,NULL,'CORRECTIVE','Tủ lạnh làm lạnh yếu','Ngăn mát làm lạnh chậm, thực phẩm không đủ lạnh.','PENDING',NULL,NULL,NULL,NULL,NULL,NULL,TIMESTAMPADD(DAY, -3, @seed_now),TIMESTAMPADD(HOUR,0,TIMESTAMPADD(DAY, -3, @seed_now)),1);

SET @seed_request_0=LAST_INSERT_ID();

INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,old_technician_id,new_technician_id,note,created_at) VALUES (@seed_request_0,@seed_owner_a,NULL,'CREATED',NULL,NULL,'Chủ sở hữu tạo yêu cầu.',TIMESTAMPADD(HOUR,0,TIMESTAMPADD(DAY, -3, @seed_now)));

INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,old_technician_id,new_technician_id,note,created_at) VALUES (@seed_request_0,@seed_owner_a,'CREATED','PENDING',NULL,NULL,'Chủ sở hữu gửi yêu cầu sửa chữa.',TIMESTAMPADD(HOUR,1,TIMESTAMPADD(DAY, -3, @seed_now)));

INSERT INTO notifications (user_id,request_id,event_type,title,content,created_at) VALUES (@seed_admin,@seed_request_0,'REQUEST_ESCALATED','Tủ lạnh làm lạnh yếu','Có yêu cầu mới đang chờ phân công.',TIMESTAMPADD(DAY, -3, @seed_now));

INSERT INTO maintenance_requests (equipment_id,requester_id,technician_id,request_type,title,description,status,actual_cause,resolution,accepted_at,started_at,resolved_at,completed_at,created_at,updated_at,version) VALUES (@seed_equipment_a_2,@seed_owner_a,@seed_tech,'CORRECTIVE','Điều hòa chảy nước','Nước nhỏ từ dàn lạnh xuống khu vực phòng khách.','ASSIGNED',NULL,NULL,NULL,NULL,NULL,NULL,TIMESTAMPADD(DAY, -4, @seed_now),TIMESTAMPADD(HOUR,2,TIMESTAMPADD(DAY, -4, @seed_now)),2);

SET @seed_request_1=LAST_INSERT_ID();

INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,old_technician_id,new_technician_id,note,created_at) VALUES (@seed_request_1,@seed_owner_a,NULL,'CREATED',NULL,NULL,'Chủ sở hữu tạo yêu cầu.',TIMESTAMPADD(HOUR,0,TIMESTAMPADD(DAY, -4, @seed_now)));

INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,old_technician_id,new_technician_id,note,created_at) VALUES (@seed_request_1,@seed_owner_a,'CREATED','PENDING',NULL,NULL,'Chủ sở hữu gửi yêu cầu sửa chữa.',TIMESTAMPADD(HOUR,1,TIMESTAMPADD(DAY, -4, @seed_now)));

INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,old_technician_id,new_technician_id,note,created_at) VALUES (@seed_request_1,@seed_admin,'PENDING','ASSIGNED',NULL,@seed_tech,'Quản trị viên phân công kỹ thuật viên.',TIMESTAMPADD(HOUR,2,TIMESTAMPADD(DAY, -4, @seed_now)));

INSERT INTO maintenance_checklist_items (request_id,source_item_id,instruction,sort_order,required,result,checked_by,checked_at) SELECT @seed_request_1,id,instruction,sort_order,required,'PENDING',NULL,NULL FROM checklist_template_items WHERE template_id=@seed_template_2;

INSERT INTO maintenance_comments (request_id,user_id,content,created_at,updated_at) VALUES (@seed_request_1,@seed_owner_a,'Tôi đã mô tả hiện tượng, nhờ kỹ thuật viên kiểm tra giúp.',TIMESTAMPADD(HOUR,1,TIMESTAMPADD(DAY, -4, @seed_now)),TIMESTAMPADD(HOUR,1,TIMESTAMPADD(DAY, -4, @seed_now)));

INSERT INTO maintenance_comments (request_id,user_id,content,created_at,updated_at) VALUES (@seed_request_1,@seed_tech,'Tôi đã nhận yêu cầu và sẽ cập nhật tiến độ tại đây.',TIMESTAMPADD(HOUR,2,TIMESTAMPADD(DAY, -4, @seed_now)),TIMESTAMPADD(HOUR,2,TIMESTAMPADD(DAY, -4, @seed_now)));

INSERT INTO notifications (user_id,request_id,event_type,title,content,created_at) VALUES (@seed_owner_a,@seed_request_1,'REQUEST_ASSIGNED','Điều hòa chảy nước','Yêu cầu đã được phân công kỹ thuật viên xử lý.',TIMESTAMPADD(HOUR,2,TIMESTAMPADD(DAY, -4, @seed_now)));

INSERT INTO maintenance_requests (equipment_id,requester_id,technician_id,request_type,title,description,status,actual_cause,resolution,accepted_at,started_at,resolved_at,completed_at,created_at,updated_at,version) VALUES (@seed_equipment_a_3,@seed_owner_a,@seed_tech,'CORRECTIVE','Máy giặt rung mạnh khi vắt','Máy giặt rung và phát ra tiếng động khi chuyển sang chế độ vắt.','IN_PROGRESS',NULL,NULL,TIMESTAMPADD(HOUR,3,TIMESTAMPADD(DAY, -5, @seed_now)),TIMESTAMPADD(HOUR,4,TIMESTAMPADD(DAY, -5, @seed_now)),NULL,NULL,TIMESTAMPADD(DAY, -5, @seed_now),TIMESTAMPADD(HOUR,4,TIMESTAMPADD(DAY, -5, @seed_now)),4);

SET @seed_request_2=LAST_INSERT_ID();

INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,old_technician_id,new_technician_id,note,created_at) VALUES (@seed_request_2,@seed_owner_a,NULL,'CREATED',NULL,NULL,'Chủ sở hữu tạo yêu cầu.',TIMESTAMPADD(HOUR,0,TIMESTAMPADD(DAY, -5, @seed_now)));

INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,old_technician_id,new_technician_id,note,created_at) VALUES (@seed_request_2,@seed_owner_a,'CREATED','PENDING',NULL,NULL,'Chủ sở hữu gửi yêu cầu sửa chữa.',TIMESTAMPADD(HOUR,1,TIMESTAMPADD(DAY, -5, @seed_now)));

INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,old_technician_id,new_technician_id,note,created_at) VALUES (@seed_request_2,@seed_admin,'PENDING','ASSIGNED',NULL,@seed_tech,'Quản trị viên phân công kỹ thuật viên.',TIMESTAMPADD(HOUR,2,TIMESTAMPADD(DAY, -5, @seed_now)));

INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,old_technician_id,new_technician_id,note,created_at) VALUES (@seed_request_2,@seed_tech,'ASSIGNED','ACCEPTED',@seed_tech,@seed_tech,'Kỹ thuật viên đã tiếp nhận.',TIMESTAMPADD(HOUR,3,TIMESTAMPADD(DAY, -5, @seed_now)));

INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,old_technician_id,new_technician_id,note,created_at) VALUES (@seed_request_2,@seed_tech,'ACCEPTED','IN_PROGRESS',@seed_tech,@seed_tech,'Kỹ thuật viên bắt đầu sửa chữa.',TIMESTAMPADD(HOUR,4,TIMESTAMPADD(DAY, -5, @seed_now)));

INSERT INTO maintenance_checklist_items (request_id,source_item_id,instruction,sort_order,required,result,checked_by,checked_at) SELECT @seed_request_2,id,instruction,sort_order,required,'PENDING',NULL,NULL FROM checklist_template_items WHERE template_id=@seed_template_3;

INSERT INTO maintenance_comments (request_id,user_id,content,created_at,updated_at) VALUES (@seed_request_2,@seed_owner_a,'Tôi đã mô tả hiện tượng, nhờ kỹ thuật viên kiểm tra giúp.',TIMESTAMPADD(HOUR,1,TIMESTAMPADD(DAY, -5, @seed_now)),TIMESTAMPADD(HOUR,1,TIMESTAMPADD(DAY, -5, @seed_now)));

INSERT INTO maintenance_comments (request_id,user_id,content,created_at,updated_at) VALUES (@seed_request_2,@seed_tech,'Tôi đã nhận yêu cầu và sẽ cập nhật tiến độ tại đây.',TIMESTAMPADD(HOUR,2,TIMESTAMPADD(DAY, -5, @seed_now)),TIMESTAMPADD(HOUR,2,TIMESTAMPADD(DAY, -5, @seed_now)));

INSERT INTO notifications (user_id,request_id,event_type,title,content,created_at) VALUES (@seed_owner_a,@seed_request_2,'REQUEST_ASSIGNED','Máy giặt rung mạnh khi vắt','Yêu cầu đã được phân công kỹ thuật viên xử lý.',TIMESTAMPADD(HOUR,2,TIMESTAMPADD(DAY, -5, @seed_now)));

INSERT INTO maintenance_requests (equipment_id,requester_id,technician_id,request_type,title,description,status,actual_cause,resolution,accepted_at,started_at,resolved_at,completed_at,created_at,updated_at,version) VALUES (@seed_equipment_a_5,@seed_owner_a,@seed_tech,'CORRECTIVE','Bình nóng lạnh không làm nóng','Đèn nguồn sáng nhưng nước không nóng sau khi vận hành.','RESOLVED','Bộ điều khiển nhiệt hoạt động không ổn định.','Đã thay bộ điều khiển và kiểm tra chu trình gia nhiệt.',TIMESTAMPADD(HOUR,3,TIMESTAMPADD(DAY, -6, @seed_now)),TIMESTAMPADD(HOUR,4,TIMESTAMPADD(DAY, -6, @seed_now)),TIMESTAMPADD(HOUR,6,TIMESTAMPADD(DAY, -6, @seed_now)),NULL,TIMESTAMPADD(DAY, -6, @seed_now),TIMESTAMPADD(HOUR,6,TIMESTAMPADD(DAY, -6, @seed_now)),5);

SET @seed_request_3=LAST_INSERT_ID();

INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,old_technician_id,new_technician_id,note,created_at) VALUES (@seed_request_3,@seed_owner_a,NULL,'CREATED',NULL,NULL,'Chủ sở hữu tạo yêu cầu.',TIMESTAMPADD(HOUR,0,TIMESTAMPADD(DAY, -6, @seed_now)));

INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,old_technician_id,new_technician_id,note,created_at) VALUES (@seed_request_3,@seed_owner_a,'CREATED','PENDING',NULL,NULL,'Chủ sở hữu gửi yêu cầu sửa chữa.',TIMESTAMPADD(HOUR,1,TIMESTAMPADD(DAY, -6, @seed_now)));

INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,old_technician_id,new_technician_id,note,created_at) VALUES (@seed_request_3,@seed_admin,'PENDING','ASSIGNED',NULL,@seed_tech,'Quản trị viên phân công kỹ thuật viên.',TIMESTAMPADD(HOUR,2,TIMESTAMPADD(DAY, -6, @seed_now)));

INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,old_technician_id,new_technician_id,note,created_at) VALUES (@seed_request_3,@seed_tech,'ASSIGNED','ACCEPTED',@seed_tech,@seed_tech,'Kỹ thuật viên đã tiếp nhận.',TIMESTAMPADD(HOUR,3,TIMESTAMPADD(DAY, -6, @seed_now)));

INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,old_technician_id,new_technician_id,note,created_at) VALUES (@seed_request_3,@seed_tech,'ACCEPTED','IN_PROGRESS',@seed_tech,@seed_tech,'Kỹ thuật viên bắt đầu sửa chữa.',TIMESTAMPADD(HOUR,4,TIMESTAMPADD(DAY, -6, @seed_now)));

INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,old_technician_id,new_technician_id,note,created_at) VALUES (@seed_request_3,@seed_tech,'IN_PROGRESS','RESOLVED',@seed_tech,@seed_tech,'Kỹ thuật viên báo sửa xong, chờ chủ sở hữu xác nhận.',TIMESTAMPADD(HOUR,6,TIMESTAMPADD(DAY, -6, @seed_now)));

INSERT INTO maintenance_checklist_items (request_id,source_item_id,instruction,sort_order,required,result,checked_by,checked_at) SELECT @seed_request_3,id,instruction,sort_order,required,'PASS',@seed_tech,TIMESTAMPADD(HOUR,5,TIMESTAMPADD(DAY, -6, @seed_now)) FROM checklist_template_items WHERE template_id=@seed_template_5;

INSERT INTO maintenance_comments (request_id,user_id,content,created_at,updated_at) VALUES (@seed_request_3,@seed_owner_a,'Tôi đã mô tả hiện tượng, nhờ kỹ thuật viên kiểm tra giúp.',TIMESTAMPADD(HOUR,1,TIMESTAMPADD(DAY, -6, @seed_now)),TIMESTAMPADD(HOUR,1,TIMESTAMPADD(DAY, -6, @seed_now)));

INSERT INTO maintenance_comments (request_id,user_id,content,created_at,updated_at) VALUES (@seed_request_3,@seed_tech,'Đã thay bộ điều khiển và kiểm tra chu trình gia nhiệt.',TIMESTAMPADD(HOUR,6,TIMESTAMPADD(DAY, -6, @seed_now)),TIMESTAMPADD(HOUR,6,TIMESTAMPADD(DAY, -6, @seed_now)));

INSERT INTO notifications (user_id,request_id,event_type,title,content,created_at) VALUES (@seed_owner_a,@seed_request_3,'REQUEST_RESOLVED','Bình nóng lạnh không làm nóng','Kỹ thuật viên đã báo sửa xong, vui lòng kiểm tra và xác nhận.',TIMESTAMPADD(HOUR,6,TIMESTAMPADD(DAY, -6, @seed_now)));

INSERT INTO maintenance_requests (equipment_id,requester_id,technician_id,request_type,title,description,status,actual_cause,resolution,accepted_at,started_at,resolved_at,completed_at,created_at,updated_at,version) VALUES (@seed_equipment_a_1,@seed_owner_a,@seed_tech,'CORRECTIVE','Bếp từ không nhận nồi','Một vùng nấu không nhận nồi phù hợp.','COMPLETED','Cảm biến nhận diện nồi bị lỗi.','Đã thay cảm biến, kiểm tra cả hai vùng nấu; chủ sở hữu xác nhận hoạt động bình thường.',TIMESTAMPADD(HOUR,3,TIMESTAMPADD(DAY, -12, @seed_now)),TIMESTAMPADD(HOUR,4,TIMESTAMPADD(DAY, -12, @seed_now)),TIMESTAMPADD(HOUR,6,TIMESTAMPADD(DAY, -12, @seed_now)),TIMESTAMPADD(HOUR,8,TIMESTAMPADD(DAY, -12, @seed_now)),TIMESTAMPADD(DAY, -12, @seed_now),TIMESTAMPADD(HOUR,8,TIMESTAMPADD(DAY, -12, @seed_now)),6);

SET @seed_request_4=LAST_INSERT_ID();

INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,old_technician_id,new_technician_id,note,created_at) VALUES (@seed_request_4,@seed_owner_a,NULL,'CREATED',NULL,NULL,'Chủ sở hữu tạo yêu cầu.',TIMESTAMPADD(HOUR,0,TIMESTAMPADD(DAY, -12, @seed_now)));

INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,old_technician_id,new_technician_id,note,created_at) VALUES (@seed_request_4,@seed_owner_a,'CREATED','PENDING',NULL,NULL,'Chủ sở hữu gửi yêu cầu sửa chữa.',TIMESTAMPADD(HOUR,1,TIMESTAMPADD(DAY, -12, @seed_now)));

INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,old_technician_id,new_technician_id,note,created_at) VALUES (@seed_request_4,@seed_admin,'PENDING','ASSIGNED',NULL,@seed_tech,'Quản trị viên phân công kỹ thuật viên.',TIMESTAMPADD(HOUR,2,TIMESTAMPADD(DAY, -12, @seed_now)));

INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,old_technician_id,new_technician_id,note,created_at) VALUES (@seed_request_4,@seed_tech,'ASSIGNED','ACCEPTED',@seed_tech,@seed_tech,'Kỹ thuật viên đã tiếp nhận.',TIMESTAMPADD(HOUR,3,TIMESTAMPADD(DAY, -12, @seed_now)));

INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,old_technician_id,new_technician_id,note,created_at) VALUES (@seed_request_4,@seed_tech,'ACCEPTED','IN_PROGRESS',@seed_tech,@seed_tech,'Kỹ thuật viên bắt đầu sửa chữa.',TIMESTAMPADD(HOUR,4,TIMESTAMPADD(DAY, -12, @seed_now)));

INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,old_technician_id,new_technician_id,note,created_at) VALUES (@seed_request_4,@seed_tech,'IN_PROGRESS','RESOLVED',@seed_tech,@seed_tech,'Kỹ thuật viên báo sửa xong, chờ chủ sở hữu xác nhận.',TIMESTAMPADD(HOUR,6,TIMESTAMPADD(DAY, -12, @seed_now)));

INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,old_technician_id,new_technician_id,note,created_at) VALUES (@seed_request_4,@seed_owner_a,'RESOLVED','COMPLETED',@seed_tech,@seed_tech,'Chủ sở hữu đã kiểm tra và xác nhận hoàn tất.',TIMESTAMPADD(HOUR,8,TIMESTAMPADD(DAY, -12, @seed_now)));

INSERT INTO maintenance_checklist_items (request_id,source_item_id,instruction,sort_order,required,result,checked_by,checked_at) SELECT @seed_request_4,id,instruction,sort_order,required,'PASS',@seed_tech,TIMESTAMPADD(HOUR,5,TIMESTAMPADD(DAY, -12, @seed_now)) FROM checklist_template_items WHERE template_id=@seed_template_1;

INSERT INTO maintenance_comments (request_id,user_id,content,created_at,updated_at) VALUES (@seed_request_4,@seed_owner_a,'Tôi đã mô tả hiện tượng, nhờ kỹ thuật viên kiểm tra giúp.',TIMESTAMPADD(HOUR,1,TIMESTAMPADD(DAY, -12, @seed_now)),TIMESTAMPADD(HOUR,1,TIMESTAMPADD(DAY, -12, @seed_now)));

INSERT INTO maintenance_comments (request_id,user_id,content,created_at,updated_at) VALUES (@seed_request_4,@seed_tech,'Đã thay cảm biến, kiểm tra cả hai vùng nấu; chủ sở hữu xác nhận hoạt động bình thường.',TIMESTAMPADD(HOUR,6,TIMESTAMPADD(DAY, -12, @seed_now)),TIMESTAMPADD(HOUR,6,TIMESTAMPADD(DAY, -12, @seed_now)));

INSERT INTO notifications (user_id,request_id,event_type,title,content,created_at) VALUES (@seed_owner_a,@seed_request_4,'REQUEST_COMPLETED','Bếp từ không nhận nồi','Yêu cầu đã hoàn tất.',TIMESTAMPADD(HOUR,8,TIMESTAMPADD(DAY, -12, @seed_now)));

INSERT INTO maintenance_feedback (request_id,user_id,technician_id,rating,comment,created_at,updated_at) VALUES (@seed_request_4,@seed_owner_a,@seed_tech,5,'Thiết bị hoạt động bình thường sau sửa chữa.',TIMESTAMPADD(HOUR,9,TIMESTAMPADD(DAY, -12, @seed_now)),TIMESTAMPADD(HOUR,9,TIMESTAMPADD(DAY, -12, @seed_now)));

INSERT INTO maintenance_requests (equipment_id,requester_id,technician_id,request_type,title,description,status,actual_cause,resolution,accepted_at,started_at,resolved_at,completed_at,created_at,updated_at,version) VALUES (@seed_equipment_b_0,@seed_owner_b,NULL,'CORRECTIVE','Tủ lạnh phát tiếng ồn','Tủ lạnh có tiếng rung bất thường khi chạy.','CREATED',NULL,NULL,NULL,NULL,NULL,NULL,TIMESTAMPADD(DAY, -1, @seed_now),TIMESTAMPADD(HOUR,0,TIMESTAMPADD(DAY, -1, @seed_now)),0);

SET @seed_request_5=LAST_INSERT_ID();

INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,old_technician_id,new_technician_id,note,created_at) VALUES (@seed_request_5,@seed_owner_b,NULL,'CREATED',NULL,NULL,'Chủ sở hữu tạo yêu cầu.',TIMESTAMPADD(HOUR,0,TIMESTAMPADD(DAY, -1, @seed_now)));

INSERT INTO maintenance_requests (equipment_id,requester_id,technician_id,request_type,title,description,status,actual_cause,resolution,accepted_at,started_at,resolved_at,completed_at,created_at,updated_at,version) VALUES (@seed_equipment_b_1,@seed_owner_b,NULL,'CORRECTIVE','Bếp từ báo lỗi khi nấu','Bảng điều khiển hiển thị thông báo lỗi trong khi nấu.','PENDING',NULL,NULL,NULL,NULL,NULL,NULL,TIMESTAMPADD(DAY, -2, @seed_now),TIMESTAMPADD(HOUR,0,TIMESTAMPADD(DAY, -2, @seed_now)),1);

SET @seed_request_6=LAST_INSERT_ID();

INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,old_technician_id,new_technician_id,note,created_at) VALUES (@seed_request_6,@seed_owner_b,NULL,'CREATED',NULL,NULL,'Chủ sở hữu tạo yêu cầu.',TIMESTAMPADD(HOUR,0,TIMESTAMPADD(DAY, -2, @seed_now)));

INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,old_technician_id,new_technician_id,note,created_at) VALUES (@seed_request_6,@seed_owner_b,'CREATED','PENDING',NULL,NULL,'Chủ sở hữu gửi yêu cầu sửa chữa.',TIMESTAMPADD(HOUR,1,TIMESTAMPADD(DAY, -2, @seed_now)));

INSERT INTO notifications (user_id,request_id,event_type,title,content,created_at) VALUES (@seed_admin,@seed_request_6,'REQUEST_ESCALATED','Bếp từ báo lỗi khi nấu','Có yêu cầu mới đang chờ phân công.',TIMESTAMPADD(DAY, -2, @seed_now));

INSERT INTO maintenance_requests (equipment_id,requester_id,technician_id,request_type,title,description,status,actual_cause,resolution,accepted_at,started_at,resolved_at,completed_at,created_at,updated_at,version) VALUES (@seed_equipment_b_2,@seed_owner_b,@seed_tech,'CORRECTIVE','Điều hòa làm lạnh chậm','Phòng không đạt nhiệt độ cài đặt sau thời gian vận hành.','ACCEPTED',NULL,NULL,TIMESTAMPADD(HOUR,3,TIMESTAMPADD(DAY, -4, @seed_now)),NULL,NULL,NULL,TIMESTAMPADD(DAY, -4, @seed_now),TIMESTAMPADD(HOUR,3,TIMESTAMPADD(DAY, -4, @seed_now)),3);

SET @seed_request_7=LAST_INSERT_ID();

INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,old_technician_id,new_technician_id,note,created_at) VALUES (@seed_request_7,@seed_owner_b,NULL,'CREATED',NULL,NULL,'Chủ sở hữu tạo yêu cầu.',TIMESTAMPADD(HOUR,0,TIMESTAMPADD(DAY, -4, @seed_now)));

INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,old_technician_id,new_technician_id,note,created_at) VALUES (@seed_request_7,@seed_owner_b,'CREATED','PENDING',NULL,NULL,'Chủ sở hữu gửi yêu cầu sửa chữa.',TIMESTAMPADD(HOUR,1,TIMESTAMPADD(DAY, -4, @seed_now)));

INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,old_technician_id,new_technician_id,note,created_at) VALUES (@seed_request_7,@seed_admin,'PENDING','ASSIGNED',NULL,@seed_tech,'Quản trị viên phân công kỹ thuật viên.',TIMESTAMPADD(HOUR,2,TIMESTAMPADD(DAY, -4, @seed_now)));

INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,old_technician_id,new_technician_id,note,created_at) VALUES (@seed_request_7,@seed_tech,'ASSIGNED','ACCEPTED',@seed_tech,@seed_tech,'Kỹ thuật viên đã tiếp nhận.',TIMESTAMPADD(HOUR,3,TIMESTAMPADD(DAY, -4, @seed_now)));

INSERT INTO maintenance_checklist_items (request_id,source_item_id,instruction,sort_order,required,result,checked_by,checked_at) SELECT @seed_request_7,id,instruction,sort_order,required,'PENDING',NULL,NULL FROM checklist_template_items WHERE template_id=@seed_template_2;

INSERT INTO maintenance_comments (request_id,user_id,content,created_at,updated_at) VALUES (@seed_request_7,@seed_owner_b,'Tôi đã mô tả hiện tượng, nhờ kỹ thuật viên kiểm tra giúp.',TIMESTAMPADD(HOUR,1,TIMESTAMPADD(DAY, -4, @seed_now)),TIMESTAMPADD(HOUR,1,TIMESTAMPADD(DAY, -4, @seed_now)));

INSERT INTO maintenance_comments (request_id,user_id,content,created_at,updated_at) VALUES (@seed_request_7,@seed_tech,'Tôi đã nhận yêu cầu và sẽ cập nhật tiến độ tại đây.',TIMESTAMPADD(HOUR,2,TIMESTAMPADD(DAY, -4, @seed_now)),TIMESTAMPADD(HOUR,2,TIMESTAMPADD(DAY, -4, @seed_now)));

INSERT INTO notifications (user_id,request_id,event_type,title,content,created_at) VALUES (@seed_owner_b,@seed_request_7,'REQUEST_ASSIGNED','Điều hòa làm lạnh chậm','Yêu cầu đã được phân công kỹ thuật viên xử lý.',TIMESTAMPADD(HOUR,2,TIMESTAMPADD(DAY, -4, @seed_now)));

INSERT INTO maintenance_requests (equipment_id,requester_id,technician_id,request_type,title,description,status,actual_cause,resolution,accepted_at,started_at,resolved_at,completed_at,created_at,updated_at,version) VALUES (@seed_equipment_b_3,@seed_owner_b,@seed_tech,'CORRECTIVE','Máy giặt không xả nước','Sau chu trình giặt, nước vẫn còn trong lồng.','ON_HOLD',NULL,NULL,TIMESTAMPADD(HOUR,3,TIMESTAMPADD(DAY, -7, @seed_now)),TIMESTAMPADD(HOUR,4,TIMESTAMPADD(DAY, -7, @seed_now)),NULL,NULL,TIMESTAMPADD(DAY, -7, @seed_now),TIMESTAMPADD(HOUR,4,TIMESTAMPADD(DAY, -7, @seed_now)),4);

SET @seed_request_8=LAST_INSERT_ID();

INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,old_technician_id,new_technician_id,note,created_at) VALUES (@seed_request_8,@seed_owner_b,NULL,'CREATED',NULL,NULL,'Chủ sở hữu tạo yêu cầu.',TIMESTAMPADD(HOUR,0,TIMESTAMPADD(DAY, -7, @seed_now)));

INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,old_technician_id,new_technician_id,note,created_at) VALUES (@seed_request_8,@seed_owner_b,'CREATED','PENDING',NULL,NULL,'Chủ sở hữu gửi yêu cầu sửa chữa.',TIMESTAMPADD(HOUR,1,TIMESTAMPADD(DAY, -7, @seed_now)));

INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,old_technician_id,new_technician_id,note,created_at) VALUES (@seed_request_8,@seed_admin,'PENDING','ASSIGNED',NULL,@seed_tech,'Quản trị viên phân công kỹ thuật viên.',TIMESTAMPADD(HOUR,2,TIMESTAMPADD(DAY, -7, @seed_now)));

INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,old_technician_id,new_technician_id,note,created_at) VALUES (@seed_request_8,@seed_tech,'ASSIGNED','ACCEPTED',@seed_tech,@seed_tech,'Kỹ thuật viên đã tiếp nhận.',TIMESTAMPADD(HOUR,3,TIMESTAMPADD(DAY, -7, @seed_now)));

INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,old_technician_id,new_technician_id,note,created_at) VALUES (@seed_request_8,@seed_tech,'ACCEPTED','IN_PROGRESS',@seed_tech,@seed_tech,'Kỹ thuật viên bắt đầu sửa chữa.',TIMESTAMPADD(HOUR,4,TIMESTAMPADD(DAY, -7, @seed_now)));

INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,old_technician_id,new_technician_id,note,created_at) VALUES (@seed_request_8,@seed_tech,'IN_PROGRESS','ON_HOLD',@seed_tech,@seed_tech,'Tạm dừng để chờ linh kiện thay thế.',TIMESTAMPADD(HOUR,5,TIMESTAMPADD(DAY, -7, @seed_now)));

INSERT INTO maintenance_checklist_items (request_id,source_item_id,instruction,sort_order,required,result,checked_by,checked_at) SELECT @seed_request_8,id,instruction,sort_order,required,'PENDING',NULL,NULL FROM checklist_template_items WHERE template_id=@seed_template_3;

INSERT INTO maintenance_comments (request_id,user_id,content,created_at,updated_at) VALUES (@seed_request_8,@seed_owner_b,'Tôi đã mô tả hiện tượng, nhờ kỹ thuật viên kiểm tra giúp.',TIMESTAMPADD(HOUR,1,TIMESTAMPADD(DAY, -7, @seed_now)),TIMESTAMPADD(HOUR,1,TIMESTAMPADD(DAY, -7, @seed_now)));

INSERT INTO maintenance_comments (request_id,user_id,content,created_at,updated_at) VALUES (@seed_request_8,@seed_tech,'Tôi đã nhận yêu cầu và sẽ cập nhật tiến độ tại đây.',TIMESTAMPADD(HOUR,2,TIMESTAMPADD(DAY, -7, @seed_now)),TIMESTAMPADD(HOUR,2,TIMESTAMPADD(DAY, -7, @seed_now)));

INSERT INTO notifications (user_id,request_id,event_type,title,content,created_at) VALUES (@seed_owner_b,@seed_request_8,'REQUEST_ASSIGNED','Máy giặt không xả nước','Yêu cầu đã được phân công kỹ thuật viên xử lý.',TIMESTAMPADD(HOUR,2,TIMESTAMPADD(DAY, -7, @seed_now)));

INSERT INTO maintenance_requests (equipment_id,requester_id,technician_id,request_type,title,description,status,actual_cause,resolution,accepted_at,started_at,resolved_at,completed_at,created_at,updated_at,version) VALUES (@seed_equipment_b_9,@seed_owner_b,@seed_tech,'CORRECTIVE','Máy lọc nước chảy yếu','Lưu lượng nước ở vòi thấp hơn bình thường.','COMPLETED','Bộ lọc đã đến kỳ thay thế.','Đã thay lõi lọc và kiểm tra lưu lượng; chủ sở hữu xác nhận nước ra ổn định.',TIMESTAMPADD(HOUR,3,TIMESTAMPADD(DAY, -10, @seed_now)),TIMESTAMPADD(HOUR,4,TIMESTAMPADD(DAY, -10, @seed_now)),TIMESTAMPADD(HOUR,6,TIMESTAMPADD(DAY, -10, @seed_now)),TIMESTAMPADD(HOUR,8,TIMESTAMPADD(DAY, -10, @seed_now)),TIMESTAMPADD(DAY, -10, @seed_now),TIMESTAMPADD(HOUR,8,TIMESTAMPADD(DAY, -10, @seed_now)),6);

SET @seed_request_9=LAST_INSERT_ID();

INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,old_technician_id,new_technician_id,note,created_at) VALUES (@seed_request_9,@seed_owner_b,NULL,'CREATED',NULL,NULL,'Chủ sở hữu tạo yêu cầu.',TIMESTAMPADD(HOUR,0,TIMESTAMPADD(DAY, -10, @seed_now)));

INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,old_technician_id,new_technician_id,note,created_at) VALUES (@seed_request_9,@seed_owner_b,'CREATED','PENDING',NULL,NULL,'Chủ sở hữu gửi yêu cầu sửa chữa.',TIMESTAMPADD(HOUR,1,TIMESTAMPADD(DAY, -10, @seed_now)));

INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,old_technician_id,new_technician_id,note,created_at) VALUES (@seed_request_9,@seed_admin,'PENDING','ASSIGNED',NULL,@seed_tech,'Quản trị viên phân công kỹ thuật viên.',TIMESTAMPADD(HOUR,2,TIMESTAMPADD(DAY, -10, @seed_now)));

INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,old_technician_id,new_technician_id,note,created_at) VALUES (@seed_request_9,@seed_tech,'ASSIGNED','ACCEPTED',@seed_tech,@seed_tech,'Kỹ thuật viên đã tiếp nhận.',TIMESTAMPADD(HOUR,3,TIMESTAMPADD(DAY, -10, @seed_now)));

INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,old_technician_id,new_technician_id,note,created_at) VALUES (@seed_request_9,@seed_tech,'ACCEPTED','IN_PROGRESS',@seed_tech,@seed_tech,'Kỹ thuật viên bắt đầu sửa chữa.',TIMESTAMPADD(HOUR,4,TIMESTAMPADD(DAY, -10, @seed_now)));

INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,old_technician_id,new_technician_id,note,created_at) VALUES (@seed_request_9,@seed_tech,'IN_PROGRESS','RESOLVED',@seed_tech,@seed_tech,'Kỹ thuật viên báo sửa xong, chờ chủ sở hữu xác nhận.',TIMESTAMPADD(HOUR,6,TIMESTAMPADD(DAY, -10, @seed_now)));

INSERT INTO maintenance_status_history (request_id,changed_by,old_status,new_status,old_technician_id,new_technician_id,note,created_at) VALUES (@seed_request_9,@seed_owner_b,'RESOLVED','COMPLETED',@seed_tech,@seed_tech,'Chủ sở hữu đã kiểm tra và xác nhận hoàn tất.',TIMESTAMPADD(HOUR,8,TIMESTAMPADD(DAY, -10, @seed_now)));

INSERT INTO maintenance_checklist_items (request_id,source_item_id,instruction,sort_order,required,result,checked_by,checked_at) SELECT @seed_request_9,id,instruction,sort_order,required,'PASS',@seed_tech,TIMESTAMPADD(HOUR,5,TIMESTAMPADD(DAY, -10, @seed_now)) FROM checklist_template_items WHERE template_id=@seed_template_9;

INSERT INTO maintenance_comments (request_id,user_id,content,created_at,updated_at) VALUES (@seed_request_9,@seed_owner_b,'Tôi đã mô tả hiện tượng, nhờ kỹ thuật viên kiểm tra giúp.',TIMESTAMPADD(HOUR,1,TIMESTAMPADD(DAY, -10, @seed_now)),TIMESTAMPADD(HOUR,1,TIMESTAMPADD(DAY, -10, @seed_now)));

INSERT INTO maintenance_comments (request_id,user_id,content,created_at,updated_at) VALUES (@seed_request_9,@seed_tech,'Đã thay lõi lọc và kiểm tra lưu lượng; chủ sở hữu xác nhận nước ra ổn định.',TIMESTAMPADD(HOUR,6,TIMESTAMPADD(DAY, -10, @seed_now)),TIMESTAMPADD(HOUR,6,TIMESTAMPADD(DAY, -10, @seed_now)));

INSERT INTO notifications (user_id,request_id,event_type,title,content,created_at) VALUES (@seed_owner_b,@seed_request_9,'REQUEST_COMPLETED','Máy lọc nước chảy yếu','Yêu cầu đã hoàn tất.',TIMESTAMPADD(HOUR,8,TIMESTAMPADD(DAY, -10, @seed_now)));

INSERT INTO maintenance_feedback (request_id,user_id,technician_id,rating,comment,created_at,updated_at) VALUES (@seed_request_9,@seed_owner_b,@seed_tech,5,'Thiết bị hoạt động bình thường sau sửa chữa.',TIMESTAMPADD(HOUR,9,TIMESTAMPADD(DAY, -10, @seed_now)),TIMESTAMPADD(HOUR,9,TIMESTAMPADD(DAY, -10, @seed_now)));

INSERT INTO maintenance_costs (request_id,created_by,cost_type,description,amount,status,reviewed_by,reviewed_at,review_note,created_at) VALUES (@seed_request_2,@seed_tech,'LABOR','Công kiểm tra máy giặt',150000,'PENDING',NULL,NULL,NULL,TIMESTAMPADD(HOUR,4,TIMESTAMPADD(DAY, -5, @seed_now)));

INSERT INTO maintenance_costs (request_id,created_by,cost_type,description,amount,status,reviewed_by,reviewed_at,review_note,created_at) VALUES (@seed_request_2,@seed_tech,'MATERIAL','Bộ giảm rung máy giặt',450000,'PENDING',NULL,NULL,NULL,TIMESTAMPADD(HOUR,4,TIMESTAMPADD(DAY, -5, @seed_now)));

INSERT INTO maintenance_costs (request_id,created_by,cost_type,description,amount,status,reviewed_by,reviewed_at,review_note,created_at) VALUES (@seed_request_3,@seed_tech,'LABOR','Công thay bộ điều khiển nhiệt',200000,'PENDING',NULL,NULL,NULL,TIMESTAMPADD(HOUR,4,TIMESTAMPADD(DAY, -6, @seed_now)));

INSERT INTO maintenance_costs (request_id,created_by,cost_type,description,amount,status,reviewed_by,reviewed_at,review_note,created_at) VALUES (@seed_request_4,@seed_tech,'MATERIAL','Cảm biến nhận diện nồi',300000,'APPROVED',@seed_admin,TIMESTAMPADD(HOUR,5,TIMESTAMPADD(DAY, -12, @seed_now)),'Đã kiểm tra chứng từ.',TIMESTAMPADD(HOUR,4,TIMESTAMPADD(DAY, -12, @seed_now)));

INSERT INTO maintenance_costs (request_id,created_by,cost_type,description,amount,status,reviewed_by,reviewed_at,review_note,created_at) VALUES (@seed_request_9,@seed_tech,'MATERIAL','Bộ lõi lọc thay thế',650000,'APPROVED',@seed_admin,TIMESTAMPADD(HOUR,5,TIMESTAMPADD(DAY, -10, @seed_now)),'Đã kiểm tra chứng từ.',TIMESTAMPADD(HOUR,4,TIMESTAMPADD(DAY, -10, @seed_now)));

INSERT INTO maintenance_costs (request_id,created_by,cost_type,description,amount,status,reviewed_by,reviewed_at,review_note,created_at) VALUES (@seed_request_8,@seed_tech,'EXTERNAL_SERVICE','Đề xuất dịch vụ kiểm tra bổ sung',100000,'REJECTED',@seed_admin,TIMESTAMPADD(HOUR,5,TIMESTAMPADD(DAY, -7, @seed_now)),'Chưa cần sử dụng dịch vụ bên ngoài.',TIMESTAMPADD(HOUR,4,TIMESTAMPADD(DAY, -7, @seed_now)));

INSERT INTO maintenance_schedules (equipment_id,template_id,created_by,preferred_technician_id,name,description,interval_value,interval_unit,next_due_at,anchor_due_at,occurrence_index,status,version,created_at,updated_at) VALUES (@seed_equipment_a_0,@seed_template_0,@seed_admin,NULL,'Bảo trì tủ lạnh căn hộ A101','Kiểm tra thiết bị định kỳ theo kế hoạch quản lý căn hộ.',6,'MONTH',TIMESTAMPADD(DAY,15,@seed_now),TIMESTAMPADD(DAY,15,@seed_now),0,'ACTIVE',0,@seed_now,@seed_now);

INSERT INTO maintenance_schedules (equipment_id,template_id,created_by,preferred_technician_id,name,description,interval_value,interval_unit,next_due_at,anchor_due_at,occurrence_index,status,version,created_at,updated_at) VALUES (@seed_equipment_a_2,@seed_template_2,@seed_admin,NULL,'Bảo trì máy điều hòa căn hộ A101','Kiểm tra thiết bị định kỳ theo kế hoạch quản lý căn hộ.',3,'MONTH',TIMESTAMPADD(DAY,7,@seed_now),TIMESTAMPADD(DAY,7,@seed_now),0,'ACTIVE',0,@seed_now,@seed_now);

INSERT INTO maintenance_schedules (equipment_id,template_id,created_by,preferred_technician_id,name,description,interval_value,interval_unit,next_due_at,anchor_due_at,occurrence_index,status,version,created_at,updated_at) VALUES (@seed_equipment_a_9,@seed_template_9,@seed_admin,NULL,'Bảo trì máy lọc nước căn hộ A101','Kiểm tra thiết bị định kỳ theo kế hoạch quản lý căn hộ.',6,'MONTH',TIMESTAMPADD(DAY,21,@seed_now),TIMESTAMPADD(DAY,21,@seed_now),0,'ACTIVE',0,@seed_now,@seed_now);

INSERT INTO maintenance_schedules (equipment_id,template_id,created_by,preferred_technician_id,name,description,interval_value,interval_unit,next_due_at,anchor_due_at,occurrence_index,status,version,created_at,updated_at) VALUES (@seed_equipment_b_3,@seed_template_3,@seed_admin,NULL,'Bảo trì máy giặt căn hộ B202','Kiểm tra thiết bị định kỳ theo kế hoạch quản lý căn hộ.',6,'MONTH',TIMESTAMPADD(DAY,10,@seed_now),TIMESTAMPADD(DAY,10,@seed_now),0,'ACTIVE',0,@seed_now,@seed_now);

INSERT INTO maintenance_schedules (equipment_id,template_id,created_by,preferred_technician_id,name,description,interval_value,interval_unit,next_due_at,anchor_due_at,occurrence_index,status,version,created_at,updated_at) VALUES (@seed_equipment_b_5,@seed_template_5,@seed_admin,NULL,'Bảo trì bình nóng lạnh căn hộ B202','Kiểm tra thiết bị định kỳ theo kế hoạch quản lý căn hộ.',6,'MONTH',TIMESTAMPADD(DAY,14,@seed_now),TIMESTAMPADD(DAY,14,@seed_now),0,'ACTIVE',0,@seed_now,@seed_now);

INSERT INTO maintenance_schedules (equipment_id,template_id,created_by,preferred_technician_id,name,description,interval_value,interval_unit,next_due_at,anchor_due_at,occurrence_index,status,version,created_at,updated_at) VALUES (@seed_equipment_b_6,@seed_template_6,@seed_admin,NULL,'Bảo trì máy hút mùi căn hộ B202','Kiểm tra thiết bị định kỳ theo kế hoạch quản lý căn hộ.',3,'MONTH',TIMESTAMPADD(DAY,5,@seed_now),TIMESTAMPADD(DAY,5,@seed_now),0,'ACTIVE',0,@seed_now,@seed_now);

INSERT INTO maintenance_attachments (request_id,uploaded_by,file_name,storage_key,mime_type,size_bytes,created_at) VALUES (@seed_request_4,@seed_tech,'bien-ban-xu-ly-bep-tu.txt','apartment-service/cooker-report','text/plain',227,TIMESTAMPADD(HOUR,5,TIMESTAMPADD(DAY, -12, @seed_now)));

SET @seed_attachment=LAST_INSERT_ID();

INSERT INTO maintenance_attachment_contents (attachment_id,content) VALUES (@seed_attachment,0x4269c3aa6e2062e1baa36e2078e1bbad206cc3bd2079c3aa752063e1baa7752062e1babf702074e1bbab0a4be1bbb920746875e1baad74207669c3aa6e20c491c3a320746861792063e1baa36d206269e1babf6e206e68e1baad6e206469e1bb876e206ee1bb93692076c3a0206b69e1bb836d207472612076e1baad6e2068c3a06e682e0a4368e1bba72073e1bb9f2068e1bbaf7520c491c3a3206b69e1bb836d2074726120746869e1babf742062e1bb8b2076c3a02078c3a163206e68e1baad6e20686fc3a06e2074e1baa574207472c3aa6e2068e1bb87207468e1bb916e672e0a);
