package com.example.device_maintenance_backend.repository;
import com.example.device_maintenance_backend.entity.ChecklistTemplate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;
import java.util.Optional;
public interface ChecklistTemplateRepository extends JpaRepository<ChecklistTemplate,Long>,JpaSpecificationExecutor<ChecklistTemplate> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select t from ChecklistTemplate t where t.id=:id")
    Optional<ChecklistTemplate> findForUpdate(@Param("id") long id);
    @Lock(LockModeType.PESSIMISTIC_READ)
    @Query("select t from ChecklistTemplate t where t.id=:id")
    Optional<ChecklistTemplate> findForSnapshot(@Param("id") long id);
}
