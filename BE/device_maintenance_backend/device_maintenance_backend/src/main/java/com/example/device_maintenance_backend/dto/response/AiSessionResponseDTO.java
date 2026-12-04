package com.example.device_maintenance_backend.dto.response;

import com.example.device_maintenance_backend.entity.AiSession;

public record AiSessionResponseDTO(Long sessionId, Long equipmentId, AiSession.Status status) {
    public static AiSessionResponseDTO from(AiSession session) {
        return new AiSessionResponseDTO(session.getId(), session.getDevice() == null ? null : session.getDevice().getId(), session.getStatus());
    }
}
