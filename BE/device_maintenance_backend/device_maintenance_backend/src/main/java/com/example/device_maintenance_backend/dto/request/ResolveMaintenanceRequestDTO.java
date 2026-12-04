package com.example.device_maintenance_backend.dto.request;

import jakarta.validation.constraints.*;

public record ResolveMaintenanceRequestDTO(@NotBlank @Size(max = 10000) String actualCause,
        @NotBlank @Size(max = 10000) String resolution, @Size(max = 2000) String note) {
    public ResolveMaintenanceRequestDTO {
        actualCause = actualCause == null ? null : actualCause.strip();
        resolution = resolution == null ? null : resolution.strip();
    }
}
