package com.example.device_maintenance_backend.dto.response;
import com.example.device_maintenance_backend.entity.MaintenanceCost.CostType;
import java.time.Instant;
import java.util.Map;
public record EquipmentCostSummaryResponseDTO(Long equipmentId,String equipmentCode,String equipmentName,boolean equipmentDeleted,
        String currency,Instant from,Instant to,long requestCount,MaintenanceCostTotalsDTO totals,Map<CostType,MaintenanceCostTotalsDTO> byType) { }
