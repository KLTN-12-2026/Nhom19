package com.example.device_maintenance_backend.controller;

import com.example.device_maintenance_backend.api.ApiPaths;
import com.example.device_maintenance_backend.dto.request.CategoryRequestDTO;
import com.example.device_maintenance_backend.dto.response.CategoryResponseDTO;
import com.example.device_maintenance_backend.dto.response.CategoryDetailResponseDTO;
import com.example.device_maintenance_backend.service.DeviceService;
import com.example.device_maintenance_backend.security.MaintenanceActor;
import org.springframework.security.core.Authentication;
import com.example.device_maintenance_backend.response.SuccessResponse;
import com.example.device_maintenance_backend.service.CategoryService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping(ApiPaths.V1 + "/categories")
public class CategoryController {
    private final CategoryService categories;
    private final DeviceService devices;

    public CategoryController(CategoryService categories, DeviceService devices) {
        this.categories = categories;
        this.devices = devices;
    }

    @GetMapping
    public SuccessResponse<List<CategoryResponseDTO>> list(@RequestParam(required = false) Boolean active,
            @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int size) {
        return SuccessResponse.paged("Categories retrieved", categories.list(active, page, size));
    }

    @GetMapping("/{id}")
    public SuccessResponse<CategoryDetailResponseDTO> detail(@PathVariable long id, Authentication auth) {
        var category = categories.detail(id);
        return SuccessResponse.of(HttpStatus.OK, "Category retrieved",
                CategoryDetailResponseDTO.from(category, devices.inCategory(id, MaintenanceActor.from(auth))));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SuccessResponse<CategoryResponseDTO> create(@Valid @RequestBody CategoryRequestDTO request) {
        return SuccessResponse.of(HttpStatus.CREATED, "Category created", categories.create(request));
    }

    @PutMapping("/{id}")
    public SuccessResponse<CategoryResponseDTO> update(@PathVariable long id, @Valid @RequestBody CategoryRequestDTO request) {
        return SuccessResponse.of(HttpStatus.OK, "Category updated", categories.update(id, request));
    }

    @DeleteMapping("/{id}")
    public SuccessResponse<Void> deactivate(@PathVariable long id) {
        categories.deactivate(id);
        return SuccessResponse.of(HttpStatus.OK, "Category deactivated", null);
    }
}
