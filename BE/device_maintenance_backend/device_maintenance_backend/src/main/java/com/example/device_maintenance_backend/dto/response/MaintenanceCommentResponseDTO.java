package com.example.device_maintenance_backend.dto.response;

import com.example.device_maintenance_backend.entity.MaintenanceComment;
import java.time.Instant;

public record MaintenanceCommentResponseDTO(Long id,Long requestId,Long userId,String content,Instant createdAt,Instant updatedAt) {
    public static MaintenanceCommentResponseDTO from(MaintenanceComment comment) {
        return new MaintenanceCommentResponseDTO(comment.getId(),comment.getRequest().getId(),comment.getUserId(),
                comment.getContent(),comment.getCreatedAt(),comment.getUpdatedAt());
    }
}
