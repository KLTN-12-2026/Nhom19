package com.example.device_maintenance_backend.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "equipment")
public class Device {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "image_id", length = 36)
    private String imageId;
    public String getImageId() { return imageId; }
    public void setImageId(String imageId) { this.imageId = imageId; }
    public String getImageUrl() {
        return imageId == null ? null : "/api/v1/devices/" + id + "/image?v=" + imageId;
    }
    @Column(nullable = false, unique = true, length = 100)
    private String code;
    @Column(nullable = false, length = 200)
    private String name;
    @Column(columnDefinition = "TEXT")
    private String description;
    @Column(length = 255)
    private String location;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "location_id")
    private Location managedLocation;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "category_id", nullable = false)
    private EquipmentCategory category;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "technician_id")
    private User technician;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_id")
    private User owner;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    @org.hibernate.annotations.ColumnDefault("'ACTIVE'")
    private DeviceStatus status = DeviceStatus.ACTIVE;
    @Column(name = "deleted_at")
    private java.time.Instant deletedAt;

    public Device(String code, String name, String description, String location,
                  EquipmentCategory category, User technician) {
        this.code = code;
        update(name, description, location, category, technician);
    }

    public void update(String name, String description, String location, EquipmentCategory category, User technician) {
        this.name = name;
        this.description = description;
        // Existing PUT requests still send a free-text location. A changed or
        // cleared value detaches the managed location rather than retaining a stale ID.
        if (managedLocation != null && !java.util.Objects.equals(managedLocation.getName(), location)) {
            managedLocation = null;
        }
        this.location = location;
        this.category = category;
        this.technician = technician;
    }

    public DeviceStatus getStatus() { return status; }
    public void setStatus(DeviceStatus status) { this.status = status; }
    public boolean isDeleted() { return deletedAt != null; }
    public void softDelete() { deletedAt = java.time.Instant.now(); }

    protected Device() { }
    public Long getId() { return id; }
    public String getCode() { return code; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public String getLocation() { return managedLocation == null ? location : managedLocation.getName(); }
    public Long getLocationId() { return managedLocation == null ? null : managedLocation.getId(); }
    public void moveTo(Location location) {
        this.managedLocation = location;
        this.location = location.getName();
    }
    public EquipmentCategory getCategory() { return category; }
    public User getTechnician() { return technician; }
    public User getOwner() { return owner; }
    public void setOwner(User owner) { this.owner = owner; }
}
