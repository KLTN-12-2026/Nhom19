package com.example.device_maintenance_backend.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name="maintenance_schedules")
public class MaintenanceSchedule {
    public enum IntervalUnit { DAY, WEEK, MONTH, YEAR }
    public enum Status { ACTIVE, PAUSED, INACTIVE }
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="equipment_id",nullable=false)
    private Device device;
    @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="template_id") private ChecklistTemplate template;
    @Column(name="created_by",nullable=false) private Long createdBy;
    @Column(name="preferred_technician_id") private Long preferredTechnicianId;
    @Column(nullable=false,length=200) private String name;
    @Column(columnDefinition="TEXT") private String description;
    @Column(name="interval_value",nullable=false) private int intervalValue;
    @Enumerated(EnumType.STRING) @Column(name="interval_unit",nullable=false) private IntervalUnit intervalUnit;
    @Column(name="next_due_at",nullable=false) private Instant nextDueAt;
    @Column(name="anchor_due_at",nullable=false) private Instant anchorDueAt;
    @Column(name="occurrence_index",nullable=false) private long occurrenceIndex;
    @Enumerated(EnumType.STRING) @Column(nullable=false) private Status status=Status.ACTIVE;
    @Column(name="created_at",nullable=false) private Instant createdAt;
    @Column(name="updated_at",nullable=false) private Instant updatedAt;
    @Version @Column(nullable=false) private long version;

    protected MaintenanceSchedule() { }
    public MaintenanceSchedule(Device device,long createdBy) { this.device=device; this.createdBy=createdBy; }
    public void configure(String name,String description,ChecklistTemplate template,Long preferredTechnicianId,
                          int intervalValue,IntervalUnit intervalUnit,Instant nextDueAt) {
        this.name=name; this.description=description; this.template=template;
        this.preferredTechnicianId=preferredTechnicianId;
        if (this.intervalValue!=intervalValue || this.intervalUnit!=intervalUnit || !nextDueAt.equals(this.nextDueAt)) {
            this.anchorDueAt=nextDueAt; this.occurrenceIndex=0;
        }
        this.intervalValue=intervalValue; this.intervalUnit=intervalUnit; this.nextDueAt=nextDueAt;
    }
    public void advance(Instant nextDueAt) { this.occurrenceIndex++; this.nextDueAt=nextDueAt; }
    public void setStatus(Status status) { this.status=status; }
    @PrePersist void onCreate() { createdAt=updatedAt=Instant.now(); }
    @PreUpdate void onUpdate() { updatedAt=Instant.now(); }
    public Long getId() { return id; }
    public Device getDevice() { return device; }
    public ChecklistTemplate getTemplate() { return template; }
    public Long getCreatedBy() { return createdBy; }
    public Long getPreferredTechnicianId() { return preferredTechnicianId; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public int getIntervalValue() { return intervalValue; }
    public IntervalUnit getIntervalUnit() { return intervalUnit; }
    public Instant getNextDueAt() { return nextDueAt; }
    public Instant getAnchorDueAt() { return anchorDueAt; }
    public long getOccurrenceIndex() { return occurrenceIndex; }
    public Status getStatus() { return status; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
    public long getVersion() { return version; }
}
