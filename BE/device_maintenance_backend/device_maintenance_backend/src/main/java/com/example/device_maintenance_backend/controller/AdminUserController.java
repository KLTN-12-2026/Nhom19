package com.example.device_maintenance_backend.controller;

import com.example.device_maintenance_backend.api.ApiPaths;
import com.example.device_maintenance_backend.dto.request.CreateUserRequestDTO;
import com.example.device_maintenance_backend.dto.response.UserResponseDTO;
import com.example.device_maintenance_backend.response.SuccessResponse;
import com.example.device_maintenance_backend.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.security.core.Authentication;
import com.example.device_maintenance_backend.dto.request.UpdateUserRequestDTO;
import com.example.device_maintenance_backend.dto.request.AccountStatusRequestDTO;
import org.springframework.web.server.ResponseStatusException;
import com.example.device_maintenance_backend.dto.response.AccountResponseDTO;
import com.example.device_maintenance_backend.service.AccountService;
import java.util.List;

@RestController
@RequestMapping(ApiPaths.ADMIN_USERS)
public class AdminUserController {
    private final com.example.device_maintenance_backend.service.ApartmentService apartments;
    private final UserService users;
    private final AccountService accounts;

    public AdminUserController(UserService users, AccountService accounts, com.example.device_maintenance_backend.service.ApartmentService apartments) {
        this.apartments = apartments;
        this.users = users;
        this.accounts = accounts;
    }

    @GetMapping
    public SuccessResponse<List<AccountResponseDTO>> list(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Long roleId,
            @RequestParam(required = false) Boolean active,
            @RequestParam(required = false) Boolean available,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return SuccessResponse.paged("Accounts retrieved", accounts.search(search, roleId, active, available, page, size));
    }

    @GetMapping("/apartments")
    public SuccessResponse<List<com.example.device_maintenance_backend.service.ApartmentService.Option>> apartments() {
        return SuccessResponse.of(HttpStatus.OK, "Available apartments retrieved", apartments.available());
    }

    @GetMapping("/{id}")
    public SuccessResponse<AccountResponseDTO> detail(@PathVariable long id) {
        if (id <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid account id");
        }
        return SuccessResponse.of(HttpStatus.OK, "Account retrieved", accounts.getById(id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SuccessResponse<UserResponseDTO> createUser(@Valid @RequestBody CreateUserRequestDTO request) {
        return SuccessResponse.of(HttpStatus.CREATED, "User created", users.createUser(request));
    }

    @PutMapping("/{id}")
    public SuccessResponse<AccountResponseDTO> update(@PathVariable long id,
            @Valid @RequestBody UpdateUserRequestDTO request, Authentication authentication) {
        return SuccessResponse.of(HttpStatus.OK, "Account updated",
                accounts.update(id, request, Long.parseLong(authentication.getName())));
    }

    @PatchMapping("/{id}/status")
    public SuccessResponse<AccountResponseDTO> status(@PathVariable long id,
            @Valid @RequestBody AccountStatusRequestDTO request, Authentication authentication) {
        return SuccessResponse.of(HttpStatus.OK, "Account status updated",
                accounts.setActive(id, request.active(), Long.parseLong(authentication.getName())));
    }

    @DeleteMapping("/{id}")
    public SuccessResponse<Void> delete(@PathVariable long id, Authentication authentication) {
        accounts.delete(id, Long.parseLong(authentication.getName()));
        return SuccessResponse.of(HttpStatus.OK, "Account deleted", null);
    }
}
