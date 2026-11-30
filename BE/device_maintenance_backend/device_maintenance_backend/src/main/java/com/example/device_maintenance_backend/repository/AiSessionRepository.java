package com.example.device_maintenance_backend.repository;

import com.example.device_maintenance_backend.entity.AiSession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.util.Optional;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface AiSessionRepository extends JpaRepository<AiSession, Long>, JpaSpecificationExecutor<AiSession> {
    @Override
    @EntityGraph(attributePaths = "device")
    Page<AiSession> findAll(Specification<AiSession> specification, Pageable pageable);

    @Override
    @EntityGraph(attributePaths = "device")
    Optional<AiSession> findById(Long id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from AiSession s where s.id = :id")
    Optional<AiSession> findForUpdate(@Param("id") long id);

    @Modifying
    @Query("update AiSession s set s.messageLockToken = null, s.messageLockUntil = null "
            + "where s.id = :id and s.messageLockToken = :token")
    int releaseMessageReservation(@Param("id") long id, @Param("token") String token);
}
