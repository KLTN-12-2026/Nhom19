package com.example.device_maintenance_backend.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "maintenance_requests", uniqueConstraints = @UniqueConstraint(columnNames = {"schedule_id", "scheduled_for"}))
public class MaintenanceRequest {
    public enum RequestType { CORRECTIVE, PREVENTIVE }
    public enum Status {
        CREATED, AI_DIAGNOSING, AI_DIAGNOSED, SELF_RESOLVED, PENDING, ASSIGNED, ACCEPTED,
        IN_PROGRESS, ON_HOLD, RESOLVED, COMPLETED, REOPENED, CANCELLED
    }

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "equipment_id", nullable = false)
    private Device device;
    @Column(name = "technician_id")
    private Long technicianId;
    @Column(name = "requester_id")
    private Long requesterId;
    @Column(name = "schedule_id")
    private Long scheduleId;
    @Column(name = "scheduled_for")
    private Instant scheduledFor;
    @Column(name="work_date")
    // A calendar date must bypass UTC timestamp conversion in JDBC.
    @org.hibernate.annotations.JdbcTypeCode(org.hibernate.type.SqlTypes.LOCAL_DATE)
    private java.time.LocalDate workDate;
    public java.time.LocalDate getWorkDate(){return workDate;}
    public void scheduleWork(java.time.LocalDate date){this.workDate=date;}
    @Enumerated(EnumType.STRING) @Column(name = "request_type", nullable = false)
    private RequestType requestType;
    @Column(nullable = false, length = 200)
    private String title;
    @Column(nullable = false, columnDefinition = "TEXT")
    private String description;
    @Enumerated(EnumType.STRING) @Column(nullable = false)
    private Status status;
    @Column(name = "actual_cause", columnDefinition = "TEXT")
    private String actualCause;
    @Column(columnDefinition = "TEXT")
    private String resolution;
    @Column(name = "created_at", nullable = false)
    private Instant createdAt;
    @Column(name = "resolved_at")
    private Instant resolvedAt;
    @Column(name = "completed_at")
    private Instant completedAt;
    @Column(name = "accepted_at")
    private Instant acceptedAt;
    @Column(name = "started_at")
    private Instant startedAt;
    @Column(name = "updated_at", nullable = false)
    @org.hibernate.annotations.ColumnDefault("CURRENT_TIMESTAMP")
    private Instant updatedAt;
    @Version @Column(nullable = false)
    @org.hibernate.annotations.ColumnDefault("0")
    private long version;

    public MaintenanceRequest(Device device, long requesterId, String title, String description) {
        this.device = device;
        this.requesterId = requesterId;
        this.title = title;
        this.description = description;
        this.requestType = RequestType.CORRECTIVE;
        this.status = Status.CREATED;
    }

    public static MaintenanceRequest preventive(MaintenanceSchedule schedule, Long technicianId) {
        var request=new MaintenanceRequest();
        request.device=schedule.getDevice();
        request.scheduleId=schedule.getId();
        request.scheduledFor=schedule.getNextDueAt();
        request.requestType=RequestType.PREVENTIVE;
        request.title=schedule.getName();
        request.description=schedule.getDescription()==null || schedule.getDescription().isBlank()
                ? "Scheduled preventive maintenance: "+schedule.getName() : schedule.getDescription();
        request.technicianId=technicianId;
        request.status=technicianId==null ? Status.PENDING : Status.ASSIGNED;
        return request;
    }

    @PrePersist
    void onCreate() { createdAt = updatedAt = Instant.now(); }
    @PreUpdate
    void onUpdate() { updatedAt = Instant.now(); }

    public void updateIssue(String title, String description) { this.title = title; this.description = description; }
    public void touch() { updatedAt=Instant.now(); }
    public void transition(Status status) { this.status = status; }
    public void assign(long technicianId) {
        this.technicianId = technicianId;
        acceptedAt = startedAt = resolvedAt = completedAt = null;
        status = Status.ASSIGNED;
    }
    public void accept(long technicianId) {
        this.technicianId = technicianId;
        acceptedAt = Instant.now();
        status = Status.ACCEPTED;
    }
    public void progress(Status status) {
        if (status == Status.IN_PROGRESS && startedAt == null) startedAt = Instant.now();
        this.status = status;
    }
    public void resolve(String actualCause, String resolution) {
        this.actualCause = actualCause;
        this.resolution = resolution;
        resolvedAt = Instant.now();
        status = Status.RESOLVED;
    }
    public void complete() { completedAt = Instant.now(); status = Status.COMPLETED; }
    public void selfResolve(String note) {
        resolution = note;
        resolvedAt = completedAt = Instant.now();
        status = Status.SELF_RESOLVED;
    }
    public void reopen() {
        acceptedAt = startedAt = resolvedAt = completedAt = null;
        status = Status.REOPENED;
    }

    protected MaintenanceRequest() { }
    public Long getId() { return id; }
    public Long getTechnicianId() { return technicianId; }
    public RequestType getRequestType() { return requestType; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public Status getStatus() { return status; }
    public String getActualCause() { return actualCause; }
    public String getResolution() { return resolution; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getResolvedAt() { return resolvedAt; }
    public Instant getCompletedAt() { return completedAt; }
    public Device getDevice() { return device; }
    public Long getRequesterId() { return requesterId; }
    public Long getResidentId() {
        return requestType==RequestType.PREVENTIVE && device.getOwner()!=null ? device.getOwner().getUserId() : requesterId;
    }
    public Long getScheduleId() { return scheduleId; }
    public Instant getScheduledFor() { return scheduledFor; }
    public Instant getAcceptedAt() { return acceptedAt; }
    public Instant getStartedAt() { return startedAt; }
    public Instant getUpdatedAt() { return updatedAt; }
    public long getVersion() { return version; }
}
