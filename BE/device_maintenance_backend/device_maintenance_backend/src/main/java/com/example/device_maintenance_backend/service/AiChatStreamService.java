package com.example.device_maintenance_backend.service;

import com.example.device_maintenance_backend.config.AiDiagnosisProperties;
import com.example.device_maintenance_backend.dto.request.SendAiMessageRequestDTO;
import com.example.device_maintenance_backend.exception.AiProviderException;
import com.example.device_maintenance_backend.security.MaintenanceActor;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.task.AsyncTaskExecutor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.Map;
import java.util.concurrent.Future;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

@Service
public class AiChatStreamService {
    private final AiMessageService messages;
    private final AsyncTaskExecutor executor;
    private final AiDiagnosisProperties properties;

    public AiChatStreamService(AiMessageService messages,
            @Qualifier("aiStreamExecutor") AsyncTaskExecutor executor, AiDiagnosisProperties properties) {
        this.messages = messages;
        this.executor = executor;
        this.properties = properties;
    }

    public SseEmitter stream(long sessionId, SendAiMessageRequestDTO request, MaintenanceActor actor) {
        var emitter = new SseEmitter(properties.requestTimeout().plusSeconds(30).toMillis());
        var closed = new AtomicBoolean();
        var task = new AtomicReference<Future<?>>();
        Runnable cancel = () -> {
            closed.set(true);
            var future = task.get();
            if (future != null) future.cancel(true);
        };
        emitter.onTimeout(cancel);
        emitter.onError(failure -> cancel.run());
        emitter.onCompletion(() -> closed.set(true));
        try {
            task.set(executor.submit(() -> {
                try {
                    send(emitter, closed, "ready", Map.of());
                    var reply = messages.send(sessionId, request, actor);
                    // This event acknowledges the database commit, not just provider completion.
                    send(emitter, closed, "complete", reply);
                } catch (RuntimeException failure) {
                    if (!closed.get()) {
                        var error = safeError(failure);
                        try { send(emitter, closed, "error", error); }
                        catch (RuntimeException ignored) { /* Client already disconnected. */ }
                    }
                } finally {
                    if (!closed.getAndSet(true)) emitter.complete();
                }
            }));
            if (closed.get()) task.get().cancel(true);
        } catch (RejectedExecutionException failure) {
            throw new ResponseStatusException(org.springframework.http.HttpStatus.SERVICE_UNAVAILABLE,
                    "AI service is busy. Please try again later");
        }
        return emitter;
    }

    private static void send(SseEmitter emitter, AtomicBoolean closed, String event, Object data) {
        if (closed.get()) throw new IllegalStateException("AI stream closed");
        try {
            emitter.send(SseEmitter.event().name(event).data(data, org.springframework.http.MediaType.APPLICATION_JSON));
        } catch (IOException failure) {
            closed.set(true);
            throw new UncheckedIOException(failure);
        }
    }

    static Map<String, Object> safeError(RuntimeException failure) {
        if (failure instanceof AiProviderException provider) {
            return Map.of("status", provider.getStatus().value(), "message", provider.getMessage());
        }
        if (failure instanceof ResponseStatusException response) {
            return Map.of("status", response.getStatusCode().value(), "message",
                    response.getReason() == null ? "AI request failed" : response.getReason());
        }
        if (failure instanceof AccessDeniedException) {
            return Map.of("status", 403, "message", "You may only access your own AI sessions");
        }
        org.slf4j.LoggerFactory.getLogger(AiChatStreamService.class)
                .warn("AI stream failed; type={}", failure.getClass().getSimpleName());
        return Map.of("status", 500, "message", "AI request failed. Reload conversation before trying again");
    }
}
