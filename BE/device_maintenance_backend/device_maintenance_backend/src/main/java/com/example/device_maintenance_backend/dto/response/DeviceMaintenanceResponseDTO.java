package com.example.device_maintenance_backend.dto.response;

import com.example.device_maintenance_backend.entity.MaintenanceRequest;
import java.time.Instant;

public record DeviceMaintenanceResponseDTO(Long id, Long technicianId, MaintenanceRequest.RequestType requestType,
        String title, String description, MaintenanceRequest.Status status,
        String actualCause, String resolution, Instant createdAt, Instant resolvedAt, Instant completedAt) {
    public static DeviceMaintenanceResponseDTO from(MaintenanceRequest request) {
        return new DeviceMaintenanceResponseDTO(request.getId(), request.getTechnicianId(), request.getRequestType(),
                request.getTitle(), request.getDescription(), request.getStatus(),
                request.getActualCause(), request.getResolution(), request.getCreatedAt(), request.getResolvedAt(), request.getCompletedAt());
    }
}
