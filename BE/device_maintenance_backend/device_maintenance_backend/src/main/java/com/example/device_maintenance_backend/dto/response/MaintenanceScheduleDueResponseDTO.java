package com.example.device_maintenance_backend.dto.response;
import java.time.Instant;
public record MaintenanceScheduleDueResponseDTO(MaintenanceScheduleResponseDTO schedule,Instant dueAt,boolean hasOpenRequest) { }
