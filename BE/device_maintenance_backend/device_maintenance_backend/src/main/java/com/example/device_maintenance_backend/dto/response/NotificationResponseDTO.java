package com.example.device_maintenance_backend.dto.response;
import com.example.device_maintenance_backend.entity.AppNotification;
import java.time.Instant;
public record NotificationResponseDTO(Long id,String eventType,String title,String content,Long requestId,Long scheduleId,
                                      boolean read,Instant readAt,Instant createdAt) {
    public static NotificationResponseDTO from(AppNotification n) {
        return new NotificationResponseDTO(n.getId(),n.getEventType(),n.getTitle(),n.getContent(),n.getRequestId(),n.getScheduleId(),
                n.getReadAt()!=null,n.getReadAt(),n.getCreatedAt());
    }
}
