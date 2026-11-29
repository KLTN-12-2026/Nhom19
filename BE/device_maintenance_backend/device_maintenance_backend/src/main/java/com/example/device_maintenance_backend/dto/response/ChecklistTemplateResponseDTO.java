package com.example.device_maintenance_backend.dto.response;
import com.example.device_maintenance_backend.entity.ChecklistTemplate;
import java.util.List;
public record ChecklistTemplateResponseDTO(Long id,Long categoryId,String categoryName,String name,boolean active,
        Long createdBy,List<ChecklistTemplateItemResponseDTO> items) {
    public static ChecklistTemplateResponseDTO from(ChecklistTemplate t,List<ChecklistTemplateItemResponseDTO> items) {
        return new ChecklistTemplateResponseDTO(t.getId(),t.getCategory().getId(),t.getCategory().getName(),t.getName(),t.isActive(),t.getCreatedBy(),items);
    }
}
