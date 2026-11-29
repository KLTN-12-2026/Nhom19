package com.example.device_maintenance_backend.dto.request;

import com.example.device_maintenance_backend.entity.MaintenanceSchedule.IntervalUnit;
import jakarta.validation.constraints.*;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

public record MaintenanceScheduleRequestDTO(@NotNull @Positive Long equipmentId,
        @Positive Long templateId,@Positive Long preferredTechnicianId,
        @NotBlank @Size(max=200) String name,@Size(max=10000) String description,
        @NotNull @Positive @Max(10000) Integer intervalValue,@NotNull IntervalUnit intervalUnit,
        @NotNull Instant nextDueAt) {
    public MaintenanceScheduleRequestDTO {
        name=name==null ? null : name.strip();
        description=description==null || description.isBlank() ? null : description.strip();
        nextDueAt=nextDueAt==null ? null : nextDueAt.truncatedTo(ChronoUnit.MICROS);
    }
}
