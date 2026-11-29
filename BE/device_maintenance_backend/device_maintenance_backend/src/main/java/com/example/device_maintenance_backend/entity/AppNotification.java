package com.example.device_maintenance_backend.entity;

import jakarta.persistence.*;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Entity @Table(name="notifications")
public class AppNotification {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="user_id",nullable=false)
    private User recipient;
    @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="request_id") private MaintenanceRequest request;
    @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="schedule_id") private MaintenanceSchedule schedule;
    @Column(name="event_type",nullable=false,length=80) private String eventType;
    @Column(nullable=false,length=200) private String title;
    @Column(nullable=false,columnDefinition="TEXT") private String content;
    @Column(name="read_at") private Instant readAt;
    @Column(name="deleted_at") private Instant deletedAt;
    @Column(name="created_at",nullable=false) private Instant createdAt;
    protected AppNotification() { }
    public AppNotification(User recipient,MaintenanceRequest request,MaintenanceSchedule schedule,String eventType,
                           String title,String content,Instant now) {
        this.recipient=recipient; this.request=request; this.schedule=schedule; this.eventType=eventType;
        this.title=title; this.content=content; this.createdAt=now.truncatedTo(ChronoUnit.MICROS);
    }
    public void markRead(Instant now) { if (readAt==null) readAt=now.truncatedTo(ChronoUnit.MICROS); }
    public void softDelete(Instant now) { deletedAt=now.truncatedTo(ChronoUnit.MICROS); }
    public Long getId() { return id; }
    public String getEventType() { return eventType; }
    public String getTitle() { return title; }
    public String getContent() { return content; }
    public Long getRequestId() { return request==null ? null : request.getId(); }
    public Long getScheduleId() { return schedule==null ? null : schedule.getId(); }
    public Instant getReadAt() { return readAt; }
    public Instant getCreatedAt() { return createdAt; }
}
