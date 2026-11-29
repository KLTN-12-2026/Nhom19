package com.example.device_maintenance_backend.dto.request;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.nio.charset.StandardCharsets;

public record ChangePasswordRequestDTO(
        @NotBlank @Size(max = 72) String currentPassword,
        @NotBlank @Size(min = 8, max = 72) String newPassword,
        @NotBlank @Size(max = 72) String confirmPassword) {
    @JsonIgnore @AssertTrue(message = "Passwords must be at most 72 bytes in UTF-8")
    public boolean isPasswordLengthValid() {
        return fits(currentPassword) && fits(newPassword) && fits(confirmPassword);
    }
    private static boolean fits(String value) {
        return value == null || value.getBytes(StandardCharsets.UTF_8).length <= 72;
    }
    @Override public String toString() { return "ChangePasswordRequestDTO"; }
}
