package com.example.device_maintenance_backend.repository;

import com.example.device_maintenance_backend.entity.AppNotification;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.time.Instant;
import java.util.Optional;

public interface NotificationRepository extends JpaRepository<AppNotification,Long>,JpaSpecificationExecutor<AppNotification> {
    long countByRecipientUserIdAndReadAtIsNullAndDeletedAtIsNull(long userId);
    Optional<AppNotification> findByIdAndRecipientUserIdAndDeletedAtIsNull(long id,long userId);
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select n from AppNotification n where n.id=:id and n.recipient.userId=:userId and n.deletedAt is null")
    Optional<AppNotification> findOwnedForUpdate(@Param("id") long id,@Param("userId") long userId);
    @Modifying(flushAutomatically=true,clearAutomatically=true)
    @Query("update AppNotification n set n.readAt=:now where n.recipient.userId=:userId and n.readAt is null and n.deletedAt is null")
    int markAllRead(@Param("userId") long userId,@Param("now") Instant now);
}
