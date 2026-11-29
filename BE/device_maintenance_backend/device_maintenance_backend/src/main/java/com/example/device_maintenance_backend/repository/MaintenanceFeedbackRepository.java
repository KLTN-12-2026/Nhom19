package com.example.device_maintenance_backend.repository;

import com.example.device_maintenance_backend.entity.MaintenanceFeedback;
import org.springframework.data.jpa.repository.*;
import java.util.Optional;

public interface MaintenanceFeedbackRepository extends JpaRepository<MaintenanceFeedback,Long>,JpaSpecificationExecutor<MaintenanceFeedback> {
    Optional<MaintenanceFeedback> findByRequestId(long requestId);
}
