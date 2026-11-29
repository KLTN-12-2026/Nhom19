package com.example.device_maintenance_backend.dto.request;

import jakarta.validation.constraints.*;

public record CreateDeviceRequestDTO(
        @NotBlank @Size(max = 100) String code,
        @NotBlank @Size(max = 200) String name,
        @Size(max = 10000) String description,
        @Size(max = 255) String location,
        @NotNull @Positive Long categoryId,
        @Positive Long technicianId,
        @NotNull @Positive Long ownerId) {
    public CreateDeviceRequestDTO {
        code = code == null ? null : code.strip();
        name = name == null ? null : name.strip();
        location = location == null || location.isBlank() ? null : location.strip();
    }
}
