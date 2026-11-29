package com.example.device_maintenance_backend.service;

import com.example.device_maintenance_backend.entity.*;
import com.example.device_maintenance_backend.repository.*;
import jakarta.persistence.EntityManager;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import java.time.Clock;
import java.util.*;

@Service @Transactional(propagation=Propagation.MANDATORY)
public class NotificationPublisher {
    private final NotificationRepository notifications;
    private final UserRepository users;
    private final EntityManager entities;
    private final Clock clock;
    public NotificationPublisher(NotificationRepository notifications,UserRepository users,EntityManager entities,Clock maintenanceScheduleClock) {
        this.notifications=notifications; this.users=users; this.entities=entities; this.clock=maintenanceScheduleClock;
    }

    public void requestChanged(MaintenanceRequest request,NotificationEventType event,Long actorId,Long previousTechnicianId) {
        var roles=new HashMap<Long,Long>();
        for(Long id:users.findActiveAdminIds()) roles.put(id,2L);
        Long requesterId=request.getRequestType()==MaintenanceRequest.RequestType.PREVENTIVE && request.getDevice().getOwner()!=null
                ? request.getDevice().getOwner().getUserId() : request.getRequesterId();
        add(roles,requesterId,1L);
        add(roles,request.getTechnicianId(),3L);
        if (event==NotificationEventType.REQUEST_REASSIGNED) add(roles,previousTechnicianId,3L);
        String title=switch(event) {
            case REQUEST_CREATED -> "Yêu cầu sửa chữa mới";
            case REQUEST_ESCALATED -> "Yêu cầu đang chờ sửa chữa";
            case REQUEST_ASSIGNED -> "Đã phân công kỹ thuật viên";
            case REQUEST_REASSIGNED -> "Đã thay đổi kỹ thuật viên phụ trách";
            case REQUEST_ACCEPTED -> "Kỹ thuật viên đã tiếp nhận yêu cầu";
            case REQUEST_IN_PROGRESS -> "Yêu cầu đang được xử lý";
            case REQUEST_ON_HOLD -> "Yêu cầu đang tạm dừng xử lý";
            case REQUEST_RESOLVED -> "Đã sửa xong, chờ xác nhận";
            case REQUEST_COMPLETED -> "Yêu cầu đã hoàn tất";
            case REQUEST_REOPENED -> "Yêu cầu đã được mở lại";
            case REQUEST_CANCELLED -> "Yêu cầu đã bị hủy";
            case REQUEST_SELF_RESOLVED -> "Người dùng đã tự xử lý sự cố";
            case REQUEST_PRIORITY_CHANGED -> "Đã cập nhật yêu cầu";
            case PREVENTIVE_REQUEST_CREATED -> "Đã tạo công việc bảo trì định kỳ";
            default -> "Đã cập nhật nội dung yêu cầu";
        };
        var device=request.getDevice();
        String context=" · "+device.getCode()+" · "+device.getName();
        String owner=device.getOwner()==null ? "Chưa gán chủ sở hữu" : device.getOwner().getFullName();
        var titles=new HashMap<Long,String>();
        if (event==NotificationEventType.REQUEST_CREATED && request.getRequesterId()!=null) {
            titles.put(request.getRequesterId(),shortTitle("Đã gửi yêu cầu thành công"+context));
        }
        if (event==NotificationEventType.REQUEST_ASSIGNED || event==NotificationEventType.REQUEST_REASSIGNED) {
            if (request.getTechnicianId()!=null) titles.put(request.getTechnicianId(),shortTitle("Bạn được phân công sửa chữa"+context+" · Chủ sở hữu: "+owner));
            if (event==NotificationEventType.REQUEST_REASSIGNED && previousTechnicianId!=null
                    && !Objects.equals(previousTechnicianId,request.getTechnicianId())) {
                titles.put(previousTechnicianId,shortTitle("Đã chuyển phân công cho kỹ thuật viên khác"+context));
            }
        }
        if (event==NotificationEventType.REQUEST_RESOLVED && requesterId!=null) {
            titles.put(requesterId,shortTitle("Đã sửa xong, chờ bạn xác nhận"+context));
        }
        String content="Yêu cầu #"+request.getId()+" · "+device.getName()+" ("+device.getCode()+")"
                +" · Chủ sở hữu: "+owner+". "+title+"."
                +(request.getWorkDate()==null ? "" : " Ngày xử lý: "+request.getWorkDate().format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy"))+".");
        publish(roles,event==NotificationEventType.REQUEST_CREATED || event==NotificationEventType.REQUEST_COMPLETED ? null : actorId,request,event,
                shortTitle(title+context),content,titles);
    }

    public void costChanged(MaintenanceCost cost,NotificationEventType event,Long actorId) {
        var roles=new HashMap<Long,Long>();
        for(Long id:users.findActiveAdminIds()) roles.put(id,2L);
        add(roles,cost.getCreatedBy(),3L);
        add(roles,cost.getRequest().getTechnicianId(),3L);
        String title=switch(event) {
            case COST_SUBMITTED -> "Chi phí bảo trì mới chờ duyệt";
            case COST_UPDATED -> "Đã cập nhật chi phí chờ duyệt";
            case COST_DELETED -> "Đã xóa chi phí chờ duyệt";
            case COST_APPROVED -> "Chi phí bảo trì đã được duyệt";
            case COST_REJECTED -> "Chi phí bảo trì đã bị từ chối";
            default -> throw new IllegalArgumentException("Not a cost notification event");
        };
        // No amounts or review notes: the originator may no longer have access after reassignment.
        publish(roles,actorId,cost.getRequest(),event,title,"Chi phí #"+cost.getId()+" của yêu cầu #"+cost.getRequest().getId()+": "+title+".");
    }

    public void feedbackChanged(MaintenanceRequest request,NotificationEventType event,Long actorId) {
        var roles=new HashMap<Long,Long>();
        for(Long id:users.findActiveAdminIds()) roles.put(id,2L);
        add(roles,request.getTechnicianId(),3L);
        String title=event==NotificationEventType.FEEDBACK_CREATED ? "Đánh giá sửa chữa mới" : "Đã cập nhật đánh giá sửa chữa";
        publish(roles,actorId,request,event,title,"Yêu cầu #"+request.getId()+": "+title+".");
    }

    public void commentChanged(MaintenanceRequest request,NotificationEventType event,Long actorId) {
        var roles=new HashMap<Long,Long>();
        for(Long id:users.findActiveAdminIds()) roles.put(id,2L);
        add(roles,request.getResidentId(),1L);
        add(roles,request.getTechnicianId(),3L);
        String title=switch(event) {
            case COMMENT_CREATED -> "Nội dung trao đổi mới";
            case COMMENT_UPDATED -> "Đã chỉnh sửa nội dung trao đổi";
            case COMMENT_DELETED -> "Đã xóa nội dung trao đổi";
            default -> throw new IllegalArgumentException("Not a comment event");
        };
        // Keep private conversation text out of notifications and the public status timeline.
        publish(roles,actorId,request,event,title,"Yêu cầu #"+request.getId()+": "+title+".");
    }

    private void publish(Map<Long,Long> roles,Long actorId,MaintenanceRequest request,NotificationEventType event,String title,String content) {
        publish(roles,actorId,request,event,title,content,Map.of());
    }
    private void publish(Map<Long,Long> roles,Long actorId,MaintenanceRequest request,NotificationEventType event,String title,String content,Map<Long,String> titles) {
        if (actorId!=null) roles.remove(actorId);
        if (roles.isEmpty()) return;
        var schedule=request.getScheduleId()==null ? null : entities.getReference(MaintenanceSchedule.class,request.getScheduleId());
        var now=clock.instant();
        var rows=users.findAllById(roles.keySet()).stream()
                .filter(u -> u.isActive() && !u.isDeleted() && Objects.equals(u.getRole().getRoleId(),roles.get(u.getUserId())))
                .map(u -> new AppNotification(u,request,schedule,event.name(),titles.getOrDefault(u.getUserId(),title),content,now)).toList();
        notifications.saveAllAndFlush(rows);
    }
    private void add(Map<Long,Long> recipients,Long id,long role) { if (id!=null) recipients.putIfAbsent(id,role); }
    private String shortTitle(String title) {
        return title.codePointCount(0,title.length())<=200 ? title : title.substring(0,title.offsetByCodePoints(0,199))+"…";
    }
}
