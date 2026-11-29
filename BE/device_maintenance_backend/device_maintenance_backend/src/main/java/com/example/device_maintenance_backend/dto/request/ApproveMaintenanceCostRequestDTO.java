package com.example.device_maintenance_backend.dto.request;
import jakarta.validation.constraints.Size;
public record ApproveMaintenanceCostRequestDTO(@Size(max=5000) String note) {
    public ApproveMaintenanceCostRequestDTO { note=note==null || note.isBlank() ? null : note.strip(); }
}
