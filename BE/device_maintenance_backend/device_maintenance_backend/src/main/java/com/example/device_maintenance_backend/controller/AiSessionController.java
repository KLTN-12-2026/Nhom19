package com.example.device_maintenance_backend.controller;

import com.example.device_maintenance_backend.api.ApiPaths;
import com.example.device_maintenance_backend.dto.request.CreateAiSessionRequestDTO;
import com.example.device_maintenance_backend.dto.response.AiSessionResponseDTO;
import com.example.device_maintenance_backend.dto.response.AiSessionSummaryResponseDTO;
import com.example.device_maintenance_backend.dto.response.AiSessionDetailResponseDTO;
import com.example.device_maintenance_backend.dto.response.AiMessageResponseDTO;
import com.example.device_maintenance_backend.entity.AiSession;
import java.util.List;
import com.example.device_maintenance_backend.response.SuccessResponse;
import com.example.device_maintenance_backend.security.MaintenanceActor;
import com.example.device_maintenance_backend.service.AiSessionService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(ApiPaths.V1 + "/ai/sessions")
public class AiSessionController {
    private final AiSessionService sessions;

    public AiSessionController(AiSessionService sessions) { this.sessions = sessions; }

    @GetMapping
    public SuccessResponse<List<AiSessionSummaryResponseDTO>> list(
            @RequestParam(required = false) Long equipmentId,
            @RequestParam(required = false) AiSession.Status status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size, Authentication authentication) {
        return SuccessResponse.paged("AI sessions retrieved",
                sessions.list(equipmentId, status, page, size, MaintenanceActor.from(authentication)));
    }

    @GetMapping("/{sessionId}")
    public SuccessResponse<AiSessionDetailResponseDTO> detail(@PathVariable long sessionId, Authentication authentication) {
        return SuccessResponse.of(HttpStatus.OK, "AI session retrieved",
                sessions.detail(sessionId, MaintenanceActor.from(authentication)));
    }

    @GetMapping("/{sessionId}/messages")
    public SuccessResponse<List<AiMessageResponseDTO>> history(@PathVariable long sessionId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size, Authentication authentication) {
        return SuccessResponse.paged("AI conversation history retrieved",
                sessions.history(sessionId, page, size, MaintenanceActor.from(authentication)));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SuccessResponse<AiSessionResponseDTO> create(
            @Valid @RequestBody CreateAiSessionRequestDTO request, Authentication authentication) {
        return SuccessResponse.of(HttpStatus.CREATED, "AI session created",
                sessions.create(request, MaintenanceActor.from(authentication)));
    }
}
