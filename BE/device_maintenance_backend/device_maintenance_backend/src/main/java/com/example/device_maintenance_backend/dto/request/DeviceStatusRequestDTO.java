package com.example.device_maintenance_backend.dto.request;

import com.example.device_maintenance_backend.entity.DeviceStatus;
import jakarta.validation.constraints.NotNull;

public record DeviceStatusRequestDTO(@NotNull DeviceStatus status) { }
