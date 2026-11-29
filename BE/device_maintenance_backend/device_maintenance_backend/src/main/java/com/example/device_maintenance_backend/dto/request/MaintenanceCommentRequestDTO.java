package com.example.device_maintenance_backend.dto.request;

import jakarta.validation.constraints.*;

public record MaintenanceCommentRequestDTO(@NotBlank @Size(max=5000) String content) { }
