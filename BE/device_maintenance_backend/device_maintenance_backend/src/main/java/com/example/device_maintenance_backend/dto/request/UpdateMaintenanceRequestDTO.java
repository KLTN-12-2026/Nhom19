package com.example.device_maintenance_backend.dto.request;

import jakarta.validation.constraints.*;

public record UpdateMaintenanceRequestDTO(@NotBlank @Size(max = 200) String title,
                                           @NotBlank @Size(max = 10000) String description) {
    public UpdateMaintenanceRequestDTO {
        title = title == null ? null : title.strip();
        description = description == null ? null : description.strip();
    }
}
