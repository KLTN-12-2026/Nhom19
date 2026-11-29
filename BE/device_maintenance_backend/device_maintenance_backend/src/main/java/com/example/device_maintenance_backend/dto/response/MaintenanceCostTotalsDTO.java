package com.example.device_maintenance_backend.dto.response;
import java.math.BigDecimal;
public record MaintenanceCostTotalsDTO(long costCount,long approvedCount,long pendingCount,long rejectedCount,
        BigDecimal submittedTotal,BigDecimal approvedTotal,BigDecimal pendingTotal,BigDecimal rejectedTotal) { }
