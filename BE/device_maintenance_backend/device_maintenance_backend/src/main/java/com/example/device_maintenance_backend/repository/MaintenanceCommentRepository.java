package com.example.device_maintenance_backend.repository;

import com.example.device_maintenance_backend.entity.MaintenanceComment;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.util.Optional;

public interface MaintenanceCommentRepository extends JpaRepository<MaintenanceComment,Long> {
    Page<MaintenanceComment> findByRequestIdAndDeletedAtIsNull(long requestId,Pageable pageable);
    @Query("select c.request.id from MaintenanceComment c where c.id=:id and c.deletedAt is null")
    Optional<Long> findLiveRequestId(@Param("id") long id);
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select c from MaintenanceComment c where c.id=:id and c.deletedAt is null")
    Optional<MaintenanceComment> findLiveForUpdate(@Param("id") long id);
}
