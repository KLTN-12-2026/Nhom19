package com.example.device_maintenance_backend.controller;

import com.example.device_maintenance_backend.api.ApiPaths;
import com.example.device_maintenance_backend.dto.request.TransferDeviceLocationRequestDTO;
import com.example.device_maintenance_backend.dto.response.DeviceResponseDTO;
import com.example.device_maintenance_backend.response.SuccessResponse;
import com.example.device_maintenance_backend.service.LocationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(ApiPaths.V1)
public class DeviceLocationController {
    private final LocationService locations;
    public DeviceLocationController(LocationService locations) { this.locations = locations; }

    @PatchMapping({"/equipment/{id}/location", "/devices/{id}/location"})
    public SuccessResponse<DeviceResponseDTO> transfer(@PathVariable long id,
            @Valid @RequestBody TransferDeviceLocationRequestDTO request) {
        return SuccessResponse.of(HttpStatus.OK, "Device location updated", locations.transfer(id, request.locationId()));
    }
}
