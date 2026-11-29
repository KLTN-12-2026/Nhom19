package com.example.device_maintenance_backend.controller;

import com.example.device_maintenance_backend.api.ApiPaths;
import com.example.device_maintenance_backend.response.SuccessResponse;
import com.example.device_maintenance_backend.security.MaintenanceActor;
import com.example.device_maintenance_backend.service.*;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.util.List;

@RestController
public class WorkAvailabilityController {
    private final TechnicianWorkloadService workload;
    private final AutomaticMaintenanceService automatic;
    public WorkAvailabilityController(TechnicianWorkloadService workload,AutomaticMaintenanceService automatic){this.workload=workload;this.automatic=automatic;}
    public record CreationAvailability(boolean allowed,LocalDate date,String message) { }
    @GetMapping(ApiPaths.V1+"/maintenance-requests/creation-availability")
    public SuccessResponse<CreationAvailability> creation(Authentication auth){
        boolean blocked=automatic.hasMaintenanceToday(MaintenanceActor.from(auth).userId());
        return SuccessResponse.of(HttpStatus.OK,"Repair creation availability",new CreationAvailability(!blocked,workload.today(),blocked
                ? "Hôm nay là lịch bảo trì định kỳ của bạn. Tạm ngừng tạo yêu cầu sửa chữa cho toàn bộ thiết bị đang sở hữu. Vui lòng trao đổi trực tiếp với kỹ thuật viên; nếu chưa xử lý kịp, bạn có thể gửi yêu cầu vào ngày hôm sau." : null));
    }
    @GetMapping(ApiPaths.V1+"/technicians/daily-capacity")
    public SuccessResponse<List<TechnicianWorkloadService.Capacity>> capacities(@RequestParam(required=false)LocalDate date){
        return SuccessResponse.of(HttpStatus.OK,"Daily technician capacity",workload.capacities(date==null ? workload.today() : date));
    }
}
