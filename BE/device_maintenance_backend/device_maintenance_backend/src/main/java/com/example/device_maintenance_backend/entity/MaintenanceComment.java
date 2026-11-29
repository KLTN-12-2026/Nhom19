package com.example.device_maintenance_backend.entity;

import jakarta.persistence.*;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Entity @Table(name="maintenance_comments")
public class MaintenanceComment {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch=FetchType.LAZY,optional=false)
    @JoinColumn(name="request_id",nullable=false) private MaintenanceRequest request;
    @Column(name="user_id",nullable=false) private Long userId;
    @Column(nullable=false,columnDefinition="TEXT") private String content;
    @Column(name="created_at",nullable=false) private Instant createdAt;
    @Column(name="updated_at",nullable=false) private Instant updatedAt;
    @Column(name="deleted_at") private Instant deletedAt;

    protected MaintenanceComment() { }
    public MaintenanceComment(MaintenanceRequest request,long userId,String content,Instant now) {
        this.request=request; this.userId=userId;
        this.createdAt=now.truncatedTo(ChronoUnit.MICROS);
        update(content,now);
    }
    public void update(String content,Instant now) { this.content=content; this.updatedAt=now.truncatedTo(ChronoUnit.MICROS); }
    public void softDelete(Instant now) { this.deletedAt=now.truncatedTo(ChronoUnit.MICROS); this.updatedAt=this.deletedAt; }
    public Long getId() { return id; }
    public MaintenanceRequest getRequest() { return request; }
    public Long getUserId() { return userId; }
    public String getContent() { return content; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
}
