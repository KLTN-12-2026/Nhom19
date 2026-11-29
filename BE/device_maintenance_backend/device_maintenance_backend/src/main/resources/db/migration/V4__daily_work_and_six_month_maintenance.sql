ALTER TABLE maintenance_requests ADD COLUMN work_date DATE NULL;
CREATE INDEX idx_requests_technician_work_date ON maintenance_requests(technician_id,work_date,status);
UPDATE maintenance_requests SET work_date=DATE(DATE_ADD(COALESCE(scheduled_for,accepted_at,created_at),INTERVAL 7 HOUR))
WHERE technician_id IS NOT NULL;

-- Give existing owned equipment without a live plan its first six-month recurrence.
INSERT INTO maintenance_schedules
    (equipment_id,created_by,name,description,interval_value,interval_unit,next_due_at,anchor_due_at,
     occurrence_index,status,created_at,updated_at,version)
SELECT e.id,a.admin_id,CONCAT('Bảo trì định kỳ · ',e.code),'Bảo trì định kỳ 6 tháng/lần.',6,'MONTH',
    TIMESTAMP(DATE(DATE_ADD(DATE_ADD(UTC_TIMESTAMP(),INTERVAL 7 HOUR),INTERVAL 6 MONTH)),'02:00:00'),
    TIMESTAMP(DATE(DATE_ADD(DATE_ADD(UTC_TIMESTAMP(),INTERVAL 7 HOUR),INTERVAL 6 MONTH)),'02:00:00'),
    0,'ACTIVE',UTC_TIMESTAMP(),UTC_TIMESTAMP(),0
FROM equipment e
CROSS JOIN (SELECT MIN(user_id) AS admin_id FROM `user` WHERE role_id=2 AND active=TRUE AND deleted_at IS NULL) a
WHERE e.owner_id IS NOT NULL AND e.deleted_at IS NULL AND e.status<>'RETIRED' AND a.admin_id IS NOT NULL
AND NOT EXISTS(SELECT 1 FROM maintenance_schedules s WHERE s.equipment_id=e.id AND s.status<>'INACTIVE');
