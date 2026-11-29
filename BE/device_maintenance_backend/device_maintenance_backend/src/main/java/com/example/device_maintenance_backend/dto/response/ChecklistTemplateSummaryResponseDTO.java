package com.example.device_maintenance_backend.dto.response;
import com.example.device_maintenance_backend.entity.ChecklistTemplate;
public record ChecklistTemplateSummaryResponseDTO(Long id,Long categoryId,String categoryName,String name,boolean active,
        Long createdBy,long itemCount) {
    public static ChecklistTemplateSummaryResponseDTO from(ChecklistTemplate t,long count) {
        return new ChecklistTemplateSummaryResponseDTO(t.getId(),t.getCategory().getId(),t.getCategory().getName(),t.getName(),t.isActive(),t.getCreatedBy(),count);
    }
}
