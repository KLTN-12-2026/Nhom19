package com.example.device_maintenance_backend.security;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;

public record MaintenanceActor(long userId, Role role) {
    public enum Role { ADMIN, USER, TECHNICIAN }
    public static MaintenanceActor from(Authentication authentication) {
        for (Role role : Role.values()) {
            if (authentication.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_"+role.name()))) {
                return new MaintenanceActor(Long.parseLong(authentication.getName()), role);
            }
        }
        throw new AccessDeniedException("Forbidden");
    }
}
