-- Requests are displayed oldest first; administrators choose the technician.
-- Existing request records and their timestamps are preserved.
ALTER TABLE maintenance_requests DROP COLUMN priority;
