package com.example.device_maintenance_backend.service;

import com.example.device_maintenance_backend.dto.response.AccountResponseDTO;
import com.example.device_maintenance_backend.dto.response.DeviceResponseDTO;
import com.example.device_maintenance_backend.entity.UploadedImage;
import com.example.device_maintenance_backend.repository.UploadedImageRepository;
import com.example.device_maintenance_backend.repository.UserRepository;
import com.example.device_maintenance_backend.security.MaintenanceActor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional(readOnly = true)
public class ProfileDeviceImageService {
    private final AuditLogService auditLog;
    private final UploadedImageRepository images;
    private final UserRepository users;
    private final DeviceService devices;
    private final ImageReaderService reader;

    public ProfileDeviceImageService(UploadedImageRepository images, UserRepository users,
                                     DeviceService devices, ImageReaderService reader,AuditLogService auditLog) {
        this.auditLog=auditLog;
        this.images = images;
        this.users = users;
        this.devices = devices;
        this.reader = reader;
    }

    @Transactional
    public AccountResponseDTO uploadAvatar(long userId, MultipartFile file) {
        var user = users.findForUpdate(userId).orElseThrow(this::missing);
        var image = images.saveAndFlush(reader.read(file));
        var before=auditLog.snapshot(user);
        String previous = user.getAvatarId();
        user.setAvatarId(image.getId());
        users.saveAndFlush(user);
        removePrevious(previous);
        auditLog.record(user,before,"Đổi ảnh đại diện",auditLog.actor(userId));
        return AccountResponseDTO.from(user);
    }

    public UploadedImage avatar(long userId) {
        var user = users.findById(userId).filter(value -> !value.isDeleted()).orElseThrow(this::missing);
        return image(user.getAvatarId());
    }

    @Transactional
    public DeviceResponseDTO uploadDeviceImage(long id, MultipartFile file) {
        var device = devices.requireDeviceForUpdate(id);
        var image = images.saveAndFlush(reader.read(file));
        var before=auditLog.snapshot(device);
        String previous = device.getImageId();
        device.setImageId(image.getId());
        images.flush();
        removePrevious(previous);
        auditLog.record(device,before,"Đổi ảnh thiết bị",null);
        return DeviceResponseDTO.from(device);
    }

    public UploadedImage deviceImage(long id, MaintenanceActor actor) {
        var device = devices.requireDevice(id);
        devices.checkOwnership(device, actor);
        return image(device.getImageId());
    }

    private UploadedImage image(String id) {
        if (id == null) throw missing();
        return images.findById(id).orElseThrow(this::missing);
    }
    private void removePrevious(String id) {
        if (id != null) {
            images.deleteById(id);
            images.flush();
        }
    }
    private ResponseStatusException missing() {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "Image or account not found");
    }
}
