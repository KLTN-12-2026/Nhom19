package com.example.device_maintenance_backend.dto.response;
import com.example.device_maintenance_backend.entity.MaintenanceSchedule;
import com.example.device_maintenance_backend.entity.User;
import java.time.Instant;
public record MaintenanceScheduleResponseDTO(Long id,Long equipmentId,String equipmentCode,String equipmentName,
        Long preferredTechnicianId,Long createdBy,String name,String description,
        int intervalValue,MaintenanceSchedule.IntervalUnit intervalUnit,Instant nextDueAt,MaintenanceSchedule.Status status,
        Instant createdAt,Instant updatedAt,long version,String preferredTechnicianName,String createdByName) {
    public static MaintenanceScheduleResponseDTO from(MaintenanceSchedule s,User technician,User creator) {
        return new MaintenanceScheduleResponseDTO(s.getId(),s.getDevice().getId(),s.getDevice().getCode(),s.getDevice().getName(),
                s.getPreferredTechnicianId(),s.getCreatedBy(),s.getName(),
                s.getDescription(),s.getIntervalValue(),s.getIntervalUnit(),s.getNextDueAt(),s.getStatus(),s.getCreatedAt(),s.getUpdatedAt(),s.getVersion(),
                displayName(technician),displayName(creator));
    }
    private static String displayName(User user) {
        return user==null ? null : user.getFullName()==null || user.getFullName().isBlank() ? user.getUserName() : user.getFullName();
    }
}
