package com.example.device_maintenance_backend.dto.request;
import jakarta.validation.constraints.*;
import java.util.List;
public record TechnicianSpecializationsRequestDTO(@NotNull @Size(max=200) List<@NotNull @Positive Long> categoryIds) { }
