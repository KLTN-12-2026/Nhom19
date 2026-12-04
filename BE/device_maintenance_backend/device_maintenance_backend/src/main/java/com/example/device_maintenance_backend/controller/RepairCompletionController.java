package com.example.device_maintenance_backend.controller;

import com.example.device_maintenance_backend.api.ApiPaths;
import com.example.device_maintenance_backend.dto.request.CompleteRepairRequestDTO;
import com.example.device_maintenance_backend.dto.response.MaintenanceRequestResponseDTO;
import com.example.device_maintenance_backend.response.SuccessResponse;
import com.example.device_maintenance_backend.security.MaintenanceActor;
import com.example.device_maintenance_backend.service.MaintenanceFeedbackService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(ApiPaths.V1+"/maintenance-requests")
public class RepairCompletionController {
    private final MaintenanceFeedbackService feedback;
    public RepairCompletionController(MaintenanceFeedbackService feedback) { this.feedback=feedback; }

    @PostMapping("/{id}/confirm-with-feedback")
    public SuccessResponse<MaintenanceRequestResponseDTO> complete(@PathVariable long id,
            @Valid @RequestBody CompleteRepairRequestDTO input,Authentication auth) {
        return SuccessResponse.of(HttpStatus.OK,"Repair completed and feedback saved",
                feedback.complete(id,input,MaintenanceActor.from(auth)));
    }
}
