package com.example.device_maintenance_backend.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "ai_sessions")
public class AiSession {
    public enum Status { OPEN, CLOSED, FAILED }
    public enum Severity { LOW, MEDIUM, HIGH, CRITICAL, UNKNOWN }

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "equipment_id")
    private Device device;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "request_id")
    private MaintenanceRequest request;
    @Enumerated(EnumType.STRING) @Column(nullable = false)
    private Status status = Status.OPEN;
    @Column(name = "model_name", length = 100)
    private String modelName;
    @Column(name = "possible_causes", columnDefinition = "TEXT")
    private String possibleCauses;
    @Column(name = "suggested_steps", columnDefinition = "TEXT")
    private String suggestedSteps;
    @Column(name = "safety_warning", columnDefinition = "TEXT")
    private String safetyWarning;
    @Enumerated(EnumType.STRING) @Column(nullable = false)
    private Severity severity = Severity.UNKNOWN;
    @Column(name = "recommend_technician")
    private Boolean recommendTechnician;
    @Column(name = "diagnosed_at")
    private Instant diagnosedAt;
    private Boolean helpful;
    @Column(name = "feedback_comment", columnDefinition = "TEXT")
    private String feedbackComment;
    @Column(name = "feedback_at")
    private Instant feedbackAt;
    @Column(name = "created_at", nullable = false)
    private Instant createdAt;
    @Column(name = "closed_at")
    private Instant closedAt;
    // Nullable until a later API records the user's resolution outcome.
    @Column(name = "self_resolved")
    private Boolean selfResolved;
    @Column(columnDefinition = "TEXT")
    private String resolution;
    @Column(name = "resolved_at")
    private Instant resolvedAt;
    @Column(name = "message_lock_token", length = 36)
    private String messageLockToken;
    @Column(name = "message_lock_until")
    private Instant messageLockUntil;

    @Column(name="repair_title",length=200) private String repairTitle;
    @Column(name="repair_description",columnDefinition="TEXT") private String repairDescription;
    @org.hibernate.annotations.ColumnDefault("false") @Column(name="repair_ready",nullable=false) private boolean repairReady;
    public String getRepairTitle(){return repairTitle;}
    public String getRepairDescription(){return repairDescription;}
    public boolean isRepairReady(){return repairReady;}
    public void diagnosisDraft(String title,String description,boolean ready){repairTitle=title;repairDescription=description;repairReady=ready;}
    public void selfResolve(String note){selfResolved=true;resolution=note;resolvedAt=Instant.now();closedAt=resolvedAt;status=Status.CLOSED;}
    public void linkRequest(MaintenanceRequest request){this.request=request;selfResolved=false;closedAt=Instant.now();status=Status.CLOSED;}

    protected AiSession() { }

    public AiSession(Device device, User user) {
        this.device = device;
        this.user = user;
    }

    @PrePersist
    void onCreate() { createdAt = Instant.now(); }

    public Long getId() { return id; }
    public Device getDevice() { return device; }
    public User getUser() { return user; }
    public Status getStatus() { return status; }
    public Instant getCreatedAt() { return createdAt; }
    public Long getRequestId() { return request == null ? null : request.getId(); }
    public String getModelName() { return modelName; }
    public String getPossibleCauses() { return possibleCauses; }
    public String getSuggestedSteps() { return suggestedSteps; }
    public String getSafetyWarning() { return safetyWarning; }
    public Severity getSeverity() { return severity; }
    public Boolean getRecommendTechnician() { return recommendTechnician; }
    public Instant getDiagnosedAt() { return diagnosedAt; }
    public Boolean getHelpful() { return helpful; }
    public String getFeedbackComment() { return feedbackComment; }
    public Instant getFeedbackAt() { return feedbackAt; }
    public Instant getClosedAt() { return closedAt; }
    public Boolean getSelfResolved() { return selfResolved; }
    public String getResolution() { return resolution; }
    public Instant getResolvedAt() { return resolvedAt; }

    public boolean messageInProgress(Instant now) {
        return messageLockToken != null && messageLockUntil != null && messageLockUntil.isAfter(now);
    }

    public void reserveMessage(String token, Instant until) {
        messageLockToken = token;
        messageLockUntil = until;
    }

    public boolean ownsMessageReservation(String token, Instant now) {
        return token.equals(messageLockToken) && messageInProgress(now);
    }

    public void completeMessage(String model) {
        modelName = model;
        messageLockToken = null;
        messageLockUntil = null;
    }
}
