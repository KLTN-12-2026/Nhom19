package com.example.device_maintenance_backend.config;

import com.example.device_maintenance_backend.service.AiChatStreamService;
import com.example.device_maintenance_backend.service.AiMessageService;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.core.task.AsyncTaskExecutor;

import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;

class AiStreamingConfigurationTest {
    @Test
    void streamServiceStartsWithItsNamedExecutor() throws Exception {
        try (var context = new AnnotationConfigApplicationContext()) {
            context.registerBean(AiMessageService.class, () -> mock(AiMessageService.class));
            context.registerBean(AiDiagnosisProperties.class, () -> mock(AiDiagnosisProperties.class));
            context.register(AiStreamingConfiguration.class, AiChatStreamService.class);
            context.refresh();

            assertNotNull(context.getBean(AiChatStreamService.class));
            var executor = context.getBean("aiStreamExecutor", AsyncTaskExecutor.class);
            assertTrue(executor.submit(() -> Thread.currentThread().getName())
                    .get(5, TimeUnit.SECONDS).startsWith("ai-stream-"));
        }
    }
}
