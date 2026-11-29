package com.example.device_maintenance_backend.dto.request;

import jakarta.validation.constraints.*;

public record AssignMaintenanceRequestDTO(@NotNull @Positive Long technicianId, @Size(max = 2000) String note, java.time.LocalDate workDate) { }
