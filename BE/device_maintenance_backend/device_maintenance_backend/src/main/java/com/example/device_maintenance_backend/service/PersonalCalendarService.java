package com.example.device_maintenance_backend.service;

import com.example.device_maintenance_backend.dto.response.PersonalCalendarEventDTO;
import com.example.device_maintenance_backend.entity.*;
import com.example.device_maintenance_backend.repository.*;
import com.example.device_maintenance_backend.security.MaintenanceActor;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.time.*;
import java.util.*;

@Service @Transactional(readOnly=true)
public class PersonalCalendarService {
    private final MaintenanceScheduleRepository schedules;
    private final MaintenanceRequestRepository requests;
    private final UserRepository users;
    public PersonalCalendarService(MaintenanceScheduleRepository schedules,MaintenanceRequestRepository requests,UserRepository users) {
        this.schedules=schedules;this.requests=requests;this.users=users;
    }
    public List<PersonalCalendarEventDTO> calendar(Instant from,Instant to,Long equipmentId,MaintenanceActor actor) {
        if(actor.role()==MaintenanceActor.Role.ADMIN)throw new AccessDeniedException("Calendar is available to residents and technicians");
        if(from==null || to==null || !from.isBefore(to) || Duration.between(from,to).compareTo(Duration.ofDays(366))>0
                || (equipmentId!=null && equipmentId<=0))throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Invalid calendar range");
        var events=new ArrayList<PersonalCalendarEventDTO>();
        var names=new HashMap<Long,String>();
        Specification<MaintenanceSchedule> planFilter=(root,query,cb)->cb.and(
                cb.equal(root.get("status"),MaintenanceSchedule.Status.ACTIVE),cb.isNull(root.get("device").get("deletedAt")),
                cb.notEqual(root.get("device").get("status"),DeviceStatus.RETIRED),
                actor.role()==MaintenanceActor.Role.USER ? cb.equal(root.get("device").get("owner").get("userId"),actor.userId())
                        : cb.equal(root.get("preferredTechnicianId"),actor.userId()),
                equipmentId==null ? cb.conjunction() : cb.equal(root.get("device").get("id"),equipmentId));
        var plans=schedules.findAll(planFilter,PageRequest.of(0,1001)).getContent();
        if(plans.size()>1000)limit();
        for(var plan:plans) {
            long index=ScheduleRecurrence.firstIndexAtOrAfter(plan.getAnchorDueAt(),plan.getOccurrenceIndex(),plan.getIntervalValue(),plan.getIntervalUnit(),from);
            while(true) {
                Instant due=ScheduleRecurrence.at(plan.getAnchorDueAt(),index++,plan.getIntervalValue(),plan.getIntervalUnit());
                if(!due.isBefore(to))break;
                if(requests.findByScheduleIdAndScheduledFor(plan.getId(),due).isEmpty()) {
                    events.add(event("plan-"+plan.getId()+"-"+due,plan.getDevice(),plan.getId(),plan.getName(),due,null,null,
                            plan.getPreferredTechnicianId(),MaintenanceRequest.RequestType.PREVENTIVE,names));
                }
                if(events.size()>5000)limit();
            }
        }
        LocalDate first=from.atZone(TechnicianWorkloadService.ZONE).toLocalDate(),last=to.atZone(TechnicianWorkloadService.ZONE).toLocalDate().plusDays(1);
        Specification<MaintenanceRequest> workFilter=(root,query,cb)->{
            var parts=new ArrayList<Predicate>();
            if(actor.role()==MaintenanceActor.Role.USER) {
                parts.add(cb.equal(root.get("device").get("owner").get("userId"),actor.userId()));
                parts.add(cb.or(cb.equal(root.get("requestType"),MaintenanceRequest.RequestType.PREVENTIVE),cb.equal(root.get("requesterId"),actor.userId())));
            } else parts.add(cb.equal(root.get("technicianId"),actor.userId()));
            parts.add(cb.isNull(root.get("device").get("deletedAt")));
            if(equipmentId!=null)parts.add(cb.equal(root.get("device").get("id"),equipmentId));
            parts.add(cb.or(cb.and(cb.greaterThanOrEqualTo(root.get("workDate"),first),cb.lessThan(root.get("workDate"),last)),
                    cb.and(cb.isNull(root.get("workDate")),cb.or(
                            cb.and(cb.greaterThanOrEqualTo(root.get("scheduledFor"),from),cb.lessThan(root.get("scheduledFor"),to)),
                            cb.and(cb.isNull(root.get("scheduledFor")),cb.greaterThanOrEqualTo(root.get("createdAt"),from),cb.lessThan(root.get("createdAt"),to))))));
            return cb.and(parts.toArray(Predicate[]::new));
        };
        var work=requests.findAll(workFilter,PageRequest.of(0,5001)).getContent();
        if(work.size()>5000)limit();
        for(var request:work) {
            Instant date=request.getWorkDate()!=null ? request.getWorkDate().atTime(9,0).atZone(TechnicianWorkloadService.ZONE).toInstant()
                    : request.getScheduledFor()!=null ? request.getScheduledFor() : request.getCreatedAt();
            if(date.isBefore(from) || !date.isBefore(to))continue;
            events.add(event("request-"+request.getId(),request.getDevice(),request.getScheduleId(),request.getTitle(),date,
                    request.getId(),request.getStatus(),request.getTechnicianId(),request.getRequestType(),names));
        }
        if(events.size()>5000)limit();
        return events.stream().sorted(Comparator.comparing(PersonalCalendarEventDTO::scheduledFor).thenComparing(PersonalCalendarEventDTO::eventId)).toList();
    }
    private PersonalCalendarEventDTO event(String key,Device device,Long schedule,String name,Instant date,Long request,
            MaintenanceRequest.Status status,Long technician,MaintenanceRequest.RequestType type,Map<Long,String> names) {
        var owner=device.getOwner();
        String technicianName=technician==null ? null : names.computeIfAbsent(technician,id->users.findById(id).map(User::getFullName).orElse("Kỹ thuật viên"));
        return new PersonalCalendarEventDTO(key,schedule,device.getId(),device.getCode(),device.getName(),name,date,request,status,
                technician,technicianName,owner==null ? null : owner.getUserId(),owner==null ? null : owner.getFullName(),type);
    }
    private void limit(){throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Too many events; narrow the calendar range");}
}
