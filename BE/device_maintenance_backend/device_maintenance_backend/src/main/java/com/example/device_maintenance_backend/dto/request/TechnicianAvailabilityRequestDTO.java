package com.example.device_maintenance_backend.dto.request;
import jakarta.validation.constraints.NotNull;
public record TechnicianAvailabilityRequestDTO(@NotNull Boolean available) { }
