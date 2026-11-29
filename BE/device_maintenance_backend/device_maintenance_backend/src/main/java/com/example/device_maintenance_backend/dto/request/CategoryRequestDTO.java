package com.example.device_maintenance_backend.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CategoryRequestDTO(
        @NotBlank(message = "Category name is required")
        @Size(max = 150, message = "Category name must be at most 150 characters") String name,
        @Size(max = 10000, message = "Description must be at most 10000 characters") String description,
        Boolean active) {
    public CategoryRequestDTO {
        name = name == null ? null : name.strip();
        description = description == null || description.isBlank() ? null : description.strip();
    }
}
