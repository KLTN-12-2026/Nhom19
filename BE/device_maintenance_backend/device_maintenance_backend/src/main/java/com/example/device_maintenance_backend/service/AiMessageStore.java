package com.example.device_maintenance_backend.service;

import com.example.device_maintenance_backend.config.AiDiagnosisProperties;
import com.example.device_maintenance_backend.dto.response.SendAiMessageResponseDTO;
import com.example.device_maintenance_backend.entity.AiMessage;
import com.example.device_maintenance_backend.entity.AiSession;
import com.example.device_maintenance_backend.entity.Device;
import com.example.device_maintenance_backend.entity.DeviceStatus;
import com.example.device_maintenance_backend.repository.AiMessageRepository;
import com.example.device_maintenance_backend.repository.AiSessionRepository;
import com.example.device_maintenance_backend.security.MaintenanceActor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.time.Clock;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

@Service
@Transactional(propagation = Propagation.REQUIRES_NEW, isolation = Isolation.READ_COMMITTED)
public class AiMessageStore {
    public record ImageData(String contentType, byte[] bytes) { }
    public record HistoryItem(AiMessage.Sender sender, String content, ImageData image) {
        public HistoryItem(AiMessage.Sender sender,String content){this(sender,content,null);}
    }
    public record EquipmentContext(String code, String name, String category, String description, DeviceStatus status) { }
    public record ConversationTurn(long sessionId, MaintenanceActor actor, String token, Instant receivedAt,
                                   EquipmentContext equipment, List<HistoryItem> history, String message, String rememberedName) {
        public ConversationTurn(long sessionId,MaintenanceActor actor,String token,Instant receivedAt,
                                EquipmentContext equipment,List<HistoryItem> history,String message){
            this(sessionId,actor,token,receivedAt,equipment,history,message,null);
        }
    }

    private final AiSessionRepository sessions;
    private final AiMessageRepository messages;
    private final DeviceService devices;
    private final AiDiagnosisProperties properties;
    private final Clock clock;
    private final AiPersonalMemoryService memory;
    private final com.example.device_maintenance_backend.repository.AiAttachmentRepository attachments;
    private final com.example.device_maintenance_backend.repository.UploadedImageRepository images;

    public AiMessageStore(AiSessionRepository sessions, AiMessageRepository messages, DeviceService devices,
                          AiDiagnosisProperties properties, Clock maintenanceScheduleClock,
                          com.example.device_maintenance_backend.repository.AiAttachmentRepository attachments,
                          com.example.device_maintenance_backend.repository.UploadedImageRepository images,AiPersonalMemoryService memory) {
        this.sessions = sessions;
        this.messages = messages;
        this.devices = devices;
        this.properties = properties;
        this.memory=memory; this.clock = maintenanceScheduleClock; this.attachments=attachments; this.images=images;
    }

    public ConversationTurn prepare(long sessionId, String message, MaintenanceActor actor) {
        var session = writable(sessionId, actor);
        Instant now = clock.instant();
        if (session.messageInProgress(now)) throw conflict("A message is already being processed for this session");
        var device = session.getDevice();
        EquipmentContext equipment = device == null ? null : equipmentContext(device);
        var history = boundedHistory(sessionId, message);
        String token = UUID.randomUUID().toString();
        session.reserveMessage(token, now.plus(properties.messageLease()));
        sessions.saveAndFlush(session);
        // Only detached values leave this transaction; no JPA entities are sent to the AI client.
        return new ConversationTurn(sessionId, actor, token, now, equipment, history, message, device==null?memory.nameFor(actor.userId()):null);
    }

    private EquipmentContext equipmentContext(Device device) {
        String description = device.getDescription();
        if (description != null && description.length() > 2000) description = description.substring(0, 2000);
        return new EquipmentContext(device.getCode(), device.getName(), device.getCategory().getName(),
                description, device.getStatus());
    }

    public SendAiMessageResponseDTO complete(ConversationTurn turn, GeminiClient.Reply reply) {
        var session = writable(turn.sessionId(), turn.actor());
        Instant now = clock.instant();
        if (!session.ownsMessageReservation(turn.token(), now)) {
            throw conflict("Message processing expired. Please send the message again");
        }
        GeminiClient.validateContent(reply.content());
        messages.save(new AiMessage(session, AiMessage.Sender.USER, turn.message(), turn.receivedAt()));
        var assistant = messages.save(new AiMessage(session, AiMessage.Sender.ASSISTANT, reply.content(), now));
        if(session.getDevice()==null)memory.remember(turn.actor().userId(),turn.message(),turn.receivedAt());
        session.completeMessage(reply.model());
        // Both messages and reservation release commit together, or all are rolled back.
        messages.flush();
        return SendAiMessageResponseDTO.from(assistant);
    }

    public com.example.device_maintenance_backend.dto.response.AiImageAnalysisResponseDTO completeImage(
            ConversationTurn turn,GeminiClient.Reply reply,AiImageReader.Image image) {
        var session=writable(turn.sessionId(),turn.actor());
        var now=clock.instant();
        if(!session.ownsMessageReservation(turn.token(),now))throw conflict("Message processing expired. Please send the message again");
        GeminiClient.validateContent(reply.content());
        var user=messages.save(new AiMessage(session,AiMessage.Sender.USER,turn.message(),turn.receivedAt()));
        var storedImage=images.save(image.data());
        var attachment=attachments.save(new com.example.device_maintenance_backend.entity.AiAttachment(session,user,storedImage,image.fileName(),now));
        var assistant=messages.save(new AiMessage(session,AiMessage.Sender.ASSISTANT,reply.content(),now));
        if(session.getDevice()==null)memory.remember(turn.actor().userId(),turn.message(),turn.receivedAt());
        session.completeMessage(reply.model());
        messages.flush(); attachments.flush();
        return new com.example.device_maintenance_backend.dto.response.AiImageAnalysisResponseDTO(session.getId(),attachment.getId(),user.getId(),assistant.getId(),
                "ASSISTANT",attachment.getFileName(),attachment.getContentType(),attachment.getFileSize(),assistant.getContent(),now);
    }

    public com.example.device_maintenance_backend.dto.response.AiDiagnosisResponseDTO completeDiagnosis(ConversationTurn turn,
            GeminiClient.Reply reply,com.example.device_maintenance_backend.dto.response.AiDiagnosisResponseDTO draft,AiImageReader.Image image){
        return completeDiagnosisImages(turn,reply,draft,image==null?List.of():List.of(image));
    }

    public com.example.device_maintenance_backend.dto.response.AiDiagnosisResponseDTO completeDiagnosisImages(ConversationTurn turn,
            GeminiClient.Reply reply,com.example.device_maintenance_backend.dto.response.AiDiagnosisResponseDTO draft,List<AiImageReader.Image> uploaded){
        var session=writable(turn.sessionId(),turn.actor());
        var now=clock.instant();
        if(!session.ownsMessageReservation(turn.token(),now))throw conflict("Message processing expired. Please send the message again");
        GeminiClient.validateContent(reply.content());
        session.diagnosisDraft(draft.title(),draft.description(),draft.ready());
        var user=messages.save(new AiMessage(session,AiMessage.Sender.USER,turn.message(),turn.receivedAt()));
        for(var image:uploaded){
            var storedImage=images.save(image.data());
            attachments.save(new com.example.device_maintenance_backend.entity.AiAttachment(session,user,storedImage,image.fileName(),now));
        }
        messages.save(new AiMessage(session,AiMessage.Sender.ASSISTANT,reply.content(),now));
        session.completeMessage(reply.model());
        messages.flush();attachments.flush();
        return new com.example.device_maintenance_backend.dto.response.AiDiagnosisResponseDTO(turn.sessionId(),draft.ready(),draft.title(),draft.description(),draft.guidance(),draft.question());
    }

    public void release(ConversationTurn turn) {
        // An expired worker must never release another worker's newer reservation.
        sessions.releaseMessageReservation(turn.sessionId(), turn.token());
    }

    private AiSession writable(long sessionId, MaintenanceActor actor) {
        if (actor.role() != MaintenanceActor.Role.USER && actor.role() != MaintenanceActor.Role.TECHNICIAN) {
            throw new AccessDeniedException("AI sessions require a user or technician account");
        }
        if (sessionId <= 0) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid AI session id");
        var session = sessions.findForUpdate(sessionId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "AI session not found"));
        if (session.getUser().getUserId() != actor.userId()) {
            throw new AccessDeniedException("You may only access your own AI sessions");
        }
        if (session.getStatus() != AiSession.Status.OPEN) throw conflict("AI session is no longer open");
        Device device = session.getDevice();
        if (device == null) return session;
        if (device.isDeleted()) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Device not found");
        devices.checkOwnership(device, actor);
        if (device.getStatus() != DeviceStatus.ACTIVE) throw conflict("Device is not available for AI diagnosis");
        return session;
    }

    private List<HistoryItem> boundedHistory(long sessionId, String question) {
        var latest = messages.findBySession_Id(sessionId, PageRequest.of(0, properties.historyMessages(),
                Sort.by(Sort.Order.desc("createdAt"), Sort.Order.desc("id")))).getContent();
        var history = new ArrayList<HistoryItem>();
        String lower=question.toLowerCase(java.util.Locale.ROOT);
        boolean needsImage=lower.contains("ảnh")||lower.contains("hình")||lower.contains("image")||lower.contains("photo");
        var related=needsImage&&!latest.isEmpty()?attachments.findByMessage_IdIn(latest.stream().map(AiMessage::getId).toList()):List.<com.example.device_maintenance_backend.entity.AiAttachment>of();
        var newestImage=related.stream().max(java.util.Comparator.comparing(com.example.device_maintenance_backend.entity.AiAttachment::getId)).orElse(null);
        int characters = 0;
        for (var message : latest) {
            if (characters + message.getContent().length() > properties.historyCharacters()) break;
            ImageData media=null;
            if(newestImage!=null&&newestImage.getMessageId().equals(message.getId()))
                media=new ImageData(newestImage.getContentType(),newestImage.getImage().getContent());
            history.add(new HistoryItem(message.getSender(), message.getContent(),media));
            characters += message.getContent().length();
        }
        Collections.reverse(history);
        // Avoid starting a shortened history with an answer whose user question was dropped.
        while (!history.isEmpty() && history.getFirst().sender() == AiMessage.Sender.ASSISTANT) history.removeFirst();
        return List.copyOf(history);
    }

    private ResponseStatusException conflict(String reason) {
        return new ResponseStatusException(HttpStatus.CONFLICT, reason);
    }
}
