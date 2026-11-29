package com.example.device_maintenance_backend.controller;

import com.example.device_maintenance_backend.api.ApiPaths;
import com.example.device_maintenance_backend.dto.request.MaintenanceCommentRequestDTO;
import com.example.device_maintenance_backend.dto.response.MaintenanceCommentResponseDTO;
import com.example.device_maintenance_backend.response.SuccessResponse;
import com.example.device_maintenance_backend.security.MaintenanceActor;
import com.example.device_maintenance_backend.service.MaintenanceCommentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController @RequestMapping(ApiPaths.V1)
public class MaintenanceCommentController {
    private final MaintenanceCommentService comments;
    public MaintenanceCommentController(MaintenanceCommentService comments) { this.comments=comments; }

    @GetMapping("/maintenance-requests/{id}/comments")
    public SuccessResponse<List<MaintenanceCommentResponseDTO>> list(@PathVariable long id,Authentication auth,
            @RequestParam(defaultValue="0") int page,@RequestParam(defaultValue="20") int size) {
        return SuccessResponse.paged("Maintenance comments retrieved",comments.list(id,page,size,MaintenanceActor.from(auth)));
    }
    @PostMapping("/maintenance-requests/{id}/comments") @ResponseStatus(HttpStatus.CREATED)
    public SuccessResponse<MaintenanceCommentResponseDTO> create(@PathVariable long id,
            @Valid @RequestBody MaintenanceCommentRequestDTO input,Authentication auth) {
        return SuccessResponse.of(HttpStatus.CREATED,"Maintenance comment added",comments.create(id,input,MaintenanceActor.from(auth)));
    }
    @PutMapping("/maintenance-comments/{id}")
    public SuccessResponse<MaintenanceCommentResponseDTO> update(@PathVariable long id,
            @Valid @RequestBody MaintenanceCommentRequestDTO input,Authentication auth) {
        return SuccessResponse.of(HttpStatus.OK,"Maintenance comment updated",comments.update(id,input,MaintenanceActor.from(auth)));
    }
    @DeleteMapping("/maintenance-comments/{id}")
    public SuccessResponse<Void> delete(@PathVariable long id,Authentication auth) {
        comments.delete(id,MaintenanceActor.from(auth));
        return SuccessResponse.of(HttpStatus.OK,"Maintenance comment deleted",null);
    }
}
