package com.example.device_maintenance_backend.service;

import com.example.device_maintenance_backend.dto.request.MaintenanceCommentRequestDTO;
import com.example.device_maintenance_backend.dto.response.MaintenanceCommentResponseDTO;
import com.example.device_maintenance_backend.entity.*;
import com.example.device_maintenance_backend.repository.*;
import com.example.device_maintenance_backend.security.MaintenanceActor;
import org.springframework.data.domain.*;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.time.Clock;
import java.util.Objects;

@Service @Transactional(readOnly=true)
public class MaintenanceCommentService {
    private final MaintenanceCommentRepository comments;
    private final MaintenanceRequestService requests;
    private final MaintenanceStatusHistoryRepository history;
    private final NotificationPublisher notifications;
    private final Clock clock;
    public MaintenanceCommentService(MaintenanceCommentRepository comments,MaintenanceRequestService requests,
            MaintenanceStatusHistoryRepository history,NotificationPublisher notifications,Clock maintenanceScheduleClock) {
        this.comments=comments; this.requests=requests; this.history=history; this.notifications=notifications; this.clock=maintenanceScheduleClock;
    }

    public Page<MaintenanceCommentResponseDTO> list(long requestId,int page,int size,MaintenanceActor actor) {
        participant(requests.readable(requestId,actor),actor);
        if (page<0 || size<1 || size>100) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Invalid pagination parameters");
        return comments.findByRequestIdAndDeletedAtIsNull(requestId,
                PageRequest.of(page,size,Sort.by(Sort.Order.asc("createdAt"),Sort.Order.asc("id"))))
                .map(MaintenanceCommentResponseDTO::from);
    }
    @Transactional
    public MaintenanceCommentResponseDTO create(long requestId,MaintenanceCommentRequestDTO input,MaintenanceActor actor) {
        var request=requests.locked(requestId,actor);
        participant(request,actor);
        var comment=comments.saveAndFlush(new MaintenanceComment(request,actor.userId(),input.content().strip(),clock.instant()));
        audit(request,actor,NotificationEventType.COMMENT_CREATED);
        return MaintenanceCommentResponseDTO.from(comment);
    }
    @Transactional
    public MaintenanceCommentResponseDTO update(long id,MaintenanceCommentRequestDTO input,MaintenanceActor actor) {
        var request=lockedRequest(id,actor);
        var comment=comments.findLiveForUpdate(id).orElseThrow(this::missing);
        if (!Objects.equals(comment.getUserId(),actor.userId())) throw new AccessDeniedException("Only the author can edit this comment");
        String content=input.content().strip();
        if (Objects.equals(content,comment.getContent())) return MaintenanceCommentResponseDTO.from(comment);
        comment.update(content,clock.instant());
        comments.saveAndFlush(comment);
        audit(request,actor,NotificationEventType.COMMENT_UPDATED);
        return MaintenanceCommentResponseDTO.from(comment);
    }
    @Transactional
    public void delete(long id,MaintenanceActor actor) {
        var request=lockedRequest(id,actor);
        var comment=comments.findLiveForUpdate(id).orElseThrow(this::missing);
        if (actor.role()!=MaintenanceActor.Role.ADMIN && !Objects.equals(comment.getUserId(),actor.userId())) {
            throw new AccessDeniedException("Only the author or admin can delete this comment");
        }
        comment.softDelete(clock.instant());
        comments.saveAndFlush(comment);
        audit(request,actor,NotificationEventType.COMMENT_DELETED);
    }
    private MaintenanceRequest lockedRequest(long id,MaintenanceActor actor) {
        if (id<=0) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Invalid comment id");
        long requestId=comments.findLiveRequestId(id).orElseThrow(this::missing);
        // Lock the request before the comment, in the same order as reassignment and other mutations.
        var request=requests.locked(requestId,actor);
        participant(request,actor);
        return request;
    }
    private void participant(MaintenanceRequest request,MaintenanceActor actor) {
        // Candidate technicians can browse an unassigned task, but its conversation is private to participants.
        boolean allowed=switch(actor.role()) {
            case ADMIN -> true;
            case USER -> Objects.equals(request.getResidentId(),actor.userId());
            case TECHNICIAN -> Objects.equals(request.getTechnicianId(),actor.userId());
        };
        if (!allowed) throw new AccessDeniedException("Only request participants can access comments");
    }
    private void audit(MaintenanceRequest request,MaintenanceActor actor,NotificationEventType event) {
        request.touch();
        String note=switch(event) {
            case COMMENT_CREATED -> "Conversation comment added";
            case COMMENT_UPDATED -> "Conversation comment updated";
            case COMMENT_DELETED -> "Conversation comment deleted";
            default -> throw new IllegalArgumentException("Not a comment event");
        };
        history.save(new MaintenanceStatusHistory(request,actor.userId(),request.getStatus(),request.getTechnicianId(),note));
        notifications.commentChanged(request,event,actor.userId());
    }
    private ResponseStatusException missing() { return new ResponseStatusException(HttpStatus.NOT_FOUND,"Comment not found"); }
}
