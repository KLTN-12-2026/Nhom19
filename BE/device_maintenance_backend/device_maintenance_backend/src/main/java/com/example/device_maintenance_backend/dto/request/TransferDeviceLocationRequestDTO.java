package com.example.device_maintenance_backend.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record TransferDeviceLocationRequestDTO(@NotNull @Positive Long locationId) { }
