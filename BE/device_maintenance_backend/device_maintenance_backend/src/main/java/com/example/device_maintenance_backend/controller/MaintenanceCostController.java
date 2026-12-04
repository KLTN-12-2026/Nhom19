package com.example.device_maintenance_backend.controller;

import com.example.device_maintenance_backend.api.ApiPaths;
import com.example.device_maintenance_backend.dto.request.*;
import com.example.device_maintenance_backend.dto.response.*;
import com.example.device_maintenance_backend.entity.MaintenanceCost.*;
import com.example.device_maintenance_backend.response.SuccessResponse;
import com.example.device_maintenance_backend.security.MaintenanceActor;
import com.example.device_maintenance_backend.service.MaintenanceCostService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.time.Instant;
import java.util.List;

@RestController @RequestMapping(ApiPaths.V1)
public class MaintenanceCostController {
    private final MaintenanceCostService costs;
    public MaintenanceCostController(MaintenanceCostService costs) { this.costs=costs; }

    @GetMapping("/maintenance-requests/{id}/costs")
    public SuccessResponse<List<MaintenanceCostResponseDTO>> list(@PathVariable long id,Authentication auth,
            @RequestParam(required=false) Status status,@RequestParam(required=false) CostType costType,
            @RequestParam(required=false) Instant from,@RequestParam(required=false) Instant to,
            @RequestParam(defaultValue="0") int page,@RequestParam(defaultValue="10") int size) {
        return SuccessResponse.paged("Maintenance costs retrieved",costs.list(id,MaintenanceActor.from(auth),status,costType,from,to,page,size));
    }
    @PostMapping("/maintenance-requests/{id}/costs") @ResponseStatus(HttpStatus.CREATED)
    public SuccessResponse<MaintenanceCostResponseDTO> create(@PathVariable long id,
            @Valid @RequestBody MaintenanceCostRequestDTO input,Authentication auth) {
        return SuccessResponse.of(HttpStatus.CREATED,"Maintenance cost submitted",costs.create(id,input,MaintenanceActor.from(auth)));
    }
    @PutMapping("/maintenance-costs/{id}")
    public SuccessResponse<MaintenanceCostResponseDTO> update(@PathVariable long id,
            @Valid @RequestBody MaintenanceCostRequestDTO input,Authentication auth) {
        return SuccessResponse.of(HttpStatus.OK,"Maintenance cost updated",costs.update(id,input,MaintenanceActor.from(auth)));
    }
    @DeleteMapping("/maintenance-costs/{id}")
    public SuccessResponse<Void> delete(@PathVariable long id,Authentication auth) {
        costs.delete(id,MaintenanceActor.from(auth));
        return SuccessResponse.of(HttpStatus.OK,"Pending maintenance cost deleted",null);
    }
    @PostMapping("/maintenance-costs/{id}/approve")
    public SuccessResponse<MaintenanceCostResponseDTO> approve(@PathVariable long id,
            @Valid @RequestBody(required=false) ApproveMaintenanceCostRequestDTO input,Authentication auth) {
        return SuccessResponse.of(HttpStatus.OK,"Maintenance cost approved",costs.approve(id,input==null ? null : input.note(),MaintenanceActor.from(auth)));
    }
    @PostMapping("/maintenance-costs/{id}/reject")
    public SuccessResponse<MaintenanceCostResponseDTO> reject(@PathVariable long id,
            @Valid @RequestBody RejectMaintenanceCostRequestDTO input,Authentication auth) {
        return SuccessResponse.of(HttpStatus.OK,"Maintenance cost rejected",costs.reject(id,input.note(),MaintenanceActor.from(auth)));
    }
    @GetMapping({"/equipment/{id}/cost-summary","/devices/{id}/cost-summary"})
    public SuccessResponse<EquipmentCostSummaryResponseDTO> summary(@PathVariable long id,Authentication auth,
            @RequestParam(required=false) Instant from,@RequestParam(required=false) Instant to) {
        return SuccessResponse.of(HttpStatus.OK,"Equipment maintenance cost summary",costs.summary(id,from,to,MaintenanceActor.from(auth)));
    }
}
