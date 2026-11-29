package com.example.device_maintenance_backend.repository;

import com.example.device_maintenance_backend.entity.MaintenanceAttachment;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface MaintenanceAttachmentRepository extends JpaRepository<MaintenanceAttachment,Long> {
    Page<MaintenanceAttachment> findByRequestIdAndDeletedAtIsNull(long requestId,Pageable pageable);
    Optional<MaintenanceAttachment> findByIdAndRequestIdAndDeletedAtIsNull(long id,long requestId);
}
