package com.example.device_maintenance_backend.controller;

import com.example.device_maintenance_backend.api.ApiPaths;
import com.example.device_maintenance_backend.dto.response.RoleResponseDTO;
import com.example.device_maintenance_backend.response.SuccessResponse;
import com.example.device_maintenance_backend.service.RoleService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping(ApiPaths.V1 + "/roles")
public class RoleController {
    private final RoleService roles;
    public RoleController(RoleService roles) { this.roles = roles; }

    @GetMapping
    public SuccessResponse<List<RoleResponseDTO>> list() {
        return SuccessResponse.of(HttpStatus.OK, "Roles retrieved", roles.list());
    }


    @GetMapping("/{id}")
    public SuccessResponse<RoleResponseDTO> detail(@PathVariable long id) {
        return SuccessResponse.of(HttpStatus.OK, "Role retrieved", roles.detail(id));
    }
}
