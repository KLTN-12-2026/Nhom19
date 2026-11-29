package com.example.device_maintenance_backend.controller;

import com.example.device_maintenance_backend.api.ApiPaths;
import com.example.device_maintenance_backend.dto.request.UpdateMaintenanceChecklistRequestDTO;
import com.example.device_maintenance_backend.dto.response.MaintenanceChecklistResponseDTO;
import com.example.device_maintenance_backend.response.SuccessResponse;
import com.example.device_maintenance_backend.security.MaintenanceActor;
import com.example.device_maintenance_backend.service.MaintenanceChecklistService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController @RequestMapping(ApiPaths.V1+"/maintenance-requests/{id}/checklist")
public class MaintenanceChecklistController {
    private final MaintenanceChecklistService checklist;
    public MaintenanceChecklistController(MaintenanceChecklistService checklist) { this.checklist=checklist; }
    @GetMapping
    public SuccessResponse<MaintenanceChecklistResponseDTO> get(@PathVariable long id,Authentication auth) {
        return SuccessResponse.of(HttpStatus.OK,"Maintenance checklist retrieved",checklist.get(id,MaintenanceActor.from(auth)));
    }
    @PutMapping
    public SuccessResponse<MaintenanceChecklistResponseDTO> update(@PathVariable long id,
            @Valid @RequestBody UpdateMaintenanceChecklistRequestDTO input,Authentication auth) {
        return SuccessResponse.of(HttpStatus.OK,"Maintenance checklist updated",checklist.update(id,input,MaintenanceActor.from(auth)));
    }
}
