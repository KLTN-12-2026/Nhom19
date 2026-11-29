package com.example.device_maintenance_backend.controller;

import com.example.device_maintenance_backend.api.ApiPaths;
import com.example.device_maintenance_backend.dto.response.AccountResponseDTO;
import com.example.device_maintenance_backend.dto.response.DeviceResponseDTO;
import com.example.device_maintenance_backend.entity.UploadedImage;
import com.example.device_maintenance_backend.response.SuccessResponse;
import com.example.device_maintenance_backend.security.MaintenanceActor;
import com.example.device_maintenance_backend.service.ProfileDeviceImageService;
import org.springframework.http.*;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
public class ProfileDeviceImageController {
    private final ProfileDeviceImageService images;
    public ProfileDeviceImageController(ProfileDeviceImageService images) { this.images = images; }

    @PostMapping(value = ApiPaths.V1 + "/auth/me/avatar", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<SuccessResponse<AccountResponseDTO>> avatar(Authentication auth, @RequestParam("file") MultipartFile file) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(SuccessResponse.of(HttpStatus.OK,
                "Avatar updated", images.uploadAvatar(MaintenanceActor.from(auth).userId(), file)));
    }

    @GetMapping(ApiPaths.V1 + "/accounts/{id}/avatar")
    public ResponseEntity<byte[]> avatar(@PathVariable long id) { return response(images.avatar(id)); }

    @PostMapping(value = ApiPaths.V1 + "/devices/{id}/image", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public SuccessResponse<DeviceResponseDTO> deviceImage(@PathVariable long id, @RequestParam("file") MultipartFile file) {
        return SuccessResponse.of(HttpStatus.OK, "Device image updated", images.uploadDeviceImage(id, file));
    }

    @GetMapping(ApiPaths.V1 + "/devices/{id}/image")
    public ResponseEntity<byte[]> deviceImage(@PathVariable long id, Authentication auth) {
        return response(images.deviceImage(id, MaintenanceActor.from(auth)));
    }

    private ResponseEntity<byte[]> response(UploadedImage image) {
        return ResponseEntity.ok().contentType(MediaType.parseMediaType(image.getContentType()))
                .cacheControl(CacheControl.noStore()).header("X-Content-Type-Options", "nosniff")
                .contentLength(image.getContent().length).body(image.getContent());
    }
}
