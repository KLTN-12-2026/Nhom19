package com.example.device_maintenance_backend.controller;

import com.example.device_maintenance_backend.api.ApiPaths;
import com.example.device_maintenance_backend.dto.request.*;
import com.example.device_maintenance_backend.dto.response.*;
import com.example.device_maintenance_backend.entity.MaintenanceRequest.*;
import com.example.device_maintenance_backend.response.SuccessResponse;
import com.example.device_maintenance_backend.security.MaintenanceActor;
import com.example.device_maintenance_backend.service.MaintenanceRequestService;
import com.example.device_maintenance_backend.service.MaintenanceRequestService.Action;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping(ApiPaths.V1+"/maintenance-requests")
public class MaintenanceRequestController {
    private final MaintenanceRequestService requests;
    public MaintenanceRequestController(MaintenanceRequestService requests) { this.requests=requests; }

    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    public SuccessResponse<MaintenanceRequestResponseDTO> create(@Valid @RequestBody CreateMaintenanceRequestDTO input, Authentication auth) {
        return SuccessResponse.of(HttpStatus.CREATED,"Maintenance request created",requests.create(input,MaintenanceActor.from(auth)));
    }

    @GetMapping
    public SuccessResponse<List<MaintenanceRequestResponseDTO>> list(Authentication auth,
            @RequestParam(required=false) String search, @RequestParam(required=false) Status status,
            @RequestParam(required=false) Long equipmentId,
            @RequestParam(required=false) String equipmentName,
            @RequestParam(required=false) RequestType requestType,
            @RequestParam(defaultValue="0") int page, @RequestParam(defaultValue="10") int size) {
        return SuccessResponse.paged("Maintenance requests retrieved",requests.list(MaintenanceActor.from(auth),false,
                search,status,equipmentId,requestType,page,size,equipmentName));
    }

    @GetMapping("/my")
    public SuccessResponse<List<MaintenanceRequestResponseDTO>> mine(Authentication auth,
            @RequestParam(required=false) String search, @RequestParam(required=false) Status status,
            @RequestParam(required=false) Long equipmentId,
            @RequestParam(required=false) String equipmentName,
            @RequestParam(required=false) RequestType requestType,
            @RequestParam(defaultValue="0") int page, @RequestParam(defaultValue="10") int size) {
        return SuccessResponse.paged("My maintenance requests",requests.list(MaintenanceActor.from(auth),true,
                search,status,equipmentId,requestType,page,size,equipmentName));
    }

    @GetMapping("/{id}")
    public SuccessResponse<MaintenanceRequestResponseDTO> detail(@PathVariable long id,Authentication auth) {
        return ok(requests.detail(id,MaintenanceActor.from(auth)));
    }

    @PutMapping("/{id}")
    public SuccessResponse<MaintenanceRequestResponseDTO> update(@PathVariable long id,
            @Valid @RequestBody UpdateMaintenanceRequestDTO input,Authentication auth) {
        return ok(requests.update(id,input,MaintenanceActor.from(auth)));
    }

    @PostMapping("/{id}/self-resolve")
    public SuccessResponse<MaintenanceRequestResponseDTO> selfResolve(@PathVariable long id,
            @Valid @RequestBody(required=false) MaintenanceNoteRequestDTO input,Authentication auth) {
        return act(id,Action.SELF_RESOLVE,input,auth);
    }
    @PostMapping("/{id}/escalate")
    public SuccessResponse<MaintenanceRequestResponseDTO> escalate(@PathVariable long id,
            @Valid @RequestBody(required=false) MaintenanceNoteRequestDTO input,Authentication auth) {
        return act(id,Action.ESCALATE,input,auth);
    }
    @PostMapping("/{id}/accept")
    public SuccessResponse<MaintenanceRequestResponseDTO> accept(@PathVariable long id,
            @Valid @RequestBody(required=false) MaintenanceNoteRequestDTO input,Authentication auth) {
        return act(id,Action.ACCEPT,input,auth);
    }
    @PostMapping("/{id}/assign")
    public SuccessResponse<MaintenanceRequestResponseDTO> assign(@PathVariable long id,
            @Valid @RequestBody AssignMaintenanceRequestDTO input,Authentication auth) {
        return ok(requests.assign(id,input,false,MaintenanceActor.from(auth)));
    }
    @PostMapping("/{id}/reassign")
    public SuccessResponse<MaintenanceRequestResponseDTO> reassign(@PathVariable long id,
            @Valid @RequestBody AssignMaintenanceRequestDTO input,Authentication auth) {
        return ok(requests.assign(id,input,true,MaintenanceActor.from(auth)));
    }
    @PatchMapping("/{id}/status")
    public SuccessResponse<MaintenanceRequestResponseDTO> progress(@PathVariable long id,
            @Valid @RequestBody MaintenanceStatusRequestDTO input,Authentication auth) {
        return ok(requests.progress(id,input,MaintenanceActor.from(auth)));
    }
    @PostMapping("/{id}/resolve")
    public SuccessResponse<MaintenanceRequestResponseDTO> resolve(@PathVariable long id,
            @Valid @RequestBody ResolveMaintenanceRequestDTO input,Authentication auth) {
        return ok(requests.resolve(id,input,MaintenanceActor.from(auth)));
    }
    @PostMapping("/{id}/confirm")
    public SuccessResponse<MaintenanceRequestResponseDTO> confirm(@PathVariable long id,
            @Valid @RequestBody(required=false) MaintenanceNoteRequestDTO input,Authentication auth) {
        return act(id,Action.CONFIRM,input,auth);
    }
    @PostMapping("/{id}/reopen")
    public SuccessResponse<MaintenanceRequestResponseDTO> reopen(@PathVariable long id,
            @Valid @RequestBody(required=false) MaintenanceNoteRequestDTO input,Authentication auth) {
        return act(id,Action.REOPEN,input,auth);
    }
    @PostMapping("/{id}/cancel")
    public SuccessResponse<MaintenanceRequestResponseDTO> cancel(@PathVariable long id,
            @Valid @RequestBody(required=false) MaintenanceNoteRequestDTO input,Authentication auth) {
        return act(id,Action.CANCEL,input,auth);
    }

    @GetMapping("/{id}/timeline")
    public SuccessResponse<List<MaintenanceTimelineResponseDTO>> timeline(@PathVariable long id,Authentication auth,
            @RequestParam(defaultValue="0") int page,@RequestParam(defaultValue="10") int size) {
        return SuccessResponse.paged("Maintenance timeline",requests.timeline(id,MaintenanceActor.from(auth),page,size));
    }

    private SuccessResponse<MaintenanceRequestResponseDTO> act(long id,Action action,MaintenanceNoteRequestDTO input,Authentication auth) {
        return ok(requests.action(id,action,input==null ? null : input.note(),MaintenanceActor.from(auth)));
    }
    private SuccessResponse<MaintenanceRequestResponseDTO> ok(MaintenanceRequestResponseDTO result) {
        return SuccessResponse.of(HttpStatus.OK,"Maintenance request retrieved or updated",result);
    }
}
