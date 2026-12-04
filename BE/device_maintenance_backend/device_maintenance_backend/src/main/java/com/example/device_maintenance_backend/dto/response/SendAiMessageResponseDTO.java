package com.example.device_maintenance_backend.dto.response;

import com.example.device_maintenance_backend.entity.AiMessage;
import java.time.Instant;

public record SendAiMessageResponseDTO(
        Long sessionId, Long messageId, AiMessage.Sender role, String content, Instant createdAt
) {
    public static SendAiMessageResponseDTO from(AiMessage message) {
        return new SendAiMessageResponseDTO(message.getSessionId(), message.getId(), message.getSender(),
                message.getContent(), message.getCreatedAt());
    }
}
