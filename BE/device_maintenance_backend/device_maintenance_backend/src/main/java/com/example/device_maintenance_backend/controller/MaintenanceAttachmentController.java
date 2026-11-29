package com.example.device_maintenance_backend.controller;

import com.example.device_maintenance_backend.api.ApiPaths;
import com.example.device_maintenance_backend.dto.response.MaintenanceAttachmentResponseDTO;
import com.example.device_maintenance_backend.response.SuccessResponse;
import com.example.device_maintenance_backend.security.MaintenanceActor;
import com.example.device_maintenance_backend.service.MaintenanceAttachmentService;
import org.springframework.http.*;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.nio.charset.StandardCharsets;
import java.util.List;

@RestController
@RequestMapping(ApiPaths.V1+"/maintenance-requests/{id}/attachments")
public class MaintenanceAttachmentController {
    private final MaintenanceAttachmentService attachments;
    public MaintenanceAttachmentController(MaintenanceAttachmentService attachments) { this.attachments=attachments; }

    @GetMapping
    public SuccessResponse<List<MaintenanceAttachmentResponseDTO>> list(@PathVariable long id,Authentication auth,
            @RequestParam(defaultValue="0") int page,@RequestParam(defaultValue="20") int size) {
        return SuccessResponse.paged("Request attachments",attachments.list(id,MaintenanceActor.from(auth),page,size));
    }
    @PostMapping(consumes=MediaType.MULTIPART_FORM_DATA_VALUE) @ResponseStatus(HttpStatus.CREATED)
    public SuccessResponse<MaintenanceAttachmentResponseDTO> upload(@PathVariable long id,Authentication auth,@RequestParam("file") MultipartFile file) {
        return SuccessResponse.of(HttpStatus.CREATED,"Attachment uploaded",attachments.upload(id,MaintenanceActor.from(auth),file));
    }
    @DeleteMapping("/{attachmentId}")
    public SuccessResponse<Void> delete(@PathVariable long id,@PathVariable long attachmentId,Authentication auth) {
        attachments.delete(id,attachmentId,MaintenanceActor.from(auth));
        return SuccessResponse.of(HttpStatus.OK,"Attachment deleted",null);
    }
    @GetMapping("/{attachmentId}/download")
    public ResponseEntity<byte[]> download(@PathVariable long id,@PathVariable long attachmentId,Authentication auth) {
        var file=attachments.download(id,attachmentId,MaintenanceActor.from(auth));
        return ResponseEntity.ok().contentType(MediaType.APPLICATION_OCTET_STREAM)
                .header(HttpHeaders.CONTENT_DISPOSITION,ContentDisposition.attachment().filename(file.fileName(),StandardCharsets.UTF_8).build().toString())
                .header("X-Content-Type-Options","nosniff").cacheControl(CacheControl.noStore())
                .contentLength(file.bytes().length).body(file.bytes());
    }
}
