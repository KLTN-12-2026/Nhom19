package com.example.device_maintenance_backend.service;

import com.example.device_maintenance_backend.dto.request.*;
import com.example.device_maintenance_backend.dto.response.*;
import com.example.device_maintenance_backend.entity.*;
import com.example.device_maintenance_backend.entity.MaintenanceRequest.*;
import com.example.device_maintenance_backend.repository.*;
import com.example.device_maintenance_backend.security.MaintenanceActor;
import com.example.device_maintenance_backend.security.MaintenanceActor.Role;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.util.*;

@Service
@Transactional(readOnly = true)
public class MaintenanceRequestService {
    private final AuditLogService auditLog;
    public enum Action { SELF_RESOLVE, ESCALATE, ACCEPT, CONFIRM, REOPEN, CANCEL }
    private final MaintenanceRequestRepository requests;
    private final MaintenanceStatusHistoryRepository history;
    private final UserRepository users;
    private final DeviceService devices;
    private final NotificationPublisher notifications;
    private final TechnicianWorkloadService workload;
    private final AutomaticMaintenanceService automaticMaintenance;

    public MaintenanceRequestService(MaintenanceRequestRepository requests, MaintenanceStatusHistoryRepository history,
                                     UserRepository users, DeviceService devices,
                                     NotificationPublisher notifications,TechnicianWorkloadService workload,AutomaticMaintenanceService automaticMaintenance,AuditLogService auditLog) {
        this.auditLog=auditLog;
        this.requests=requests;
        this.history=history;
        this.users=users;
        this.devices=devices;
        this.notifications=notifications;
        this.workload=workload;this.automaticMaintenance=automaticMaintenance;
    }

    @Transactional
    public MaintenanceRequestResponseDTO create(CreateMaintenanceRequestDTO input, MaintenanceActor actor) {
        requireRole(actor,Role.USER);
        Device device=devices.requireDeviceForUpdate(input.equipmentId());
        devices.checkOwnership(device,actor);
        automaticMaintenance.requireRepairAllowed(actor.userId());
        if (device.getStatus()==DeviceStatus.RETIRED) conflict("Retired equipment cannot receive new requests");
        var request=new MaintenanceRequest(device,actor.userId(),input.title(),input.description());
        var before=Map.<String,String>of();
        return saveEvent(request,actor,null,null,"Request created",NotificationEventType.REQUEST_CREATED,before);
    }

    public MaintenanceRequestResponseDTO detail(long id, MaintenanceActor actor) {
        return response(readable(id,actor));
    }

    public MaintenanceRequest readable(long id, MaintenanceActor actor) {
        validateId(id);
        var request=requests.findById(id).orElseThrow(() -> missing());
        checkRead(request,actor);
        return request;
    }

    public MaintenanceRequest locked(long id, MaintenanceActor actor) {
        validateId(id);
        var request=requests.findForUpdate(id).orElseThrow(() -> missing());
        checkRead(request,actor);
        return request;
    }

    public void checkRead(MaintenanceRequest request, MaintenanceActor actor) {
        boolean visible=switch(actor.role()) {
            case ADMIN -> true;
            case USER -> request.getRequestType()==RequestType.PREVENTIVE
                    ? request.getDevice().getOwner()!=null && Objects.equals(request.getDevice().getOwner().getUserId(),actor.userId())
                    : Objects.equals(request.getRequesterId(),actor.userId());
            case TECHNICIAN -> Objects.equals(request.getTechnicianId(),actor.userId())
                    || (request.getTechnicianId()==null && request.getStatus()==Status.PENDING);
        };
        if (!visible) throw new AccessDeniedException("Forbidden");
    }

    public Page<MaintenanceRequestResponseDTO> list(MaintenanceActor actor, boolean mine, String search,
            Status status, Long equipmentId, RequestType requestType, int page, int size) {
        return list(actor,mine,search,status,equipmentId,requestType,page,size,null);
    }

    public Page<MaintenanceRequestResponseDTO> list(MaintenanceActor actor, boolean mine, String search,
            Status status, Long equipmentId, RequestType requestType, int page, int size,String equipmentName) {
        if (mine) requireRole(actor,Role.USER,Role.TECHNICIAN);
        validatePage(page,size);
        if ((equipmentId!=null && equipmentId<=0) || (search!=null && search.length()>254)
                || (equipmentName!=null && equipmentName.length()>200)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Invalid search parameters");
        }
        Specification<MaintenanceRequest> filter=(root,query,cb) -> {
            var predicates=new ArrayList<Predicate>();
            if (actor.role()==Role.USER) predicates.add(cb.or(
                    cb.and(cb.equal(root.get("requestType"),RequestType.CORRECTIVE),cb.equal(root.get("requesterId"),actor.userId())),
                    cb.and(cb.equal(root.get("requestType"),RequestType.PREVENTIVE),cb.equal(root.get("device").get("owner").get("userId"),actor.userId()))));
            if (actor.role()==Role.TECHNICIAN) {
                Predicate assigned=cb.equal(root.get("technicianId"),actor.userId());
                predicates.add(mine ? assigned : cb.or(assigned,cb.and(cb.isNull(root.get("technicianId")),
                        cb.equal(root.get("status"),Status.PENDING))));
            }
            if (status!=null) predicates.add(cb.equal(root.get("status"),status));
            if (equipmentId!=null) predicates.add(cb.equal(root.get("device").get("id"),equipmentId));
            if(equipmentName!=null && !equipmentName.isBlank()) {
                String term="%"+equipmentName.strip().toLowerCase(Locale.ROOT).replace("\\","\\\\")
                        .replace("%","\\%").replace("_","\\_")+"%";
                predicates.add(cb.like(cb.lower(root.get("device").get("name")),term,'\\'));
            }
            if (requestType!=null) predicates.add(cb.equal(root.get("requestType"),requestType));
            if (search!=null && !search.isBlank()) {
                String term="%"+search.strip().toLowerCase(Locale.ROOT).replace("\\","\\\\")
                        .replace("%","\\%").replace("_","\\_")+"%";
                predicates.add(cb.or(cb.like(cb.lower(root.get("title")),term,'\\'),
                        cb.like(cb.lower(root.get("description")),term,'\\')));
            }
            return cb.and(predicates.toArray(Predicate[]::new));
        };
        var result=requests.findAll(filter,PageRequest.of(page,size,Sort.by(Sort.Order.desc("createdAt"),Sort.Order.desc("id"))));
        var technicianIds=result.stream().flatMap(request->java.util.stream.Stream.of(request.getTechnicianId(),request.getRequesterId())).filter(Objects::nonNull).distinct().toList();
        var technicians=new HashMap<Long,User>();
        if(!technicianIds.isEmpty())users.findAllById(technicianIds).forEach(user->technicians.put(user.getUserId(),user));
        return result.map(request->MaintenanceRequestResponseDTO.from(request,technicians.get(request.getTechnicianId()),technicians.get(request.getRequesterId())));
    }

    @Transactional
    public MaintenanceRequestResponseDTO update(long id, UpdateMaintenanceRequestDTO input, MaintenanceActor actor) {
        requireRole(actor,Role.USER);
        var request=locked(id,actor);
        var before=auditLog.snapshot(request);
        requireState(request,Status.CREATED,Status.AI_DIAGNOSED,Status.PENDING);
        if (Objects.equals(request.getTitle(),input.title()) && Objects.equals(request.getDescription(),input.description())) {
            return response(request);
        }
        var old=request.getStatus();
        request.updateIssue(input.title(),input.description());
        return saveEvent(request,actor,old,request.getTechnicianId(),"Issue details updated",NotificationEventType.REQUEST_UPDATED,before);
    }

    @Transactional(isolation=org.springframework.transaction.annotation.Isolation.READ_COMMITTED)
    public MaintenanceRequestResponseDTO action(long id, Action action, String note, MaintenanceActor actor) {
        switch(action) {
            case SELF_RESOLVE,ESCALATE,REOPEN -> requireRole(actor,Role.USER);
            case ACCEPT -> requireRole(actor,Role.TECHNICIAN);
            case CONFIRM,CANCEL -> requireRole(actor,Role.ADMIN,Role.USER);
        }
        var request=locked(id,actor);
        var before=auditLog.snapshot(request);
        // Resident repair requests are closed or cancelled by their requester, never by dispatch.
        if(request.getRequesterId()!=null && (action==Action.CONFIRM || action==Action.CANCEL)) {
            requireRole(actor,Role.USER);
        }
        Status old=request.getStatus();
        Long oldTech=request.getTechnicianId();
        switch(action) {
            case SELF_RESOLVE -> {
                requireState(request,Status.CREATED,Status.AI_DIAGNOSED);
                request.selfResolve(note==null || note.isBlank() ? "Requester confirmed self-resolution" : note.strip());
            }
            case ESCALATE -> {
                automaticMaintenance.requireRepairAllowed(actor.userId());
                requireState(request,Status.CREATED,Status.AI_DIAGNOSED);
                request.transition(Status.PENDING);
            }
            case ACCEPT -> {
                requireState(request,Status.PENDING,Status.ASSIGNED,Status.REOPENED);
                if (oldTech!=null) requireAssigned(request,actor);
                else availableTechnician(actor.userId());
                var day=request.getWorkDate()==null || request.getWorkDate().isBefore(workload.today()) ? workload.today() : request.getWorkDate();
                if(oldTech==null)workload.requireSlot(actor.userId(),day,request.getId(),request.getScheduleId());
                else workload.requireAssignedSlot(actor.userId(),day,request.getId(),request.getScheduleId());
                request.scheduleWork(day);
                request.accept(actor.userId());
            }
            case CONFIRM -> {
                requireState(request,Status.RESOLVED);
                request.complete();
            }
            case REOPEN -> {
                requireState(request,Status.RESOLVED);
                request.reopen();
            }
            case CANCEL -> {
                if (actor.role()==Role.ADMIN) {
                    requireState(request,Status.CREATED,Status.AI_DIAGNOSING,Status.AI_DIAGNOSED,Status.PENDING,
                            Status.ASSIGNED,Status.ACCEPTED,Status.IN_PROGRESS,Status.ON_HOLD,Status.REOPENED);
                } else {
                    requireState(request,Status.CREATED,Status.AI_DIAGNOSING,Status.AI_DIAGNOSED,Status.PENDING,
                            Status.ASSIGNED,Status.ACCEPTED,Status.REOPENED);
                }
                request.transition(Status.CANCELLED);
            }
        }
        NotificationEventType event=switch(action) {
            case SELF_RESOLVE -> NotificationEventType.REQUEST_SELF_RESOLVED;
            case ESCALATE -> NotificationEventType.REQUEST_ESCALATED;
            case ACCEPT -> NotificationEventType.REQUEST_ACCEPTED;
            case CONFIRM -> NotificationEventType.REQUEST_COMPLETED;
            case REOPEN -> NotificationEventType.REQUEST_REOPENED;
            case CANCEL -> NotificationEventType.REQUEST_CANCELLED;
        };
        return saveEvent(request,actor,old,oldTech,message(action.name(),note),event,before);
    }

    @Transactional(isolation=org.springframework.transaction.annotation.Isolation.READ_COMMITTED)
    public MaintenanceRequestResponseDTO assign(long id, AssignMaintenanceRequestDTO input, boolean reassign, MaintenanceActor actor) {
        requireRole(actor,Role.ADMIN);
        var request=locked(id,actor);
        var before=auditLog.snapshot(request);
        Status old=request.getStatus();
        Long oldTech=request.getTechnicianId();
        if (reassign) {
            requireState(request,Status.ASSIGNED,Status.ACCEPTED,Status.IN_PROGRESS,Status.ON_HOLD,Status.REOPENED);
            if (oldTech==null) conflict("Request has no assigned technician");
            if (Objects.equals(oldTech,input.technicianId()) && Objects.equals(request.getWorkDate(),input.workDate()==null ? workload.today() : input.workDate())) {
                conflict("Technician is already assigned on this date");
            }
        } else {
            requireState(request,Status.PENDING,Status.REOPENED);
            if (oldTech!=null) conflict("Use reassign to replace the technician");
        }
        if (reassign && oldTech!=null) {
            // Reassignment notifies both technicians. Lock their user rows in a consistent order before FK inserts.
            for(Long technicianId:new TreeSet<>(List.of(oldTech,input.technicianId()))) users.findForUpdate(technicianId);
        }
        availableTechnician(input.technicianId());
        var day=input.workDate()==null ? workload.today() : input.workDate();
        workload.requireSlot(input.technicianId(),day,request.getId(),request.getScheduleId());
        request.assign(input.technicianId());
        request.scheduleWork(day);
        return saveEvent(request,actor,old,oldTech,message(reassign ? "Technician reassigned" : "Technician assigned",input.note()),
                reassign ? NotificationEventType.REQUEST_REASSIGNED : NotificationEventType.REQUEST_ASSIGNED,before);
    }

    @Transactional
    public MaintenanceRequestResponseDTO progress(long id, MaintenanceStatusRequestDTO input, MaintenanceActor actor) {
        requireRole(actor,Role.TECHNICIAN);
        var request=locked(id,actor);
        var before=auditLog.snapshot(request);
        requireAssigned(request,actor);
        Status old=request.getStatus();
        boolean allowed=(input.status()==Status.IN_PROGRESS && (old==Status.ACCEPTED || old==Status.ON_HOLD))
                || (input.status()==Status.ON_HOLD && old==Status.IN_PROGRESS);
        if (!allowed) conflict("Invalid progress transition");
        request.progress(input.status());
        return saveEvent(request,actor,old,request.getTechnicianId(),message("Progress updated",input.note()),
                input.status()==Status.IN_PROGRESS ? NotificationEventType.REQUEST_IN_PROGRESS : NotificationEventType.REQUEST_ON_HOLD,before);
    }

    @Transactional
    public MaintenanceRequestResponseDTO resolve(long id, ResolveMaintenanceRequestDTO input, MaintenanceActor actor) {
        requireRole(actor,Role.TECHNICIAN);
        var request=locked(id,actor);
        var before=auditLog.snapshot(request);
        requireAssigned(request,actor);
        requireState(request,Status.IN_PROGRESS,Status.ON_HOLD);
        Status old=request.getStatus();
        request.resolve(input.actualCause(),input.resolution());
        return saveEvent(request,actor,old,request.getTechnicianId(),message("Repair resolved",input.note()),NotificationEventType.REQUEST_RESOLVED,before);
    }

    public Page<MaintenanceTimelineResponseDTO> timeline(long id, MaintenanceActor actor, int page, int size) {
        validatePage(page,size);
        readable(id,actor);
        return history.findByRequestId(id,PageRequest.of(page,size,Sort.by(Sort.Order.asc("createdAt"),Sort.Order.asc("id"))))
                .map(MaintenanceTimelineResponseDTO::from);
    }

    public void checkAttachmentWrite(MaintenanceRequest request, MaintenanceActor actor) {
        requireRole(actor,Role.USER,Role.TECHNICIAN);
        checkRead(request,actor);
        if (actor.role()==Role.TECHNICIAN) requireAssigned(request,actor);
        requireOpen(request);
    }

    public void checkAttachmentDelete(MaintenanceRequest request, long uploadedBy, MaintenanceActor actor) {
        checkRead(request,actor);
        if (actor.role()==Role.ADMIN) return;
        if (uploadedBy!=actor.userId()) throw new AccessDeniedException("Forbidden");
        checkAttachmentWrite(request,actor);
    }

    private void availableTechnician(long id) {
        var technician=users.findForUpdate(id)
                .filter(user -> user.isActive() && user.getRole().getRoleId()==3L && user.isAvailable())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST,"Technician is unavailable"));
    }

    private MaintenanceRequestResponseDTO saveEvent(MaintenanceRequest request, MaintenanceActor actor,
            Status old, Long oldTech, String note,NotificationEventType event,Map<String,String> before) {
        requests.saveAndFlush(request);
        history.saveAndFlush(new MaintenanceStatusHistory(request,actor.userId(),old,oldTech,note));
        notifications.requestChanged(request,event,actor.userId(),oldTech);
        auditLog.record(request,before,auditAction(event),actor);
        return response(request);
    }

    private String auditAction(NotificationEventType event) {
        return switch(event){
            case REQUEST_CREATED -> "Tạo yêu cầu"; case REQUEST_UPDATED -> "Sửa nội dung yêu cầu";
            case REQUEST_ESCALATED -> "Gửi yêu cầu sửa chữa"; case REQUEST_ASSIGNED -> "Phân công kỹ thuật viên";
            case REQUEST_REASSIGNED -> "Đổi kỹ thuật viên"; case REQUEST_ACCEPTED -> "Tiếp nhận công việc";
            case REQUEST_IN_PROGRESS -> "Bắt đầu xử lý"; case REQUEST_ON_HOLD -> "Tạm dừng xử lý";
            case REQUEST_RESOLVED -> "Báo sửa xong"; case REQUEST_COMPLETED -> "Xác nhận hoàn tất";
            case REQUEST_REOPENED -> "Mở lại yêu cầu"; case REQUEST_CANCELLED -> "Hủy yêu cầu";
            case REQUEST_SELF_RESOLVED -> "Xác nhận tự xử lý"; default -> event.name();
        };
    }

    private MaintenanceRequestResponseDTO response(MaintenanceRequest request) {
        return MaintenanceRequestResponseDTO.from(request,request.getTechnicianId()==null ? null : users.findById(request.getTechnicianId()).orElse(null),request.getRequesterId()==null ? null : users.findById(request.getRequesterId()).orElse(null));
    }

    private void requireAssigned(MaintenanceRequest request, MaintenanceActor actor) {
        if (!Objects.equals(request.getTechnicianId(),actor.userId())) throw new AccessDeniedException("Forbidden");
    }
    private void requireRole(MaintenanceActor actor, Role... roles) {
        if (!Arrays.asList(roles).contains(actor.role())) throw new AccessDeniedException("Forbidden");
    }
    private void requireState(MaintenanceRequest request, Status... states) {
        if (!Arrays.asList(states).contains(request.getStatus())) conflict("Action is not allowed from "+request.getStatus());
    }
    private void requireOpen(MaintenanceRequest request) {
        if (EnumSet.of(Status.SELF_RESOLVED,Status.RESOLVED,Status.COMPLETED,Status.CANCELLED).contains(request.getStatus())) {
            conflict("Request is closed or awaiting confirmation");
        }
    }
    private void validateId(long id) {
        if (id<=0) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Invalid maintenance request id");
    }
    private void validatePage(int page,int size) {
        if (page<0 || size<1 || size>100) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Invalid pagination parameters");
    }
    private ResponseStatusException missing() { return new ResponseStatusException(HttpStatus.NOT_FOUND,"Maintenance request not found"); }
    private void conflict(String message) { throw new ResponseStatusException(HttpStatus.CONFLICT,message); }
    private String message(String event,String note) { return event+(note==null || note.isBlank() ? "" : ": "+note.strip()); }
}
