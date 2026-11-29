package com.example.device_maintenance_backend.dto.response;

import com.example.device_maintenance_backend.entity.MaintenanceAttachment;
import java.time.Instant;

public record MaintenanceAttachmentResponseDTO(Long id,String fileName,String mimeType,long sizeBytes,Long uploadedBy,Instant createdAt) {
    public static MaintenanceAttachmentResponseDTO from(MaintenanceAttachment a) {
        return new MaintenanceAttachmentResponseDTO(a.getId(),a.getFileName(),a.getMimeType(),a.getSizeBytes(),a.getUploadedBy(),a.getCreatedAt());
    }
}
