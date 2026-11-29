-- V18 is immutable: it has already been applied to development databases.
-- MySQL retains the old status index after removing its priority column.
DROP INDEX status ON maintenance_requests;
CREATE INDEX idx_maintenance_request_fifo ON maintenance_requests(created_at, id);
CREATE INDEX idx_maintenance_request_status_fifo ON maintenance_requests(status, created_at, id);
