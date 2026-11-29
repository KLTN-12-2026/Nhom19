package com.example.device_maintenance_backend.repository;
import com.example.device_maintenance_backend.entity.MaintenanceChecklistItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.Collection;
import java.util.List;
public interface MaintenanceChecklistItemRepository extends JpaRepository<MaintenanceChecklistItem,Long> {
    List<MaintenanceChecklistItem> findByRequestIdOrderBySortOrderAsc(long requestId);
    @Modifying(flushAutomatically=true,clearAutomatically=true)
    @Query("update MaintenanceChecklistItem i set i.sourceItemId=null where i.sourceItemId in :ids")
    void detachSources(@Param("ids") Collection<Long> ids);
}
