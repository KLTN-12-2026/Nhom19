package com.example.device_maintenance_backend.service;

import com.example.device_maintenance_backend.entity.Location;
import com.example.device_maintenance_backend.repository.LocationRepository;
import com.example.device_maintenance_backend.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional(readOnly = true)
public class ApartmentService {
    private final LocationRepository locations;
    private final UserRepository users;
    public ApartmentService(LocationRepository locations, UserRepository users) {
        this.locations = locations;
        this.users = users;
    }
    public record Option(Long id, String name) { }
    public java.util.List<Option> available() {
        return locations.findAvailableApartments().stream().map(l -> new Option(l.getId(), l.getName())).toList();
    }
    @Transactional
    public Location assign(Long apartmentId, Long roleId, Long userId) {
        if (!Long.valueOf(1).equals(roleId)) return null;
        if (apartmentId == null) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Vui lòng chọn căn hộ cho cư dân.");
        var apartment = locations.findForUpdate(apartmentId)
                .filter(l -> l.isApartment() && l.isActive())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Căn hộ không tồn tại hoặc đã ngừng sử dụng."));
        if (users.existsByApartment_IdAndUserIdNot(apartmentId, userId == null ? -1L : userId))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Căn hộ đã được gắn với tài khoản khác. Vui lòng chọn căn hộ còn trống.");
        return apartment;
    }
}
