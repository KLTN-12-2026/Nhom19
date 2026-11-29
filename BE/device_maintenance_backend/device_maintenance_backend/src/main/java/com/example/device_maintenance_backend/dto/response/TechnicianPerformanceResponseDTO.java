package com.example.device_maintenance_backend.dto.response;
import java.time.Instant;
public record TechnicianPerformanceResponseDTO(Long technicianId,Instant requestCreatedFrom,Instant requestCreatedTo,
        long totalTasks,long completedTasks,long resolvedTasks,long cancelledTasks,long reopenedRequests,
        double completionRatePercent,long timedRepairs,Double averageRepairSeconds) { }
