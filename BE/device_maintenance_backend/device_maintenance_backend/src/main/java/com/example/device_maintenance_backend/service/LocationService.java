package com.example.device_maintenance_backend.service;

import com.example.device_maintenance_backend.dto.request.LocationRequestDTO;
import com.example.device_maintenance_backend.dto.response.LocationResponseDTO;
import com.example.device_maintenance_backend.dto.response.DeviceResponseDTO;
import com.example.device_maintenance_backend.entity.Location;
import com.example.device_maintenance_backend.repository.LocationRepository;
import com.example.device_maintenance_backend.repository.DeviceRepository;
import org.springframework.data.domain.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional(readOnly = true)
public class LocationService {
    private final AuditLogService auditLog;
    private final LocationRepository locations;
    private final DeviceRepository equipment;
    private final DeviceService devices;

    public LocationService(LocationRepository locations, DeviceRepository equipment, DeviceService devices,AuditLogService auditLog) {
        this.auditLog=auditLog;
        this.locations = locations;
        this.equipment = equipment;
        this.devices = devices;
    }

    public Page<LocationResponseDTO> list(Boolean active, int page, int size) {
        if (page < 0 || size < 1 || size > 100) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid pagination parameters");
        }
        var pageable = PageRequest.of(page, size, Sort.by("id").descending());
        var result = active == null ? locations.findAll(pageable) : locations.findByActive(active, pageable);
        return result.map(LocationResponseDTO::from);
    }

    public LocationResponseDTO detail(long id) {
        validateId(id);
        return LocationResponseDTO.from(locations.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Location not found")));
    }

    @Transactional
    public LocationResponseDTO create(LocationRequestDTO request) {
        var location = new Location(request.name(), request.description(), request.active() == null || request.active());
        return LocationResponseDTO.from(locations.saveAndFlush(location));
    }

    @Transactional
    public LocationResponseDTO update(long id, LocationRequestDTO request) {
        var location = requireForUpdate(id);
        location.update(request.name(), request.description(), request.active());
        locations.saveAndFlush(location);
        equipment.synchronizeLocationName(id, location.getName());
        return LocationResponseDTO.from(location);
    }

    @Transactional
    public void deactivate(long id) {
        var location = requireForUpdate(id);
        location.deactivate();
        locations.saveAndFlush(location);
    }

    @Transactional
    public DeviceResponseDTO transfer(long deviceId, long locationId) {
        // Use the same lock order as rename: location first, equipment second.
        var location = requireForUpdate(locationId);
        if (!location.isActive()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Location is inactive");
        var device = devices.requireDeviceForUpdate(deviceId);
        var before=auditLog.snapshot(device);
        device.moveTo(location);
        var saved=equipment.saveAndFlush(device);
        auditLog.record(saved,before,"Điều chuyển thiết bị",null);
        return DeviceResponseDTO.from(saved);
    }

    private Location requireForUpdate(long id) {
        validateId(id);
        return locations.findForUpdate(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Location not found"));
    }

    private void validateId(long id) {
        if (id <= 0) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid location id");
    }
}
