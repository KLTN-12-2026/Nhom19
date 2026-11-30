package com.example.device_maintenance_backend.controller;

import com.example.device_maintenance_backend.api.ApiPaths;
import com.example.device_maintenance_backend.dto.request.SendAiMessageRequestDTO;
import com.example.device_maintenance_backend.dto.response.SendAiMessageResponseDTO;
import com.example.device_maintenance_backend.response.SuccessResponse;
import com.example.device_maintenance_backend.security.MaintenanceActor;
import com.example.device_maintenance_backend.service.AiMessageService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(ApiPaths.V1 + "/ai/sessions/{sessionId}/messages")
public class AiMessageController {
    private final AiMessageService messages;
    private final com.example.device_maintenance_backend.service.AiAttachmentService attachments;

    public AiMessageController(AiMessageService messages,com.example.device_maintenance_backend.service.AiAttachmentService attachments) { this.messages = messages; this.attachments=attachments; }

    @PostMapping(consumes="application/json")
    public SuccessResponse<SendAiMessageResponseDTO> send(@PathVariable long sessionId,
            @Valid @RequestBody SendAiMessageRequestDTO request, Authentication authentication) {
        return SuccessResponse.of(HttpStatus.OK, "AI response received",
                messages.send(sessionId, request, MaintenanceActor.from(authentication)));
    }
    @PostMapping(consumes="multipart/form-data")
    public SuccessResponse<com.example.device_maintenance_backend.dto.response.AiImageAnalysisResponseDTO> sendImage(@PathVariable long sessionId,
            @RequestPart("file") org.springframework.web.multipart.MultipartFile file,@RequestParam(required=false) String message,Authentication auth){
        return SuccessResponse.of(HttpStatus.OK,"AI image response received",attachments.send(sessionId,message,file,MaintenanceActor.from(auth)));
    }
}
