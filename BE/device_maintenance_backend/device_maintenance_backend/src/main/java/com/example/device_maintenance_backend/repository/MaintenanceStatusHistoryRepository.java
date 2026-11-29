package com.example.device_maintenance_backend.repository;

import com.example.device_maintenance_backend.entity.MaintenanceStatusHistory;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MaintenanceStatusHistoryRepository extends JpaRepository<MaintenanceStatusHistory, Long> {
    Page<MaintenanceStatusHistory> findByRequestId(long requestId, Pageable pageable);
}
