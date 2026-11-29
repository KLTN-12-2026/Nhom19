package com.example.device_maintenance_backend.controller;

import com.example.device_maintenance_backend.api.ApiPaths;
import com.example.device_maintenance_backend.dto.response.AccountResponseDTO;
import com.example.device_maintenance_backend.response.SuccessResponse;
import com.example.device_maintenance_backend.security.TokenRevocationService;
import com.example.device_maintenance_backend.service.AccountService;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.authentication.InsufficientAuthenticationException;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(ApiPaths.V1 + "/auth")
public class AccountController {
    private final AccountService accounts;
    private final TokenRevocationService tokens;

    public AccountController(AccountService accounts, TokenRevocationService tokens) {
        this.accounts = accounts;
        this.tokens = tokens;
    }

    @GetMapping("/me")
    public ResponseEntity<SuccessResponse<AccountResponseDTO>> me(Authentication authentication) {
        // Spring MVC resolves this Authentication from the current SecurityContext.
        long userId;
        try {
            userId = Long.parseLong(authentication.getName());
            if (userId <= 0) throw new NumberFormatException();
        } catch (NumberFormatException exception) {
            throw new InsufficientAuthenticationException("Invalid token subject");
        }
        return ResponseEntity.ok().cacheControl(CacheControl.noStore())
                .body(SuccessResponse.of(HttpStatus.OK, "Current account", accounts.getById(userId)));
    }

    @PostMapping("/logout")
    public ResponseEntity<SuccessResponse<Void>> logout(Authentication authentication) {
        tokens.revoke(((JwtAuthenticationToken) authentication).getToken());
        return ResponseEntity.ok().cacheControl(CacheControl.noStore())
                .body(SuccessResponse.of(HttpStatus.OK, "Logout successful", null));
    }

    @PutMapping("/me")
    public ResponseEntity<SuccessResponse<AccountResponseDTO>> updateMe(Authentication authentication,
            @jakarta.validation.Valid @RequestBody com.example.device_maintenance_backend.dto.request.UpdateProfileRequestDTO input) {
        long actorId=Long.parseLong(authentication.getName());
        return ResponseEntity.ok().cacheControl(CacheControl.noStore())
                .body(SuccessResponse.of(HttpStatus.OK,"Profile updated",accounts.updateOwnProfile(actorId,input)));
    }

    @PostMapping("/me/password/verify")
    public ResponseEntity<SuccessResponse<java.util.Map<String, Boolean>>> verifyPassword(Authentication auth,
            @jakarta.validation.Valid @RequestBody com.example.device_maintenance_backend.dto.request.VerifyPasswordRequestDTO request) {
        boolean valid = accounts.verifyPassword(Long.parseLong(auth.getName()), request.currentPassword());
        return ResponseEntity.ok().cacheControl(CacheControl.noStore())
                .body(SuccessResponse.of(HttpStatus.OK, "Password checked", java.util.Map.of("valid", valid)));
    }

    @PutMapping("/me/password")
    public ResponseEntity<SuccessResponse<Void>> changePassword(Authentication auth,
            @jakarta.validation.Valid @RequestBody com.example.device_maintenance_backend.dto.request.ChangePasswordRequestDTO request) {
        accounts.changePassword(Long.parseLong(auth.getName()), request);
        return ResponseEntity.ok().cacheControl(CacheControl.noStore())
                .body(SuccessResponse.of(HttpStatus.OK, "Password changed. Please sign in again", null));
    }
}
