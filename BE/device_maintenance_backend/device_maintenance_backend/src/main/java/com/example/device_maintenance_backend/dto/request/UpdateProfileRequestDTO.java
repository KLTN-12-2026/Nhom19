package com.example.device_maintenance_backend.dto.request;

import jakarta.validation.constraints.*;

public record UpdateProfileRequestDTO(
        @NotBlank @Size(max=150) String fullName,
        @NotBlank @Email @Size(max=254) String email,
        @Pattern(regexp = "^0[0-9]{9}$", message = "Số điện thoại phải có đúng 10 chữ số và bắt đầu bằng 0") String phone) {
    public UpdateProfileRequestDTO {
        fullName=fullName==null ? null : fullName.strip();
        email=email==null ? null : email.strip();
        phone=phone==null || phone.isEmpty() ? null : phone;
    }
}
