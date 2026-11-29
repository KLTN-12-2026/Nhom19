package com.example.device_maintenance_backend.service;

import com.example.device_maintenance_backend.dto.request.*;
import com.example.device_maintenance_backend.dto.response.*;
import com.example.device_maintenance_backend.entity.*;
import com.example.device_maintenance_backend.entity.MaintenanceSchedule.Status;
import com.example.device_maintenance_backend.repository.*;
import com.example.device_maintenance_backend.security.MaintenanceActor;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.time.*;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly=true)
public class MaintenanceScheduleService {
    private static final int MAX_CALENDAR_EVENTS=5000;
    private static final Set<MaintenanceRequest.Status> FINISHED=EnumSet.of(MaintenanceRequest.Status.COMPLETED,
            MaintenanceRequest.Status.CANCELLED,MaintenanceRequest.Status.SELF_RESOLVED);
    private final MaintenanceScheduleRepository schedules;
    private final MaintenanceRequestRepository requests;
    private final MaintenanceStatusHistoryRepository history;
    private final ChecklistTemplateRepository templates;
    private final ChecklistTemplateItemRepository templateItems;
    private final MaintenanceChecklistItemRepository checklist;
    private final UserRepository users;
    private final DeviceService devices;
    private final Clock clock;
    private final NotificationPublisher notifications;
    private final TechnicianWorkloadService workload;

    public MaintenanceScheduleService(MaintenanceScheduleRepository schedules,MaintenanceRequestRepository requests,
            MaintenanceStatusHistoryRepository history,ChecklistTemplateRepository templates,
            ChecklistTemplateItemRepository templateItems,MaintenanceChecklistItemRepository checklist,
            UserRepository users,DeviceService devices,Clock maintenanceScheduleClock,NotificationPublisher notifications,TechnicianWorkloadService workload) {
        this.schedules=schedules; this.requests=requests; this.history=history; this.templates=templates;
        this.templateItems=templateItems; this.checklist=checklist; this.users=users; this.devices=devices; this.clock=maintenanceScheduleClock;
        this.notifications=notifications;
        this.workload=workload;
    }

    private MaintenanceRequestResponseDTO requestResponse(MaintenanceRequest request) {
        return MaintenanceRequestResponseDTO.from(request,request.getTechnicianId()==null ? null : users.findById(request.getTechnicianId()).orElse(null),null);
    }

    public Page<MaintenanceScheduleResponseDTO> list(Status status,Long equipmentId,int page,int size) {
        validatePage(page,size); validateEquipmentFilter(equipmentId);
        Specification<MaintenanceSchedule> filter=(root,query,cb) -> {
            var parts=new ArrayList<Predicate>();
            if (status!=null) parts.add(cb.equal(root.get("status"),status));
            if (equipmentId!=null) parts.add(cb.equal(root.get("device").get("id"),equipmentId));
            return cb.and(parts.toArray(Predicate[]::new));
        };
        return schedules.findAll(filter,pageable(page,size)).map(MaintenanceScheduleResponseDTO::from);
    }

    public MaintenanceScheduleResponseDTO detail(long id) {
        validateId(id);
        return MaintenanceScheduleResponseDTO.from(schedules.findById(id).orElseThrow(this::missing));
    }

    @Transactional(isolation=org.springframework.transaction.annotation.Isolation.READ_COMMITTED)
    public MaintenanceScheduleResponseDTO create(MaintenanceScheduleRequestDTO input,MaintenanceActor actor) {
        admin(actor);
        Device device=devices.requireDeviceForUpdate(input.equipmentId());
        usable(device);
        var schedule=new MaintenanceSchedule(device,actor.userId());
        configure(schedule,input);
        return MaintenanceScheduleResponseDTO.from(schedules.saveAndFlush(schedule));
    }

    @Transactional(isolation=org.springframework.transaction.annotation.Isolation.READ_COMMITTED)
    public MaintenanceScheduleResponseDTO update(long id,MaintenanceScheduleRequestDTO input,MaintenanceActor actor) {
        admin(actor);
        var schedule=locked(id);
        if (schedule.getStatus()==Status.INACTIVE) conflict("Stopped schedules cannot be edited");
        if (!schedule.getDevice().getId().equals(input.equipmentId())) conflict("Create a new schedule to change equipment");
        usable(devices.requireDeviceForUpdate(input.equipmentId()));
        if (!input.nextDueAt().equals(schedule.getNextDueAt())
                && requests.findByScheduleIdAndScheduledFor(id,input.nextDueAt()).isPresent()) {
            conflict("This occurrence already has a maintenance request");
        }
        configure(schedule,input);
        return MaintenanceScheduleResponseDTO.from(schedules.saveAndFlush(schedule));
    }

    @Transactional(isolation=org.springframework.transaction.annotation.Isolation.READ_COMMITTED)
    public MaintenanceScheduleResponseDTO status(long id,Status status,MaintenanceActor actor) {
        admin(actor);
        if (status==Status.INACTIVE) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Use DELETE to stop a schedule");
        var schedule=locked(id);
        if (schedule.getStatus()==Status.INACTIVE) conflict("Stopped schedules cannot be reactivated");
        if (status==Status.ACTIVE) {
            usable(devices.requireDeviceForUpdate(schedule.getDevice().getId()));
            if(schedule.getPreferredTechnicianId()!=null)workload.requirePlannedSlot(schedule.getPreferredTechnicianId(),
                    schedule.getNextDueAt().atZone(TechnicianWorkloadService.ZONE).toLocalDate(),schedule.getId());
        }
        schedule.setStatus(status);
        return MaintenanceScheduleResponseDTO.from(schedules.saveAndFlush(schedule));
    }

    @Transactional
    public void deactivate(long id,MaintenanceActor actor) {
        admin(actor);
        var schedule=locked(id);
        schedule.setStatus(Status.INACTIVE);
        schedules.saveAndFlush(schedule);
    }

    public record Generation(MaintenanceRequestResponseDTO request,boolean created) { }

    @Transactional(isolation=org.springframework.transaction.annotation.Isolation.READ_COMMITTED)
    public Generation generate(long id,GenerateScheduleRequestDTO input,MaintenanceActor actor) {
        admin(actor);
        var schedule=locked(id);
        Instant occurrence=input==null ? schedule.getNextDueAt() : input.scheduledFor();
        return generateLocked(schedule,occurrence,actor.userId(),input==null);
    }

    @Transactional(isolation=org.springframework.transaction.annotation.Isolation.READ_COMMITTED)
    public boolean generateDue(long id,Instant cutoff) {
        var schedule=locked(id);
        if (schedule.getStatus()!=Status.ACTIVE || schedule.getNextDueAt().isAfter(cutoff)) return false;
        return generateLocked(schedule,schedule.getNextDueAt(),null,true).created();
    }

    private Generation generateLocked(MaintenanceSchedule schedule,Instant occurrence,Long changedBy,boolean dueOnly) {
        var existing=requests.findByScheduleIdAndScheduledFor(schedule.getId(),occurrence);
        if (existing.isPresent()) {
            // Recover a legacy/reset pointer without recreating the occurrence or its checklist.
            if (schedule.getStatus()==Status.ACTIVE && occurrence.equals(schedule.getNextDueAt())) advance(schedule);
            return new Generation(requestResponse(existing.get()),false);
        }
        if (schedule.getStatus()!=Status.ACTIVE) conflict("Schedule is not active");
        if (!occurrence.equals(schedule.getNextDueAt())) conflict("scheduledFor must match the next due occurrence");
        if (dueOnly && occurrence.isAfter(clock.instant())) conflict("Schedule is not due yet; supply scheduledFor to generate it early");
        usable(devices.requireDeviceForUpdate(schedule.getDevice().getId()));
        if (schedule.getTemplate()!=null) template(schedule.getTemplate().getId(),schedule.getDevice());
        var workDay=occurrence.atZone(TechnicianWorkloadService.ZONE).toLocalDate();
        if(workDay.isBefore(workload.today()))workDay=workload.today();
        Long technicianId=eligiblePreferred(schedule.getPreferredTechnicianId());
        if(technicianId!=null) {
            try {workload.requireSlot(technicianId,workDay,null,schedule.getId());}
            catch(ResponseStatusException failure){if(failure.getStatusCode().value()!=409)throw failure;technicianId=null;}
        }
        var generated=MaintenanceRequest.preventive(schedule,technicianId);
        generated.scheduleWork(workDay);
        var request=requests.saveAndFlush(generated);
        history.saveAndFlush(new MaintenanceStatusHistory(request,changedBy,null,null,
                "Preventive request generated from schedule #"+schedule.getId()));
        if (schedule.getTemplate()!=null) {
            var copies=templateItems.findForSnapshot(schedule.getTemplate().getId()).stream()
                    .map(item -> new MaintenanceChecklistItem(request,item)).toList();
            checklist.saveAllAndFlush(copies);
        }
        advance(schedule);
        notifications.requestChanged(request,NotificationEventType.PREVENTIVE_REQUEST_CREATED,changedBy,null);
        return new Generation(requestResponse(request),true);
    }

    private void advance(MaintenanceSchedule schedule) {
        try {
            Instant next=ScheduleRecurrence.at(schedule.getAnchorDueAt(),Math.addExact(schedule.getOccurrenceIndex(),1),
                    schedule.getIntervalValue(),schedule.getIntervalUnit());
            schedule.advance(next);
            schedules.saveAndFlush(schedule);
        } catch(DateTimeException|ArithmeticException exception) {
            conflict("Next occurrence is outside the supported date range");
        }
    }

    public List<MaintenanceCalendarEventDTO> calendar(Instant from,Instant to,Long equipmentId) {
        validateEquipmentFilter(equipmentId);
        if (from==null || to==null || !supportedDate(from) || !supportedDate(to) || !from.isBefore(to)
                || Duration.between(from,to).compareTo(Duration.ofDays(366))>0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Calendar range must be positive and at most 366 days");
        }
        Specification<MaintenanceSchedule> filter=(root,query,cb) -> cb.and(
                cb.equal(root.get("status"),Status.ACTIVE),cb.isNull(root.get("device").get("deletedAt")),
                cb.notEqual(root.get("device").get("status"),DeviceStatus.RETIRED),cb.lessThan(root.get("nextDueAt"),to),
                equipmentId==null ? cb.conjunction() : cb.equal(root.get("device").get("id"),equipmentId));
        var plans=schedules.findAll(filter,PageRequest.of(0,1001)).getContent();
        if (plans.size()>1000) calendarLimit();
        var events=new HashMap<String,MaintenanceCalendarEventDTO>();
        for(var schedule:plans) {
            try {
                long index=ScheduleRecurrence.firstIndexAtOrAfter(schedule.getAnchorDueAt(),schedule.getOccurrenceIndex(),
                        schedule.getIntervalValue(),schedule.getIntervalUnit(),from);
                while (true) {
                    Instant due=ScheduleRecurrence.at(schedule.getAnchorDueAt(),index++,schedule.getIntervalValue(),schedule.getIntervalUnit());
                    if (!due.isBefore(to)) break;
                    var d=schedule.getDevice();
                    events.put(schedule.getId()+"/"+due,new MaintenanceCalendarEventDTO(schedule.getId(),d.getId(),d.getCode(),d.getName(),
                            schedule.getName(),due,null,null,schedule.getPreferredTechnicianId()));
                    if (events.size()>MAX_CALENDAR_EVENTS) calendarLimit();
                }
            } catch(DateTimeException|ArithmeticException ignored) {
                // A recurrence beyond year 9999 has no event inside a valid database date window.
            }
        }
        Specification<MaintenanceRequest> generatedFilter=(root,query,cb) -> cb.and(
                cb.isNotNull(root.get("scheduleId")),cb.greaterThanOrEqualTo(root.get("scheduledFor"),from),
                cb.lessThan(root.get("scheduledFor"),to),equipmentId==null ? cb.conjunction() : cb.equal(root.get("device").get("id"),equipmentId));
        var generated=requests.findAll(generatedFilter,PageRequest.of(0,MAX_CALENDAR_EVENTS+1)).getContent();
        if (generated.size()>MAX_CALENDAR_EVENTS) calendarLimit();
        for(var r:generated) {
            var d=r.getDevice();
            events.put(r.getScheduleId()+"/"+r.getScheduledFor(),new MaintenanceCalendarEventDTO(r.getScheduleId(),d.getId(),d.getCode(),d.getName(),
                    r.getTitle(),r.getScheduledFor(),r.getId(),r.getStatus(),r.getTechnicianId()));
        }
        if (events.size()>MAX_CALENDAR_EVENTS) calendarLimit();
        return events.values().stream().sorted(Comparator.comparing(MaintenanceCalendarEventDTO::scheduledFor)
                .thenComparing(MaintenanceCalendarEventDTO::scheduleId)).toList();
    }

    public Page<MaintenanceScheduleDueResponseDTO> upcoming(int days,Long equipmentId,int page,int size) {
        if (days<1 || days>365) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"days must be between 1 and 365");
        Instant from=clock.instant();
        return dueView(from,from.plus(days,ChronoUnit.DAYS),false,equipmentId,page,size);
    }

    public Page<MaintenanceScheduleDueResponseDTO> overdue(Long equipmentId,int page,int size) {
        return dueView(null,clock.instant(),true,equipmentId,page,size);
    }

    private Page<MaintenanceScheduleDueResponseDTO> dueView(Instant from,Instant to,boolean overdue,Long equipmentId,int page,int size) {
        validatePage(page,size); validateEquipmentFilter(equipmentId);
        Specification<MaintenanceSchedule> filter=(root,query,cb) -> {
            var open=query.subquery(Long.class);
            var r=open.from(MaintenanceRequest.class);
            var openParts=new ArrayList<Predicate>();
            openParts.add(cb.equal(r.get("scheduleId"),root.get("id")));
            openParts.add(cb.not(r.get("status").in(FINISHED)));
            openParts.add(cb.lessThan(r.get("scheduledFor"),to));
            if (!overdue) openParts.add(cb.greaterThanOrEqualTo(r.get("scheduledFor"),from));
            open.select(r.get("id")).where(openParts.toArray(Predicate[]::new));
            var planned=new ArrayList<Predicate>();
            planned.add(cb.equal(root.get("status"),Status.ACTIVE));
            planned.add(cb.isNull(root.get("device").get("deletedAt")));
            planned.add(cb.notEqual(root.get("device").get("status"),DeviceStatus.RETIRED));
            planned.add(cb.lessThan(root.get("nextDueAt"),to));
            if (!overdue) planned.add(cb.greaterThanOrEqualTo(root.get("nextDueAt"),from));
            return cb.and(cb.or(cb.and(planned.toArray(Predicate[]::new)),cb.exists(open)),
                    equipmentId==null ? cb.conjunction() : cb.equal(root.get("device").get("id"),equipmentId));
        };
        var result=schedules.findAll(filter,pageable(page,size));
        if (result.isEmpty()) return result.map(s -> new MaintenanceScheduleDueResponseDTO(MaintenanceScheduleResponseDTO.from(s),s.getNextDueAt(),false));
        var ids=result.getContent().stream().map(MaintenanceSchedule::getId).toList();
        var open=overdue ? requests.earliestOpenBefore(ids,FINISHED,to) : requests.earliestOpenBetween(ids,FINISHED,from,to);
        var dueDates=open.stream().collect(Collectors.toMap(MaintenanceRequestRepository.DueOccurrence::getScheduleId,
                MaintenanceRequestRepository.DueOccurrence::getDueAt));
        return result.map(s -> {
            Instant due=dueDates.get(s.getId());
            boolean planned=s.getStatus()==Status.ACTIVE && !s.getDevice().isDeleted() && s.getDevice().getStatus()!=DeviceStatus.RETIRED
                    && s.getNextDueAt().isBefore(to) && (overdue || !s.getNextDueAt().isBefore(from));
            if (planned && (due==null || s.getNextDueAt().isBefore(due))) due=s.getNextDueAt();
            return new MaintenanceScheduleDueResponseDTO(MaintenanceScheduleResponseDTO.from(s),due,dueDates.containsKey(s.getId()));
        });
    }

    private void configure(MaintenanceSchedule schedule,MaintenanceScheduleRequestDTO input) {
        try {
            ScheduleRecurrence.at(input.nextDueAt(),0,input.intervalValue(),input.intervalUnit());
            ScheduleRecurrence.at(input.nextDueAt(),1,input.intervalValue(),input.intervalUnit());
        } catch(DateTimeException|ArithmeticException exception) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Recurrence is outside the supported date range");
        }
        ChecklistTemplate template=input.templateId()==null ? null : template(input.templateId(),schedule.getDevice());
        if (input.preferredTechnicianId()!=null) users.findById(input.preferredTechnicianId())
                .filter(u -> u.isActive() && !u.isDeleted() && u.getRole().getRoleId()==3L)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST,"Preferred technician is invalid"));
        if(input.preferredTechnicianId()!=null && schedule.getStatus()==Status.ACTIVE) {
            workload.requirePlannedSlot(input.preferredTechnicianId(),input.nextDueAt().atZone(TechnicianWorkloadService.ZONE).toLocalDate(),schedule.getId());
        }
        schedule.configure(input.name(),input.description(),template,input.preferredTechnicianId(),input.intervalValue(),input.intervalUnit(),input.nextDueAt());
    }
    private ChecklistTemplate template(long id,Device device) {
        return templates.findForSnapshot(id).filter(t -> t.isActive() && t.getCategory().getId().equals(device.getCategory().getId()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST,"Checklist template is inactive, missing or belongs to another category"));
    }
    private Long eligiblePreferred(Long id) {
        if (id==null) return null;
        return users.findForUpdate(id).filter(u -> u.isActive() && u.isAvailable() && u.getRole().getRoleId()==3L)
                .map(User::getUserId).orElse(null);
    }
    private MaintenanceSchedule locked(long id) { validateId(id); return schedules.findForUpdate(id).orElseThrow(this::missing); }
    private void usable(Device device) { if (device.isDeleted() || device.getStatus()==DeviceStatus.RETIRED) conflict("Equipment is unavailable for scheduling"); }
    private void admin(MaintenanceActor actor) { if (actor.role()!=MaintenanceActor.Role.ADMIN) throw new AccessDeniedException("Forbidden"); }
    private void validatePage(int page,int size) { if (page<0 || size<1 || size>100) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Invalid pagination parameters"); }
    private void validateEquipmentFilter(Long id) { if (id!=null && id<=0) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Invalid equipment id"); }
    private boolean supportedDate(Instant date) {
        try { int year=date.atZone(ZoneOffset.UTC).getYear(); return year>=1 && year<=9999; }
        catch(DateTimeException exception) { return false; }
    }
    private void validateId(long id) { if (id<=0) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Invalid schedule id"); }
    private PageRequest pageable(int page,int size) { return PageRequest.of(page,size,Sort.by(Sort.Order.asc("nextDueAt"),Sort.Order.asc("id"))); }
    private ResponseStatusException missing() { return new ResponseStatusException(HttpStatus.NOT_FOUND,"Maintenance schedule not found"); }
    private void conflict(String reason) { throw new ResponseStatusException(HttpStatus.CONFLICT,reason); }
    private void calendarLimit() { throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Too many calendar events; narrow the date range or equipment filter"); }
}
