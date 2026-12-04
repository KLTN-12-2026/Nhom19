package com.example.device_maintenance_backend.dto.request;
import jakarta.validation.constraints.NotNull;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
public record GenerateScheduleRequestDTO(@NotNull Instant scheduledFor) {
    public GenerateScheduleRequestDTO { scheduledFor=scheduledFor==null ? null : scheduledFor.truncatedTo(ChronoUnit.MICROS); }
}
