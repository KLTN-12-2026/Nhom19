package com.example.device_maintenance_backend.entity;

import jakarta.persistence.*;

@Entity @Table(name="checklist_templates")
public class ChecklistTemplate {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="category_id",nullable=false)
    private EquipmentCategory category;
    @Column(nullable=false,length=150) private String name;
    @Column(nullable=false) private boolean active=true;
    @Column(name="created_by",nullable=false) private Long createdBy;
    protected ChecklistTemplate() { }
    public ChecklistTemplate(EquipmentCategory category,String name,boolean active,long createdBy) {
        this.category=category; this.name=name; this.active=active; this.createdBy=createdBy;
    }
    public void update(EquipmentCategory category,String name,Boolean active) {
        this.category=category; this.name=name;
        if (active!=null) this.active=active;
    }
    public void deactivate() { active=false; }
    public Long getId() { return id; }
    public EquipmentCategory getCategory() { return category; }
    public boolean isActive() { return active; }
    public String getName() { return name; }
    public Long getCreatedBy() { return createdBy; }
}
