package com.example.device_maintenance_backend.controller;

import com.example.device_maintenance_backend.api.ApiPaths;
import com.example.device_maintenance_backend.dto.request.BatchQrCodeRequestDTO;
import com.example.device_maintenance_backend.dto.response.DeviceResponseDTO;
import com.example.device_maintenance_backend.response.SuccessResponse;
import com.example.device_maintenance_backend.service.DeviceService;
import com.example.device_maintenance_backend.service.EquipmentQrCodeService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import com.example.device_maintenance_backend.security.MaintenanceActor;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(ApiPaths.V1)
public class EquipmentQrCodeController {
    private final EquipmentQrCodeService qrCodes;
    private final DeviceService devices;
    public EquipmentQrCodeController(EquipmentQrCodeService qrCodes, DeviceService devices) {
        this.qrCodes = qrCodes;
        this.devices = devices;
    }

    @PostMapping(value = {"/equipment/{id}/qr-code", "/devices/{id}/qr-code"}, produces = MediaType.IMAGE_PNG_VALUE)
    public ResponseEntity<byte[]> generate(@PathVariable long id, @RequestParam(defaultValue = "320") int size) {
        return png(id, size, false);
    }

    @GetMapping(value = {"/equipment/{id}/qr-code", "/devices/{id}/qr-code"}, produces = MediaType.IMAGE_PNG_VALUE)
    public ResponseEntity<byte[]> view(@PathVariable long id, @RequestParam(defaultValue = "320") int size,
                                      @RequestParam(defaultValue = "false") boolean download,Authentication auth) {
        devices.detail(id,MaintenanceActor.from(auth));
        return png(id, size, download);
    }

    @PostMapping(value = {"/equipment/qr-codes/batch", "/devices/qr-codes/batch"}, produces = "application/zip")
    public ResponseEntity<byte[]> batch(@Valid @RequestBody BatchQrCodeRequestDTO request,
                                      @RequestParam(defaultValue = "320") int size) {
        byte[] archive = qrCodes.batch(request.equipmentIds(), size);
        return ResponseEntity.ok().contentType(MediaType.parseMediaType("application/zip"))
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment().filename("equipment-qr-codes.zip").build().toString())
                .cacheControl(CacheControl.noStore()).contentLength(archive.length).body(archive);
    }

    @GetMapping({"/equipment/code/{code}", "/devices/code/{code}"})
    public SuccessResponse<DeviceResponseDTO> lookup(@PathVariable String code,Authentication auth) {
        return SuccessResponse.of(HttpStatus.OK, "Device retrieved", devices.detailByCode(code,MaintenanceActor.from(auth)));
    }

    // Query parameters also support codes with slashes or other reserved URL characters.
    @GetMapping({"/equipment/code", "/devices/code"})
    public SuccessResponse<DeviceResponseDTO> lookupQuery(@RequestParam String code,Authentication auth) {
        return lookup(code,auth);
    }

    private ResponseEntity<byte[]> png(long id, int size, boolean download) {
        byte[] image = qrCodes.png(id, size);
        var disposition = download ? ContentDisposition.attachment() : ContentDisposition.inline();
        return ResponseEntity.ok().contentType(MediaType.IMAGE_PNG)
                .header(HttpHeaders.CONTENT_DISPOSITION, disposition.filename("equipment-" + id + ".png").build().toString())
                .cacheControl(CacheControl.noStore()).contentLength(image.length).body(image);
    }
}
