package com.example.device_maintenance_backend.dto.response;

import com.example.device_maintenance_backend.entity.MaintenanceStatusHistory;
import java.time.Instant;

public record MaintenanceTimelineResponseDTO(Long id, Long changedBy, String oldStatus, String newStatus,
        Long oldTechnicianId, Long newTechnicianId, String note, Instant createdAt) {
    public static MaintenanceTimelineResponseDTO from(MaintenanceStatusHistory h) {
        return new MaintenanceTimelineResponseDTO(h.getId(),h.getChangedBy(),h.getOldStatus(),h.getNewStatus(),
                h.getOldTechnicianId(),h.getNewTechnicianId(),h.getNote(),h.getCreatedAt());
    }
}
