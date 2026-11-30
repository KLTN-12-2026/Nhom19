package com.example.device_maintenance_backend.dto.response;
import java.time.Instant;
public record AiImageAnalysisResponseDTO(Long sessionId,Long attachmentId,Long userMessageId,Long messageId,String role,
        String fileName,String contentType,long fileSize,String content,Instant createdAt) { }
