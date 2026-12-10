package com.example.device_maintenance_backend.service;

import com.example.device_maintenance_backend.dto.response.DeviceResponseDTO;
import com.example.device_maintenance_backend.entity.Device;
import com.example.device_maintenance_backend.entity.DeviceStatus;
import com.example.device_maintenance_backend.entity.User;
import com.example.device_maintenance_backend.entity.EquipmentCategory;
import com.example.device_maintenance_backend.dto.request.CreateDeviceRequestDTO;
import com.example.device_maintenance_backend.dto.request.UpdateDeviceRequestDTO;
import com.example.device_maintenance_backend.repository.EquipmentCategoryRepository;
import com.example.device_maintenance_backend.repository.UserRepository;
import org.springframework.dao.DataIntegrityViolationException;
import com.example.device_maintenance_backend.repository.DeviceRepository;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.util.ArrayList;
import java.util.Locale;
import com.example.device_maintenance_backend.security.MaintenanceActor;
import org.springframework.security.access.AccessDeniedException;

@Service
@Transactional(readOnly = true)
public class DeviceService {
    private final AuditLogService auditLog;
    private final DeviceRepository devices;
    private final EquipmentCategoryRepository categories;
    private final UserRepository users;
    private final AutomaticMaintenanceService automaticMaintenance;
    public DeviceService(DeviceRepository devices, EquipmentCategoryRepository categories, UserRepository users,AutomaticMaintenanceService automaticMaintenance,AuditLogService auditLog) {
        this.auditLog=auditLog;
        this.devices = devices;
        this.categories = categories;
        this.users = users;
        this.automaticMaintenance=automaticMaintenance;
    }

    public Device requireDevice(long id) {
        validateId(id);
        return devices.findById(id).filter(device -> !device.isDeleted())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Device not found"));
    }

    public DeviceResponseDTO detail(long id) {
        return DeviceResponseDTO.from(requireDevice(id));
    }

    public java.util.List<DeviceResponseDTO> inCategory(long categoryId, MaintenanceActor actor) {
        Specification<Device> filter = (root, query, cb) -> {
            var predicates = new ArrayList<Predicate>();
            predicates.add(cb.isNull(root.get("deletedAt")));
            predicates.add(cb.equal(root.get("category").get("id"), categoryId));
            if (actor.role() == MaintenanceActor.Role.USER) {
                predicates.add(cb.equal(root.get("owner").get("userId"), actor.userId()));
            }
            return cb.and(predicates.toArray(Predicate[]::new));
        };
        return devices.findAll(filter, Sort.by("id").descending()).stream().map(DeviceResponseDTO::from).toList();
    }

    public void checkOwnership(Device device, MaintenanceActor actor) {
        if(actor.role()==MaintenanceActor.Role.USER && (device.getOwner()==null || device.getOwner().getUserId()!=actor.userId())) {
            throw new AccessDeniedException("You may only access equipment you own");
        }
    }

    public DeviceResponseDTO detail(long id, MaintenanceActor actor) {
        var device=requireDevice(id);checkOwnership(device,actor);
        return DeviceResponseDTO.from(device);
    }

    public DeviceResponseDTO detailByCode(String code, MaintenanceActor actor) {
        if(code==null || code.isBlank() || code.strip().length()>100)throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Invalid device code");
        var device=devices.findByCodeAndDeletedAtIsNull(code.strip()).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Device not found"));
        checkOwnership(device,actor);return DeviceResponseDTO.from(device);
    }

    public DeviceResponseDTO detailByCode(String code) {
        if (code == null || code.isBlank() || code.strip().length() > 100) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid device code");
        }
        return DeviceResponseDTO.from(devices.findByCodeAndDeletedAtIsNull(code.strip())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Device not found")));
    }

    public Device requireDeviceForUpdate(long id) {
        validateId(id);
        return devices.findForUpdate(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Device not found"));
    }

    private void validateId(long id) {
        if (id <= 0) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid device id");
    }

    @Transactional(isolation=org.springframework.transaction.annotation.Isolation.READ_COMMITTED)
    public DeviceResponseDTO create(CreateDeviceRequestDTO request,long actorId) {
        if (devices.existsByCode(request.code())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Device code already exists");
        }
        var device = new Device(request.code(), request.name(), request.description(), request.location(),
                category(request.categoryId()), technician(request.technicianId()));
        var owner = owner(request.ownerId());
        device.setOwner(owner);
        device.moveTo(owner.getApartment());
        var response=save(device);
        automaticMaintenance.create(device,actorId);
        auditLog.record(device,java.util.Map.of(),"Thêm thiết bị",auditLog.actor(actorId));
        return response;
    }

    @Transactional
    public DeviceResponseDTO update(long id, UpdateDeviceRequestDTO request) {
        var device = requireDeviceForUpdate(id);
        var before=auditLog.snapshot(device);
        boolean ownerChanged = device.getOwner() == null || !device.getOwner().getUserId().equals(request.ownerId());
        device.update(request.name(), request.description(), device.getLocation(),
                category(request.categoryId()), technician(request.technicianId()));
        var owner = owner(request.ownerId());
        device.setOwner(owner);
        if (ownerChanged) device.moveTo(owner.getApartment());
        var result=save(device);
        auditLog.record(device,before,"Cập nhật thiết bị",null);
        return result;
    }

    @Transactional
    public DeviceResponseDTO changeStatus(long id, DeviceStatus status) {
        var device = requireDeviceForUpdate(id);
        var before=auditLog.snapshot(device);
        device.setStatus(status);
        var result=save(device);
        auditLog.record(device,before,"Đổi trạng thái thiết bị",null);
        return result;
    }

    @Transactional
    public void delete(long id) {
        var device = requireDeviceForUpdate(id);
        var before=auditLog.snapshot(device);
        device.softDelete();
        devices.saveAndFlush(device);
        auditLog.record(device,before,"Xóa thiết bị",null);
    }

    private EquipmentCategory category(long id) {
        return categories.findById(id).filter(EquipmentCategory::isActive)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Category not found or inactive"));
    }

    private User technician(Long id) {
        if (id == null) return null;
        return users.findById(id).filter(user -> user.isActive() && !user.isDeleted() && user.getRole().getRoleId() == 3L)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Technician not found or inactive"));
    }

    private User owner(Long id) {
        if(id==null)throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Owner is required");
        return users.findForUpdate(id).filter(user->user.isActive() && user.getRole().getRoleId()==1L && user.getApartment()!=null && user.getApartment().isActive())
                .orElseThrow(()->new ResponseStatusException(HttpStatus.BAD_REQUEST,"Chủ sở hữu phải là cư dân đang hoạt động và đã được gắn căn hộ"));
    }

    private DeviceResponseDTO save(Device device) {
        try {
            return DeviceResponseDTO.from(devices.saveAndFlush(device));
        } catch (DataIntegrityViolationException exception) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Device conflicts with existing data");
        }
    }

    public Page<DeviceResponseDTO> search(String search, Long categoryId, Long technicianId, String location,
                                          int page, int size) {
        return search(search, categoryId, technicianId, location, null, page, size);
    }

    public Page<DeviceResponseDTO> search(String search, Long categoryId, Long technicianId, String location,
                                          DeviceStatus status, int page, int size) {
        return search(search,categoryId,technicianId,location,status,page,size,null);
    }

    public Page<DeviceResponseDTO> search(String search, Long categoryId, Long technicianId, String location,
                                          DeviceStatus status, int page, int size, MaintenanceActor actor) {
        return search(search,categoryId,technicianId,location,status,page,size,actor,null);
    }

    public Page<DeviceResponseDTO> search(String search, Long categoryId, Long technicianId, String location,
                                          DeviceStatus status, int page, int size, MaintenanceActor actor,Long ownerId) {
        if (page < 0 || size < 1 || size > 100 || (categoryId != null && categoryId <= 0)
                || (technicianId != null && technicianId <= 0) || (ownerId != null && ownerId <= 0) || (search != null && search.length() > 255)
                || (location != null && location.length() > 255)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid device search parameters");
        }
        Specification<Device> filter = (root, query, cb) -> {
            var predicates = new ArrayList<Predicate>();
            predicates.add(cb.isNull(root.get("deletedAt")));
            if(actor!=null && actor.role()==MaintenanceActor.Role.USER)predicates.add(cb.equal(root.get("owner").get("userId"),actor.userId()));
            if(ownerId!=null)predicates.add(cb.equal(root.get("owner").get("userId"),ownerId));
            if (status != null) predicates.add(cb.equal(root.get("status"), status));
            if (search != null && !search.isBlank()) {
                String term = pattern(search);
                predicates.add(cb.or(cb.like(cb.lower(root.get("code")), term, '\\'),
                        cb.like(cb.lower(root.get("name")), term, '\\'),
                        cb.like(cb.lower(root.get("description")), term, '\\'),
                        cb.like(cb.lower(root.get("location")), term, '\\')));
            }
            if (categoryId != null) predicates.add(cb.equal(root.get("category").get("id"), categoryId));
            if (technicianId != null) predicates.add(cb.equal(root.get("technician").get("userId"), technicianId));
            if (location != null && !location.isBlank()) {
                predicates.add(cb.like(cb.lower(root.get("location")), pattern(location), '\\'));
            }
            return cb.and(predicates.toArray(Predicate[]::new));
        };
        return devices.findAll(filter, PageRequest.of(page, size, Sort.by("id").descending())).map(DeviceResponseDTO::from);
    }

    private static String pattern(String value) {
        return "%" + value.strip().toLowerCase(Locale.ROOT).replace("\\", "\\\\")
                .replace("%", "\\%").replace("_", "\\_") + "%";
    }
}
