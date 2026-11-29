package com.example.device_maintenance_backend.dto.request;
import com.example.device_maintenance_backend.entity.MaintenanceSchedule.Status;
import jakarta.validation.constraints.NotNull;
public record MaintenanceScheduleStatusRequestDTO(@NotNull Status status) { }
