package com.example.device_maintenance_backend.dto.request;

import jakarta.validation.constraints.*;

public record CompleteRepairRequestDTO(
        @NotNull @Min(1) @Max(5) Integer quality,
        @NotNull @Min(1) @Max(5) Integer timeliness,
        @NotNull @Min(1) @Max(5) Integer attitude,
        @NotNull @Min(1) @Max(5) Integer expertise,
        @Size(max=5000) String comment) {
    public int rating() { return Math.round((quality+timeliness+attitude+expertise)/4f); }
}
