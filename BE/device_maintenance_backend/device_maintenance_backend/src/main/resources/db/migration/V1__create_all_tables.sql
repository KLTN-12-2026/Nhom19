-- Complete current application schema. No business data is inserted here.

CREATE TABLE `equipment_categories` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `name` varchar(150) NOT NULL,
  `description` text,
  `active` tinyint(1) NOT NULL DEFAULT '1',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `locations` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `name` varchar(255) NOT NULL,
  `description` text,
  `active` tinyint(1) NOT NULL DEFAULT '1',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `revoked_access_tokens` (
  `token_hash` varchar(64) NOT NULL,
  `expires_at` datetime(6) NOT NULL,
  PRIMARY KEY (`token_hash`),
  KEY `idx_revoked_access_tokens_expiry` (`expires_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `role` (
  `role_id` bigint NOT NULL AUTO_INCREMENT,
  `description` varchar(255) NOT NULL,
  PRIMARY KEY (`role_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `user` (
  `user_id` bigint NOT NULL AUTO_INCREMENT,
  `user_name` varchar(64) COLLATE utf8mb4_0900_as_ci NOT NULL,
  `password` varchar(255) COLLATE utf8mb4_0900_as_ci NOT NULL,
  `email` varchar(254) COLLATE utf8mb4_0900_as_ci NOT NULL,
  `phone` varchar(32) COLLATE utf8mb4_0900_as_ci DEFAULT NULL,
  `full_name` varchar(150) COLLATE utf8mb4_0900_as_ci NOT NULL,
  `role_id` bigint NOT NULL,
  `active` tinyint(1) NOT NULL DEFAULT '1',
  `available` tinyint(1) NOT NULL DEFAULT '0',
  `created_at` datetime(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  `updated_at` datetime(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
  `deleted_at` datetime(6) DEFAULT NULL,
  `token_version` bigint NOT NULL DEFAULT '0',
  PRIMARY KEY (`user_id`),
  UNIQUE KEY `uk_user_name` (`user_name`),
  UNIQUE KEY `uk_user_email` (`email`),
  KEY `fk_user_role` (`role_id`),
  KEY `idx_user_deleted_active_role` (`deleted_at`,`active`,`role_id`),
  CONSTRAINT `fk_user_role` FOREIGN KEY (`role_id`) REFERENCES `role` (`role_id`),
  CONSTRAINT `ck_user_email_has_at` CHECK ((locate(_utf8mb4'@',`email`) > 1)),
  CONSTRAINT `ck_user_name_no_at` CHECK ((locate(_utf8mb4'@',`user_name`) = 0))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_as_ci;

CREATE TABLE `checklist_templates` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `category_id` bigint NOT NULL,
  `name` varchar(150) NOT NULL,
  `active` tinyint(1) NOT NULL DEFAULT '1',
  `created_by` bigint NOT NULL,
  PRIMARY KEY (`id`),
  KEY `category_id` (`category_id`),
  KEY `created_by` (`created_by`),
  CONSTRAINT `checklist_templates_ibfk_1` FOREIGN KEY (`category_id`) REFERENCES `equipment_categories` (`id`),
  CONSTRAINT `checklist_templates_ibfk_2` FOREIGN KEY (`created_by`) REFERENCES `user` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `equipment` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `code` varchar(100) NOT NULL,
  `name` varchar(200) NOT NULL,
  `description` text,
  `location` varchar(255) DEFAULT NULL,
  `technician_id` bigint DEFAULT NULL,
  `category_id` bigint NOT NULL,
  `created_at` datetime(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  `updated_at` datetime(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
  `status` enum('ACTIVE','UNDER_MAINTENANCE','INACTIVE','RETIRED') NOT NULL DEFAULT 'ACTIVE',
  `deleted_at` datetime(6) DEFAULT NULL,
  `location_id` bigint DEFAULT NULL,
  `owner_id` bigint DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `code` (`code`),
  KEY `technician_id` (`technician_id`),
  KEY `category_id` (`category_id`),
  KEY `idx_equipment_deleted_status_category` (`deleted_at`,`status`,`category_id`),
  KEY `fk_equipment_location` (`location_id`),
  KEY `idx_equipment_owner` (`owner_id`),
  CONSTRAINT `equipment_ibfk_1` FOREIGN KEY (`technician_id`) REFERENCES `user` (`user_id`),
  CONSTRAINT `equipment_ibfk_2` FOREIGN KEY (`category_id`) REFERENCES `equipment_categories` (`id`),
  CONSTRAINT `fk_equipment_location` FOREIGN KEY (`location_id`) REFERENCES `locations` (`id`),
  CONSTRAINT `fk_equipment_owner` FOREIGN KEY (`owner_id`) REFERENCES `user` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `technician_specializations` (
  `technician_id` bigint NOT NULL,
  `category_id` bigint NOT NULL,
  PRIMARY KEY (`technician_id`,`category_id`),
  KEY `idx_specialization_category_technician` (`category_id`,`technician_id`),
  CONSTRAINT `fk_specialization_category` FOREIGN KEY (`category_id`) REFERENCES `equipment_categories` (`id`),
  CONSTRAINT `fk_specialization_technician` FOREIGN KEY (`technician_id`) REFERENCES `user` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `checklist_template_items` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `template_id` bigint NOT NULL,
  `instruction` varchar(500) NOT NULL,
  `sort_order` int unsigned NOT NULL,
  `required` tinyint(1) NOT NULL DEFAULT '1',
  PRIMARY KEY (`id`),
  UNIQUE KEY `template_id` (`template_id`,`sort_order`),
  CONSTRAINT `checklist_template_items_ibfk_1` FOREIGN KEY (`template_id`) REFERENCES `checklist_templates` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `maintenance_schedules` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `equipment_id` bigint NOT NULL,
  `template_id` bigint DEFAULT NULL,
  `created_by` bigint NOT NULL,
  `preferred_technician_id` bigint DEFAULT NULL,
  `name` varchar(200) NOT NULL,
  `description` text,
  `interval_value` int unsigned NOT NULL,
  `interval_unit` enum('DAY','WEEK','MONTH','YEAR') NOT NULL,
  `next_due_at` datetime(6) NOT NULL,
  `status` enum('ACTIVE','PAUSED','INACTIVE') NOT NULL DEFAULT 'ACTIVE',
  `created_at` datetime(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  `updated_at` datetime(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
  `anchor_due_at` datetime(6) NOT NULL,
  `occurrence_index` bigint NOT NULL DEFAULT '0',
  `version` bigint NOT NULL DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `equipment_id` (`equipment_id`),
  KEY `template_id` (`template_id`),
  KEY `created_by` (`created_by`),
  KEY `preferred_technician_id` (`preferred_technician_id`),
  KEY `status` (`status`,`next_due_at`),
  CONSTRAINT `maintenance_schedules_ibfk_1` FOREIGN KEY (`equipment_id`) REFERENCES `equipment` (`id`),
  CONSTRAINT `maintenance_schedules_ibfk_2` FOREIGN KEY (`template_id`) REFERENCES `checklist_templates` (`id`),
  CONSTRAINT `maintenance_schedules_ibfk_3` FOREIGN KEY (`created_by`) REFERENCES `user` (`user_id`),
  CONSTRAINT `maintenance_schedules_ibfk_4` FOREIGN KEY (`preferred_technician_id`) REFERENCES `user` (`user_id`),
  CONSTRAINT `maintenance_schedules_chk_1` CHECK ((`interval_value` > 0))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `technical_documents` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `equipment_id` bigint NOT NULL,
  `uploaded_by` bigint NOT NULL,
  `file_name` varchar(255) NOT NULL,
  `mime_type` varchar(100) NOT NULL,
  `size_bytes` bigint NOT NULL,
  `content` longblob NOT NULL,
  `created_at` datetime(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  PRIMARY KEY (`id`),
  KEY `uploaded_by` (`uploaded_by`),
  KEY `idx_technical_documents_equipment_created` (`equipment_id`,`created_at`,`id`),
  CONSTRAINT `technical_documents_ibfk_1` FOREIGN KEY (`equipment_id`) REFERENCES `equipment` (`id`),
  CONSTRAINT `technical_documents_ibfk_2` FOREIGN KEY (`uploaded_by`) REFERENCES `user` (`user_id`),
  CONSTRAINT `technical_documents_chk_1` CHECK (((`size_bytes` > 0) and (`size_bytes` <= 10485760)))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `maintenance_requests` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `equipment_id` bigint NOT NULL,
  `requester_id` bigint DEFAULT NULL,
  `technician_id` bigint DEFAULT NULL,
  `schedule_id` bigint DEFAULT NULL,
  `scheduled_for` datetime(6) DEFAULT NULL,
  `request_type` enum('CORRECTIVE','PREVENTIVE') NOT NULL,
  `title` varchar(200) NOT NULL,
  `description` text NOT NULL,
  `status` enum('CREATED','AI_DIAGNOSING','AI_DIAGNOSED','SELF_RESOLVED','PENDING','ASSIGNED','ACCEPTED','IN_PROGRESS','ON_HOLD','RESOLVED','COMPLETED','REOPENED','CANCELLED') NOT NULL DEFAULT 'CREATED',
  `actual_cause` text,
  `resolution` text,
  `accepted_at` datetime(6) DEFAULT NULL,
  `started_at` datetime(6) DEFAULT NULL,
  `resolved_at` datetime(6) DEFAULT NULL,
  `completed_at` datetime(6) DEFAULT NULL,
  `created_at` datetime(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  `updated_at` datetime(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
  `version` bigint NOT NULL DEFAULT '0',
  PRIMARY KEY (`id`),
  UNIQUE KEY `schedule_id` (`schedule_id`,`scheduled_for`),
  KEY `equipment_id` (`equipment_id`,`created_at`),
  KEY `requester_id` (`requester_id`,`status`),
  KEY `technician_id` (`technician_id`,`status`),
  KEY `idx_maintenance_request_fifo` (`created_at`,`id`),
  KEY `idx_maintenance_request_status_fifo` (`status`,`created_at`,`id`),
  CONSTRAINT `maintenance_requests_ibfk_1` FOREIGN KEY (`equipment_id`) REFERENCES `equipment` (`id`),
  CONSTRAINT `maintenance_requests_ibfk_2` FOREIGN KEY (`requester_id`) REFERENCES `user` (`user_id`),
  CONSTRAINT `maintenance_requests_ibfk_3` FOREIGN KEY (`technician_id`) REFERENCES `user` (`user_id`),
  CONSTRAINT `maintenance_requests_ibfk_4` FOREIGN KEY (`schedule_id`) REFERENCES `maintenance_schedules` (`id`),
  CONSTRAINT `maintenance_requests_chk_1` CHECK ((((`request_type` = _utf8mb4'CORRECTIVE') and (`requester_id` is not null) and (`schedule_id` is null) and (`scheduled_for` is null)) or ((`request_type` = _utf8mb4'PREVENTIVE') and (`schedule_id` is not null) and (`scheduled_for` is not null))))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `ai_sessions` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `request_id` bigint NOT NULL,
  `user_id` bigint NOT NULL,
  `status` enum('OPEN','CLOSED','FAILED') NOT NULL DEFAULT 'OPEN',
  `model_name` varchar(100) DEFAULT NULL,
  `possible_causes` text,
  `suggested_steps` text,
  `safety_warning` text,
  `severity` enum('LOW','MEDIUM','HIGH','CRITICAL','UNKNOWN') NOT NULL DEFAULT 'UNKNOWN',
  `recommend_technician` tinyint(1) DEFAULT NULL,
  `diagnosed_at` datetime(6) DEFAULT NULL,
  `helpful` tinyint(1) DEFAULT NULL,
  `feedback_comment` text,
  `feedback_at` datetime(6) DEFAULT NULL,
  `created_at` datetime(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  `closed_at` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`),
  KEY `request_id` (`request_id`,`created_at`),
  CONSTRAINT `ai_sessions_ibfk_1` FOREIGN KEY (`request_id`) REFERENCES `maintenance_requests` (`id`),
  CONSTRAINT `ai_sessions_ibfk_2` FOREIGN KEY (`user_id`) REFERENCES `user` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `maintenance_checklist_items` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `request_id` bigint NOT NULL,
  `source_item_id` bigint DEFAULT NULL,
  `instruction` varchar(500) NOT NULL,
  `sort_order` int unsigned NOT NULL,
  `required` tinyint(1) NOT NULL DEFAULT '1',
  `result` enum('PENDING','PASS','FAIL','NOT_APPLICABLE') NOT NULL DEFAULT 'PENDING',
  `note` text,
  `checked_by` bigint DEFAULT NULL,
  `checked_at` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `request_id` (`request_id`,`sort_order`),
  KEY `source_item_id` (`source_item_id`),
  KEY `checked_by` (`checked_by`),
  CONSTRAINT `maintenance_checklist_items_ibfk_1` FOREIGN KEY (`request_id`) REFERENCES `maintenance_requests` (`id`),
  CONSTRAINT `maintenance_checklist_items_ibfk_2` FOREIGN KEY (`source_item_id`) REFERENCES `checklist_template_items` (`id`) ON DELETE SET NULL,
  CONSTRAINT `maintenance_checklist_items_ibfk_3` FOREIGN KEY (`checked_by`) REFERENCES `user` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `maintenance_comments` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `request_id` bigint NOT NULL,
  `user_id` bigint NOT NULL,
  `content` text NOT NULL,
  `created_at` datetime(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  `updated_at` datetime(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
  `deleted_at` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`),
  KEY `request_id` (`request_id`,`created_at`),
  CONSTRAINT `maintenance_comments_ibfk_1` FOREIGN KEY (`request_id`) REFERENCES `maintenance_requests` (`id`),
  CONSTRAINT `maintenance_comments_ibfk_2` FOREIGN KEY (`user_id`) REFERENCES `user` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `maintenance_costs` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `request_id` bigint NOT NULL,
  `created_by` bigint NOT NULL,
  `cost_type` enum('LABOR','MATERIAL','EXTERNAL_SERVICE','OTHER') NOT NULL,
  `description` varchar(500) NOT NULL,
  `amount` decimal(18,2) NOT NULL,
  `status` enum('PENDING','APPROVED','REJECTED') NOT NULL DEFAULT 'PENDING',
  `reviewed_by` bigint DEFAULT NULL,
  `reviewed_at` datetime(6) DEFAULT NULL,
  `review_note` text,
  `created_at` datetime(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  PRIMARY KEY (`id`),
  KEY `created_by` (`created_by`),
  KEY `reviewed_by` (`reviewed_by`),
  KEY `request_id` (`request_id`,`status`),
  CONSTRAINT `maintenance_costs_ibfk_1` FOREIGN KEY (`request_id`) REFERENCES `maintenance_requests` (`id`),
  CONSTRAINT `maintenance_costs_ibfk_2` FOREIGN KEY (`created_by`) REFERENCES `user` (`user_id`),
  CONSTRAINT `maintenance_costs_ibfk_3` FOREIGN KEY (`reviewed_by`) REFERENCES `user` (`user_id`),
  CONSTRAINT `maintenance_costs_chk_1` CHECK ((`amount` >= 0))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `maintenance_feedback` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `request_id` bigint NOT NULL,
  `user_id` bigint NOT NULL,
  `rating` tinyint unsigned NOT NULL,
  `comment` text,
  `created_at` datetime(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  `updated_at` datetime(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
  `technician_id` bigint DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `request_id` (`request_id`),
  KEY `user_id` (`user_id`),
  KEY `idx_feedback_technician_created` (`technician_id`,`created_at`,`id`),
  CONSTRAINT `fk_feedback_technician` FOREIGN KEY (`technician_id`) REFERENCES `user` (`user_id`),
  CONSTRAINT `maintenance_feedback_ibfk_1` FOREIGN KEY (`request_id`) REFERENCES `maintenance_requests` (`id`),
  CONSTRAINT `maintenance_feedback_ibfk_2` FOREIGN KEY (`user_id`) REFERENCES `user` (`user_id`),
  CONSTRAINT `maintenance_feedback_chk_1` CHECK ((`rating` between 1 and 5))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `maintenance_status_history` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `request_id` bigint NOT NULL,
  `changed_by` bigint DEFAULT NULL,
  `old_status` varchar(30) DEFAULT NULL,
  `new_status` varchar(30) NOT NULL,
  `note` text,
  `old_technician_id` bigint DEFAULT NULL,
  `new_technician_id` bigint DEFAULT NULL,
  `created_at` datetime(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  PRIMARY KEY (`id`),
  KEY `changed_by` (`changed_by`),
  KEY `old_technician_id` (`old_technician_id`),
  KEY `new_technician_id` (`new_technician_id`),
  KEY `request_id` (`request_id`,`created_at`),
  CONSTRAINT `maintenance_status_history_ibfk_1` FOREIGN KEY (`request_id`) REFERENCES `maintenance_requests` (`id`),
  CONSTRAINT `maintenance_status_history_ibfk_2` FOREIGN KEY (`changed_by`) REFERENCES `user` (`user_id`),
  CONSTRAINT `maintenance_status_history_ibfk_3` FOREIGN KEY (`old_technician_id`) REFERENCES `user` (`user_id`),
  CONSTRAINT `maintenance_status_history_ibfk_4` FOREIGN KEY (`new_technician_id`) REFERENCES `user` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `notifications` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NOT NULL,
  `request_id` bigint DEFAULT NULL,
  `schedule_id` bigint DEFAULT NULL,
  `event_type` varchar(80) NOT NULL,
  `title` varchar(200) NOT NULL,
  `content` text NOT NULL,
  `read_at` datetime(6) DEFAULT NULL,
  `deleted_at` datetime(6) DEFAULT NULL,
  `created_at` datetime(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  PRIMARY KEY (`id`),
  KEY `request_id` (`request_id`),
  KEY `schedule_id` (`schedule_id`),
  KEY `user_id` (`user_id`,`read_at`,`created_at`),
  CONSTRAINT `notifications_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `user` (`user_id`),
  CONSTRAINT `notifications_ibfk_2` FOREIGN KEY (`request_id`) REFERENCES `maintenance_requests` (`id`),
  CONSTRAINT `notifications_ibfk_3` FOREIGN KEY (`schedule_id`) REFERENCES `maintenance_schedules` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `ai_messages` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `session_id` bigint NOT NULL,
  `sender` enum('USER','ASSISTANT') NOT NULL,
  `content` text NOT NULL,
  `created_at` datetime(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  PRIMARY KEY (`id`),
  KEY `session_id` (`session_id`,`id`),
  CONSTRAINT `ai_messages_ibfk_1` FOREIGN KEY (`session_id`) REFERENCES `ai_sessions` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `maintenance_attachments` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `request_id` bigint NOT NULL,
  `ai_message_id` bigint DEFAULT NULL,
  `uploaded_by` bigint NOT NULL,
  `file_name` varchar(255) NOT NULL,
  `storage_key` varchar(512) NOT NULL,
  `mime_type` varchar(100) NOT NULL,
  `size_bytes` bigint unsigned NOT NULL,
  `created_at` datetime(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  `deleted_at` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `storage_key` (`storage_key`),
  KEY `request_id` (`request_id`),
  KEY `ai_message_id` (`ai_message_id`),
  KEY `uploaded_by` (`uploaded_by`),
  CONSTRAINT `maintenance_attachments_ibfk_1` FOREIGN KEY (`request_id`) REFERENCES `maintenance_requests` (`id`),
  CONSTRAINT `maintenance_attachments_ibfk_2` FOREIGN KEY (`ai_message_id`) REFERENCES `ai_messages` (`id`),
  CONSTRAINT `maintenance_attachments_ibfk_3` FOREIGN KEY (`uploaded_by`) REFERENCES `user` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `maintenance_attachment_contents` (
  `attachment_id` bigint NOT NULL,
  `content` longblob NOT NULL,
  PRIMARY KEY (`attachment_id`),
  CONSTRAINT `fk_maintenance_attachment_content` FOREIGN KEY (`attachment_id`) REFERENCES `maintenance_attachments` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
