package com.example.device_maintenance_backend.dto.request;
import com.example.device_maintenance_backend.entity.MaintenanceCost.CostType;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
public record MaintenanceCostRequestDTO(@NotNull CostType costType,@NotBlank @Size(max=500) String description,
        @NotNull @DecimalMin("0.00") @Digits(integer=16,fraction=2) BigDecimal amount) {
    public MaintenanceCostRequestDTO { description=description==null ? null : description.strip(); }
}
