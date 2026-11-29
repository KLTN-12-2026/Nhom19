package com.example.device_maintenance_backend.service;

import com.example.device_maintenance_backend.dto.response.NotificationResponseDTO;
import com.example.device_maintenance_backend.entity.AppNotification;
import com.example.device_maintenance_backend.repository.NotificationRepository;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.time.Clock;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;

@Service @Transactional(readOnly=true)
public class NotificationService {
    private final NotificationRepository notifications;
    private final Clock clock;
    public NotificationService(NotificationRepository notifications,Clock maintenanceScheduleClock) {
        this.notifications=notifications; this.clock=maintenanceScheduleClock;
    }
    public Page<NotificationResponseDTO> list(long userId,Boolean unread,String eventType,Long requestId,Long scheduleId,int page,int size) {
        if (page<0 || size<1 || size>100 || (eventType!=null && (eventType.isBlank() || eventType.length()>80))
                || (requestId!=null && requestId<=0) || (scheduleId!=null && scheduleId<=0)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Invalid notification filters");
        }
        Specification<AppNotification> filter=(root,query,cb) -> {
            var parts=new ArrayList<Predicate>();
            parts.add(cb.equal(root.get("recipient").get("userId"),userId));
            parts.add(cb.isNull(root.get("deletedAt")));
            if (unread!=null) parts.add(unread ? cb.isNull(root.get("readAt")) : cb.isNotNull(root.get("readAt")));
            if (eventType!=null) parts.add(cb.equal(root.get("eventType"),eventType.strip()));
            if (requestId!=null) parts.add(cb.equal(root.get("request").get("id"),requestId));
            if (scheduleId!=null) parts.add(cb.equal(root.get("schedule").get("id"),scheduleId));
            return cb.and(parts.toArray(Predicate[]::new));
        };
        return notifications.findAll(filter,PageRequest.of(page,size,Sort.by(Sort.Order.desc("createdAt"),Sort.Order.desc("id"))))
                .map(NotificationResponseDTO::from);
    }
    public long unreadCount(long userId) { return notifications.countByRecipientUserIdAndReadAtIsNullAndDeletedAtIsNull(userId); }
    public NotificationResponseDTO detail(long id,long userId) {
        validateId(id);
        return NotificationResponseDTO.from(notifications.findByIdAndRecipientUserIdAndDeletedAtIsNull(id,userId).orElseThrow(this::missing));
    }
    @Transactional public NotificationResponseDTO read(long id,long userId) {
        var notification=owned(id,userId);
        notification.markRead(clock.instant());
        return NotificationResponseDTO.from(notifications.saveAndFlush(notification));
    }
    @Transactional public int readAll(long userId) { return notifications.markAllRead(userId,clock.instant().truncatedTo(ChronoUnit.MICROS)); }
    @Transactional public void delete(long id,long userId) {
        var notification=owned(id,userId); notification.softDelete(clock.instant()); notifications.saveAndFlush(notification);
    }
    private AppNotification owned(long id,long userId) {
        validateId(id); return notifications.findOwnedForUpdate(id,userId).orElseThrow(this::missing);
    }
    private void validateId(long id) { if (id<=0) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Invalid notification id"); }
    private ResponseStatusException missing() { return new ResponseStatusException(HttpStatus.NOT_FOUND,"Notification not found"); }
}
