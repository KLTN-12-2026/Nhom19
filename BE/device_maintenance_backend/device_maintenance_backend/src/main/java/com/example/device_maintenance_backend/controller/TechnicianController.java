package com.example.device_maintenance_backend.controller;

import com.example.device_maintenance_backend.api.ApiPaths;
import com.example.device_maintenance_backend.dto.request.*;
import com.example.device_maintenance_backend.dto.response.*;
import com.example.device_maintenance_backend.entity.MaintenanceRequest.*;
import com.example.device_maintenance_backend.response.SuccessResponse;
import com.example.device_maintenance_backend.security.MaintenanceActor;
import com.example.device_maintenance_backend.service.TechnicianService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.time.Instant;
import java.util.List;

@RestController @RequestMapping(ApiPaths.V1+"/technicians")
public class TechnicianController {
    private final TechnicianService technicians;
    public TechnicianController(TechnicianService technicians) { this.technicians=technicians; }
    @GetMapping
    public SuccessResponse<List<TechnicianResponseDTO>> list(Authentication auth,@RequestParam(required=false) String search,
            @RequestParam(required=false) Boolean active,@RequestParam(required=false) Boolean available,
            @RequestParam(required=false) Long categoryId,@RequestParam(defaultValue="0") int page,@RequestParam(defaultValue="10") int size) {
        return SuccessResponse.paged("Technicians retrieved",technicians.list(search,active,available,categoryId,false,page,size,MaintenanceActor.from(auth)));
    }
    @GetMapping("/available")
    public SuccessResponse<List<TechnicianResponseDTO>> available(Authentication auth,@RequestParam(required=false) String search,
            @RequestParam(required=false) Long categoryId,@RequestParam(defaultValue="0") int page,@RequestParam(defaultValue="10") int size) {
        return SuccessResponse.paged("Available technicians",technicians.list(search,null,null,categoryId,true,page,size,MaintenanceActor.from(auth)));
    }
    @GetMapping("/{id}")
    public SuccessResponse<TechnicianResponseDTO> detail(@PathVariable long id,Authentication auth) {
        return SuccessResponse.of(HttpStatus.OK,"Technician retrieved",technicians.detail(id,MaintenanceActor.from(auth)));
    }
    @GetMapping("/{id}/workload")
    public SuccessResponse<TechnicianWorkloadResponseDTO> workload(@PathVariable long id,Authentication auth) {
        return SuccessResponse.of(HttpStatus.OK,"Technician workload",technicians.workload(id,MaintenanceActor.from(auth)));
    }
    @GetMapping("/{id}/tasks")
    public SuccessResponse<List<MaintenanceRequestResponseDTO>> tasks(@PathVariable long id,Authentication auth,
            @RequestParam(required=false) String search,@RequestParam(required=false) Status status,
            @RequestParam(required=false) RequestType requestType,
            @RequestParam(required=false) Long equipmentId,@RequestParam(required=false) Instant from,@RequestParam(required=false) Instant to,
            @RequestParam(defaultValue="0") int page,@RequestParam(defaultValue="10") int size) {
        return SuccessResponse.paged("Technician tasks",technicians.tasks(id,MaintenanceActor.from(auth),search,status,requestType,equipmentId,from,to,page,size));
    }
    @GetMapping("/{id}/performance")
    public SuccessResponse<TechnicianPerformanceResponseDTO> performance(@PathVariable long id,Authentication auth,
            @RequestParam(required=false) Instant from,@RequestParam(required=false) Instant to) {
        return SuccessResponse.of(HttpStatus.OK,"Technician performance",technicians.performance(id,MaintenanceActor.from(auth),from,to));
    }
    @PutMapping("/{id}/specializations")
    public SuccessResponse<TechnicianResponseDTO> specializations(@PathVariable long id,
            @Valid @RequestBody TechnicianSpecializationsRequestDTO input,Authentication auth) {
        return SuccessResponse.of(HttpStatus.OK,"Technician specializations updated",technicians.specializations(id,input,MaintenanceActor.from(auth)));
    }
    @PatchMapping("/{id}/availability")
    public SuccessResponse<TechnicianResponseDTO> availability(@PathVariable long id,
            @Valid @RequestBody TechnicianAvailabilityRequestDTO input,Authentication auth) {
        return SuccessResponse.of(HttpStatus.OK,"Technician availability updated",technicians.availability(id,input,MaintenanceActor.from(auth)));
    }
}
