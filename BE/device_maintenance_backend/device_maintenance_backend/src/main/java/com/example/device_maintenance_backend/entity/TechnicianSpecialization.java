package com.example.device_maintenance_backend.entity;

import jakarta.persistence.*;

@Entity @Table(name="technician_specializations")
public class TechnicianSpecialization {
    @EmbeddedId private TechnicianSpecializationId id;
    @MapsId("technicianId") @ManyToOne(fetch=FetchType.LAZY,optional=false)
    @JoinColumn(name="technician_id",nullable=false) private User technician;
    @MapsId("categoryId") @ManyToOne(fetch=FetchType.LAZY,optional=false)
    @JoinColumn(name="category_id",nullable=false) private EquipmentCategory category;
    protected TechnicianSpecialization() { }
    public TechnicianSpecialization(User technician,EquipmentCategory category) {
        this.id=new TechnicianSpecializationId(technician.getUserId(),category.getId());
        this.technician=technician; this.category=category;
    }
    public Long getTechnicianId() { return technician.getUserId(); }
    public EquipmentCategory getCategory() { return category; }
}
