package com.example.device_maintenance_backend.dto.response;
import com.example.device_maintenance_backend.entity.MaintenanceSchedule;
import java.time.Instant;
public record MaintenanceScheduleResponseDTO(Long id,Long equipmentId,String equipmentCode,String equipmentName,
        Long templateId,Long preferredTechnicianId,Long createdBy,String name,String description,
        int intervalValue,MaintenanceSchedule.IntervalUnit intervalUnit,Instant nextDueAt,MaintenanceSchedule.Status status,
        Instant createdAt,Instant updatedAt,long version) {
    public static MaintenanceScheduleResponseDTO from(MaintenanceSchedule s) {
        return new MaintenanceScheduleResponseDTO(s.getId(),s.getDevice().getId(),s.getDevice().getCode(),s.getDevice().getName(),
                s.getTemplate()==null ? null : s.getTemplate().getId(),s.getPreferredTechnicianId(),s.getCreatedBy(),s.getName(),
                s.getDescription(),s.getIntervalValue(),s.getIntervalUnit(),s.getNextDueAt(),s.getStatus(),s.getCreatedAt(),s.getUpdatedAt(),s.getVersion());
    }
}
