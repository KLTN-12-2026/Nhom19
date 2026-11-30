-- Account-scoped conversational name; authentication/profile identity stays unchanged.
ALTER TABLE `user` ADD COLUMN ai_preferred_name varchar(100) NULL;
ALTER TABLE `user` ADD COLUMN ai_name_updated_at datetime(6) NULL;
