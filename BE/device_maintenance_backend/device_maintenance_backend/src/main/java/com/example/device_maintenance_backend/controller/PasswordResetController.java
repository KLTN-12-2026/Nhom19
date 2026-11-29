package com.example.device_maintenance_backend.controller;

import com.example.device_maintenance_backend.api.ApiPaths;
import com.example.device_maintenance_backend.dto.request.PasswordResetRequests;
import com.example.device_maintenance_backend.response.SuccessResponse;
import com.example.device_maintenance_backend.service.PasswordResetService;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(ApiPaths.V1 + "/auth/password-reset")
public class PasswordResetController {
    private final PasswordResetService reset;
    public PasswordResetController(PasswordResetService reset) { this.reset=reset; }
    @PostMapping("/request")
    public ResponseEntity<SuccessResponse<PasswordResetService.Started>> start(@Valid @RequestBody PasswordResetRequests.Start request) {
        return response("Recovery started",reset.start(request.identifier()));
    }
    @PostMapping("/verify")
    public ResponseEntity<SuccessResponse<PasswordResetService.Verified>> verify(@Valid @RequestBody PasswordResetRequests.Verify request) {
        return response("OTP verified",reset.verify(request));
    }
    @PostMapping("/complete")
    public ResponseEntity<SuccessResponse<Void>> complete(@Valid @RequestBody PasswordResetRequests.Complete request) {
        reset.complete(request);
        return response("Password reset successfully",null);
    }
    private <T> ResponseEntity<SuccessResponse<T>> response(String message,T data) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(SuccessResponse.of(HttpStatus.OK,message,data));
    }
}
