package com.example.device_maintenance_backend.entity;
import jakarta.persistence.*;
import java.time.Instant;
@Entity @Table(name="ai_attachments")
public class AiAttachment {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="session_id",nullable=false) private AiSession session;
    @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="message_id",nullable=false) private AiMessage message;
    @OneToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="image_id",nullable=false,unique=true) private UploadedImage image;
    @Column(name="original_file_name",nullable=false,length=255) private String fileName;
    @Column(name="content_type",nullable=false,length=30) private String contentType;
    @Column(name="file_size",nullable=false) private long fileSize;
    @Column(name="created_at",nullable=false) private Instant createdAt;
    protected AiAttachment() { }
    public AiAttachment(AiSession session,AiMessage message,UploadedImage image,String fileName,Instant now) {
        this.session=session;this.message=message;this.image=image;this.fileName=fileName;
        this.contentType=image.getContentType();this.fileSize=image.getContent().length;this.createdAt=now;
    }
    public Long getId(){return id;}
    public Long getSessionId(){return session.getId();}
    public Long getMessageId(){return message.getId();}
    public UploadedImage getImage(){return image;}
    public String getFileName(){return fileName;}
    public String getContentType(){return contentType;}
    public long getFileSize(){return fileSize;}
    public Instant getCreatedAt(){return createdAt;}
}
