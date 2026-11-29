package com.example.device_maintenance_backend.dto.response;

import com.example.device_maintenance_backend.entity.TechnicalDocument;
import java.time.Instant;

public record TechnicalDocumentResponseDTO(Long id, String fileName, String mimeType, long sizeBytes,
                                           Long uploadedBy, Instant createdAt) {
    public static TechnicalDocumentResponseDTO from(TechnicalDocument document) {
        return new TechnicalDocumentResponseDTO(document.getId(), document.getFileName(), document.getMimeType(),
                document.getSizeBytes(), document.getUploadedById(), document.getCreatedAt());
    }
}
