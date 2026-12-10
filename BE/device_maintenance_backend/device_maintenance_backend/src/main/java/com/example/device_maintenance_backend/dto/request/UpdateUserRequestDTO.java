package com.example.device_maintenance_backend.dto.request;

import jakarta.validation.constraints.*;

public record UpdateUserRequestDTO(
        @NotBlank @Size(max = 64) @Pattern(regexp = "^[A-Za-z0-9._]+$", message = "Tên đăng nhập chỉ được chứa chữ không dấu (A-Z, a-z), số, dấu chấm và gạch dưới; không có khoảng trắng") String userName,
        @NotBlank @Email @Size(max = 254) String email,
        @NotBlank @Size(max = 150) String fullName,
        @Pattern(regexp = "^0[0-9]{9}$", message = "Số điện thoại phải có đúng 10 chữ số và bắt đầu bằng 0") String phone,
        @NotNull @Positive Long roleId,
        @Positive Long apartmentId) {
    public UpdateUserRequestDTO {
        email = email == null ? null : email.strip();
        fullName = fullName == null ? null : fullName.strip();
        phone = phone == null || phone.isEmpty() ? null : phone;
    }
}
