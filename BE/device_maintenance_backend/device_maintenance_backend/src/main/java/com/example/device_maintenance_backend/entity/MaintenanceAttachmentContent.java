package com.example.device_maintenance_backend.entity;

import jakarta.persistence.*;

@Entity
@Table(name="maintenance_attachment_contents")
public class MaintenanceAttachmentContent {
    @Id @Column(name="attachment_id") private Long attachmentId;
    @OneToOne(fetch=FetchType.LAZY,optional=false) @MapsId @JoinColumn(name="attachment_id")
    private MaintenanceAttachment attachment;
    @Lob @Column(nullable=false,columnDefinition="LONGBLOB") private byte[] content;

    protected MaintenanceAttachmentContent() { }
    public MaintenanceAttachmentContent(MaintenanceAttachment attachment,byte[] content) {
        this.attachment=attachment;
        this.content=content;
    }
    public byte[] getContent() { return content; }
}
