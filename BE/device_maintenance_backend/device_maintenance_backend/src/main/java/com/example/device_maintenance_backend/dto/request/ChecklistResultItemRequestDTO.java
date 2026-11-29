package com.example.device_maintenance_backend.dto.request;
import com.example.device_maintenance_backend.entity.MaintenanceChecklistItem.Result;
import jakarta.validation.constraints.*;
public record ChecklistResultItemRequestDTO(@NotNull @Positive Long id,@NotNull Result result,@Size(max=5000) String note) {
    public ChecklistResultItemRequestDTO { note=note==null || note.isBlank() ? null : note.strip(); }
}
