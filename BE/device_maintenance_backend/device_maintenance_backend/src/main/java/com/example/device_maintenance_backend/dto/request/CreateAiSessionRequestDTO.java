package com.example.device_maintenance_backend.dto.request;

import jakarta.validation.constraints.Positive;

public record CreateAiSessionRequestDTO(
        @Positive(message = "Equipment ID must be positive") Long equipmentId
) { }
