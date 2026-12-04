package com.example.device_maintenance_backend.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "maintenance_status_history")
public class MaintenanceStatusHistory {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "request_id", nullable = false)
    private MaintenanceRequest request;
    @Column(name = "changed_by") private Long changedBy;
    @Column(name = "old_status", length = 30) private String oldStatus;
    @Column(name = "new_status", nullable = false, length = 30) private String newStatus;
    @Column(columnDefinition = "TEXT") private String note;
    @Column(name = "old_technician_id") private Long oldTechnicianId;
    @Column(name = "new_technician_id") private Long newTechnicianId;
    @Column(name = "created_at", nullable = false) private Instant createdAt;

    protected MaintenanceStatusHistory() { }
    public MaintenanceStatusHistory(MaintenanceRequest request, Long changedBy, MaintenanceRequest.Status oldStatus,
                                    Long oldTechnicianId, String note) {
        this.request=request;
        this.changedBy=changedBy;
        this.oldStatus=oldStatus == null ? null : oldStatus.name();
        this.newStatus=request.getStatus().name();
        this.oldTechnicianId=oldTechnicianId;
        this.newTechnicianId=request.getTechnicianId();
        this.note=note;
        this.createdAt=Instant.now();
    }
    public Long getId() { return id; }
    public Long getChangedBy() { return changedBy; }
    public String getOldStatus() { return oldStatus; }
    public String getNewStatus() { return newStatus; }
    public String getNote() { return note; }
    public Long getOldTechnicianId() { return oldTechnicianId; }
    public Long getNewTechnicianId() { return newTechnicianId; }
    public Instant getCreatedAt() { return createdAt; }
}
