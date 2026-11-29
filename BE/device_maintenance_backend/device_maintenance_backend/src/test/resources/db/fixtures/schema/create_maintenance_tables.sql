-- Keep the existing `user` and role tables and their data unchanged.
-- The supplied SQL starts at the equipment foreign keys. The two definitions
-- below provide a minimal category/equipment schema for the remaining tables.
CREATE TABLE equipment_categories (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(150) NOT NULL,
    description TEXT,
    active BOOLEAN NOT NULL DEFAULT TRUE
) ENGINE=InnoDB;

CREATE TABLE equipment (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    code VARCHAR(100) NOT NULL UNIQUE,
    name VARCHAR(200) NOT NULL,
    description TEXT,
    location VARCHAR(255),
    technician_id BIGINT,
    category_id BIGINT NOT NULL,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    FOREIGN KEY(technician_id) REFERENCES `user`(user_id),
    FOREIGN KEY(category_id) REFERENCES equipment_categories(id)
) ENGINE=InnoDB;

CREATE TABLE checklist_templates (
 id BIGINT PRIMARY KEY AUTO_INCREMENT, category_id BIGINT NOT NULL,
 name VARCHAR(150) NOT NULL, active BOOLEAN NOT NULL DEFAULT TRUE, created_by BIGINT NOT NULL,
 FOREIGN KEY(category_id) REFERENCES equipment_categories(id), FOREIGN KEY(created_by) REFERENCES `user`(user_id)
) ENGINE=InnoDB;
CREATE TABLE checklist_template_items (
 id BIGINT PRIMARY KEY AUTO_INCREMENT, template_id BIGINT NOT NULL,
 instruction VARCHAR(500) NOT NULL, sort_order INT UNSIGNED NOT NULL,
 required BOOLEAN NOT NULL DEFAULT TRUE,
 FOREIGN KEY(template_id) REFERENCES checklist_templates(id), UNIQUE(template_id,sort_order)
) ENGINE=InnoDB;
CREATE TABLE maintenance_schedules (
 id BIGINT PRIMARY KEY AUTO_INCREMENT, equipment_id BIGINT NOT NULL, template_id BIGINT,
 created_by BIGINT NOT NULL, preferred_technician_id BIGINT,
 name VARCHAR(200) NOT NULL, description TEXT,
 interval_value INT UNSIGNED NOT NULL, interval_unit ENUM('DAY','WEEK','MONTH','YEAR') NOT NULL,
 next_due_at DATETIME(6) NOT NULL, status ENUM('ACTIVE','PAUSED','INACTIVE') NOT NULL DEFAULT 'ACTIVE',
 created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
 updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
 CHECK(interval_value > 0), FOREIGN KEY(equipment_id) REFERENCES equipment(id),
 FOREIGN KEY(template_id) REFERENCES checklist_templates(id), FOREIGN KEY(created_by) REFERENCES `user`(user_id),
 FOREIGN KEY(preferred_technician_id) REFERENCES `user`(user_id), INDEX(status,next_due_at)
) ENGINE=InnoDB;
CREATE TABLE maintenance_requests (
 id BIGINT PRIMARY KEY AUTO_INCREMENT, equipment_id BIGINT NOT NULL, requester_id BIGINT,
 technician_id BIGINT, schedule_id BIGINT, scheduled_for DATETIME(6),
 request_type ENUM('CORRECTIVE','PREVENTIVE') NOT NULL,
 title VARCHAR(200) NOT NULL, description TEXT NOT NULL,
 priority ENUM('LOW','MEDIUM','HIGH','CRITICAL') NOT NULL DEFAULT 'MEDIUM',
 status ENUM('CREATED','AI_DIAGNOSING','AI_DIAGNOSED','SELF_RESOLVED','PENDING','ASSIGNED','ACCEPTED','IN_PROGRESS','ON_HOLD','RESOLVED','COMPLETED','REOPENED','CANCELLED') NOT NULL DEFAULT 'CREATED',
 actual_cause TEXT, resolution TEXT, accepted_at DATETIME(6), started_at DATETIME(6),
 resolved_at DATETIME(6), completed_at DATETIME(6),
 created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
 updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
 version BIGINT NOT NULL DEFAULT 0,
 FOREIGN KEY(equipment_id) REFERENCES equipment(id), FOREIGN KEY(requester_id) REFERENCES `user`(user_id),
 FOREIGN KEY(technician_id) REFERENCES `user`(user_id), FOREIGN KEY(schedule_id) REFERENCES maintenance_schedules(id),
 UNIQUE(schedule_id,scheduled_for),
 CHECK((request_type='CORRECTIVE' AND requester_id IS NOT NULL AND schedule_id IS NULL AND scheduled_for IS NULL) OR (request_type='PREVENTIVE' AND schedule_id IS NOT NULL AND scheduled_for IS NOT NULL)),
 INDEX(equipment_id,created_at), INDEX(requester_id,status), INDEX(technician_id,status), INDEX(status,priority,created_at)
) ENGINE=InnoDB;
CREATE TABLE maintenance_status_history (
 id BIGINT PRIMARY KEY AUTO_INCREMENT, request_id BIGINT NOT NULL, changed_by BIGINT,
 old_status VARCHAR(30), new_status VARCHAR(30) NOT NULL, note TEXT,
 old_technician_id BIGINT, new_technician_id BIGINT,
 created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
 FOREIGN KEY(request_id) REFERENCES maintenance_requests(id), FOREIGN KEY(changed_by) REFERENCES `user`(user_id),
 FOREIGN KEY(old_technician_id) REFERENCES `user`(user_id), FOREIGN KEY(new_technician_id) REFERENCES `user`(user_id),
 INDEX(request_id,created_at)
) ENGINE=InnoDB;
CREATE TABLE maintenance_checklist_items (
 id BIGINT PRIMARY KEY AUTO_INCREMENT, request_id BIGINT NOT NULL, source_item_id BIGINT,
 instruction VARCHAR(500) NOT NULL, sort_order INT UNSIGNED NOT NULL, required BOOLEAN NOT NULL DEFAULT TRUE,
 result ENUM('PENDING','PASS','FAIL','NOT_APPLICABLE') NOT NULL DEFAULT 'PENDING',
 note TEXT, checked_by BIGINT, checked_at DATETIME(6),
 FOREIGN KEY(request_id) REFERENCES maintenance_requests(id), FOREIGN KEY(source_item_id) REFERENCES checklist_template_items(id) ON DELETE SET NULL,
 FOREIGN KEY(checked_by) REFERENCES `user`(user_id), UNIQUE(request_id,sort_order)
) ENGINE=InnoDB;
CREATE TABLE ai_sessions (
 id BIGINT PRIMARY KEY AUTO_INCREMENT, request_id BIGINT NOT NULL, user_id BIGINT NOT NULL,
 status ENUM('OPEN','CLOSED','FAILED') NOT NULL DEFAULT 'OPEN', model_name VARCHAR(100),
 possible_causes TEXT, suggested_steps TEXT, safety_warning TEXT,
 severity ENUM('LOW','MEDIUM','HIGH','CRITICAL','UNKNOWN') NOT NULL DEFAULT 'UNKNOWN',
 recommend_technician BOOLEAN DEFAULT NULL, diagnosed_at DATETIME(6),
 helpful BOOLEAN DEFAULT NULL, feedback_comment TEXT, feedback_at DATETIME(6),
 created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6), closed_at DATETIME(6),
 FOREIGN KEY(request_id) REFERENCES maintenance_requests(id), FOREIGN KEY(user_id) REFERENCES `user`(user_id), INDEX(request_id,created_at)
) ENGINE=InnoDB;
CREATE TABLE ai_messages (
 id BIGINT PRIMARY KEY AUTO_INCREMENT, session_id BIGINT NOT NULL,
 sender ENUM('USER','ASSISTANT') NOT NULL, content TEXT NOT NULL,
 created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
 FOREIGN KEY(session_id) REFERENCES ai_sessions(id), INDEX(session_id,id)
) ENGINE=InnoDB;
CREATE TABLE maintenance_attachments (
 id BIGINT PRIMARY KEY AUTO_INCREMENT, request_id BIGINT NOT NULL, ai_message_id BIGINT,
 uploaded_by BIGINT NOT NULL, file_name VARCHAR(255) NOT NULL, storage_key VARCHAR(512) NOT NULL UNIQUE,
 mime_type VARCHAR(100) NOT NULL, size_bytes BIGINT UNSIGNED NOT NULL,
 created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6), deleted_at DATETIME(6),
 FOREIGN KEY(request_id) REFERENCES maintenance_requests(id), FOREIGN KEY(ai_message_id) REFERENCES ai_messages(id),
 FOREIGN KEY(uploaded_by) REFERENCES `user`(user_id)
) ENGINE=InnoDB;
CREATE TABLE maintenance_costs (
 id BIGINT PRIMARY KEY AUTO_INCREMENT, request_id BIGINT NOT NULL, created_by BIGINT NOT NULL,
 cost_type ENUM('LABOR','MATERIAL','EXTERNAL_SERVICE','OTHER') NOT NULL,
 description VARCHAR(500) NOT NULL, amount DECIMAL(18,2) NOT NULL,
 status ENUM('PENDING','APPROVED','REJECTED') NOT NULL DEFAULT 'PENDING',
 reviewed_by BIGINT, reviewed_at DATETIME(6), review_note TEXT,
 created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
 CHECK(amount >= 0), FOREIGN KEY(request_id) REFERENCES maintenance_requests(id),
 FOREIGN KEY(created_by) REFERENCES `user`(user_id), FOREIGN KEY(reviewed_by) REFERENCES `user`(user_id), INDEX(request_id,status)
) ENGINE=InnoDB;
CREATE TABLE maintenance_feedback (
 id BIGINT PRIMARY KEY AUTO_INCREMENT, request_id BIGINT NOT NULL UNIQUE, user_id BIGINT NOT NULL,
 rating TINYINT UNSIGNED NOT NULL, comment TEXT,
 created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
 updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
 CHECK(rating BETWEEN 1 AND 5), FOREIGN KEY(request_id) REFERENCES maintenance_requests(id), FOREIGN KEY(user_id) REFERENCES `user`(user_id)
) ENGINE=InnoDB;
CREATE TABLE maintenance_comments (
 id BIGINT PRIMARY KEY AUTO_INCREMENT, request_id BIGINT NOT NULL, user_id BIGINT NOT NULL,
 content TEXT NOT NULL, created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
 updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6), deleted_at DATETIME(6),
 FOREIGN KEY(request_id) REFERENCES maintenance_requests(id), FOREIGN KEY(user_id) REFERENCES `user`(user_id), INDEX(request_id,created_at)
) ENGINE=InnoDB;
CREATE TABLE notifications (
 id BIGINT PRIMARY KEY AUTO_INCREMENT, user_id BIGINT NOT NULL, request_id BIGINT, schedule_id BIGINT,
 event_type VARCHAR(80) NOT NULL, title VARCHAR(200) NOT NULL, content TEXT NOT NULL,
 read_at DATETIME(6), deleted_at DATETIME(6), created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
 FOREIGN KEY(user_id) REFERENCES `user`(user_id), FOREIGN KEY(request_id) REFERENCES maintenance_requests(id),
 FOREIGN KEY(schedule_id) REFERENCES maintenance_schedules(id), INDEX(user_id,read_at,created_at)
) ENGINE=InnoDB;

