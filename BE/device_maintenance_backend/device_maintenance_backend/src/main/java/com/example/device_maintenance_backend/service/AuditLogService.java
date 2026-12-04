package com.example.device_maintenance_backend.service;

import com.example.device_maintenance_backend.entity.*;
import com.example.device_maintenance_backend.repository.*;
import com.example.device_maintenance_backend.security.MaintenanceActor;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.time.*;
import java.util.*;

@Service
@Transactional(readOnly=true)
public class AuditLogService {
    public static final ZoneId ZONE=ZoneId.of("Asia/Ho_Chi_Minh");
    private final AuditLogRepository logs;
    private final UserRepository users;
    private final Clock clock;
    private final tools.jackson.databind.ObjectMapper json=new tools.jackson.databind.ObjectMapper();
    public AuditLogService(AuditLogRepository logs,UserRepository users,Clock maintenanceScheduleClock){this.logs=logs;this.users=users;this.clock=maintenanceScheduleClock;}

    public record Filter(LocalDate from,LocalDate to,String actor,String role,String category,String action,String search) { }
    public record Entry(Long id,Instant occurredAt,Long actorId,String actorName,String actorUsername,String actorRole,
                        String category,String action,Long entityId,String entityName,String deviceName,String ownerName,
                        String summary,String result,Map<String,String> before,Map<String,String> after) { }

    @Transactional
    public void record(Object entity,Map<String,String> before,String action,MaintenanceActor actor){
        record(entity,before,action,actor,Map.of());
    }
    @Transactional
    public void record(Object entity,Map<String,String> before,String action,MaintenanceActor actor,Map<String,String> extra){
        var after=snapshot(entity);
        after.putAll(extra);
        if(before.equals(after))return;
        if(actor==null){
            var auth=SecurityContextHolder.getContext().getAuthentication();
            if(auth!=null && auth.isAuthenticated() && !"anonymousUser".equals(auth.getName()))actor=MaintenanceActor.from(auth);
        }
        User person=actor==null?null:users.findById(actor.userId()).orElse(null);
        String category;long id;String label;String device=null;String owner=null;
        if(entity instanceof User u){category="ACCOUNT";id=u.getUserId();label=name(u);}
        else if(entity instanceof Device d){category="DEVICE";id=d.getId();label=d.getName();device=d.getName();owner=name(d.getOwner());}
        else if(entity instanceof MaintenanceSchedule s){category="SCHEDULE";id=s.getId();label=s.getName();device=s.getDevice().getName();owner=name(s.getDevice().getOwner());}
        else if(entity instanceof MaintenanceRequest r){category="REQUEST";id=r.getId();label=r.getTitle();device=r.getDevice().getName();owner=userName(r.getResidentId());}
        else throw new IllegalArgumentException("Unsupported audit entity");
        String summary=action+": "+label;
        if(before.get("Trạng thái")!=null && !Objects.equals(before.get("Trạng thái"),after.get("Trạng thái")))summary+=" · "+before.get("Trạng thái")+" → "+after.get("Trạng thái");
        logs.save(new AuditLog(clock.instant(),actor==null?null:actor.userId(),actor==null?"Hệ thống":person==null?"Tài khoản đã ngừng sử dụng":name(person),
                person==null?"":person.getUserName(),actor==null?"SYSTEM":actor.role().name(),category,action,id,label,device,owner,
                summary.length()>1000?summary.substring(0,1000):summary,json.writeValueAsString(before),json.writeValueAsString(after)));
    }
    public MaintenanceActor actor(long id){
        var user=users.findById(id).orElseThrow();
        return new MaintenanceActor(id,switch(user.getRole().getRoleId().intValue()){case 2->MaintenanceActor.Role.ADMIN;case 3->MaintenanceActor.Role.TECHNICIAN;default->MaintenanceActor.Role.USER;});
    }
    public Map<String,String> snapshot(Object entity){
        if(entity instanceof User u)return values("Họ tên",name(u),"Tên đăng nhập",u.getUserName(),"Email",u.getEmail(),"Số điện thoại",u.getPhone(),
                "Vai trò",role(u.getRole().getRoleId()),"Trạng thái",u.isDeleted()?"Đã xóa":u.isActive()?"Đang hoạt động":"Đã khóa","Ảnh đại diện",u.getAvatarUrl());
        if(entity instanceof Device d)return values("Tên thiết bị",d.getName(),"Danh mục",d.getCategory().getName(),"Vị trí",d.getLocation(),"Chủ sở hữu",name(d.getOwner()),
                "Trạng thái",d.isDeleted()?"Đã xóa":deviceStatus(d.getStatus()),"Mô tả",d.getDescription(),"Ảnh thiết bị",d.getImageUrl());
        if(entity instanceof MaintenanceSchedule s)return values("Tên kế hoạch",s.getName(),"Thiết bị",s.getDevice().getName(),"Kỹ thuật viên",userName(s.getPreferredTechnicianId()),
                "Chu kỳ",s.getIntervalValue()+" "+switch(s.getIntervalUnit()){case DAY->"ngày";case WEEK->"tuần";case MONTH->"tháng";case YEAR->"năm";},"Kỳ đến hạn",s.getNextDueAt(),"Trạng thái",switch(s.getStatus()){case ACTIVE->"Đang hoạt động";case PAUSED->"Tạm dừng";case INACTIVE->"Đã ngừng";},"Mô tả",s.getDescription());
        if(entity instanceof MaintenanceRequest r)return values("Tên yêu cầu",r.getTitle(),"Thiết bị",r.getDevice().getName(),"Chủ sở hữu",userName(r.getResidentId()),
                "Kỹ thuật viên",userName(r.getTechnicianId()),"Trạng thái",status(r.getStatus()),"Nội dung",r.getDescription(),"Nguyên nhân",r.getActualCause(),"Kết quả xử lý",r.getResolution(),
                "Ngày hẹn",r.getWorkDate(),"Tiếp nhận lúc",r.getAcceptedAt(),"Bắt đầu lúc",r.getStartedAt(),"Sửa xong lúc",r.getResolvedAt(),"Hoàn tất lúc",r.getCompletedAt());
        throw new IllegalArgumentException("Unsupported audit entity");
    }
    public static Map<String,String> values(Object... entries){var result=new LinkedHashMap<String,String>();for(int i=0;i<entries.length;i+=2)result.put(entries[i].toString(),entries[i+1]==null?null:entries[i+1].toString());return result;}
    private String name(User user){return user==null?null:user.getFullName()==null||user.getFullName().isBlank()?user.getUserName():user.getFullName();}
    private String userName(Long id){return id==null?null:users.findById(id).map(this::name).orElse("Tài khoản đã ngừng sử dụng");}
    private String role(Long id){return id==2?"Quản trị viên":id==3?"Kỹ thuật viên":"Người dùng";}
    private String deviceStatus(DeviceStatus status){return switch(status){case ACTIVE->"Đang hoạt động";case UNDER_MAINTENANCE->"Đang bảo trì";case RETIRED->"Đã thanh lý";case INACTIVE->"Ngừng hoạt động";};}
    private String status(MaintenanceRequest.Status status){return switch(status){case CREATED->"Mới tạo";case AI_DIAGNOSING->"Đang chẩn đoán AI";case AI_DIAGNOSED->"Đã chẩn đoán AI";case SELF_RESOLVED->"Đã tự xử lý";case PENDING->"Chờ tiếp nhận";case ASSIGNED->"Đã phân công";case ACCEPTED->"Đã tiếp nhận";case IN_PROGRESS->"Đang xử lý";case ON_HOLD->"Tạm dừng";case RESOLVED->"Chờ xác nhận";case COMPLETED->"Hoàn tất";case REOPENED->"Mở lại";case CANCELLED->"Đã hủy";};}

    public Page<Entry> list(Filter filter,int page,int size,MaintenanceActor actor){admin(actor);if(page<0||size<1||size>100)bad("Invalid pagination");return logs.findAll(spec(filter),PageRequest.of(page,size,sort())).map(log->entry(log,false));}
    public Entry detail(long id,MaintenanceActor actor){admin(actor);return entry(logs.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Audit log not found")),true);}
    public List<String> actions(MaintenanceActor actor){admin(actor);return logs.actions();}
    public List<AuditLog> export(Filter filter,MaintenanceActor actor){admin(actor);var rows=logs.findAll(spec(filter),PageRequest.of(0,50001,sort()));if(rows.getTotalElements()>50000)bad("Quá 50.000 nhật ký. Vui lòng thu hẹp bộ lọc trước khi xuất Excel.");return rows.getContent();}
    public Entry entry(AuditLog log,boolean detail){return new Entry(log.getId(),log.getOccurredAt(),log.getActorId(),log.getActorName(),log.getActorUsername(),log.getActorRole(),log.getCategory(),log.getAction(),log.getEntityId(),log.getEntityName(),log.getDeviceName(),log.getOwnerName(),log.getSummary(),"SUCCESS",detail?decode(log.getBeforeValues()):null,detail?decode(log.getAfterValues()):null);}
    @SuppressWarnings("unchecked") public Map<String,String> decode(String value){return json.readValue(value,LinkedHashMap.class);}
    private Sort sort(){return Sort.by(Sort.Order.desc("occurredAt"),Sort.Order.desc("id"));}
    private void admin(MaintenanceActor actor){if(actor.role()!=MaintenanceActor.Role.ADMIN)throw new AccessDeniedException("Admin only");}
    private void bad(String message){throw new ResponseStatusException(HttpStatus.BAD_REQUEST,message);}
    private String like(String value){return "%"+value.strip().toLowerCase(Locale.ROOT).replace("\\","\\\\").replace("%","\\%").replace("_","\\_")+"%";}
    private Specification<AuditLog> spec(Filter f){
        if(f.from()!=null&&f.to()!=null&&f.from().isAfter(f.to()))bad("Ngày bắt đầu phải trước hoặc bằng ngày kết thúc.");
        for(String v:new String[]{f.actor(),f.search(),f.action()})if(v!=null&&v.length()>254)bad("Filter is too long");
        if(f.category()!=null&&!f.category().isBlank()&&!Set.of("ACCOUNT","DEVICE","SCHEDULE","REQUEST").contains(f.category()))bad("Invalid category");
        if(f.role()!=null&&!f.role().isBlank()&&!Set.of("ADMIN","USER","TECHNICIAN","SYSTEM").contains(f.role()))bad("Invalid role");
        return (root,query,cb)->{
            var p=new ArrayList<jakarta.persistence.criteria.Predicate>();
            if(f.from()!=null)p.add(cb.greaterThanOrEqualTo(root.get("occurredAt"),f.from().atStartOfDay(ZONE).toInstant()));
            if(f.to()!=null)p.add(cb.lessThan(root.get("occurredAt"),f.to().plusDays(1).atStartOfDay(ZONE).toInstant()));
            if(f.actor()!=null&&!f.actor().isBlank())p.add(cb.or(cb.like(cb.lower(root.get("actorName")),like(f.actor()),'\\'),cb.like(cb.lower(root.get("actorUsername")),like(f.actor()),'\\')));
            if(f.role()!=null&&!f.role().isBlank())p.add(cb.equal(root.get("actorRole"),f.role()));
            if(f.category()!=null&&!f.category().isBlank())p.add(cb.equal(root.get("category"),f.category()));
            if(f.action()!=null&&!f.action().isBlank())p.add(cb.equal(root.get("action"),f.action()));
            if(f.search()!=null&&!f.search().isBlank())p.add(cb.or(cb.like(cb.lower(root.get("entityName")),like(f.search()),'\\'),cb.like(cb.lower(root.get("deviceName")),like(f.search()),'\\'),cb.like(cb.lower(root.get("ownerName")),like(f.search()),'\\'),cb.like(cb.lower(root.get("summary")),like(f.search()),'\\')));
            return cb.and(p.toArray(jakarta.persistence.criteria.Predicate[]::new));
        };
    }
}
