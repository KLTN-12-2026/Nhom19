package com.example.device_maintenance_backend.repository;

import com.example.device_maintenance_backend.entity.*;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface MaintenanceScheduleRepository extends JpaRepository<MaintenanceSchedule,Long>,JpaSpecificationExecutor<MaintenanceSchedule> {
    List<MaintenanceSchedule> findByPreferredTechnicianIdAndStatus(long technicianId,MaintenanceSchedule.Status status);
    List<MaintenanceSchedule> findByDeviceOwnerUserIdAndStatus(long ownerId,MaintenanceSchedule.Status status);
    boolean existsByTemplateIdAndStatusNot(long templateId,MaintenanceSchedule.Status status);
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from MaintenanceSchedule s where s.id=:id")
    Optional<MaintenanceSchedule> findForUpdate(@Param("id") long id);

    @Query("select s.id from MaintenanceSchedule s where s.status=:status and s.nextDueAt<=:cutoff "
            + "and s.device.deletedAt is null and s.device.status<>:retired order by s.nextDueAt,s.id")
    List<Long> findDueIds(@Param("status") MaintenanceSchedule.Status status,@Param("cutoff") Instant cutoff,
                          @Param("retired") DeviceStatus retired,Pageable pageable);
}
