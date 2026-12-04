package com.example.device_maintenance_backend.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record LocationRequestDTO(
        @NotBlank(message = "Location name is required")
        @Size(max = 255, message = "Location name must be at most 255 characters") String name,
        @Size(max = 10000, message = "Description must be at most 10000 characters") String description,
        Boolean active) {
    public LocationRequestDTO {
        name = name == null ? null : name.strip();
        description = description == null || description.isBlank() ? null : description.strip();
    }
}
