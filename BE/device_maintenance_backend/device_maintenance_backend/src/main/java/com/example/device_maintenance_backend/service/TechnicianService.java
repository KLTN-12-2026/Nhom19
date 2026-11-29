package com.example.device_maintenance_backend.service;

import com.example.device_maintenance_backend.dto.request.*;
import com.example.device_maintenance_backend.dto.response.*;
import com.example.device_maintenance_backend.entity.*;
import com.example.device_maintenance_backend.entity.MaintenanceRequest.*;
import com.example.device_maintenance_backend.repository.*;
import com.example.device_maintenance_backend.security.MaintenanceActor;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.time.*;
import java.util.*;
import java.util.stream.Collectors;

@Service @Transactional(readOnly=true)
public class TechnicianService {
    private static final Set<Status> FINISHED=EnumSet.of(Status.COMPLETED,Status.CANCELLED,Status.SELF_RESOLVED);
    private final UserRepository users;
    private final EquipmentCategoryRepository categories;
    private final TechnicianSpecializationRepository specializations;
    private final MaintenanceRequestRepository requests;
    private final TechnicianPerformanceRepository performance;

    public TechnicianService(UserRepository users,EquipmentCategoryRepository categories,
            TechnicianSpecializationRepository specializations,MaintenanceRequestRepository requests,
            TechnicianPerformanceRepository performance) {
        this.users=users; this.categories=categories; this.specializations=specializations;
        this.requests=requests; this.performance=performance;
    }

    public Page<TechnicianResponseDTO> list(String search,Boolean active,Boolean available,Long categoryId,
            boolean availableOnly,int page,int size,MaintenanceActor actor) {
        admin(actor); validatePage(page,size); validateSearch(search); validateCategory(categoryId);
        Specification<User> filter=(root,query,cb) -> {
            var parts=new ArrayList<Predicate>();
            parts.add(cb.equal(root.get("role").get("roleId"),3L));
            parts.add(cb.isNull(root.get("deletedAt")));
            if (availableOnly || active!=null) parts.add(cb.equal(root.get("active"),availableOnly || active));
            if (availableOnly || available!=null) parts.add(cb.equal(root.get("available"),availableOnly || available));
            if (search!=null && !search.isBlank()) {
                String term=pattern(search);
                parts.add(cb.or(cb.like(cb.lower(root.get("userName")),term,'\\'),cb.like(cb.lower(root.get("fullName")),term,'\\'),
                        cb.like(cb.lower(root.get("email")),term,'\\'),cb.like(cb.lower(root.get("phone")),term,'\\')));
            }
            if (categoryId!=null) {
                var match=query.subquery(Long.class);
                var s=match.from(TechnicianSpecialization.class);
                match.select(s.get("category").get("id")).where(cb.equal(s.get("technician").get("userId"),root.get("userId")),
                        cb.equal(s.get("category").get("id"),categoryId),availableOnly ? cb.isTrue(s.get("category").get("active")) : cb.conjunction());
                parts.add(cb.exists(match));
            }
            return cb.and(parts.toArray(Predicate[]::new));
        };
        var result=users.findAll(filter,PageRequest.of(page,size,Sort.by("userId").ascending()));
        var ids=result.getContent().stream().map(User::getUserId).toList();
        var skills=skills(ids);
        var counts=openCounts(ids);
        return result.map(u -> TechnicianResponseDTO.from(u,skills.getOrDefault(u.getUserId(),List.of()),counts.getOrDefault(u.getUserId(),0L)));
    }

    public TechnicianResponseDTO detail(long id,MaintenanceActor actor) { return profile(readable(id,actor)); }

    public TechnicianWorkloadResponseDTO workload(long id,MaintenanceActor actor) {
        readable(id,actor);
        var counts=new EnumMap<Status,Long>(Status.class);
        for(Status status:Status.values()) counts.put(status,0L);
        for(var count:requests.countTechnicianStatuses(List.of(id))) counts.put(count.getStatus(),count.getTaskCount());
        long total=counts.values().stream().mapToLong(Long::longValue).sum();
        long closed=FINISHED.stream().mapToLong(counts::get).sum();
        return new TechnicianWorkloadResponseDTO(id,total,total-closed,counts.get(Status.ASSIGNED)+counts.get(Status.REOPENED),
                counts.get(Status.ACCEPTED),counts.get(Status.IN_PROGRESS),counts.get(Status.ON_HOLD),counts.get(Status.RESOLVED),
                counts.get(Status.COMPLETED),counts.get(Status.CANCELLED),Collections.unmodifiableMap(counts));
    }

    public Page<MaintenanceRequestResponseDTO> tasks(long id,MaintenanceActor actor,String search,Status status,
            RequestType requestType,Long equipmentId,Instant from,Instant to,int page,int size) {
        var technician=readable(id,actor); validatePage(page,size); validateSearch(search); validateDates(from,to);
        if (equipmentId!=null && equipmentId<=0) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Invalid equipment id");
        Specification<MaintenanceRequest> filter=(root,query,cb) -> {
            var parts=new ArrayList<Predicate>(); parts.add(cb.equal(root.get("technicianId"),id));
            if (status!=null) parts.add(cb.equal(root.get("status"),status));
            if (requestType!=null) parts.add(cb.equal(root.get("requestType"),requestType));
            if (equipmentId!=null) parts.add(cb.equal(root.get("device").get("id"),equipmentId));
            if (from!=null) parts.add(cb.greaterThanOrEqualTo(root.get("createdAt"),from));
            if (to!=null) parts.add(cb.lessThan(root.get("createdAt"),to));
            if (search!=null && !search.isBlank()) parts.add(cb.or(cb.like(cb.lower(root.get("title")),pattern(search),'\\'),
                    cb.like(cb.lower(root.get("description")),pattern(search),'\\')));
            return cb.and(parts.toArray(Predicate[]::new));
        };
        var result=requests.findAll(filter,PageRequest.of(page,size,Sort.by(Sort.Order.asc("createdAt"),Sort.Order.asc("id"))));
        var requesterIds=result.stream().map(MaintenanceRequest::getRequesterId).filter(Objects::nonNull).distinct().toList();
        var requesters=new HashMap<Long,User>();
        if(!requesterIds.isEmpty())users.findAllById(requesterIds).forEach(user->requesters.put(user.getUserId(),user));
        return result.map(request->MaintenanceRequestResponseDTO.from(request,technician,requesters.get(request.getRequesterId())));
    }

    public TechnicianPerformanceResponseDTO performance(long id,MaintenanceActor actor,Instant from,Instant to) {
        readable(id,actor); validateDates(from,to);
        return performance.performance(id,from,to);
    }

    @Transactional
    public TechnicianResponseDTO specializations(long id,TechnicianSpecializationsRequestDTO input,MaintenanceActor actor) {
        admin(actor);
        locked(id);
        var ids=input.categoryIds();
        if (new HashSet<>(ids).size()!=ids.size()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Category IDs must be unique");
        var categoriesToAssign=categories.findAllById(ids);
        if (categoriesToAssign.size()!=ids.size() || categoriesToAssign.stream().anyMatch(c -> !c.isActive())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"One or more categories are missing or inactive");
        }
        specializations.deleteSpecializations(id);
        var technician=users.findById(id).orElseThrow(this::missing);
        specializations.saveAllAndFlush(categoriesToAssign.stream().map(c -> new TechnicianSpecialization(technician,c)).toList());
        return profile(technician);
    }

    @Transactional
    public TechnicianResponseDTO availability(long id,TechnicianAvailabilityRequestDTO input,MaintenanceActor actor) {
        authorizeSelfOrAdmin(id,actor);
        var technician=locked(id);
        if (input.available() && !technician.isActive()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,"A locked account cannot accept new work");
        }
        technician.setAvailable(input.available());
        users.saveAndFlush(technician);
        return profile(technician);
    }

    private TechnicianResponseDTO profile(User technician) {
        var ids=List.of(technician.getUserId());
        return TechnicianResponseDTO.from(technician,skills(ids).getOrDefault(technician.getUserId(),List.of()),
                openCounts(ids).getOrDefault(technician.getUserId(),0L));
    }
    private Map<Long,List<TechnicianSpecializationResponseDTO>> skills(List<Long> ids) {
        if (ids.isEmpty()) return Map.of();
        return specializations.findByTechnicianUserIdIn(ids).stream()
                .sorted(Comparator.comparing(s -> s.getCategory().getId()))
                .collect(Collectors.groupingBy(TechnicianSpecialization::getTechnicianId,
                        Collectors.mapping(TechnicianSpecializationResponseDTO::from,Collectors.toList())));
    }
    private Map<Long,Long> openCounts(List<Long> ids) {
        if (ids.isEmpty()) return Map.of();
        return requests.countTechnicianStatuses(ids).stream().filter(c -> !FINISHED.contains(c.getStatus()))
                .collect(Collectors.groupingBy(MaintenanceRequestRepository.TechnicianStatusCount::getTechnicianId,
                        Collectors.summingLong(MaintenanceRequestRepository.TechnicianStatusCount::getTaskCount)));
    }
    private User readable(long id,MaintenanceActor actor) {
        authorizeSelfOrAdmin(id,actor);
        return users.findById(id).filter(u -> !u.isDeleted() && u.getRole().getRoleId()==3L).orElseThrow(this::missing);
    }
    private User locked(long id) {
        validateId(id);
        return users.findForUpdate(id).filter(u -> u.getRole().getRoleId()==3L).orElseThrow(this::missing);
    }
    private void authorizeSelfOrAdmin(long id,MaintenanceActor actor) {
        validateId(id);
        if (actor.role()!=MaintenanceActor.Role.ADMIN && (actor.role()!=MaintenanceActor.Role.TECHNICIAN || actor.userId()!=id)) {
            throw new AccessDeniedException("Forbidden");
        }
    }
    private void admin(MaintenanceActor actor) { if (actor.role()!=MaintenanceActor.Role.ADMIN) throw new AccessDeniedException("Forbidden"); }
    private void validateId(long id) { if (id<=0) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Invalid technician id"); }
    private void validateCategory(Long id) { if (id!=null && id<=0) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Invalid category id"); }
    private void validateSearch(String search) { if (search!=null && search.length()>254) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Search must be at most 254 characters"); }
    private void validatePage(int page,int size) { if (page<0 || size<1 || size>100) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Invalid pagination parameters"); }
    private void validateDates(Instant from,Instant to) {
        if ((from!=null && !supportedDate(from)) || (to!=null && !supportedDate(to)) || (from!=null && to!=null && !from.isBefore(to))) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Invalid date range; from must be before to");
        }
    }
    private boolean supportedDate(Instant date) {
        try { int year=date.atZone(ZoneOffset.UTC).getYear(); return year>=1 && year<=9999; }
        catch(DateTimeException exception) { return false; }
    }
    private String pattern(String input) { return "%"+input.strip().toLowerCase(Locale.ROOT).replace("\\","\\\\").replace("%","\\%").replace("_","\\_")+"%"; }
    private ResponseStatusException missing() { return new ResponseStatusException(HttpStatus.NOT_FOUND,"Technician not found"); }
}
