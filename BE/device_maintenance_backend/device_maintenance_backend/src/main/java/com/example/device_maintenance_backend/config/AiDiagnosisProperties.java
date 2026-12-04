package com.example.device_maintenance_backend.config;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;
import org.springframework.validation.annotation.Validated;
import java.time.Duration;

@Validated
@ConfigurationProperties("app.ai")
public record AiDiagnosisProperties(
        @DefaultValue("20") @Min(2) @Max(100) int historyMessages,
        @DefaultValue("24000") @Min(16000) @Max(100000) int historyCharacters,
        @DefaultValue("45s") Duration requestTimeout,
        @DefaultValue("120s") Duration messageLease
) {
    public AiDiagnosisProperties {
        if (requestTimeout == null || requestTimeout.compareTo(Duration.ofSeconds(1)) < 0
                || requestTimeout.compareTo(Duration.ofSeconds(90)) > 0) {
            throw new IllegalArgumentException("AI request timeout must be between 1 and 90 seconds");
        }
        if (messageLease == null || messageLease.compareTo(requestTimeout.plusSeconds(15)) <= 0) {
            throw new IllegalArgumentException("AI message lease must exceed the request timeout by more than 15 seconds");
        }
    }
}
