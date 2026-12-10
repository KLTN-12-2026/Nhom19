package com.example.device_maintenance_backend.dto.request;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.nio.charset.StandardCharsets;

public record CreateUserRequestDTO(
        @NotBlank(message = "Username is required")
        @Size(max = 64, message = "Username must be at most 64 characters")
        @Pattern(regexp = "^[A-Za-z0-9._]+$", message = "Tên đăng nhập chỉ được chứa chữ không dấu (A-Z, a-z), số, dấu chấm và gạch dưới; không có khoảng trắng")
        String userName,

        @NotBlank(message = "Password is required")
        @Size(min = 8, message = "Password must be at least 8 characters")
        String password,

        @NotBlank(message = "Email is required")
        @Email(message = "Email must be valid")
        @Size(max = 254, message = "Email must be at most 254 characters")
        String email,

        @Size(max = 150, message = "Full name must be at most 150 characters")
        String fullName,

        @Pattern(regexp = "^0[0-9]{9}$", message = "Số điện thoại phải có đúng 10 chữ số và bắt đầu bằng 0")
        String phone,

        @NotNull(message = "Role is required")
        @Positive(message = "Role ID must be positive")
        Long roleId,
        @Positive Long apartmentId
) {
    public CreateUserRequestDTO {
        email = email == null ? null : email.strip();
        fullName = fullName == null || fullName.isBlank() ? userName : fullName.strip();
        phone = phone == null || phone.isEmpty() ? null : phone;
    }

    @JsonIgnore
    @AssertTrue(message = "Password must be at most 72 bytes in UTF-8")
    public boolean isPasswordLengthValid() {
        return password == null || password.getBytes(StandardCharsets.UTF_8).length <= 72;
    }

    @Override
    public String toString() {
        return "CreateUserRequestDTO";
    }
}
