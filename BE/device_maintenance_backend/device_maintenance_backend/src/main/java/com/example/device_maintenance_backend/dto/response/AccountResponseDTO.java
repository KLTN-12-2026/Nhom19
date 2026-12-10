package com.example.device_maintenance_backend.dto.response;

import com.example.device_maintenance_backend.entity.User;

public record AccountResponseDTO(Long userId, String userName, String email, String phone,
                                 String fullName, Long roleId, boolean active, boolean available, String avatarUrl, Long apartmentId, String apartmentName) {
    public static AccountResponseDTO from(User user) {
        return new AccountResponseDTO(user.getUserId(), user.getUserName(), user.getEmail(), user.getPhone(),
                user.getFullName(), user.getRole().getRoleId(), user.isActive(), user.isAvailable(), user.getAvatarUrl(), user.getApartmentId(), user.getApartmentName());
    }
}
