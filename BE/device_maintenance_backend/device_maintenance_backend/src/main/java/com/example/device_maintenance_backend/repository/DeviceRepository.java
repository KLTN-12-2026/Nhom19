package com.example.device_maintenance_backend.repository;

import com.example.device_maintenance_backend.entity.Device;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;
import java.util.Optional;
import java.util.Collection;
import java.util.List;

public interface DeviceRepository extends JpaRepository<Device, Long>, JpaSpecificationExecutor<Device> {
    boolean existsByCode(String code);
    Optional<Device> findByCodeAndDeletedAtIsNull(String code);
    List<Device> findByIdInAndDeletedAtIsNull(Collection<Long> ids);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select d from Device d where d.id = :id and d.deletedAt is null")
    Optional<Device> findForUpdate(@Param("id") long id);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("update Device d set d.location = :name where d.managedLocation.id = :locationId")
    void synchronizeLocationName(@Param("locationId") long locationId, @Param("name") String name);
}
