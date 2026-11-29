package com.example.device_maintenance_backend.dto.request;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.List;
public record ChecklistTemplateRequestDTO(@NotNull @Positive Long categoryId,@NotBlank @Size(max=150) String name,
        Boolean active,@NotEmpty @Size(max=200) List<@NotNull @Valid ChecklistTemplateItemRequestDTO> items) {
    public ChecklistTemplateRequestDTO { name=name==null ? null : name.strip(); }
}
