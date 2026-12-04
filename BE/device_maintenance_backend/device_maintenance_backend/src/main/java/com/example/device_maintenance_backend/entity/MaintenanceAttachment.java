package com.example.device_maintenance_backend.entity;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name="maintenance_attachments")
public class MaintenanceAttachment {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="request_id",nullable=false)
    private MaintenanceRequest request;
    @Column(name="ai_message_id") private Long aiMessageId;
    @Column(name="uploaded_by",nullable=false) private Long uploadedBy;
    @Column(name="file_name",nullable=false,length=255) private String fileName;
    @Column(name="storage_key",nullable=false,unique=true,length=512) private String storageKey;
    @Column(name="mime_type",nullable=false,length=100) private String mimeType;
    @Column(name="size_bytes",nullable=false) private long sizeBytes;
    @Column(name="created_at",nullable=false) private Instant createdAt;
    @Column(name="deleted_at") private Instant deletedAt;

    protected MaintenanceAttachment() { }
    public MaintenanceAttachment(MaintenanceRequest request,long uploadedBy,String fileName,String mimeType,long sizeBytes) {
        this.request=request;
        this.uploadedBy=uploadedBy;
        this.fileName=fileName;
        this.mimeType=mimeType;
        this.sizeBytes=sizeBytes;
        this.storageKey="maintenance-attachments/"+UUID.randomUUID();
        this.createdAt=Instant.now();
    }
    public void softDelete() { deletedAt=Instant.now(); }
    public Long getId() { return id; }
    public Long getUploadedBy() { return uploadedBy; }
    public String getFileName() { return fileName; }
    public String getMimeType() { return mimeType; }
    public long getSizeBytes() { return sizeBytes; }
    public Instant getCreatedAt() { return createdAt; }
}
