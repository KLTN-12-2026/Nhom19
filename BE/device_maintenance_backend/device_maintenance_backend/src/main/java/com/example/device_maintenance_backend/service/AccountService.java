package com.example.device_maintenance_backend.service;

import com.example.device_maintenance_backend.dto.response.AccountResponseDTO;
import com.example.device_maintenance_backend.entity.User;
import com.example.device_maintenance_backend.dto.request.UpdateUserRequestDTO;
import com.example.device_maintenance_backend.repository.RoleRepository;
import org.springframework.dao.DataIntegrityViolationException;
import com.example.device_maintenance_backend.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.util.Locale;

@Service
@Transactional(readOnly = true)
public class AccountService {
    private final ApartmentService apartments;
    private final AuditLogService auditLog;
    private final UserRepository users;
    private final RoleRepository roles;
    private final org.springframework.security.crypto.password.PasswordEncoder passwords;

    public AccountService(UserRepository users, RoleRepository roles,
                          org.springframework.security.crypto.password.PasswordEncoder passwords,AuditLogService auditLog, ApartmentService apartments) {
        this.apartments = apartments;
        this.auditLog=auditLog;
        this.users = users;
        this.roles = roles;
        this.passwords = passwords;
    }

    public AccountResponseDTO getById(long id) {
        return AccountResponseDTO.from(requireUser(id));
    }

    public boolean verifyPassword(long userId, String currentPassword) {
        return passwords.matches(currentPassword, requireUser(userId).getPassword());
    }

    @Transactional
    public void changePassword(long userId, com.example.device_maintenance_backend.dto.request.ChangePasswordRequestDTO request) {
        var user = requireUserForUpdate(userId);
        var before=auditLog.snapshot(user);
        if (!passwords.matches(request.currentPassword(), user.getPassword())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Current password is incorrect");
        }
        if (!request.newPassword().equals(request.confirmPassword())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Password confirmation does not match");
        }
        if (passwords.matches(request.newPassword(), user.getPassword())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "New password must differ from current password");
        }
        user.changePassword(passwords.encode(request.newPassword()));
        users.saveAndFlush(user);
        auditLog.record(user,before,"Đổi mật khẩu",auditLog.actor(userId),AuditLogService.values("Bảo mật","Đã đổi mật khẩu"));
    }

    private User requireUser(long id) {
        if (id <= 0) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid account id");
        return users.findById(id).filter(user -> !user.isDeleted())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Account not found"));
    }

    @Transactional
    public AccountResponseDTO update(long id, UpdateUserRequestDTO request, long actorId) {
        User user = requireUserForUpdate(id);
        var before=auditLog.snapshot(user);
        if (id == actorId && request.roleId() != 2L) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Cannot remove your own admin role");
        }
        var role = roles.findById(request.roleId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Role not found"));
        if (users.existsByUserNameAndUserIdNot(request.userName(), id)
                || users.existsByEmailAndUserIdNot(request.email(), id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Username or email already exists");
        }
        user.setApartment(apartments.assign(request.apartmentId(), request.roleId(), id));
        user.updateProfile(request.userName(), request.email(), request.fullName(), request.phone(), role);
        try {
            var saved=users.saveAndFlush(user); auditLog.record(saved,before,"Cập nhật tài khoản",auditLog.actor(actorId)); return AccountResponseDTO.from(saved);
        } catch (DataIntegrityViolationException exception) {
            if (exception.getCause() instanceof org.hibernate.exception.ConstraintViolationException violation
                    && violation.getConstraintName() != null && violation.getConstraintName().contains("uk_user_apartment")) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Căn hộ đã được gắn với tài khoản khác. Vui lòng chọn căn hộ còn trống.");
            }
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Account update conflicts with existing data");
        }
    }

    @Transactional
    public AccountResponseDTO updateOwnProfile(long actorId,
            com.example.device_maintenance_backend.dto.request.UpdateProfileRequestDTO request) {
        User user=requireUserForUpdate(actorId);
        var before=auditLog.snapshot(user);
        if (users.existsByEmailAndUserIdNot(request.email(),actorId)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,"Email already exists");
        }
        user.updateProfile(user.getUserName(),request.email(),request.fullName(),request.phone(),user.getRole());
        try { var saved=users.saveAndFlush(user); auditLog.record(saved,before,"Cập nhật hồ sơ",auditLog.actor(actorId)); return AccountResponseDTO.from(saved); }
        catch (DataIntegrityViolationException exception) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,"Email already exists");
        }
    }

    @Transactional
    public AccountResponseDTO setActive(long id, boolean active, long actorId) {
        User user = requireUserForUpdate(id);
        var before=auditLog.snapshot(user);
        if (id == actorId && !active) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Cannot lock your own account");
        }
        user.setActive(active);
        var saved=users.saveAndFlush(user); auditLog.record(saved,before,"Đổi trạng thái tài khoản",auditLog.actor(actorId)); return AccountResponseDTO.from(saved);
    }

    @Transactional
    public void delete(long id, long actorId) {
        User user = requireUserForUpdate(id);
        var before=auditLog.snapshot(user);
        if (id == actorId) throw new ResponseStatusException(HttpStatus.CONFLICT, "Cannot delete your own account");
        user.softDelete();
        users.saveAndFlush(user);
        auditLog.record(user,before,"Xóa tài khoản",auditLog.actor(actorId));
    }

    private User requireUserForUpdate(long id) {
        if (id <= 0) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid account id");
        return users.findForUpdate(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Account not found"));
    }

    public Page<AccountResponseDTO> search(String search, Long roleId, Boolean active, Boolean available,
                                          int page, int size) {
        if (page < 0 || size < 1 || size > 100 || (roleId != null && roleId <= 0)
                || (search != null && search.length() > 254)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid account search parameters");
        }
        Specification<User> filter = (root, query, cb) -> {
            var predicates = new java.util.ArrayList<jakarta.persistence.criteria.Predicate>();
            predicates.add(cb.isNull(root.get("deletedAt")));
            if (search != null && !search.isBlank()) {
                String term = search.strip().toLowerCase(Locale.ROOT)
                        .replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_") + "%";
                // Vietnamese name order: the last word is the given name.
                var firstName = cb.function("substring_index", String.class,
                        cb.trim(root.<String>get("fullName")), cb.literal(" "), cb.literal(-1));
                predicates.add(cb.like(cb.lower(firstName), term, '\\'));
            }
            if (roleId != null) predicates.add(cb.equal(root.get("role").get("roleId"), roleId));
            if (active != null) predicates.add(cb.equal(root.get("active"), active));
            if (available != null) predicates.add(cb.equal(root.get("available"), available));
            return cb.and(predicates.toArray(jakarta.persistence.criteria.Predicate[]::new));
        };
        return users.findAll(filter, PageRequest.of(page, size, Sort.by("userId").descending()))
                .map(AccountResponseDTO::from);
    }
}
