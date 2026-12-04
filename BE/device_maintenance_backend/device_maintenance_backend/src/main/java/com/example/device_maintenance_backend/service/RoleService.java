package com.example.device_maintenance_backend.service;

import com.example.device_maintenance_backend.dto.response.RoleResponseDTO;
import com.example.device_maintenance_backend.entity.Role;
import com.example.device_maintenance_backend.repository.RoleRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;
import java.util.Map;

@Service
@Transactional(readOnly = true)
public class RoleService {
    private static final Map<Long, String> CODES = Map.of(1L, "USER", 2L, "ADMIN", 3L, "TECHNICIAN");
    private final RoleRepository roles;

    public RoleService(RoleRepository roles) { this.roles = roles; }

    public List<RoleResponseDTO> list() {
        return roles.findAllById(List.of(1L, 2L, 3L)).stream()
                .sorted(java.util.Comparator.comparing(Role::getRoleId)).map(this::toDTO).toList();
    }

    public RoleResponseDTO detail(long id) {
        if (id <= 0) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid role id");
        if (!CODES.containsKey(id)) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Role not found");
        return toDTO(roles.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Role not found")));
    }

    private RoleResponseDTO toDTO(Role role) {
        return new RoleResponseDTO(role.getRoleId(), CODES.get(role.getRoleId()), role.getDescription());
    }
}
