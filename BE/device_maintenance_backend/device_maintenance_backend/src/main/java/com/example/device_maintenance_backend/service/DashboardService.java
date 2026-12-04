package com.example.device_maintenance_backend.service;

import com.example.device_maintenance_backend.dto.response.*;
import com.example.device_maintenance_backend.entity.*;
import com.example.device_maintenance_backend.repository.*;
import com.example.device_maintenance_backend.security.MaintenanceActor;
import jakarta.persistence.EntityManager;
import jakarta.persistence.Tuple;
import jakarta.persistence.criteria.*;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.time.*;
import java.time.temporal.TemporalAdjusters;
import java.util.*;

@Service @Transactional(readOnly=true)
public class DashboardService {
    private static final Set<MaintenanceRequest.Status> CLOSED=EnumSet.of(MaintenanceRequest.Status.COMPLETED,
            MaintenanceRequest.Status.CANCELLED,MaintenanceRequest.Status.SELF_RESOLVED);
    private final EntityManager entities;
    private final MaintenanceRequestRepository requests;
    private final UserRepository users;
    private final NotificationService notifications;
    private final PersonalCalendarService calendar;
    private final TechnicianWorkloadService workload;
    private final Clock clock;
    public DashboardService(EntityManager entities,MaintenanceRequestRepository requests,UserRepository users,
            NotificationService notifications,PersonalCalendarService calendar,TechnicianWorkloadService workload,Clock maintenanceScheduleClock) {
        this.entities=entities;this.requests=requests;this.users=users;this.notifications=notifications;
        this.calendar=calendar;this.workload=workload;this.clock=maintenanceScheduleClock;
    }
    public DashboardResponseDTO summary(MaintenanceActor actor,String period,MaintenanceRequest.Status status) {
        if(!Set.of("week","month").contains(period))throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Period must be week or month");
        LocalDate today=workload.today(),week=today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        var equipment=equipmentCounts(actor);
        var counts=requestCounts(actor);
        Specification<MaintenanceRequest> recent=(root,query,cb)->cb.and(scope(root,cb,actor),
                status==null ? cb.conjunction() : cb.equal(root.get("status"),status));
        var rows=requests.findAll(recent,PageRequest.of(0,5,Sort.by(Sort.Order.desc("updatedAt"),Sort.Order.desc("id")))).getContent();
        List<MaintenanceRequest> jobs=List.of();
        if(actor.role()==MaintenanceActor.Role.TECHNICIAN) {
            Specification<MaintenanceRequest> todayWork=(root,query,cb)->cb.and(scope(root,cb,actor),cb.equal(root.get("workDate"),today),
                    cb.not(root.get("status").in(CLOSED)),status==null ? cb.conjunction() : cb.equal(root.get("status"),status));
            jobs=requests.findAll(todayWork,PageRequest.of(0,10,Sort.by(Sort.Order.asc("createdAt"),Sort.Order.asc("id")))).getContent();
        }
        List<PersonalCalendarEventDTO> upcoming=actor.role()==MaintenanceActor.Role.ADMIN ? List.of()
                : calendar.calendar(start(today),start(today.plusDays(7)),null,actor).stream()
                    .filter(event->!CLOSED.contains(event.requestStatus())).limit(5).toList();
        var ratings=actor.role()==MaintenanceActor.Role.TECHNICIAN ? ratings(actor.userId()) : new Rating(null,0);
        boolean available=actor.role()==MaintenanceActor.Role.TECHNICIAN && users.findById(actor.userId()).map(User::isAvailable).orElse(false);
        return new DashboardResponseDTO(clock.instant(),today,period,equipment.values().stream().mapToLong(Long::longValue).sum(),
                equipment,counts,
                ratings.average(),ratings.count(),available,
                actor.role()==MaintenanceActor.Role.TECHNICIAN ? workload.capacity(actor.userId(),today,null,null) : null,
                completed(actor,week,week.plusWeeks(1)),trends(actor,period,today),responses(rows),responses(jobs),upcoming,
                notifications.list(actor.userId(),null,null,null,null,0,3).getContent());
    }
    private Predicate scope(Root<MaintenanceRequest> root,CriteriaBuilder cb,MaintenanceActor actor) {
        return switch(actor.role()) {
            case ADMIN -> cb.conjunction();
            case TECHNICIAN -> cb.equal(root.get("technicianId"),actor.userId());
            case USER -> {
                var owner=root.join("device").join("owner",JoinType.LEFT);
                yield cb.or(cb.and(cb.equal(root.get("requestType"),MaintenanceRequest.RequestType.CORRECTIVE),cb.equal(root.get("requesterId"),actor.userId())),
                        cb.and(cb.equal(root.get("requestType"),MaintenanceRequest.RequestType.PREVENTIVE),cb.equal(owner.get("userId"),actor.userId())));
            }
        };
    }
    private Map<String,Long> requestCounts(MaintenanceActor actor) {
        var cb=entities.getCriteriaBuilder();var query=cb.createTupleQuery();var root=query.from(MaintenanceRequest.class);
        query.multiselect(root.get("status"),cb.count(root)).where(scope(root,cb,actor)).groupBy(root.get("status"));
        var counts=new LinkedHashMap<String,Long>();
        for(var state:MaintenanceRequest.Status.values())counts.put(state.name(),0L);
        for(Tuple row:entities.createQuery(query).getResultList())counts.put(row.get(0).toString(),number(row.get(1)));
        return counts;
    }
    private Map<String,Long> equipmentCounts(MaintenanceActor actor) {
        if(actor.role()==MaintenanceActor.Role.TECHNICIAN)return Map.of();
        var cb=entities.getCriteriaBuilder();var query=cb.createTupleQuery();var root=query.from(Device.class);
        Predicate filter=cb.isNull(root.get("deletedAt"));
        if(actor.role()==MaintenanceActor.Role.USER)filter=cb.and(filter,cb.equal(root.get("owner").get("userId"),actor.userId()));
        query.multiselect(root.get("status"),cb.count(root)).where(filter).groupBy(root.get("status"));
        var counts=new LinkedHashMap<String,Long>();for(var state:DeviceStatus.values())counts.put(state.name(),0L);
        for(Tuple row:entities.createQuery(query).getResultList())counts.put(row.get(0).toString(),number(row.get(1)));
        return counts;
    }
    private long completed(MaintenanceActor actor,LocalDate from,LocalDate to) {
        var cb=entities.getCriteriaBuilder();var query=cb.createQuery(Long.class);var root=query.from(MaintenanceRequest.class);
        query.select(cb.count(root)).where(scope(root,cb,actor),successful(root),cb.greaterThanOrEqualTo(root.get("completedAt"),start(from)),cb.lessThan(root.get("completedAt"),start(to)));
        return entities.createQuery(query).getSingleResult();
    }
    private record Rating(Double average,long count) { }
    private Rating ratings(long technician) {
        var cb=entities.getCriteriaBuilder();var query=cb.createTupleQuery();var root=query.from(MaintenanceFeedback.class);
        var total=cb.sum(cb.sum(root.<Integer>get("quality"),root.<Integer>get("timeliness")),
                cb.sum(root.<Integer>get("attitude"),root.<Integer>get("expertise")));
        var score=cb.coalesce(cb.quot(total,4.0).as(Double.class),root.get("rating").as(Double.class));
        query.multiselect(cb.avg(score),cb.count(root)).where(cb.equal(root.get("technicianId"),technician));
        Tuple row=entities.createQuery(query).getSingleResult();
        return new Rating(row.get(0)==null ? null : ((Number)row.get(0)).doubleValue(),number(row.get(1)));
    }
    private record Bucket(String label,LocalDate from,LocalDate to) { }
    private List<DashboardResponseDTO.TrendPoint> trends(MaintenanceActor actor,String period,LocalDate today) {
        var buckets=new ArrayList<Bucket>();
        if(period.equals("week")) {
            LocalDate from=today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
            for(int i=0;i<7;i++)buckets.add(new Bucket(i==6 ? "CN" : "T"+(i+2),from.plusDays(i),from.plusDays(i+1)));
        } else {
            LocalDate first=today.withDayOfMonth(1),end=first.plusMonths(1);
            for(LocalDate day=first;day.isBefore(end);day=day.plusDays(7)) {
                LocalDate to=day.plusDays(7).isAfter(end) ? end : day.plusDays(7);
                buckets.add(new Bucket(day.getDayOfMonth()+"–"+to.minusDays(1).getDayOfMonth(),day,to));
            }
        }
        var cb=entities.getCriteriaBuilder();var query=cb.createTupleQuery();var root=query.from(MaintenanceRequest.class);
        var selections=new ArrayList<Selection<?>>();
        for(var bucket:buckets) {
            Predicate created=cb.and(cb.greaterThanOrEqualTo(root.get("createdAt"),start(bucket.from())),cb.lessThan(root.get("createdAt"),start(bucket.to())));
            Predicate done=cb.and(successful(root),cb.greaterThanOrEqualTo(root.get("completedAt"),start(bucket.from())),cb.lessThan(root.get("completedAt"),start(bucket.to())));
            selections.add(cb.sum(cb.<Long>selectCase().when(created,1L).otherwise(0L)));
            selections.add(cb.sum(cb.<Long>selectCase().when(done,1L).otherwise(0L)));
        }
        query.multiselect(selections).where(scope(root,cb,actor),cb.or(
                cb.and(cb.greaterThanOrEqualTo(root.get("createdAt"),start(buckets.getFirst().from())),cb.lessThan(root.get("createdAt"),start(buckets.getLast().to()))),
                cb.and(cb.greaterThanOrEqualTo(root.get("completedAt"),start(buckets.getFirst().from())),cb.lessThan(root.get("completedAt"),start(buckets.getLast().to())))));
        Tuple row=entities.createQuery(query).getSingleResult();
        var result=new ArrayList<DashboardResponseDTO.TrendPoint>();
        for(int i=0;i<buckets.size();i++) {
            var bucket=buckets.get(i);result.add(new DashboardResponseDTO.TrendPoint(bucket.label(),bucket.from(),bucket.to(),number(row.get(i*2)),number(row.get(i*2+1))));
        }
        return result;
    }
    private Predicate successful(Root<MaintenanceRequest> root) {
        return root.get("status").in(MaintenanceRequest.Status.COMPLETED,MaintenanceRequest.Status.SELF_RESOLVED);
    }
    private List<MaintenanceRequestResponseDTO> responses(List<MaintenanceRequest> rows) {
        var ids=new HashSet<Long>();
        for(var row:rows){if(row.getTechnicianId()!=null)ids.add(row.getTechnicianId());if(row.getResidentId()!=null)ids.add(row.getResidentId());}
        var people=new HashMap<Long,User>();if(!ids.isEmpty())users.findAllById(ids).forEach(user->people.put(user.getUserId(),user));
        return rows.stream().map(row->MaintenanceRequestResponseDTO.from(row,people.get(row.getTechnicianId()),people.get(row.getResidentId()))).toList();
    }
    private Instant start(LocalDate date){return date.atStartOfDay(TechnicianWorkloadService.ZONE).toInstant();}
    private long number(Object value){return value==null ? 0 : ((Number)value).longValue();}
}
