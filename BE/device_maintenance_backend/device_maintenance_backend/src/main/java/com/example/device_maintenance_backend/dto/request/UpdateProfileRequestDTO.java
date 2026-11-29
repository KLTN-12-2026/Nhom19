package com.example.device_maintenance_backend.dto.request;

import jakarta.validation.constraints.*;

public record UpdateProfileRequestDTO(
        @NotBlank @Size(max=150) String fullName,
        @NotBlank @Email @Size(max=254) String email,
        @Size(max=32) String phone) {
    public UpdateProfileRequestDTO {
        fullName=fullName==null ? null : fullName.strip();
        email=email==null ? null : email.strip();
        phone=phone==null || phone.isBlank() ? null : phone.strip();
    }
}
