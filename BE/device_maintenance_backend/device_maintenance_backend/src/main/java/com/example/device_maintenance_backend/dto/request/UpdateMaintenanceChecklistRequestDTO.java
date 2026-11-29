package com.example.device_maintenance_backend.dto.request;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.List;
public record UpdateMaintenanceChecklistRequestDTO(@NotEmpty @Size(max=200) List<@NotNull @Valid ChecklistResultItemRequestDTO> items) { }
