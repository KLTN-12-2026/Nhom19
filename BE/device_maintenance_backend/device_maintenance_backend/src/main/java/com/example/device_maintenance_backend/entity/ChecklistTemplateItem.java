package com.example.device_maintenance_backend.entity;

import jakarta.persistence.*;

@Entity @Table(name="checklist_template_items",uniqueConstraints=@UniqueConstraint(columnNames={"template_id","sort_order"}))
public class ChecklistTemplateItem {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="template_id",nullable=false) private ChecklistTemplate template;
    @Column(nullable=false,length=500) private String instruction;
    @Column(name="sort_order",nullable=false) private int sortOrder;
    @Column(name="`required`",nullable=false) private boolean required=true;
    protected ChecklistTemplateItem() { }
    public ChecklistTemplateItem(ChecklistTemplate template,String instruction,int sortOrder,boolean required) {
        this.template=template; this.instruction=instruction; this.sortOrder=sortOrder; this.required=required;
    }
    public Long getId() { return id; }
    public String getInstruction() { return instruction; }
    public int getSortOrder() { return sortOrder; }
    public boolean isRequired() { return required; }
}
