package com.example.device_maintenance_backend.dto.request;

import jakarta.validation.constraints.Size;

public record MaintenanceNoteRequestDTO(@Size(max = 2000) String note) {
    public MaintenanceNoteRequestDTO { note = note == null || note.isBlank() ? null : note.strip(); }
}
