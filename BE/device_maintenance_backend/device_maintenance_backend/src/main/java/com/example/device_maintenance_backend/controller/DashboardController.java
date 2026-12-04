package com.example.device_maintenance_backend.controller;

import com.example.device_maintenance_backend.api.ApiPaths;
import com.example.device_maintenance_backend.dto.response.DashboardResponseDTO;
import com.example.device_maintenance_backend.entity.MaintenanceRequest;
import com.example.device_maintenance_backend.response.SuccessResponse;
import com.example.device_maintenance_backend.security.MaintenanceActor;
import com.example.device_maintenance_backend.service.DashboardService;
import org.springframework.http.*;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController @RequestMapping(ApiPaths.V1+"/dashboard")
public class DashboardController {
    private final DashboardService dashboard;
    public DashboardController(DashboardService dashboard){this.dashboard=dashboard;}
    @GetMapping
    public ResponseEntity<SuccessResponse<DashboardResponseDTO>> summary(Authentication auth,
            @RequestParam(defaultValue="week")String period,@RequestParam(required=false)MaintenanceRequest.Status status) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(SuccessResponse.of(HttpStatus.OK,
                "Dashboard retrieved",dashboard.summary(MaintenanceActor.from(auth),period,status)));
    }
}
