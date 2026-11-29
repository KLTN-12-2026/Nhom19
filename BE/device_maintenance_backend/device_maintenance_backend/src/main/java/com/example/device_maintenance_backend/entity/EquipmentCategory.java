package com.example.device_maintenance_backend.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "equipment_categories")
public class EquipmentCategory {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, length = 150)
    private String name;
    @Column(columnDefinition = "TEXT")
    private String description;
    @Column(nullable = false)
    private boolean active = true;

    protected EquipmentCategory() { }
    public EquipmentCategory(String name, String description, boolean active) {
        this.name = name;
        this.description = description;
        this.active = active;
    }

    public void update(String name, String description, Boolean active) {
        this.name = name;
        this.description = description;
        if (active != null) this.active = active;
    }

    public void deactivate() { active = false; }
    public Long getId() { return id; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public boolean isActive() { return active; }
}
