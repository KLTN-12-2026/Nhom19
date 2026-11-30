package com.example.device_maintenance_backend.controller;

import com.example.device_maintenance_backend.api.ApiPaths;
import com.example.device_maintenance_backend.dto.response.TechnicalDocumentResponseDTO;
import com.example.device_maintenance_backend.response.SuccessResponse;
import com.example.device_maintenance_backend.service.TechnicalDocumentService;
import com.example.device_maintenance_backend.service.DeviceService;
import com.example.device_maintenance_backend.security.MaintenanceActor;
import org.springframework.http.*;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.nio.charset.StandardCharsets;
import java.util.List;

@RestController
@RequestMapping(ApiPaths.V1 + "/devices/{deviceId}/documents")
public class TechnicalDocumentController {
    private final TechnicalDocumentService documents;
    private final DeviceService devices;
    public TechnicalDocumentController(TechnicalDocumentService documents,DeviceService devices) { this.documents = documents;this.devices=devices; }

    @GetMapping
    public SuccessResponse<List<TechnicalDocumentResponseDTO>> list(@PathVariable long deviceId,
            @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int size,Authentication auth) {
        devices.detail(deviceId,MaintenanceActor.from(auth));
        return SuccessResponse.paged("Technical documents retrieved", documents.list(deviceId, page, size));
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public SuccessResponse<TechnicalDocumentResponseDTO> upload(@PathVariable long deviceId,
            @RequestParam("file") MultipartFile file, Authentication authentication) {
        return SuccessResponse.of(HttpStatus.CREATED, "Technical document uploaded",
                documents.upload(deviceId, Long.parseLong(authentication.getName()), file));
    }

    @GetMapping("/{documentId}/download")
    public ResponseEntity<byte[]> download(@PathVariable long deviceId, @PathVariable long documentId,Authentication auth) {
        devices.detail(deviceId,MaintenanceActor.from(auth));
        var document = documents.download(deviceId, documentId);
        return ResponseEntity.ok().contentType(MediaType.APPLICATION_OCTET_STREAM)
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment()
                        .filename(document.fileName(), StandardCharsets.UTF_8).build().toString())
                .header("X-Content-Type-Options", "nosniff")
                .cacheControl(CacheControl.noStore()).contentLength(document.content().length).body(document.content());
    }

    @DeleteMapping("/{documentId}")
    public SuccessResponse<Void> delete(@PathVariable long deviceId, @PathVariable long documentId) {
        documents.delete(deviceId, documentId);
        return SuccessResponse.of(HttpStatus.OK, "Technical document deleted", null);
    }
}
