package com.example.device_maintenance_backend.controller;

import com.example.device_maintenance_backend.api.ApiPaths;
import com.example.device_maintenance_backend.dto.request.*;
import com.example.device_maintenance_backend.dto.response.*;
import com.example.device_maintenance_backend.entity.MaintenanceSchedule.Status;
import com.example.device_maintenance_backend.response.SuccessResponse;
import com.example.device_maintenance_backend.security.MaintenanceActor;
import com.example.device_maintenance_backend.service.MaintenanceScheduleService;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.time.Instant;
import java.util.List;

@RestController
@RequestMapping(ApiPaths.V1+"/maintenance-schedules")
public class MaintenanceScheduleController {
    private final MaintenanceScheduleService schedules;
    private final com.example.device_maintenance_backend.service.PersonalCalendarService personalCalendar;
    public MaintenanceScheduleController(MaintenanceScheduleService schedules,com.example.device_maintenance_backend.service.PersonalCalendarService personalCalendar) { this.schedules=schedules;this.personalCalendar=personalCalendar; }

    @GetMapping
    public SuccessResponse<List<MaintenanceScheduleResponseDTO>> list(@RequestParam(required=false) Status status,
            @RequestParam(required=false) Long equipmentId,@RequestParam(defaultValue="0") int page,@RequestParam(defaultValue="10") int size) {
        return SuccessResponse.paged("Maintenance schedules retrieved",schedules.list(status,equipmentId,page,size));
    }
    @GetMapping("/{id}")
    public SuccessResponse<MaintenanceScheduleResponseDTO> detail(@PathVariable long id) {
        return SuccessResponse.of(HttpStatus.OK,"Maintenance schedule retrieved",schedules.detail(id));
    }
    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    public SuccessResponse<MaintenanceScheduleResponseDTO> create(@Valid @RequestBody MaintenanceScheduleRequestDTO input,Authentication auth) {
        return SuccessResponse.of(HttpStatus.CREATED,"Maintenance schedule created",schedules.create(input,MaintenanceActor.from(auth)));
    }
    @PutMapping("/{id}")
    public SuccessResponse<MaintenanceScheduleResponseDTO> update(@PathVariable long id,
            @Valid @RequestBody MaintenanceScheduleRequestDTO input,Authentication auth) {
        return SuccessResponse.of(HttpStatus.OK,"Maintenance schedule updated",schedules.update(id,input,MaintenanceActor.from(auth)));
    }
    @DeleteMapping("/{id}")
    public SuccessResponse<Void> deactivate(@PathVariable long id,Authentication auth) {
        schedules.deactivate(id,MaintenanceActor.from(auth));
        return SuccessResponse.of(HttpStatus.OK,"Maintenance schedule stopped",null);
    }
    @PatchMapping("/{id}/status")
    public SuccessResponse<MaintenanceScheduleResponseDTO> status(@PathVariable long id,
            @Valid @RequestBody MaintenanceScheduleStatusRequestDTO input,Authentication auth) {
        return SuccessResponse.of(HttpStatus.OK,"Maintenance schedule status updated",schedules.status(id,input.status(),MaintenanceActor.from(auth)));
    }
    @GetMapping("/calendar")
    public SuccessResponse<List<PersonalCalendarEventDTO>> calendar(@RequestParam Instant from,@RequestParam Instant to,
            @RequestParam(required=false) Long equipmentId,Authentication auth) {
        return SuccessResponse.of(HttpStatus.OK,"Personal work calendar",personalCalendar.calendar(from,to,equipmentId,MaintenanceActor.from(auth)));
    }
    @GetMapping("/upcoming")
    public SuccessResponse<List<MaintenanceScheduleDueResponseDTO>> upcoming(@RequestParam(defaultValue="7") int days,
            @RequestParam(required=false) Long equipmentId,@RequestParam(defaultValue="0") int page,@RequestParam(defaultValue="10") int size) {
        return SuccessResponse.paged("Upcoming maintenance",schedules.upcoming(days,equipmentId,page,size));
    }
    @GetMapping("/overdue")
    public SuccessResponse<List<MaintenanceScheduleDueResponseDTO>> overdue(@RequestParam(required=false) Long equipmentId,
            @RequestParam(defaultValue="0") int page,@RequestParam(defaultValue="10") int size) {
        return SuccessResponse.paged("Overdue maintenance",schedules.overdue(equipmentId,page,size));
    }
    @PostMapping("/{id}/generate-request")
    public ResponseEntity<SuccessResponse<MaintenanceRequestResponseDTO>> generate(@PathVariable long id,
            @Valid @RequestBody(required=false) GenerateScheduleRequestDTO input,Authentication auth) {
        var result=schedules.generate(id,input,MaintenanceActor.from(auth));
        HttpStatus status=result.created() ? HttpStatus.CREATED : HttpStatus.OK;
        return ResponseEntity.status(status).body(SuccessResponse.of(status,
                result.created() ? "Preventive request generated" : "Occurrence already generated",result.request()));
    }
}
