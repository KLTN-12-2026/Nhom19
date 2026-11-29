package com.example.device_maintenance_backend.dto.request;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.util.List;

public record BatchQrCodeRequestDTO(
        @NotEmpty(message = "Equipment IDs are required")
        @Size(max = 100, message = "At most 100 equipment IDs are allowed")
        List<@NotNull @Positive Long> equipmentIds) { }
