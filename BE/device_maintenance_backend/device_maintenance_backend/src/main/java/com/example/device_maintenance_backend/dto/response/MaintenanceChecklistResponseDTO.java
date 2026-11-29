package com.example.device_maintenance_backend.dto.response;
import com.example.device_maintenance_backend.entity.MaintenanceChecklistItem;
import java.util.List;
public record MaintenanceChecklistResponseDTO(Long requestId,List<MaintenanceChecklistItemResponseDTO> items,
        int total,long requiredTotal,long completedTotal,long blockingRequiredCount,boolean readyToResolve) {
    public static MaintenanceChecklistResponseDTO from(long requestId,List<MaintenanceChecklistItem> items) {
        long blocking=items.stream().filter(MaintenanceChecklistItem::isBlocking).count();
        return new MaintenanceChecklistResponseDTO(requestId,items.stream().map(MaintenanceChecklistItemResponseDTO::from).toList(),
                items.size(),items.stream().filter(MaintenanceChecklistItem::isRequired).count(),
                items.stream().filter(i -> i.getResult()!=MaintenanceChecklistItem.Result.PENDING).count(),blocking,blocking==0);
    }
}
