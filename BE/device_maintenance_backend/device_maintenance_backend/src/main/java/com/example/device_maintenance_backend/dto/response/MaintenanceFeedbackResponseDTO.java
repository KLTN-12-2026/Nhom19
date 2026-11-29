package com.example.device_maintenance_backend.dto.response;

import com.example.device_maintenance_backend.entity.MaintenanceFeedback;
import java.time.Instant;

public record MaintenanceFeedbackResponseDTO(Long id,Long requestId,Long userId,Long technicianId,
        int rating,String comment,Instant createdAt,Instant updatedAt,java.util.Map<String,Integer> criteria,double averageRating) {
    public static MaintenanceFeedbackResponseDTO from(MaintenanceFeedback feedback) {
        return new MaintenanceFeedbackResponseDTO(feedback.getId(),feedback.getRequest().getId(),feedback.getUserId(),
                feedback.getTechnicianId(),feedback.getRating(),feedback.getComment(),feedback.getCreatedAt(),feedback.getUpdatedAt(),feedback.getCriteria(),feedback.getAverageRating());
    }
}
