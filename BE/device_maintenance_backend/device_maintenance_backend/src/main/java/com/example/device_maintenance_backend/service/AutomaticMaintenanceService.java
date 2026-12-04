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
public class AutomaticMaintenanceService {
    private final AuditLogService auditLog;
    private final MaintenanceScheduleRepository schedules;
    private final MaintenanceRequestRepository requests;
    private final TechnicianWorkloadService workload;
    public AutomaticMaintenanceService(MaintenanceScheduleRepository schedules,MaintenanceRequestRepository requests,TechnicianWorkloadService workload,AuditLogService auditLog) {
        this.auditLog=auditLog;
        this.schedules=schedules;this.requests=requests;this.workload=workload;
    }
    @Transactional(isolation=org.springframework.transaction.annotation.Isolation.READ_COMMITTED)
    public void create(Device device,long actorId) {
        var plan=new MaintenanceSchedule(device,actorId);
        Instant due=workload.today().plusMonths(6).atTime(9,0).atZone(TechnicianWorkloadService.ZONE).toInstant();
        Long preferred=device.getTechnician()==null ? null : device.getTechnician().getUserId();
        if(preferred!=null)workload.requireSlot(preferred,due.atZone(TechnicianWorkloadService.ZONE).toLocalDate(),null,null);
        plan.configure("Bảo trì định kỳ · "+device.getCode(),"Bảo trì định kỳ 6 tháng/lần.",preferred,6,MaintenanceSchedule.IntervalUnit.MONTH,due);
        schedules.saveAndFlush(plan);
        auditLog.record(plan,Map.of(),"Tạo kế hoạch tự động",auditLog.actor(actorId));
    }
    public boolean hasMaintenanceToday(long ownerId) {
        LocalDate day=workload.today();
        Instant from=day.atStartOfDay(TechnicianWorkloadService.ZONE).toInstant(),to=day.plusDays(1).atStartOfDay(TechnicianWorkloadService.ZONE).toInstant();
        var visits=requests.findAll((root,query,cb)->cb.and(cb.equal(root.get("device").get("owner").get("userId"),ownerId),
                cb.isNull(root.get("device").get("deletedAt")),cb.notEqual(root.get("device").get("status"),DeviceStatus.RETIRED),
                cb.equal(root.get("requestType"),MaintenanceRequest.RequestType.PREVENTIVE),
                cb.notEqual(root.get("status"),MaintenanceRequest.Status.CANCELLED),
                cb.or(cb.equal(root.get("workDate"),day),cb.and(cb.isNull(root.get("workDate")),
                        cb.greaterThanOrEqualTo(root.get("scheduledFor"),from),cb.lessThan(root.get("scheduledFor"),to)))));
        if(!visits.isEmpty())return true;
        for(var plan:schedules.findByDeviceOwnerUserIdAndStatus(ownerId,MaintenanceSchedule.Status.ACTIVE)) {
            if(plan.getDevice().isDeleted() || plan.getDevice().getStatus()==DeviceStatus.RETIRED)continue;
            // Include occurrences already generated: the pointer may have advanced to the next six months.
            long index=ScheduleRecurrence.firstIndexAtOrAfter(plan.getAnchorDueAt(),0,plan.getIntervalValue(),plan.getIntervalUnit(),from);
            Instant due=ScheduleRecurrence.at(plan.getAnchorDueAt(),index,plan.getIntervalValue(),plan.getIntervalUnit());
            if(due.isBefore(to) && requests.findByScheduleIdAndScheduledFor(plan.getId(),due).isEmpty())return true;
        }
        return false;
    }
    public void requireRepairAllowed(long ownerId) {
        if(hasMaintenanceToday(ownerId))throw new ResponseStatusException(HttpStatus.CONFLICT,
                "Hôm nay là lịch bảo trì định kỳ thiết bị của bạn nên chưa thể tạo yêu cầu sửa chữa mới cho các thiết bị đang sở hữu. Vui lòng trao đổi trực tiếp với kỹ thuật viên; nếu chưa xử lý kịp, bạn có thể gửi yêu cầu vào ngày hôm sau.");
    }
}
