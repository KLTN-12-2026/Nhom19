package com.example.device_maintenance_backend.entity;

import jakarta.persistence.*;
import java.util.UUID;

@Entity
@Table(name = "uploaded_images")
public class UploadedImage {
    @Id @Column(length = 36)
    private String id;
    @Column(name = "content_type", nullable = false, length = 30)
    private String contentType;
    @Lob @Column(nullable = false, columnDefinition = "LONGBLOB")
    private byte[] content;

    protected UploadedImage() { }
    public UploadedImage(String contentType, byte[] content) {
        this.id = UUID.randomUUID().toString();
        this.contentType = contentType;
        this.content = content;
    }
    public String getId() { return id; }
    public String getContentType() { return contentType; }
    public byte[] getContent() { return content; }
}
