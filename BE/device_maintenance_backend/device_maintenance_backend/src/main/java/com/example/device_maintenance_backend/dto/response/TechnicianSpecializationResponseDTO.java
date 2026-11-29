package com.example.device_maintenance_backend.dto.response;
import com.example.device_maintenance_backend.entity.TechnicianSpecialization;
public record TechnicianSpecializationResponseDTO(Long categoryId,String categoryName,boolean active) {
    public static TechnicianSpecializationResponseDTO from(TechnicianSpecialization s) {
        return new TechnicianSpecializationResponseDTO(s.getCategory().getId(),s.getCategory().getName(),s.getCategory().isActive());
    }
}
