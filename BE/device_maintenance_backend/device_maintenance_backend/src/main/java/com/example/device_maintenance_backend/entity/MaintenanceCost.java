package com.example.device_maintenance_backend.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;

@Entity @Table(name="maintenance_costs")
public class MaintenanceCost {
    public enum CostType { LABOR, MATERIAL, EXTERNAL_SERVICE, OTHER }
    public enum Status { PENDING, APPROVED, REJECTED }
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="request_id",nullable=false)
    private MaintenanceRequest request;
    @Column(name="created_by",nullable=false) private Long createdBy;
    @Enumerated(EnumType.STRING) @Column(name="cost_type",nullable=false) private CostType costType;
    @Column(nullable=false,length=500) private String description;
    @Column(nullable=false,precision=18,scale=2) private BigDecimal amount;
    @Enumerated(EnumType.STRING) @Column(nullable=false) private Status status=Status.PENDING;
    @Column(name="reviewed_by") private Long reviewedBy;
    @Column(name="reviewed_at") private Instant reviewedAt;
    @Column(name="review_note",columnDefinition="TEXT") private String reviewNote;
    @Column(name="created_at",nullable=false) private Instant createdAt;

    protected MaintenanceCost() { }
    public MaintenanceCost(MaintenanceRequest request,long createdBy,CostType type,String description,BigDecimal amount,Instant now) {
        this.request=request; this.createdBy=createdBy; this.createdAt=now;
        update(type,description,amount);
    }
    public void update(CostType type,String description,BigDecimal amount) {
        this.costType=type; this.description=description; this.amount=amount.setScale(2,RoundingMode.UNNECESSARY);
    }
    public void review(Status status,long reviewedBy,String note,Instant now) {
        this.status=status; this.reviewedBy=reviewedBy; this.reviewNote=note; this.reviewedAt=now;
    }
    public Long getId() { return id; }
    public MaintenanceRequest getRequest() { return request; }
    public Long getCreatedBy() { return createdBy; }
    public CostType getCostType() { return costType; }
    public String getDescription() { return description; }
    public BigDecimal getAmount() { return amount; }
    public Status getStatus() { return status; }
    public Long getReviewedBy() { return reviewedBy; }
    public Instant getReviewedAt() { return reviewedAt; }
    public String getReviewNote() { return reviewNote; }
    public Instant getCreatedAt() { return createdAt; }
}
