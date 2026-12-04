package com.example.device_maintenance_backend.security;

import com.example.device_maintenance_backend.repository.RevokedAccessTokenRepository;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.util.HexFormat;

@Service
public class TokenRevocationService {
    private final RevokedAccessTokenRepository tokens;

    public TokenRevocationService(RevokedAccessTokenRepository tokens) {
        this.tokens = tokens;
    }

    @Transactional
    public void revoke(Jwt jwt) {
        tokens.deleteExpired(Instant.now());
        tokens.revoke(hash(jwt.getTokenValue()), jwt.getExpiresAt());
    }

    @Transactional(readOnly = true)
    public boolean isRevoked(String token) {
        return tokens.existsByTokenHashAndExpiresAtAfter(hash(token), Instant.now());
    }

    private static String hash(String token) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256")
                    .digest(token.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 is unavailable", exception);
        }
    }
}
