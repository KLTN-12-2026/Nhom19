package com.example.device_maintenance_backend.dto.response;
import com.example.device_maintenance_backend.entity.User;
import java.util.List;
public record TechnicianResponseDTO(Long userId,String userName,String email,String phone,String fullName,
        boolean active,boolean available,List<TechnicianSpecializationResponseDTO> specializations,long openTasks) {
    public static TechnicianResponseDTO from(User u,List<TechnicianSpecializationResponseDTO> specializations,long openTasks) {
        return new TechnicianResponseDTO(u.getUserId(),u.getUserName(),u.getEmail(),u.getPhone(),u.getFullName(),
                u.isActive(),u.isAvailable(),specializations,openTasks);
    }
}
