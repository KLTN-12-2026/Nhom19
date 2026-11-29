package com.example.device_maintenance_backend.controller;

import com.example.device_maintenance_backend.api.ApiPaths;
import com.example.device_maintenance_backend.dto.response.*;
import com.example.device_maintenance_backend.response.SuccessResponse;
import com.example.device_maintenance_backend.security.MaintenanceActor;
import com.example.device_maintenance_backend.service.NotificationService;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController @RequestMapping(ApiPaths.V1+"/notifications")
public class NotificationController {
    private final NotificationService notifications;
    public NotificationController(NotificationService notifications) { this.notifications=notifications; }
    @GetMapping
    public SuccessResponse<List<NotificationResponseDTO>> list(Authentication auth,@RequestParam(required=false) Boolean unread,
            @RequestParam(required=false) String eventType,@RequestParam(required=false) Long requestId,@RequestParam(required=false) Long scheduleId,
            @RequestParam(defaultValue="0") int page,@RequestParam(defaultValue="20") int size) {
        return SuccessResponse.paged("Notifications retrieved",notifications.list(owner(auth),unread,eventType,requestId,scheduleId,page,size));
    }
    @GetMapping("/unread-count")
    public SuccessResponse<NotificationUnreadCountDTO> unread(Authentication auth) {
        return SuccessResponse.of(HttpStatus.OK,"Unread notification count",new NotificationUnreadCountDTO(notifications.unreadCount(owner(auth))));
    }
    @GetMapping("/{id}")
    public SuccessResponse<NotificationResponseDTO> detail(@PathVariable long id,Authentication auth) {
        return SuccessResponse.of(HttpStatus.OK,"Notification retrieved",notifications.detail(id,owner(auth)));
    }
    @PatchMapping("/{id}/read")
    public SuccessResponse<NotificationResponseDTO> read(@PathVariable long id,Authentication auth) {
        return SuccessResponse.of(HttpStatus.OK,"Notification marked as read",notifications.read(id,owner(auth)));
    }
    @PatchMapping("/read-all")
    public SuccessResponse<NotificationReadAllResponseDTO> readAll(Authentication auth) {
        return SuccessResponse.of(HttpStatus.OK,"Notifications marked as read",new NotificationReadAllResponseDTO(notifications.readAll(owner(auth))));
    }
    @DeleteMapping("/{id}")
    public SuccessResponse<Void> delete(@PathVariable long id,Authentication auth) {
        notifications.delete(id,owner(auth)); return SuccessResponse.of(HttpStatus.OK,"Notification deleted",null);
    }
    private long owner(Authentication auth) { return MaintenanceActor.from(auth).userId(); }
}
