package com.example.device_maintenance_backend.service;

import com.example.device_maintenance_backend.entity.*;
import com.example.device_maintenance_backend.repository.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.time.*;
import java.util.*;

@Service
@Transactional(readOnly=true)
public class TechnicianWorkloadService {
    public static final ZoneId ZONE=ZoneId.of("Asia/Ho_Chi_Minh");
    public static final int LIMIT=4;
    private static final Set<MaintenanceRequest.Status> FINISHED=EnumSet.of(MaintenanceRequest.Status.COMPLETED,
            MaintenanceRequest.Status.CANCELLED,MaintenanceRequest.Status.SELF_RESOLVED);
    private final MaintenanceRequestRepository requests;
    private final MaintenanceScheduleRepository schedules;
    private final UserRepository users;
    private final Clock clock;
    public TechnicianWorkloadService(MaintenanceRequestRepository requests,MaintenanceScheduleRepository schedules,
                                    UserRepository users,Clock maintenanceScheduleClock) {
        this.requests=requests;this.schedules=schedules;this.users=users;this.clock=maintenanceScheduleClock;
    }
    public LocalDate today(){return LocalDate.now(clock.withZone(ZONE));}
    public record Capacity(long userId,LocalDate date,long used,int limit,long remaining) { }
    public Capacity capacity(long technicianId,LocalDate date,Long excludeRequest,Long excludeSchedule) {
        if(date==null || date.getYear()<1 || date.getYear()>9999)throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Invalid work date");
        long count=requests.countDailyWork(technicianId,date,FINISHED,excludeRequest);
        Instant from=date.atStartOfDay(ZONE).toInstant(),to=date.plusDays(1).atStartOfDay(ZONE).toInstant();
        for(var plan:schedules.findByPreferredTechnicianIdAndStatus(technicianId,MaintenanceSchedule.Status.ACTIVE)) {
            if(Objects.equals(plan.getId(),excludeSchedule) || plan.getDevice().isDeleted() || plan.getDevice().getStatus()==DeviceStatus.RETIRED)continue;
            long index=ScheduleRecurrence.firstIndexAtOrAfter(plan.getAnchorDueAt(),plan.getOccurrenceIndex(),plan.getIntervalValue(),plan.getIntervalUnit(),from);
            Instant due=ScheduleRecurrence.at(plan.getAnchorDueAt(),index,plan.getIntervalValue(),plan.getIntervalUnit());
            if(due.isBefore(to) && requests.findByScheduleIdAndScheduledFor(plan.getId(),due).isEmpty())count++;
        }
        return new Capacity(technicianId,date,count,LIMIT,Math.max(0,LIMIT-count));
    }
    public List<Capacity> capacities(LocalDate date) {
        return users.findAll().stream().filter(u->u.isActive() && !u.isDeleted() && u.getRole().getRoleId()==3L)
                .map(u->capacity(u.getUserId(),date,null,null)).toList();
    }
    // Call inside the assignment transaction. The technician row serializes all slot claims.
    public void requireSlot(long technicianId,LocalDate date,Long excludeRequest,Long excludeSchedule) {
        requireSlot(technicianId,date,excludeRequest,excludeSchedule,true);
    }
    public void requireAssignedSlot(long technicianId,LocalDate date,Long excludeRequest,Long excludeSchedule) {
        requireSlot(technicianId,date,excludeRequest,excludeSchedule,false);
    }
    private void requireSlot(long technicianId,LocalDate date,Long excludeRequest,Long excludeSchedule,boolean receivingNewWork) {
        if(date.isBefore(today()))throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Không thể phân công công việc vào ngày đã qua.");
        users.findForUpdate(technicianId).filter(u->u.isActive() && !u.isDeleted() && u.getRole().getRoleId()==3L && (!receivingNewWork || u.isAvailable()))
                .orElseThrow(()->new ResponseStatusException(HttpStatus.BAD_REQUEST,"Kỹ thuật viên chưa sẵn sàng nhận việc."));
        if(capacity(technicianId,date,excludeRequest,excludeSchedule).used()>=LIMIT) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,"Kỹ thuật viên đã kín lịch ngày "+date+" (4 công việc chưa hoàn tất, gồm bảo trì và sửa chữa). Vui lòng chọn ngày hoặc kỹ thuật viên khác.");
        }
    }
    public void requirePlannedSlot(long technicianId,LocalDate date,Long excludeSchedule) {
        users.findForUpdate(technicianId).filter(u->u.isActive() && !u.isDeleted() && u.getRole().getRoleId()==3L)
                .orElseThrow(()->new ResponseStatusException(HttpStatus.BAD_REQUEST,"Preferred technician is invalid"));
        if(capacity(technicianId,date,null,excludeSchedule).used()>=LIMIT) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,"Kỹ thuật viên đã kín lịch ngày "+date+" (4 công việc bảo trì và sửa chữa). Vui lòng chọn người hoặc ngày khác.");
        }
    }
}
