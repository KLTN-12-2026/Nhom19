package com.example.device_maintenance_backend.dto.request;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.*;
import java.nio.charset.StandardCharsets;

public final class PasswordResetRequests {
    private PasswordResetRequests() { }
    public record Start(@NotBlank @Size(max=254) String identifier) {
        @Override public String toString() { return "PasswordResetStart"; }
    }
    public record Verify(@NotBlank @Size(max=36) String challengeId,
                         @NotBlank @Pattern(regexp="[0-9]{6}") String otp) {
        @Override public String toString() { return "PasswordResetVerify"; }
    }
    public record Complete(@NotBlank @Size(max=36) String challengeId,
                           @NotBlank @Size(max=36) String resetToken,
                           @NotBlank @Size(min=8,max=72) String newPassword,
                           @NotBlank @Size(max=72) String confirmPassword) {
        @JsonIgnore @AssertTrue(message="Passwords must be at most 72 bytes in UTF-8")
        public boolean isPasswordLengthValid() {
            return (newPassword==null || newPassword.getBytes(StandardCharsets.UTF_8).length<=72)
                    && (confirmPassword==null || confirmPassword.getBytes(StandardCharsets.UTF_8).length<=72);
        }
        @Override public String toString() { return "PasswordResetComplete"; }
    }
}
