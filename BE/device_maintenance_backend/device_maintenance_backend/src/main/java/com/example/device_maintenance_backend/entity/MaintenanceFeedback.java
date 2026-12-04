package com.example.device_maintenance_backend.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Entity @Table(name="maintenance_feedback")
public class MaintenanceFeedback {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch=FetchType.LAZY,optional=false)
    @JoinColumn(name="request_id",nullable=false,unique=true) private MaintenanceRequest request;
    @Column(name="user_id",nullable=false) private Long userId;
    @Column(name="technician_id") private Long technicianId;
    @JdbcTypeCode(SqlTypes.TINYINT) @Column(nullable=false) private int rating;
    @JdbcTypeCode(SqlTypes.TINYINT) @Column(name="quality_rating") private Integer quality;
    @JdbcTypeCode(SqlTypes.TINYINT) @Column(name="timeliness_rating") private Integer timeliness;
    @JdbcTypeCode(SqlTypes.TINYINT) @Column(name="attitude_rating") private Integer attitude;
    @JdbcTypeCode(SqlTypes.TINYINT) @Column(name="expertise_rating") private Integer expertise;
    @Column(columnDefinition="TEXT") private String comment;
    @Column(name="created_at",nullable=false) private Instant createdAt;
    @Column(name="updated_at",nullable=false) private Instant updatedAt;

    protected MaintenanceFeedback() { }
    public MaintenanceFeedback(MaintenanceRequest request,long userId,int rating,String comment,Instant now) {
        this.request=request; this.userId=userId; this.createdAt=now.truncatedTo(ChronoUnit.MICROS);
        update(rating,comment,now);
    }
    // An explicit edit after a new repair cycle reviews the currently assigned technician.
    public void update(int rating,String comment,Instant now) {
        quality=null; timeliness=null; attitude=null; expertise=null;
        this.rating=rating; this.comment=comment; this.technicianId=request.getTechnicianId();
        this.updatedAt=now.truncatedTo(ChronoUnit.MICROS);
    }
    public Long getId() { return id; }
    public MaintenanceRequest getRequest() { return request; }
    public Long getUserId() { return userId; }
    public Long getTechnicianId() { return technicianId; }
    public int getRating() { return rating; }
    public double getAverageRating() { return quality==null ? rating : (quality+timeliness+attitude+expertise)/4.0; }
    public void rateCriteria(int quality,int timeliness,int attitude,int expertise) {
        this.quality=quality; this.timeliness=timeliness; this.attitude=attitude; this.expertise=expertise;
    }
    public java.util.Map<String,Integer> getCriteria() {
        return quality==null ? null : java.util.Map.of("quality",quality,"timeliness",timeliness,"attitude",attitude,"expertise",expertise);
    }
    public String getComment() { return comment; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
}
