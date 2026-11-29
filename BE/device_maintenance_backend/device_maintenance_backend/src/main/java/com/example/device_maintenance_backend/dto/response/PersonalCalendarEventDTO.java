package com.example.device_maintenance_backend.dto.response;

import com.example.device_maintenance_backend.entity.MaintenanceRequest;
import java.time.Instant;

public record PersonalCalendarEventDTO(String eventId,Long scheduleId,Long equipmentId,String equipmentCode,
        String equipmentName,String name,Instant scheduledFor,Long requestId,MaintenanceRequest.Status requestStatus,
        Long technicianId,String technicianFullName,Long ownerId,String ownerFullName,MaintenanceRequest.RequestType requestType) { }
