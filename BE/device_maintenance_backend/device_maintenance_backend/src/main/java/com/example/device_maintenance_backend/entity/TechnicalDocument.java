package com.example.device_maintenance_backend.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "technical_documents")
public class TechnicalDocument {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "equipment_id", nullable = false)
    private Device device;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "uploaded_by", nullable = false)
    private User uploadedBy;
    @Column(name = "file_name", nullable = false, length = 255)
    private String fileName;
    @Column(name = "mime_type", nullable = false, length = 100)
    private String mimeType;
    @Column(name = "size_bytes", nullable = false)
    private long sizeBytes;
    @Lob @Basic(fetch = FetchType.LAZY) @Column(nullable = false, columnDefinition = "LONGBLOB")
    private byte[] content;
    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected TechnicalDocument() { }
    public TechnicalDocument(Device device, User uploadedBy, String fileName, String mimeType, byte[] content) {
        this.device = device;
        this.uploadedBy = uploadedBy;
        this.fileName = fileName;
        this.mimeType = mimeType;
        this.content = content;
        this.sizeBytes = content.length;
        this.createdAt = Instant.now();
    }
    public Long getId() { return id; }
    public String getFileName() { return fileName; }
    public String getMimeType() { return mimeType; }
    public long getSizeBytes() { return sizeBytes; }
    public byte[] getContent() { return content; }
    public Long getUploadedById() { return uploadedBy.getUserId(); }
    public Instant getCreatedAt() { return createdAt; }
}
