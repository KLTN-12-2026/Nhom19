package com.example.device_maintenance_backend.security;

import com.example.device_maintenance_backend.repository.UserRepository;
import org.springframework.security.oauth2.core.*;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AccountTokenValidator implements OAuth2TokenValidator<Jwt> {
    private final UserRepository users;

    public AccountTokenValidator(UserRepository users) { this.users = users; }

    @Override
    @Transactional(readOnly = true)
    public OAuth2TokenValidatorResult validate(Jwt jwt) {
        try {
            long id = Long.parseLong(jwt.getSubject());
            long role = Long.parseLong(String.valueOf(jwt.getClaims().get("roleId")));
            Object versionClaim = jwt.getClaims().getOrDefault("tokenVersion", 0L);
            long version = Long.parseLong(String.valueOf(versionClaim));
            if (id > 0 && users.findById(id).filter(user -> user.isActive() && !user.isDeleted()
                    && user.getRole().getRoleId() == role && user.getTokenVersion() == version).isPresent()) {
                return OAuth2TokenValidatorResult.success();
            }
        } catch (NumberFormatException ignored) {
            // Invalid claims are authentication failures, not server errors.
        }
        return OAuth2TokenValidatorResult.failure(new OAuth2Error("invalid_token", "Account token is no longer valid", null));
    }
}
