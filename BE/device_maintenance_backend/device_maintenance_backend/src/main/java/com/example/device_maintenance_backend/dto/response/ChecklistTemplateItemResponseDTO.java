package com.example.device_maintenance_backend.dto.response;
import com.example.device_maintenance_backend.entity.ChecklistTemplateItem;
public record ChecklistTemplateItemResponseDTO(Long id,String instruction,int sortOrder,boolean required) {
    public static ChecklistTemplateItemResponseDTO from(ChecklistTemplateItem i) {
        return new ChecklistTemplateItemResponseDTO(i.getId(),i.getInstruction(),i.getSortOrder(),i.isRequired());
    }
}
