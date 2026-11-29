package com.example.device_maintenance_backend.dto.response;

import com.example.device_maintenance_backend.entity.MaintenanceRequest;
import com.example.device_maintenance_backend.entity.User;
import java.time.Instant;

public record MaintenanceRequestResponseDTO(Long id, Long equipmentId, String equipmentCode, String equipmentName,
        Long requesterId, String requesterFullName, Long technicianId, String technicianFullName, Long scheduleId, Instant scheduledFor, MaintenanceRequest.RequestType requestType,
        String title, String description, MaintenanceRequest.Status status,
        String actualCause, String resolution, Instant acceptedAt, Instant startedAt, Instant resolvedAt,
        Instant completedAt, Instant createdAt, Instant updatedAt, long version,java.time.LocalDate workDate) {
    public static MaintenanceRequestResponseDTO from(MaintenanceRequest r, User technician, User requester) {
        boolean preventive=r.getRequestType()==MaintenanceRequest.RequestType.PREVENTIVE;
        if(preventive)requester=r.getDevice().getOwner();
        String name=technician==null ? null : technician.getFullName();
        if(technician!=null && (name==null || name.isBlank()))name=technician.getUserName();
        String requesterName=requester==null ? null : requester.getFullName();
        if(requester!=null && (requesterName==null || requesterName.isBlank()))requesterName=requester.getUserName();
        return new MaintenanceRequestResponseDTO(r.getId(),r.getDevice().getId(),r.getDevice().getCode(),r.getDevice().getName(),
                preventive && requester!=null ? requester.getUserId() : r.getRequesterId(),requesterName,r.getTechnicianId(),name,r.getScheduleId(),r.getScheduledFor(),r.getRequestType(),r.getTitle(),r.getDescription(),
                r.getStatus(),r.getActualCause(),r.getResolution(),r.getAcceptedAt(),r.getStartedAt(),
                r.getResolvedAt(),r.getCompletedAt(),r.getCreatedAt(),r.getUpdatedAt(),r.getVersion(),r.getWorkDate());
    }
}
