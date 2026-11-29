package com.example.device_maintenance_backend.dto.response;

import com.example.device_maintenance_backend.entity.EquipmentCategory;

public record CategoryResponseDTO(Long id, String name, String description, boolean active) {
    public static CategoryResponseDTO from(EquipmentCategory category) {
        return new CategoryResponseDTO(category.getId(), category.getName(), category.getDescription(), category.isActive());
    }
}
