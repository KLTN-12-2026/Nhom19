package com.example.device_maintenance_backend.dto.response;
import com.example.device_maintenance_backend.entity.MaintenanceRequest.Status;
import java.util.Map;
public record TechnicianWorkloadResponseDTO(Long technicianId,long totalTasks,long openTasks,long awaitingAcceptance,
        long acceptedTasks,long inProgress,long onHold,long awaitingConfirmation,long completedTasks,long cancelledTasks,
        Map<Status,Long> byStatus) { }
