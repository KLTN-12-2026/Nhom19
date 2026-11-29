package com.example.device_maintenance_backend.dto.request;

import com.example.device_maintenance_backend.entity.MaintenanceRequest.Status;
import jakarta.validation.constraints.*;

public record MaintenanceStatusRequestDTO(@NotNull Status status, @Size(max = 2000) String note) { }
