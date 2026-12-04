package com.example.device_maintenance_backend.service;

import com.example.device_maintenance_backend.dto.request.CreateAiSessionRequestDTO;
import com.example.device_maintenance_backend.dto.response.AiSessionResponseDTO;
import com.example.device_maintenance_backend.dto.response.AiSessionSummaryResponseDTO;
import com.example.device_maintenance_backend.dto.response.AiSessionDetailResponseDTO;
import com.example.device_maintenance_backend.dto.response.AiMessageResponseDTO;
import com.example.device_maintenance_backend.entity.AiSession;
import com.example.device_maintenance_backend.entity.DeviceStatus;
import com.example.device_maintenance_backend.repository.AiSessionRepository;
import com.example.device_maintenance_backend.repository.AiMessageRepository;
import com.example.device_maintenance_backend.repository.UserRepository;
import com.example.device_maintenance_backend.security.MaintenanceActor;
import org.springframework.http.HttpStatus;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional(readOnly = true)
public class AiSessionService {
    private final AiSessionRepository sessions;
    private final DeviceService devices;
    private final UserRepository users;
    private final AiMessageRepository messages;
    private final com.example.device_maintenance_backend.repository.AiAttachmentRepository attachments;

    public AiSessionService(AiSessionRepository sessions, DeviceService devices, UserRepository users,
                            AiMessageRepository messages, com.example.device_maintenance_backend.repository.AiAttachmentRepository attachments) {
        this.sessions = sessions;
        this.devices = devices;
        this.users = users;
        this.messages = messages; this.attachments=attachments;
    }

    @Transactional
    public AiSessionResponseDTO create(CreateAiSessionRequestDTO request, MaintenanceActor actor) {
        requireAiRole(actor);
        var user = users.getReferenceById(actor.userId());
        // No equipment means a general conversation; equipment sessions retain all existing checks.
        if (request.equipmentId() == null) {
            return AiSessionResponseDTO.from(sessions.saveAndFlush(new AiSession(null, user)));
        }
        // Serialize against equipment transfers, status changes and soft deletion.
        var device = devices.requireDeviceForUpdate(request.equipmentId());
        devices.checkOwnership(device, actor);
        if (device.getStatus() != DeviceStatus.ACTIVE) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Device is not available for AI diagnosis");
        }
        return AiSessionResponseDTO.from(sessions.saveAndFlush(new AiSession(device, user)));
    }

    public Page<AiSessionSummaryResponseDTO> list(Long equipmentId, AiSession.Status status,
                                                 int page, int size, MaintenanceActor actor) {
        requireAiRole(actor);
        validatePagination(page, size);
        if (equipmentId != null && equipmentId <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid equipment id");
        }
        Specification<AiSession> filter = (root, query, cb) -> {
            var predicate = cb.equal(root.get("user").get("userId"), actor.userId());
            if (equipmentId != null) predicate = cb.and(predicate, cb.equal(root.get("device").get("id"), equipmentId));
            if (status != null) predicate = cb.and(predicate, cb.equal(root.get("status"), status));
            return predicate;
        };
        return sessions.findAll(filter, PageRequest.of(page, size,
                Sort.by(Sort.Order.desc("createdAt"), Sort.Order.desc("id"))))
                .map(AiSessionSummaryResponseDTO::from);
    }

    public AiSessionDetailResponseDTO detail(long sessionId, MaintenanceActor actor) {
        return AiSessionDetailResponseDTO.from(readable(sessionId, actor));
    }

    public Page<AiMessageResponseDTO> history(long sessionId, int page, int size, MaintenanceActor actor) {
        validatePagination(page, size);
        readable(sessionId, actor);
        var history=messages.findBySession_Id(sessionId, PageRequest.of(page, size,
                Sort.by(Sort.Order.asc("createdAt"), Sort.Order.asc("id"))));
        var ids=history.getContent().stream().map(com.example.device_maintenance_backend.entity.AiMessage::getId).toList();
        var related=ids.isEmpty()?java.util.List.<com.example.device_maintenance_backend.entity.AiAttachment>of():attachments.findByMessage_IdIn(ids);
        var byMessage=related.stream().collect(java.util.stream.Collectors.groupingBy(
                com.example.device_maintenance_backend.entity.AiAttachment::getMessageId));
        return history.map(message -> AiMessageResponseDTO.from(message,
                byMessage.getOrDefault(message.getId(),java.util.List.of()).stream()
                        .map(com.example.device_maintenance_backend.dto.response.AiAttachmentResponseDTO::from).toList()));
    }

    public record ImageDownload(String contentType,byte[] bytes) { }
    public ImageDownload image(long sessionId,long attachmentId,MaintenanceActor actor){
        readable(sessionId,actor);
        var attachment=attachments.findByIdAndSession_Id(attachmentId,sessionId)
                .orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Attachment not found"));
        return new ImageDownload(attachment.getContentType(),attachment.getImage().getContent());
    }

    private AiSession readable(long sessionId, MaintenanceActor actor) {
        requireAiRole(actor);
        if (sessionId <= 0) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid AI session id");
        var session = sessions.findById(sessionId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "AI session not found"));
        if (session.getUser().getUserId() != actor.userId()) {
            throw new AccessDeniedException("You may only access your own AI sessions");
        }
        // Session history belongs to its creator even after the equipment is transferred or soft-deleted.
        return session;
    }

    private void requireAiRole(MaintenanceActor actor) {
        if (actor.role() != MaintenanceActor.Role.USER && actor.role() != MaintenanceActor.Role.TECHNICIAN) {
            throw new AccessDeniedException("AI sessions require a user or technician account");
        }
    }

    private void validatePagination(int page, int size) {
        if (page < 0 || size < 1 || size > 100) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid pagination parameters");
        }
    }
}
