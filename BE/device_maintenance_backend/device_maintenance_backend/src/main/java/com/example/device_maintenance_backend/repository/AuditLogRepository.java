package com.example.device_maintenance_backend.repository;
import com.example.device_maintenance_backend.entity.AuditLog;
import org.springframework.data.jpa.repository.*;
import java.util.List;
public interface AuditLogRepository extends JpaRepository<AuditLog,Long>,JpaSpecificationExecutor<AuditLog> {
    @Query("select distinct a.action from AuditLog a order by a.action") List<String> actions();
}
