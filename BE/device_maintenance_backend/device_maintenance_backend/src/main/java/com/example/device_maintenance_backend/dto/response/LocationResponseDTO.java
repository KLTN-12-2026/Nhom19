package com.example.device_maintenance_backend.dto.response;

import com.example.device_maintenance_backend.entity.Location;

public record LocationResponseDTO(Long id, String name, String description, boolean active) {
    public static LocationResponseDTO from(Location location) {
        return new LocationResponseDTO(location.getId(), location.getName(), location.getDescription(), location.isActive());
    }
}
