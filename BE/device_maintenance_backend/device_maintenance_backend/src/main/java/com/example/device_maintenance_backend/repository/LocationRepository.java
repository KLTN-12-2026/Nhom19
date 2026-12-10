package com.example.device_maintenance_backend.repository;

import com.example.device_maintenance_backend.entity.Location;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.util.Optional;

public interface LocationRepository extends JpaRepository<Location, Long> {
    @Query("select l from Location l where l.apartment=true and l.active=true "
            + "and not exists (select u.userId from User u where u.apartment=l) order by l.name")
    java.util.List<Location> findAvailableApartments();

    Page<Location> findByActive(boolean active, Pageable pageable);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select l from Location l where l.id = :id")
    Optional<Location> findForUpdate(@Param("id") long id);
}
