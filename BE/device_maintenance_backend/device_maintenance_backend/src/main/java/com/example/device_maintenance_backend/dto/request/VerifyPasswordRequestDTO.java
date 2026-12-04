package com.example.device_maintenance_backend.dto.request;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.nio.charset.StandardCharsets;

public record VerifyPasswordRequestDTO(@NotBlank @Size(max = 72) String currentPassword) {
    @JsonIgnore @AssertTrue(message = "Password must be at most 72 bytes in UTF-8")
    public boolean isPasswordLengthValid() {
        return currentPassword == null || currentPassword.getBytes(StandardCharsets.UTF_8).length <= 72;
    }
    @Override public String toString() { return "VerifyPasswordRequestDTO"; }
}
