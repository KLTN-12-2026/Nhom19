package com.example.device_maintenance_backend.dto.request;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.*;

@JsonIgnoreProperties("priority")
public record CreateMaintenanceRequestDTO(@NotNull @Positive Long equipmentId,
        @NotBlank @Size(max = 200) String title, @NotBlank @Size(max = 10000) String description) {
    public CreateMaintenanceRequestDTO {
        title = title == null ? null : title.strip();
        description = description == null ? null : description.strip();
    }
}
