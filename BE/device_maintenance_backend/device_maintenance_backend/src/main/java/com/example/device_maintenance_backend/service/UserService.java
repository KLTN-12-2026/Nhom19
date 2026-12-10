package com.example.device_maintenance_backend.service;

import com.example.device_maintenance_backend.dto.request.CreateUserRequestDTO;
import com.example.device_maintenance_backend.dto.response.UserResponseDTO;
import com.example.device_maintenance_backend.mapper.UserMapper;
import com.example.device_maintenance_backend.repository.RoleRepository;
import com.example.device_maintenance_backend.repository.UserRepository;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class UserService {
    private final ApartmentService apartments;
    private final AuditLogService auditLog;
    private static final int MYSQL_DUPLICATE_ENTRY = 1062;

    private final UserRepository users;
    private final RoleRepository roles;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository users, RoleRepository roles, PasswordEncoder passwordEncoder,AuditLogService auditLog, ApartmentService apartments) {
        this.apartments = apartments;
        this.auditLog=auditLog;
        this.users = users;
        this.roles = roles;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public UserResponseDTO createUser(CreateUserRequestDTO request) {
        var role = roles.findById(request.roleId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Role not found"));
        var user = UserMapper.toEntity(request, passwordEncoder.encode(request.password()), role);

        user.setApartment(apartments.assign(request.apartmentId(), request.roleId(), null));
        try {
            var saved=users.saveAndFlush(user);
            auditLog.record(saved,java.util.Map.of(),"Tạo tài khoản",null);
            return UserMapper.toResponseDTO(saved);
        } catch (DataIntegrityViolationException exception) {
            if (exception.getCause() instanceof ConstraintViolationException violation
                    && violation.getErrorCode() == MYSQL_DUPLICATE_ENTRY) {
                if (violation.getConstraintName() != null && violation.getConstraintName().contains("uk_user_apartment")) {
                    throw new ResponseStatusException(HttpStatus.CONFLICT, "Căn hộ đã được gắn với tài khoản khác. Vui lòng chọn căn hộ còn trống.");
                }
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Username or email already exists");
            }
            throw exception;
        }
    }
}
