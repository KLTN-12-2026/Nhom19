ALTER TABLE ai_sessions ADD COLUMN repair_title varchar(200) NULL;
ALTER TABLE ai_sessions ADD COLUMN repair_description text NULL;
ALTER TABLE ai_sessions ADD COLUMN repair_ready boolean NOT NULL DEFAULT false;
