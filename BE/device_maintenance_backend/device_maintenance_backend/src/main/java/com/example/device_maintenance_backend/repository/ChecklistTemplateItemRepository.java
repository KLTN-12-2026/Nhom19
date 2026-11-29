package com.example.device_maintenance_backend.repository;
import com.example.device_maintenance_backend.entity.ChecklistTemplateItem;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Collection;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Lock;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
public interface ChecklistTemplateItemRepository extends JpaRepository<ChecklistTemplateItem,Long> {
    List<ChecklistTemplateItem> findByTemplateIdOrderBySortOrderAsc(long templateId);
    @Lock(LockModeType.PESSIMISTIC_READ)
    @Query("select i from ChecklistTemplateItem i where i.template.id=:templateId order by i.sortOrder")
    List<ChecklistTemplateItem> findForSnapshot(@Param("templateId") long templateId);
    @Modifying
    @Query("delete from ChecklistTemplateItem i where i.template.id=:templateId")
    void deleteItems(@Param("templateId") long templateId);
    interface ItemCount { Long getTemplateId(); long getItemCount(); }
    @Query("select i.template.id as templateId,count(i.id) as itemCount from ChecklistTemplateItem i "
            + "where i.template.id in :ids group by i.template.id")
    List<ItemCount> countItems(@Param("ids") Collection<Long> ids);
}
