package com.example.device_maintenance_backend.service;

import com.example.device_maintenance_backend.dto.request.MaintenanceFeedbackRequestDTO;
import com.example.device_maintenance_backend.dto.request.CompleteRepairRequestDTO;
import com.example.device_maintenance_backend.dto.response.MaintenanceRequestResponseDTO;
import com.example.device_maintenance_backend.dto.response.MaintenanceFeedbackResponseDTO;
import com.example.device_maintenance_backend.entity.*;
import com.example.device_maintenance_backend.repository.*;
import com.example.device_maintenance_backend.security.MaintenanceActor;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.time.Clock;
import java.util.Objects;

@Service @Transactional(readOnly=true)
public class MaintenanceFeedbackService {
    private final AuditLogService auditLog;
    private final MaintenanceFeedbackRepository feedbacks;
    private final MaintenanceRequestService requests;
    private final UserRepository users;
    private final MaintenanceStatusHistoryRepository history;
    private final NotificationPublisher notifications;
    private final Clock clock;
    public MaintenanceFeedbackService(MaintenanceFeedbackRepository feedbacks,MaintenanceRequestService requests,
            UserRepository users,MaintenanceStatusHistoryRepository history,NotificationPublisher notifications,Clock maintenanceScheduleClock,AuditLogService auditLog) {
        this.auditLog=auditLog;
        this.feedbacks=feedbacks; this.requests=requests; this.users=users; this.history=history;
        this.notifications=notifications; this.clock=maintenanceScheduleClock;
    }

    public MaintenanceFeedbackResponseDTO get(long id,MaintenanceActor actor) {
        requests.readable(id,actor);
        return MaintenanceFeedbackResponseDTO.from(feedbacks.findByRequestId(id).orElseThrow(this::missing));
    }

    @Transactional
    public MaintenanceRequestResponseDTO complete(long id,CompleteRepairRequestDTO input,MaintenanceActor actor) {
        if(actor.role()!=MaintenanceActor.Role.USER) throw new AccessDeniedException("Only the resident can complete and review repairs");
        var request=requests.locked(id,actor);
        if(!Objects.equals(request.getResidentId(),actor.userId())) throw new AccessDeniedException("Forbidden");
        if(request.getTechnicianId()==null) throw conflict("Feedback requires an assigned technician");
        requests.action(id,MaintenanceRequestService.Action.CONFIRM,null,actor);
        var feedback=feedbacks.findByRequestId(id).orElse(null);
        boolean creating=feedback==null;
        var before=auditLog.snapshot(request);
        if(feedback!=null)before.putAll(auditValues(feedback));
        if(creating)feedback=new MaintenanceFeedback(request,actor.userId(),input.rating(),clean(input.comment()),clock.instant());
        else {
            if(!Objects.equals(feedback.getUserId(),actor.userId())) throw new AccessDeniedException("Only the feedback author can edit it");
            feedback.update(input.rating(),clean(input.comment()),clock.instant());
        }
        feedback.rateCriteria(input.quality(),input.timeliness(),input.attitude(),input.expertise());
        feedbacks.saveAndFlush(feedback);
        auditLog.record(request,before,"Ghi nhận đánh giá",actor,auditValues(feedback));
        audit(request,actor,creating ? NotificationEventType.FEEDBACK_CREATED : NotificationEventType.FEEDBACK_UPDATED);
        return requests.detail(id,actor);
    }

    @Transactional
    public MaintenanceFeedbackResponseDTO create(long id,MaintenanceFeedbackRequestDTO input,MaintenanceActor actor) {
        var request=editable(id,actor);
        if (feedbacks.findByRequestId(id).isPresent()) throw conflict("This request already has feedback");
        var before=auditLog.snapshot(request);
        var feedback=new MaintenanceFeedback(request,actor.userId(),input.effectiveRating(),clean(input.comment()),clock.instant());
        applyCriteria(feedback,input);
        feedbacks.saveAndFlush(feedback);
        auditLog.record(request,before,"Ghi nhận đánh giá",actor,auditValues(feedback));
        audit(request,actor,NotificationEventType.FEEDBACK_CREATED);
        return MaintenanceFeedbackResponseDTO.from(feedback);
    }

    @Transactional
    public MaintenanceFeedbackResponseDTO update(long id,MaintenanceFeedbackRequestDTO input,MaintenanceActor actor) {
        var request=editable(id,actor);
        var feedback=feedbacks.findByRequestId(id).orElseThrow(this::missing);
        var before=auditLog.snapshot(request);
        before.putAll(auditValues(feedback));
        if (!Objects.equals(feedback.getUserId(),actor.userId())) throw new AccessDeniedException("Only the feedback author can edit it");
        String comment=clean(input.comment());
        if (feedback.getRating()==input.effectiveRating() && Objects.equals(feedback.getComment(),comment)
                && Objects.equals(feedback.getCriteria(),input.criteria()==null ? null : input.criteria().values())
                && Objects.equals(feedback.getTechnicianId(),request.getTechnicianId())) return MaintenanceFeedbackResponseDTO.from(feedback);
        feedback.update(input.effectiveRating(),comment,clock.instant());
        applyCriteria(feedback,input);
        feedbacks.saveAndFlush(feedback);
        auditLog.record(request,before,"Ghi nhận đánh giá",actor,auditValues(feedback));
        audit(request,actor,NotificationEventType.FEEDBACK_UPDATED);
        return MaintenanceFeedbackResponseDTO.from(feedback);
    }

    public Page<MaintenanceFeedbackResponseDTO> list(long technicianId,Integer rating,int page,int size,MaintenanceActor actor) {
        if (actor.role()!=MaintenanceActor.Role.ADMIN && (actor.role()!=MaintenanceActor.Role.TECHNICIAN || actor.userId()!=technicianId)) {
            throw new AccessDeniedException("Forbidden");
        }
        if (technicianId<=0 || page<0 || size<1 || size>100 || (rating!=null && (rating<1 || rating>5))) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Invalid technician, rating or pagination parameters");
        }
        users.findById(technicianId).filter(u -> !u.isDeleted() && u.getRole().getRoleId()==3L)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,"Technician not found"));
        Specification<MaintenanceFeedback> filter=(root,query,cb) -> rating==null
                ? cb.equal(root.get("technicianId"),technicianId)
                : cb.and(cb.equal(root.get("technicianId"),technicianId),cb.equal(root.get("rating"),rating));
        return feedbacks.findAll(filter,PageRequest.of(page,size,Sort.by(Sort.Order.desc("createdAt"),Sort.Order.desc("id"))))
                .map(MaintenanceFeedbackResponseDTO::from);
    }

    private MaintenanceRequest editable(long id,MaintenanceActor actor) {
        if (actor.role()!=MaintenanceActor.Role.USER) throw new AccessDeniedException("Only the requester can submit feedback");
        // Shared root lock serializes create/edit with reopen, completion and reassignment.
        var request=requests.locked(id,actor);
        if (!Objects.equals(request.getResidentId(),actor.userId())) throw new AccessDeniedException("Forbidden");
        if (request.getStatus()!=MaintenanceRequest.Status.COMPLETED || request.getTechnicianId()==null) {
            throw conflict("Feedback requires a completed request with an assigned technician");
        }
        return request;
    }
    private void audit(MaintenanceRequest request,MaintenanceActor actor,NotificationEventType event) {
        request.touch();
        history.save(new MaintenanceStatusHistory(request,actor.userId(),request.getStatus(),request.getTechnicianId(),
                event==NotificationEventType.FEEDBACK_CREATED ? "Repair feedback submitted" : "Repair feedback updated"));
        notifications.feedbackChanged(request,event,actor.userId());
    }
    private java.util.Map<String,String> auditValues(MaintenanceFeedback feedback) {
        var criteria=feedback.getCriteria();
        return AuditLogService.values("Điểm đánh giá",feedback.getRating(),"Nhận xét",feedback.getComment(),
                "Chất lượng",criteria==null?null:criteria.get("quality"),"Thời gian xử lý",criteria==null?null:criteria.get("timeliness"),
                "Thái độ",criteria==null?null:criteria.get("attitude"),"Chuyên môn",criteria==null?null:criteria.get("expertise"));
    }
    private void applyCriteria(MaintenanceFeedback feedback,MaintenanceFeedbackRequestDTO input) {
        if(input.criteria()!=null) {
            var c=input.criteria();
            feedback.rateCriteria(c.quality(),c.timeliness(),c.attitude(),c.expertise());
        }
    }
    private String clean(String value) { return value==null || value.isBlank() ? null : value.strip(); }
    private ResponseStatusException conflict(String message) { return new ResponseStatusException(HttpStatus.CONFLICT,message); }
    private ResponseStatusException missing() { return new ResponseStatusException(HttpStatus.NOT_FOUND,"Feedback not found"); }
}
