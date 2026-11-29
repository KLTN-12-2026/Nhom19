package com.example.device_maintenance_backend.dto.response;
import com.example.device_maintenance_backend.entity.MaintenanceChecklistItem;
import java.time.Instant;
public record MaintenanceChecklistItemResponseDTO(Long id,Long sourceItemId,String instruction,int sortOrder,boolean required,
        MaintenanceChecklistItem.Result result,String note,Long checkedBy,Instant checkedAt) {
    public static MaintenanceChecklistItemResponseDTO from(MaintenanceChecklistItem i) {
        return new MaintenanceChecklistItemResponseDTO(i.getId(),i.getSourceItemId(),i.getInstruction(),i.getSortOrder(),i.isRequired(),
                i.getResult(),i.getNote(),i.getCheckedBy(),i.getCheckedAt());
    }
}
