package com.example.device_maintenance_backend.repository;

import com.example.device_maintenance_backend.entity.MaintenanceRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;
import java.util.Optional;
import java.time.Instant;
import java.util.Collection;
import java.util.List;

public interface MaintenanceRequestRepository extends JpaRepository<MaintenanceRequest, Long>, JpaSpecificationExecutor<MaintenanceRequest> {
    @Query("select count(r) from MaintenanceRequest r where r.technicianId=:technicianId and r.workDate=:date "
            + "and r.status not in :finished and (:excludeId is null or r.id<>:excludeId)")
    long countDailyWork(@Param("technicianId") long technicianId,@Param("date") java.time.LocalDate date,
            @Param("finished") Collection<MaintenanceRequest.Status> finished,@Param("excludeId") Long excludeId);
    Page<MaintenanceRequest> findByDeviceId(long deviceId, Pageable pageable);
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select r from MaintenanceRequest r where r.id = :id")
    Optional<MaintenanceRequest> findForUpdate(@Param("id") long id);
    Optional<MaintenanceRequest> findByScheduleIdAndScheduledFor(long scheduleId,Instant scheduledFor);

    interface DueOccurrence { Long getScheduleId(); Instant getDueAt(); }
    interface TechnicianStatusCount { Long getTechnicianId(); MaintenanceRequest.Status getStatus(); long getTaskCount(); }
    @Query("select r.technicianId as technicianId,r.status as status,count(r.id) as taskCount "
            + "from MaintenanceRequest r where r.technicianId in :ids group by r.technicianId,r.status")
    List<TechnicianStatusCount> countTechnicianStatuses(@Param("ids") Collection<Long> ids);

    @Query("select r.scheduleId as scheduleId,min(r.scheduledFor) as dueAt from MaintenanceRequest r "
            + "where r.scheduleId in :ids and r.status not in :finished and r.scheduledFor<:before group by r.scheduleId")
    List<DueOccurrence> earliestOpenBefore(@Param("ids") Collection<Long> ids,
            @Param("finished") Collection<MaintenanceRequest.Status> finished,@Param("before") Instant before);

    @Query("select r.scheduleId as scheduleId,min(r.scheduledFor) as dueAt from MaintenanceRequest r "
            + "where r.scheduleId in :ids and r.status not in :finished and r.scheduledFor>=:from and r.scheduledFor<:to group by r.scheduleId")
    List<DueOccurrence> earliestOpenBetween(@Param("ids") Collection<Long> ids,
            @Param("finished") Collection<MaintenanceRequest.Status> finished,@Param("from") Instant from,@Param("to") Instant to);
}
