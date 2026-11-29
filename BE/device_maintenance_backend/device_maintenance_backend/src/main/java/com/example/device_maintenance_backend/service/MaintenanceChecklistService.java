package com.example.device_maintenance_backend.service;

import com.example.device_maintenance_backend.dto.request.UpdateMaintenanceChecklistRequestDTO;
import com.example.device_maintenance_backend.dto.response.MaintenanceChecklistResponseDTO;
import com.example.device_maintenance_backend.entity.*;
import com.example.device_maintenance_backend.entity.MaintenanceChecklistItem.Result;
import com.example.device_maintenance_backend.repository.*;
import com.example.device_maintenance_backend.security.MaintenanceActor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.time.Clock;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service @Transactional(readOnly=true)
public class MaintenanceChecklistService {
    private final MaintenanceRequestService access;
    private final MaintenanceRequestRepository requests;
    private final MaintenanceChecklistItemRepository items;
    private final MaintenanceStatusHistoryRepository history;
    private final Clock clock;
    public MaintenanceChecklistService(MaintenanceRequestService access,MaintenanceRequestRepository requests,
            MaintenanceChecklistItemRepository items,MaintenanceStatusHistoryRepository history,Clock maintenanceScheduleClock) {
        this.access=access; this.requests=requests; this.items=items; this.history=history; this.clock=maintenanceScheduleClock;
    }

    public MaintenanceChecklistResponseDTO get(long id,MaintenanceActor actor) {
        if (actor.role()==MaintenanceActor.Role.USER) throw new AccessDeniedException("Forbidden");
        access.readable(id,actor);
        return MaintenanceChecklistResponseDTO.from(id,items.findByRequestIdOrderBySortOrderAsc(id));
    }

    @Transactional
    public MaintenanceChecklistResponseDTO update(long id,UpdateMaintenanceChecklistRequestDTO input,MaintenanceActor actor) {
        if (actor.role()!=MaintenanceActor.Role.TECHNICIAN) throw new AccessDeniedException("Forbidden");
        var request=access.locked(id,actor);
        if (!Objects.equals(request.getTechnicianId(),actor.userId())) throw new AccessDeniedException("Forbidden");
        if (!EnumSet.of(MaintenanceRequest.Status.ACCEPTED,MaintenanceRequest.Status.IN_PROGRESS,MaintenanceRequest.Status.ON_HOLD).contains(request.getStatus())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,"Accept the request before editing its checklist; closed checklists cannot be edited");
        }
        if (input.items().stream().map(i -> i.id()).distinct().count()!=input.items().size()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Checklist item IDs must be unique");
        }
        var rows=items.findByRequestIdOrderBySortOrderAsc(id);
        var byId=rows.stream().collect(Collectors.toMap(MaintenanceChecklistItem::getId,Function.identity()));
        // Validate the entire batch before changing any row.
        for(var change:input.items()) {
            if (!byId.containsKey(change.id())) throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Checklist item not found in this request");
            if ((change.result()==Result.FAIL || change.result()==Result.NOT_APPLICABLE) && change.note()==null) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"A note is required for FAIL or NOT_APPLICABLE");
            }
        }
        var checkedAt=clock.instant();
        for(var change:input.items()) byId.get(change.id()).record(change.result(),change.note(),actor.userId(),checkedAt);
        request.touch();
        items.saveAllAndFlush(rows);
        requests.saveAndFlush(request);
        history.saveAndFlush(new MaintenanceStatusHistory(request,actor.userId(),request.getStatus(),request.getTechnicianId(),
                "Checklist results updated: "+input.items().size()+" items"));
        return MaintenanceChecklistResponseDTO.from(id,rows);
    }
}
