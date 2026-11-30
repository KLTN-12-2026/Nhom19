package com.example.device_maintenance_backend.controller;
import com.example.device_maintenance_backend.service.*;
import com.example.device_maintenance_backend.security.MaintenanceActor;
import com.example.device_maintenance_backend.response.SuccessResponse;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.*;
import org.springframework.security.core.Authentication;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;
import java.util.List;

@RestController @RequestMapping("/api/v1/audit-logs")
public class AuditLogController {
    private final AuditLogService audit;private final AuditExcelWriter excel;
    public AuditLogController(AuditLogService audit,AuditExcelWriter excel){this.audit=audit;this.excel=excel;}
    @GetMapping public SuccessResponse<List<AuditLogService.Entry>> list(
            @RequestParam(required=false) @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate from,@RequestParam(required=false) @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate to,
            @RequestParam(required=false) String actor,@RequestParam(required=false) String role,
            @RequestParam(required=false) String category,@RequestParam(required=false) String action,@RequestParam(required=false) String search,
            @RequestParam(defaultValue="0") int page,@RequestParam(defaultValue="10") int size,Authentication auth){
        return SuccessResponse.paged("Audit logs",audit.list(new AuditLogService.Filter(from,to,actor,role,category,action,search),page,size,MaintenanceActor.from(auth)));
    }
    @GetMapping("/actions") public SuccessResponse<List<String>> actions(Authentication auth){return SuccessResponse.of(HttpStatus.OK,"Audit actions",audit.actions(MaintenanceActor.from(auth)));}
    @GetMapping("/{id}") public SuccessResponse<AuditLogService.Entry> detail(@PathVariable long id,Authentication auth){return SuccessResponse.of(HttpStatus.OK,"Audit detail",audit.detail(id,MaintenanceActor.from(auth)));}
    @GetMapping("/export") public ResponseEntity<byte[]> export(
            @RequestParam(required=false) @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate from,@RequestParam(required=false) @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate to,
            @RequestParam(required=false) String actor,@RequestParam(required=false) String role,
            @RequestParam(required=false) String category,@RequestParam(required=false) String action,@RequestParam(required=false) String search,Authentication auth){
        byte[] bytes=excel.write(audit.export(new AuditLogService.Filter(from,to,actor,role,category,action,search),MaintenanceActor.from(auth)));
        return ResponseEntity.ok().contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .header(HttpHeaders.CONTENT_DISPOSITION,"attachment; filename=\"nhat-ky-hoat-dong.xlsx\"").cacheControl(CacheControl.noStore()).body(bytes);
    }
}
