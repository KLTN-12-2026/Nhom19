package com.example.device_maintenance_backend.dto.request;
import jakarta.validation.constraints.*;
public record RejectMaintenanceCostRequestDTO(@NotBlank @Size(max=5000) String note) {
    public RejectMaintenanceCostRequestDTO { note=note==null ? null : note.strip(); }
}
