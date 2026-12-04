package com.example.device_maintenance_backend.config;

import com.google.genai.Client;
import com.google.genai.types.HttpOptions;
import com.google.genai.types.HttpRetryOptions;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.util.Assert;

@Configuration(proxyBeanMethods = false)
@EnableConfigurationProperties(AiDiagnosisProperties.class)
public class GeminiConfiguration {
    @Bean(destroyMethod = "close")
    @ConditionalOnProperty(name = "spring.ai.model.chat", havingValue = "google-genai")
    Client googleGenAiClient(@Value("${spring.ai.google.genai.api-key}") String apiKey,
                            AiDiagnosisProperties properties) {
        Assert.hasText(apiKey, "GEMINI_API_KEY must be configured");
        // Bound the HTTP call itself; a timed-out call must not outlive its reservation indefinitely.
        return Client.builder().apiKey(apiKey)
                .httpOptions(HttpOptions.builder()
                        .timeout(Math.toIntExact(properties.requestTimeout().toMillis()))
                        .retryOptions(HttpRetryOptions.builder().attempts(1).build()).build())
                .build();
    }
}
