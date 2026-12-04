package com.example.device_maintenance_backend.controller;

import com.example.device_maintenance_backend.api.ApiPaths;
import com.example.device_maintenance_backend.dto.request.LocationRequestDTO;
import com.example.device_maintenance_backend.dto.response.LocationResponseDTO;
import com.example.device_maintenance_backend.response.SuccessResponse;
import com.example.device_maintenance_backend.service.LocationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping(ApiPaths.V1 + "/locations")
public class LocationController {
    private final LocationService locations;
    public LocationController(LocationService locations) { this.locations = locations; }

    @GetMapping
    public SuccessResponse<List<LocationResponseDTO>> list(@RequestParam(required = false) Boolean active,
            @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int size) {
        return SuccessResponse.paged("Locations retrieved", locations.list(active, page, size));
    }

    @GetMapping("/{id}")
    public SuccessResponse<LocationResponseDTO> detail(@PathVariable long id) {
        return SuccessResponse.of(HttpStatus.OK, "Location retrieved", locations.detail(id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SuccessResponse<LocationResponseDTO> create(@Valid @RequestBody LocationRequestDTO request) {
        return SuccessResponse.of(HttpStatus.CREATED, "Location created", locations.create(request));
    }

    @PutMapping("/{id}")
    public SuccessResponse<LocationResponseDTO> update(@PathVariable long id, @Valid @RequestBody LocationRequestDTO request) {
        return SuccessResponse.of(HttpStatus.OK, "Location updated", locations.update(id, request));
    }

    @DeleteMapping("/{id}")
    public SuccessResponse<Void> deactivate(@PathVariable long id) {
        locations.deactivate(id);
        return SuccessResponse.of(HttpStatus.OK, "Location deactivated", null);
    }
}
