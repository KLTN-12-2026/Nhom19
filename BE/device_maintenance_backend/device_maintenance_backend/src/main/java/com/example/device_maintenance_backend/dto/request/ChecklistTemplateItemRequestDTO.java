package com.example.device_maintenance_backend.dto.request;
import jakarta.validation.constraints.*;
public record ChecklistTemplateItemRequestDTO(@NotBlank @Size(max=500) String instruction,
        @NotNull @Min(0) Integer sortOrder,Boolean required) {
    public ChecklistTemplateItemRequestDTO {
        instruction=instruction==null ? null : instruction.strip();
        required=required==null ? true : required;
    }
}
