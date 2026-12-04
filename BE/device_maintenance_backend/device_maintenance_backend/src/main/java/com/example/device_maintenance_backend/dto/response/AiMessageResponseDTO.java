package com.example.device_maintenance_backend.dto.response;

import com.example.device_maintenance_backend.entity.AiMessage;
import java.time.Instant;

public record AiMessageResponseDTO(Long messageId, AiMessage.Sender sender, String content, Instant createdAt, java.util.List<AiAttachmentResponseDTO> attachments) {
    public static AiMessageResponseDTO from(AiMessage message) {
        return from(message,java.util.List.of());
    }
    public static AiMessageResponseDTO from(AiMessage message,java.util.List<AiAttachmentResponseDTO> attachments){
        return new AiMessageResponseDTO(message.getId(), message.getSender(), message.getContent(), message.getCreatedAt(), attachments);
    }
}
