package com.example.device_maintenance_backend.dto.response;

import com.example.device_maintenance_backend.entity.AiSession;
import java.time.Instant;

public record AiSessionDetailResponseDTO(
        Long sessionId, Long equipmentId, String equipmentCode, String equipmentName,
        Long requestId, AiSession.Status status, Instant createdAt, Instant closedAt,
        String modelName, String possibleCauses, String suggestedSteps, String safetyWarning,
        AiSession.Severity severity, Boolean recommendTechnician, Instant diagnosedAt,
        Boolean helpful, String feedbackComment, Instant feedbackAt,
        Boolean selfResolved, String resolution, Instant resolvedAt
) {
    public static AiSessionDetailResponseDTO from(AiSession session) {
        var device = session.getDevice();
        return new AiSessionDetailResponseDTO(session.getId(), device == null ? null : device.getId(),
                device == null ? null : device.getCode(), device == null ? null : device.getName(),
                session.getRequestId(), session.getStatus(), session.getCreatedAt(), session.getClosedAt(),
                session.getModelName(), session.getPossibleCauses(), session.getSuggestedSteps(), session.getSafetyWarning(),
                session.getSeverity(), session.getRecommendTechnician(), session.getDiagnosedAt(),
                session.getHelpful(), session.getFeedbackComment(), session.getFeedbackAt(),
                session.getSelfResolved(), session.getResolution(), session.getResolvedAt());
    }
}
