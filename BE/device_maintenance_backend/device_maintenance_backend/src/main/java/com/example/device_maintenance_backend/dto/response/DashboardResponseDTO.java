package com.example.device_maintenance_backend.dto.response;

import com.example.device_maintenance_backend.service.TechnicianWorkloadService;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public record DashboardResponseDTO(Instant generatedAt,LocalDate today,String period,
        long equipmentCount,Map<String,Long> equipmentStatusCounts,Map<String,Long> requestStatusCounts,
        Double averageRating,long ratingCount,boolean available,
        TechnicianWorkloadService.Capacity dailyCapacity,long completedThisWeek,
        List<TrendPoint> trends,List<MaintenanceRequestResponseDTO> recentRequests,
        List<MaintenanceRequestResponseDTO> todayJobs,List<PersonalCalendarEventDTO> upcoming,
        List<NotificationResponseDTO> activities) {
    public record TrendPoint(String label,LocalDate from,LocalDate to,long created,long completed) { }
}
