package com.example.device_maintenance_backend.entity;

import jakarta.persistence.*;
import java.io.Serializable;
import java.util.Objects;

@Embeddable
public class TechnicianSpecializationId implements Serializable {
    @Column(name="technician_id") private Long technicianId;
    @Column(name="category_id") private Long categoryId;
    protected TechnicianSpecializationId() { }
    public TechnicianSpecializationId(Long technicianId,Long categoryId) { this.technicianId=technicianId; this.categoryId=categoryId; }
    @Override public boolean equals(Object other) {
        if (this==other) return true;
        if (!(other instanceof TechnicianSpecializationId that)) return false;
        return Objects.equals(technicianId,that.technicianId) && Objects.equals(categoryId,that.categoryId);
    }
    @Override public int hashCode() { return Objects.hash(technicianId,categoryId); }
}
