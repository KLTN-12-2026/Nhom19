package com.example.device_maintenance_backend.repository;

import com.example.device_maintenance_backend.entity.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.util.Collection;
import java.util.List;

public interface TechnicianSpecializationRepository extends JpaRepository<TechnicianSpecialization,TechnicianSpecializationId> {
    @EntityGraph(attributePaths="category")
    List<TechnicianSpecialization> findByTechnicianUserIdIn(Collection<Long> ids);

    @Modifying(flushAutomatically=true,clearAutomatically=true)
    @Query("delete from TechnicianSpecialization s where s.technician.userId=:id")
    void deleteSpecializations(@Param("id") long id);
}
