package com.example.device_maintenance_backend.repository;

import com.example.device_maintenance_backend.entity.RevokedAccessToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.Instant;

public interface RevokedAccessTokenRepository extends JpaRepository<RevokedAccessToken, String> {
    boolean existsByTokenHashAndExpiresAtAfter(String tokenHash, Instant now);

    @Modifying
    @Query(value = "INSERT INTO revoked_access_tokens (token_hash, expires_at) VALUES (:hash, :expiry) "
            + "ON DUPLICATE KEY UPDATE expires_at = GREATEST(expires_at, :expiry)", nativeQuery = true)
    void revoke(@Param("hash") String hash, @Param("expiry") Instant expiry);

    @Modifying
    @Query("delete from RevokedAccessToken t where t.expiresAt <= :now")
    void deleteExpired(@Param("now") Instant now);
}
