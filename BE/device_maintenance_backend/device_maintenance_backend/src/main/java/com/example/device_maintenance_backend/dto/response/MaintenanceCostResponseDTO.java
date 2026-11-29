package com.example.device_maintenance_backend.dto.response;
import com.example.device_maintenance_backend.entity.MaintenanceCost;
import java.math.BigDecimal;
import java.time.Instant;
public record MaintenanceCostResponseDTO(Long id,Long requestId,Long equipmentId,Long createdBy,
        MaintenanceCost.CostType costType,String description,BigDecimal amount,MaintenanceCost.Status status,
        Long reviewedBy,Instant reviewedAt,String reviewNote,Instant createdAt) {
    public static MaintenanceCostResponseDTO from(MaintenanceCost c) {
        return new MaintenanceCostResponseDTO(c.getId(),c.getRequest().getId(),c.getRequest().getDevice().getId(),c.getCreatedBy(),
                c.getCostType(),c.getDescription(),c.getAmount(),c.getStatus(),c.getReviewedBy(),c.getReviewedAt(),c.getReviewNote(),c.getCreatedAt());
    }
}
