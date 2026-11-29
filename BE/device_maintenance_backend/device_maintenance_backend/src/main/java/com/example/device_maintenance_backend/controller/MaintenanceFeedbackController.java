package com.example.device_maintenance_backend.controller;

import com.example.device_maintenance_backend.api.ApiPaths;
import com.example.device_maintenance_backend.dto.request.MaintenanceFeedbackRequestDTO;
import com.example.device_maintenance_backend.dto.response.MaintenanceFeedbackResponseDTO;
import com.example.device_maintenance_backend.response.SuccessResponse;
import com.example.device_maintenance_backend.security.MaintenanceActor;
import com.example.device_maintenance_backend.service.MaintenanceFeedbackService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController @RequestMapping(ApiPaths.V1)
public class MaintenanceFeedbackController {
    private final MaintenanceFeedbackService feedbacks;
    public MaintenanceFeedbackController(MaintenanceFeedbackService feedbacks) { this.feedbacks=feedbacks; }

    @PostMapping("/maintenance-requests/{id}/feedback") @ResponseStatus(HttpStatus.CREATED)
    public SuccessResponse<MaintenanceFeedbackResponseDTO> create(@PathVariable long id,
            @Valid @RequestBody MaintenanceFeedbackRequestDTO input,Authentication auth) {
        return SuccessResponse.of(HttpStatus.CREATED,"Repair feedback submitted",feedbacks.create(id,input,MaintenanceActor.from(auth)));
    }
    @GetMapping("/maintenance-requests/{id}/feedback")
    public SuccessResponse<MaintenanceFeedbackResponseDTO> get(@PathVariable long id,Authentication auth) {
        return SuccessResponse.of(HttpStatus.OK,"Repair feedback retrieved",feedbacks.get(id,MaintenanceActor.from(auth)));
    }
    @PutMapping("/maintenance-requests/{id}/feedback")
    public SuccessResponse<MaintenanceFeedbackResponseDTO> update(@PathVariable long id,
            @Valid @RequestBody MaintenanceFeedbackRequestDTO input,Authentication auth) {
        return SuccessResponse.of(HttpStatus.OK,"Repair feedback updated",feedbacks.update(id,input,MaintenanceActor.from(auth)));
    }
    @GetMapping("/technicians/{id}/feedbacks")
    public SuccessResponse<List<MaintenanceFeedbackResponseDTO>> list(@PathVariable long id,Authentication auth,
            @RequestParam(required=false) Integer rating,@RequestParam(defaultValue="0") int page,@RequestParam(defaultValue="20") int size) {
        return SuccessResponse.paged("Technician feedback retrieved",feedbacks.list(id,rating,page,size,MaintenanceActor.from(auth)));
    }
}
