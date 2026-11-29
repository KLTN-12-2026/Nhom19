package com.example.device_maintenance_backend.dto.response;

import com.example.device_maintenance_backend.entity.Device;
import com.example.device_maintenance_backend.entity.DeviceStatus;

public record DeviceResponseDTO(Long id, String code, String name, String description, String location,
                                Long categoryId, String categoryName, Long technicianId, DeviceStatus status, Long locationId,
                                String technicianFullName,Long ownerId,String ownerFullName, String imageUrl) {
    public static DeviceResponseDTO from(Device device) {
        var technician=device.getTechnician();
        String technicianName=technician==null ? null : technician.getFullName();
        if(technician!=null && (technicianName==null || technicianName.isBlank()))technicianName=technician.getUserName();
        var owner=device.getOwner();
        String ownerName=owner==null ? null : owner.getFullName();
        if(owner!=null && (ownerName==null || ownerName.isBlank()))ownerName=owner.getUserName();
        return new DeviceResponseDTO(device.getId(), device.getCode(), device.getName(), device.getDescription(),
                device.getLocation(), device.getCategory().getId(), device.getCategory().getName(),
                technician == null ? null : technician.getUserId(), device.getStatus(), device.getLocationId(),technicianName,
                owner==null ? null : owner.getUserId(),ownerName,device.getImageUrl());
    }
}
