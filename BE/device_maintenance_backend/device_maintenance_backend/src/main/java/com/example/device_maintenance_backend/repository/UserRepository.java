package com.example.device_maintenance_backend.repository;

import com.example.device_maintenance_backend.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;

import java.util.Optional;
import java.util.List;

public interface UserRepository extends JpaRepository<User, Long>, JpaSpecificationExecutor<User> {
    @org.springframework.data.jpa.repository.Modifying
    @Query("update User u set u.aiPreferredName=:name, u.aiNameUpdatedAt=:at where u.userId=:id "
            + "and (u.aiNameUpdatedAt is null or u.aiNameUpdatedAt<=:at)")
    int rememberAiName(@Param("id") long userId,@Param("name") String name,@Param("at") java.time.Instant at);

    boolean existsByApartment_IdAndUserIdNot(Long apartmentId, Long userId);

    Optional<User> findByUserName(String userName);

    Optional<User> findByEmail(String email);

    boolean existsByUserNameAndEmailAndRole_RoleId(String userName, String email, Long roleId);

    boolean existsByUserNameOrEmail(String userName, String email);

    boolean existsByUserNameAndUserIdNot(String userName, Long userId);
    boolean existsByEmailAndUserIdNot(String email, Long userId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select u from User u where u.userId = :id and u.deletedAt is null")
    Optional<User> findForUpdate(@Param("id") long id);

    @Query("select u.userId from User u where u.role.roleId=2 and u.active=true and u.deletedAt is null")
    List<Long> findActiveAdminIds();
}
