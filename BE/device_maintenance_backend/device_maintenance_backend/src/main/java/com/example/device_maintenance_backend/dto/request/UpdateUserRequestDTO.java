package com.example.device_maintenance_backend.dto.request;

import jakarta.validation.constraints.*;

public record UpdateUserRequestDTO(
        @NotBlank @Size(max = 64) @Pattern(regexp = "^[^@]*$") String userName,
        @NotBlank @Email @Size(max = 254) String email,
        @NotBlank @Size(max = 150) String fullName,
        @Size(max = 32) String phone,
        @NotNull @Positive Long roleId) {
    public UpdateUserRequestDTO {
        userName = userName == null ? null : userName.strip();
        email = email == null ? null : email.strip();
        fullName = fullName == null ? null : fullName.strip();
        phone = phone == null || phone.isBlank() ? null : phone.strip();
    }
}
