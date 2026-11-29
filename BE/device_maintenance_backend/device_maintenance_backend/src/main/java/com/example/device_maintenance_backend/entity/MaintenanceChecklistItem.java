package com.example.device_maintenance_backend.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity @Table(name="maintenance_checklist_items",uniqueConstraints=@UniqueConstraint(columnNames={"request_id","sort_order"}))
public class MaintenanceChecklistItem {
    public enum Result { PENDING, PASS, FAIL, NOT_APPLICABLE }
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="request_id",nullable=false) private MaintenanceRequest request;
    @Column(name="source_item_id") private Long sourceItemId;
    @Column(nullable=false,length=500) private String instruction;
    @Column(name="sort_order",nullable=false) private int sortOrder;
    @Column(name="`required`",nullable=false) private boolean required;
    @Enumerated(EnumType.STRING) @Column(nullable=false) private Result result=Result.PENDING;
    @Column(columnDefinition="TEXT") private String note;
    @Column(name="checked_by") private Long checkedBy;
    @Column(name="checked_at") private Instant checkedAt;
    protected MaintenanceChecklistItem() { }
    public MaintenanceChecklistItem(MaintenanceRequest request,ChecklistTemplateItem source) {
        this.request=request; this.sourceItemId=source.getId(); this.instruction=source.getInstruction();
        this.sortOrder=source.getSortOrder(); this.required=source.isRequired();
    }
    public void record(Result result,String note,long actorId,Instant checkedAt) {
        this.result=result; this.note=note;
        this.checkedBy=result==Result.PENDING ? null : actorId;
        this.checkedAt=result==Result.PENDING ? null : checkedAt;
    }
    public boolean isBlocking() {
        return required && (result==Result.PENDING || result==Result.FAIL
                || (result==Result.NOT_APPLICABLE && (note==null || note.isBlank())));
    }
    public Long getId() { return id; }
    public Long getSourceItemId() { return sourceItemId; }
    public String getInstruction() { return instruction; }
    public int getSortOrder() { return sortOrder; }
    public boolean isRequired() { return required; }
    public Result getResult() { return result; }
    public String getNote() { return note; }
    public Long getCheckedBy() { return checkedBy; }
    public Instant getCheckedAt() { return checkedAt; }
}
