package com.example.device_maintenance_backend.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name="audit_logs")
@org.hibernate.annotations.Immutable
public class AuditLog {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @Column(name="occurred_at",nullable=false,updatable=false) private Instant occurredAt;
    @Column(name="actor_id",updatable=false) private Long actorId;
    @Column(name="actor_name",nullable=false,length=150,updatable=false) private String actorName;
    @Column(name="actor_username",nullable=false,length=64,updatable=false) private String actorUsername;
    @Column(name="actor_role",nullable=false,length=20,updatable=false) private String actorRole;
    @Column(nullable=false,length=20,updatable=false) private String category;
    @Column(nullable=false,length=120,updatable=false) private String action;
    @Column(name="entity_id",nullable=false,updatable=false) private Long entityId;
    @Column(name="entity_name",nullable=false,length=255,updatable=false) private String entityName;
    @Column(name="device_name",length=200,updatable=false) private String deviceName;
    @Column(name="owner_name",length=150,updatable=false) private String ownerName;
    @Column(nullable=false,length=1000,updatable=false) private String summary;
    @Column(name="before_values",nullable=false,columnDefinition="LONGTEXT",updatable=false) private String beforeValues;
    @Column(name="after_values",nullable=false,columnDefinition="LONGTEXT",updatable=false) private String afterValues;
    protected AuditLog() { }
    public AuditLog(Instant time,Long actorId,String actorName,String username,String role,String category,String action,
                    long entityId,String entityName,String deviceName,String ownerName,String summary,String before,String after) {
        this.occurredAt=time;this.actorId=actorId;this.actorName=actorName;this.actorUsername=username;this.actorRole=role;
        this.category=category;this.action=action;this.entityId=entityId;this.entityName=entityName;this.deviceName=deviceName;
        this.ownerName=ownerName;this.summary=summary;this.beforeValues=before;this.afterValues=after;
    }
    public Long getId(){return id;} public Instant getOccurredAt(){return occurredAt;}
    public Long getActorId(){return actorId;} public String getActorName(){return actorName;}
    public String getActorUsername(){return actorUsername;} public String getActorRole(){return actorRole;}
    public String getCategory(){return category;} public String getAction(){return action;}
    public Long getEntityId(){return entityId;} public String getEntityName(){return entityName;}
    public String getDeviceName(){return deviceName;} public String getOwnerName(){return ownerName;}
    public String getSummary(){return summary;} public String getBeforeValues(){return beforeValues;} public String getAfterValues(){return afterValues;}
}
