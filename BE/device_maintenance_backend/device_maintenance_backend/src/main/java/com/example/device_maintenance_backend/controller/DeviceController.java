package com.example.device_maintenance_backend.controller;

import com.example.device_maintenance_backend.api.ApiPaths;
import com.example.device_maintenance_backend.dto.response.DeviceResponseDTO;
import com.example.device_maintenance_backend.response.SuccessResponse;
import com.example.device_maintenance_backend.service.DeviceService;
import com.example.device_maintenance_backend.service.DeviceMaintenanceService;
import com.example.device_maintenance_backend.dto.response.DeviceMaintenanceResponseDTO;
import com.example.device_maintenance_backend.dto.request.CreateDeviceRequestDTO;
import com.example.device_maintenance_backend.dto.request.UpdateDeviceRequestDTO;
import com.example.device_maintenance_backend.dto.request.DeviceStatusRequestDTO;
import com.example.device_maintenance_backend.entity.DeviceStatus;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import com.example.device_maintenance_backend.security.MaintenanceActor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping(ApiPaths.V1 + "/devices")
public class DeviceController {
    private final DeviceService devices;
    private final DeviceMaintenanceService maintenance;
    public DeviceController(DeviceService devices, DeviceMaintenanceService maintenance) {
        this.devices = devices;
        this.maintenance = maintenance;
    }

    @GetMapping
    public SuccessResponse<List<DeviceResponseDTO>> list(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Long technicianId,
            @RequestParam(required = false) Long ownerId,
            @RequestParam(required = false) String location,
            @RequestParam(required = false) DeviceStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size, Authentication auth) {
        return SuccessResponse.paged("Devices retrieved", devices.search(search, categoryId, technicianId, location, status, page, size,MaintenanceActor.from(auth),ownerId));
    }

    @GetMapping("/{id}")
    public SuccessResponse<DeviceResponseDTO> detail(@PathVariable long id,Authentication auth) {
        return SuccessResponse.of(HttpStatus.OK, "Device retrieved", devices.detail(id,MaintenanceActor.from(auth)));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SuccessResponse<DeviceResponseDTO> create(@Valid @RequestBody CreateDeviceRequestDTO request,Authentication auth) {
        return SuccessResponse.of(HttpStatus.CREATED, "Device created", devices.create(request,MaintenanceActor.from(auth).userId()));
    }

    @PutMapping("/{id}")
    public SuccessResponse<DeviceResponseDTO> update(@PathVariable long id, @Valid @RequestBody UpdateDeviceRequestDTO request) {
        return SuccessResponse.of(HttpStatus.OK, "Device updated", devices.update(id, request));
    }

    @PatchMapping("/{id}/status")
    public SuccessResponse<DeviceResponseDTO> status(@PathVariable long id, @Valid @RequestBody DeviceStatusRequestDTO request) {
        return SuccessResponse.of(HttpStatus.OK, "Device status updated", devices.changeStatus(id, request.status()));
    }

    @DeleteMapping("/{id}")
    public SuccessResponse<Void> delete(@PathVariable long id) {
        devices.delete(id);
        return SuccessResponse.of(HttpStatus.OK, "Device deleted", null);
    }

    @GetMapping("/{id}/maintenance-history")
    public SuccessResponse<List<DeviceMaintenanceResponseDTO>> history(@PathVariable long id,
            @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int size) {
        return SuccessResponse.paged("Device maintenance history", maintenance.history(id, page, size));
    }
}
