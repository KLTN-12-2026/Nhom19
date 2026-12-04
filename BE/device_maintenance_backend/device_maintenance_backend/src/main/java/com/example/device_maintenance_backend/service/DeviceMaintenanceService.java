package com.example.device_maintenance_backend.service;

import com.example.device_maintenance_backend.dto.response.DeviceMaintenanceResponseDTO;
import com.example.device_maintenance_backend.repository.MaintenanceRequestRepository;
import org.springframework.data.domain.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional(readOnly = true)
public class DeviceMaintenanceService {
    private final DeviceService devices;
    private final MaintenanceRequestRepository requests;
    public DeviceMaintenanceService(DeviceService devices, MaintenanceRequestRepository requests) {
        this.devices = devices;
        this.requests = requests;
    }

    public Page<DeviceMaintenanceResponseDTO> history(long deviceId, int page, int size) {
        if (page < 0 || size < 1 || size > 100) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid pagination parameters");
        }
        devices.requireDevice(deviceId);
        return requests.findByDeviceId(deviceId, PageRequest.of(page, size,
                Sort.by(Sort.Order.desc("createdAt"), Sort.Order.desc("id")))).map(DeviceMaintenanceResponseDTO::from);
    }
}
