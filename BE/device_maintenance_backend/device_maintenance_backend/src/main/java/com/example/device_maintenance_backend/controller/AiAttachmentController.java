package com.example.device_maintenance_backend.controller;
import com.example.device_maintenance_backend.api.ApiPaths;
import com.example.device_maintenance_backend.dto.response.AiImageAnalysisResponseDTO;
import com.example.device_maintenance_backend.response.SuccessResponse;
import com.example.device_maintenance_backend.security.MaintenanceActor;
import com.example.device_maintenance_backend.service.*;
import org.springframework.http.*;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
@RestController
@RequestMapping(ApiPaths.V1+"/ai/sessions/{sessionId}")
public class AiAttachmentController {
    private final AiAttachmentService attachments; private final AiSessionService sessions;
    public AiAttachmentController(AiAttachmentService attachments,AiSessionService sessions){this.attachments=attachments;this.sessions=sessions;}
    @PostMapping(value="/attachments",consumes=MediaType.MULTIPART_FORM_DATA_VALUE)
    public SuccessResponse<AiImageAnalysisResponseDTO> upload(@PathVariable long sessionId,@RequestPart("file") MultipartFile file,
            @RequestParam(required=false) String message,Authentication auth){
        return SuccessResponse.of(HttpStatus.OK,"AI image analysis completed",attachments.send(sessionId,message,file,MaintenanceActor.from(auth)));
    }
    @GetMapping("/attachments/{attachmentId}")
    public ResponseEntity<byte[]> download(@PathVariable long sessionId,@PathVariable long attachmentId,Authentication auth){
        var image=sessions.image(sessionId,attachmentId,MaintenanceActor.from(auth));
        return ResponseEntity.ok().contentType(MediaType.parseMediaType(image.contentType()))
                .cacheControl(CacheControl.noStore()).header("X-Content-Type-Options","nosniff").body(image.bytes());
    }
}
