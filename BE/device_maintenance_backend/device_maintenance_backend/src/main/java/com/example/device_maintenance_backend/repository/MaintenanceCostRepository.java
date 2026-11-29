package com.example.device_maintenance_backend.repository;

import com.example.device_maintenance_backend.entity.MaintenanceCost;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface MaintenanceCostRepository extends JpaRepository<MaintenanceCost,Long>,JpaSpecificationExecutor<MaintenanceCost> {
    @Query("select c.request.id from MaintenanceCost c where c.id=:id")
    Optional<Long> findRequestId(@Param("id") long id);
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select c from MaintenanceCost c where c.id=:id")
    Optional<MaintenanceCost> findForUpdate(@Param("id") long id);

    interface TotalsRow {
        MaintenanceCost.CostType getCostType(); MaintenanceCost.Status getStatus();
        BigDecimal getAmountTotal(); long getItemCount();
    }
    @Query("select c.costType as costType,c.status as status,sum(c.amount) as amountTotal,count(c.id) as itemCount "
            + "from MaintenanceCost c where c.request.device.id=:equipmentId "
            + "and (:from is null or c.createdAt>=:from) and (:to is null or c.createdAt<:to) group by c.costType,c.status")
    List<TotalsRow> summarize(@Param("equipmentId") long equipmentId,@Param("from") Instant from,@Param("to") Instant to);
    @Query("select count(distinct c.request.id) from MaintenanceCost c where c.request.device.id=:equipmentId "
            + "and (:from is null or c.createdAt>=:from) and (:to is null or c.createdAt<:to)")
    long countRequests(@Param("equipmentId") long equipmentId,@Param("from") Instant from,@Param("to") Instant to);
}
