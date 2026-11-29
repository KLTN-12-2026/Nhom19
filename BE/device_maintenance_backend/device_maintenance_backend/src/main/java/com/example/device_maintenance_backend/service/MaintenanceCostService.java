package com.example.device_maintenance_backend.service;

import com.example.device_maintenance_backend.dto.request.*;
import com.example.device_maintenance_backend.dto.response.*;
import com.example.device_maintenance_backend.entity.*;
import com.example.device_maintenance_backend.entity.MaintenanceCost.*;
import com.example.device_maintenance_backend.repository.*;
import com.example.device_maintenance_backend.security.MaintenanceActor;
import com.example.device_maintenance_backend.security.MaintenanceActor.Role;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;

@Service @Transactional(readOnly=true)
public class MaintenanceCostService {
    private final MaintenanceCostRepository costs;
    private final MaintenanceRequestService access;
    private final MaintenanceRequestRepository requests;
    private final MaintenanceStatusHistoryRepository history;
    private final DeviceRepository devices;
    private final Clock clock;
    private final NotificationPublisher notifications;
    public MaintenanceCostService(MaintenanceCostRepository costs,MaintenanceRequestService access,MaintenanceRequestRepository requests,
            MaintenanceStatusHistoryRepository history,DeviceRepository devices,Clock maintenanceScheduleClock,NotificationPublisher notifications) {
        this.costs=costs; this.access=access; this.requests=requests; this.history=history; this.devices=devices; this.clock=maintenanceScheduleClock;
        this.notifications=notifications;
    }

    public Page<MaintenanceCostResponseDTO> list(long requestId,MaintenanceActor actor,Status status,CostType type,
            Instant from,Instant to,int page,int size) {
        requireRole(actor,Role.ADMIN,Role.TECHNICIAN);
        if (page<0 || size<1 || size>100) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Invalid pagination parameters");
        dates(from,to);
        var request=access.readable(requestId,actor);
        if (actor.role()==Role.TECHNICIAN) assigned(request,actor);
        Specification<MaintenanceCost> filter=(root,query,cb) -> {
            var parts=new ArrayList<Predicate>(); parts.add(cb.equal(root.get("request").get("id"),requestId));
            if (status!=null) parts.add(cb.equal(root.get("status"),status));
            if (type!=null) parts.add(cb.equal(root.get("costType"),type));
            if (from!=null) parts.add(cb.greaterThanOrEqualTo(root.get("createdAt"),from));
            if (to!=null) parts.add(cb.lessThan(root.get("createdAt"),to));
            return cb.and(parts.toArray(Predicate[]::new));
        };
        return costs.findAll(filter,PageRequest.of(page,size,Sort.by(Sort.Order.desc("createdAt"),Sort.Order.desc("id"))))
                .map(MaintenanceCostResponseDTO::from);
    }

    @Transactional
    public MaintenanceCostResponseDTO create(long requestId,MaintenanceCostRequestDTO input,MaintenanceActor actor) {
        requireRole(actor,Role.TECHNICIAN);
        var request=access.locked(requestId,actor); assigned(request,actor); editableRequest(request);
        var cost=costs.saveAndFlush(new MaintenanceCost(request,actor.userId(),input.costType(),input.description(),input.amount(),clock.instant()));
        audit(request,actor,"Cost #"+cost.getId()+" submitted");
        notifications.costChanged(cost,NotificationEventType.COST_SUBMITTED,actor.userId());
        return MaintenanceCostResponseDTO.from(cost);
    }

    @Transactional
    public MaintenanceCostResponseDTO update(long id,MaintenanceCostRequestDTO input,MaintenanceActor actor) {
        requireRole(actor,Role.TECHNICIAN);
        var cost=locked(id,actor); owner(cost,actor); pending(cost); editableRequest(cost.getRequest());
        if (cost.getCostType()==input.costType() && cost.getDescription().equals(input.description()) && cost.getAmount().compareTo(input.amount())==0) {
            return MaintenanceCostResponseDTO.from(cost);
        }
        cost.update(input.costType(),input.description(),input.amount());
        costs.saveAndFlush(cost); audit(cost.getRequest(),actor,"Cost #"+id+" updated");
        notifications.costChanged(cost,NotificationEventType.COST_UPDATED,actor.userId());
        return MaintenanceCostResponseDTO.from(cost);
    }

    @Transactional
    public void delete(long id,MaintenanceActor actor) {
        requireRole(actor,Role.ADMIN,Role.TECHNICIAN);
        var cost=locked(id,actor);
        if (actor.role()==Role.TECHNICIAN) owner(cost,actor);
        pending(cost);
        var request=cost.getRequest(); costs.delete(cost); costs.flush();
        audit(request,actor,"Pending cost #"+id+" deleted");
        notifications.costChanged(cost,NotificationEventType.COST_DELETED,actor.userId());
    }

    @Transactional
    public MaintenanceCostResponseDTO approve(long id,String note,MaintenanceActor actor) {
        return review(id,Status.APPROVED,note,actor);
    }
    @Transactional
    public MaintenanceCostResponseDTO reject(long id,String note,MaintenanceActor actor) {
        return review(id,Status.REJECTED,note,actor);
    }
    private MaintenanceCostResponseDTO review(long id,Status status,String note,MaintenanceActor actor) {
        requireRole(actor,Role.ADMIN);
        var cost=locked(id,actor); pending(cost);
        cost.review(status,actor.userId(),note,clock.instant()); costs.saveAndFlush(cost);
        audit(cost.getRequest(),actor,"Cost #"+id+" "+status.name().toLowerCase(Locale.ROOT));
        notifications.costChanged(cost,status==Status.APPROVED ? NotificationEventType.COST_APPROVED : NotificationEventType.COST_REJECTED,actor.userId());
        return MaintenanceCostResponseDTO.from(cost);
    }

    public EquipmentCostSummaryResponseDTO summary(long equipmentId,Instant from,Instant to,MaintenanceActor actor) {
        requireRole(actor,Role.ADMIN); dates(from,to);
        if (equipmentId<=0) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Invalid equipment id");
        // Financial history remains available to ADMIN after equipment has been soft deleted.
        var device=devices.findById(equipmentId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,"Equipment not found"));
        var rows=costs.summarize(equipmentId,from,to);
        var byType=new EnumMap<CostType,MaintenanceCostTotalsDTO>(CostType.class);
        for(CostType type:CostType.values()) byType.put(type,totals(rows.stream().filter(r -> r.getCostType()==type).toList()));
        return new EquipmentCostSummaryResponseDTO(equipmentId,device.getCode(),device.getName(),device.isDeleted(),"VND",from,to,
                costs.countRequests(equipmentId,from,to),totals(rows),Collections.unmodifiableMap(byType));
    }

    private MaintenanceCostTotalsDTO totals(List<MaintenanceCostRepository.TotalsRow> rows) {
        var amounts=new EnumMap<Status,BigDecimal>(Status.class);
        var counts=new EnumMap<Status,Long>(Status.class);
        for(Status status:Status.values()) { amounts.put(status,new BigDecimal("0.00")); counts.put(status,0L); }
        for(var row:rows) {
            amounts.put(row.getStatus(),amounts.get(row.getStatus()).add(row.getAmountTotal()));
            counts.put(row.getStatus(),counts.get(row.getStatus())+row.getItemCount());
        }
        return new MaintenanceCostTotalsDTO(counts.values().stream().mapToLong(Long::longValue).sum(),counts.get(Status.APPROVED),
                counts.get(Status.PENDING),counts.get(Status.REJECTED),amounts.values().stream().reduce(new BigDecimal("0.00"),BigDecimal::add),
                amounts.get(Status.APPROVED),amounts.get(Status.PENDING),amounts.get(Status.REJECTED));
    }
    private MaintenanceCost locked(long id,MaintenanceActor actor) {
        if (id<=0) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Invalid maintenance cost id");
        long requestId=costs.findRequestId(id).orElseThrow(this::missing);
        // All mutations take the request lock before the cost lock, including administrative reviews.
        access.locked(requestId,actor);
        return costs.findForUpdate(id).orElseThrow(this::missing);
    }
    private void owner(MaintenanceCost cost,MaintenanceActor actor) {
        assigned(cost.getRequest(),actor);
        if (!Objects.equals(cost.getCreatedBy(),actor.userId())) throw new AccessDeniedException("Forbidden");
    }
    private void assigned(MaintenanceRequest request,MaintenanceActor actor) {
        if (!Objects.equals(request.getTechnicianId(),actor.userId())) throw new AccessDeniedException("Forbidden");
    }
    private void pending(MaintenanceCost cost) { if (cost.getStatus()!=Status.PENDING) throw new ResponseStatusException(HttpStatus.CONFLICT,"Only pending costs can be changed or reviewed"); }
    private void editableRequest(MaintenanceRequest request) {
        if (!EnumSet.of(MaintenanceRequest.Status.ACCEPTED,MaintenanceRequest.Status.IN_PROGRESS,MaintenanceRequest.Status.ON_HOLD,
                MaintenanceRequest.Status.RESOLVED,MaintenanceRequest.Status.COMPLETED).contains(request.getStatus())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,"Accept the request before declaring costs; cancelled requests cannot receive new costs");
        }
    }
    private void audit(MaintenanceRequest request,MaintenanceActor actor,String event) {
        // The requester can read the timeline, so monetary values and private review notes stay in cost endpoints.
        request.touch(); requests.saveAndFlush(request);
        history.saveAndFlush(new MaintenanceStatusHistory(request,actor.userId(),request.getStatus(),request.getTechnicianId(),event));
    }
    private void requireRole(MaintenanceActor actor,Role... roles) { if (!Arrays.asList(roles).contains(actor.role())) throw new AccessDeniedException("Forbidden"); }
    private void dates(Instant from,Instant to) {
        if ((from!=null && !supportedDate(from)) || (to!=null && !supportedDate(to)) || (from!=null && to!=null && !from.isBefore(to))) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Invalid date range; from must be before to");
        }
    }
    private boolean supportedDate(Instant date) {
        try { int year=date.atZone(ZoneOffset.UTC).getYear(); return year>=1 && year<=9999; }
        catch(DateTimeException exception) { return false; }
    }
    private ResponseStatusException missing() { return new ResponseStatusException(HttpStatus.NOT_FOUND,"Maintenance cost not found"); }
}
