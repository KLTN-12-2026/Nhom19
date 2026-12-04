package com.example.device_maintenance_backend.dto.response;
import com.example.device_maintenance_backend.entity.AiAttachment;
public record AiAttachmentResponseDTO(Long attachmentId,String fileName,String contentType,long fileSize,String url) {
    public static AiAttachmentResponseDTO from(AiAttachment a){return new AiAttachmentResponseDTO(a.getId(),a.getFileName(),a.getContentType(),a.getFileSize(),
            "/api/v1/ai/sessions/"+a.getSessionId()+"/attachments/"+a.getId());}
}
