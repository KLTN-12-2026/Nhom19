package com.example.device_maintenance_backend.dto.response;

import java.util.List;

public record CategoryDetailResponseDTO(Long id, String name, String description, boolean active,
                                        List<DeviceResponseDTO> devices) {
    public static CategoryDetailResponseDTO from(CategoryResponseDTO category, List<DeviceResponseDTO> devices) {
        return new CategoryDetailResponseDTO(category.id(), category.name(), category.description(), category.active(), devices);
    }
}
