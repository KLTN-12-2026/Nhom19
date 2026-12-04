package com.example.device_maintenance_backend.dto.response;

import com.example.device_maintenance_backend.entity.AiSession;
import java.time.Instant;

public record AiSessionSummaryResponseDTO(
        Long sessionId, Long equipmentId, String equipmentCode, String equipmentName,
        Long requestId, AiSession.Status status, AiSession.Severity severity,
        Boolean selfResolved, Instant createdAt, Instant closedAt
) {
    public static AiSessionSummaryResponseDTO from(AiSession session) {
        var device = session.getDevice();
        return new AiSessionSummaryResponseDTO(session.getId(), device == null ? null : device.getId(),
                device == null ? null : device.getCode(), device == null ? null : device.getName(),
                session.getRequestId(), session.getStatus(), session.getSeverity(), session.getSelfResolved(),
                session.getCreatedAt(), session.getClosedAt());
    }
}
