package com.example.device_maintenance_backend.service;

import com.example.device_maintenance_backend.dto.response.MaintenanceAttachmentResponseDTO;
import com.example.device_maintenance_backend.entity.*;
import com.example.device_maintenance_backend.repository.*;
import com.example.device_maintenance_backend.security.MaintenanceActor;
import org.springframework.data.domain.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional(readOnly=true)
public class MaintenanceAttachmentService {
    private final AuditLogService auditLog;
    private final MaintenanceRequestService requests;
    private final MaintenanceAttachmentRepository attachments;
    private final MaintenanceAttachmentContentRepository contents;
    private final MaintenanceFileReader files;
    public MaintenanceAttachmentService(MaintenanceRequestService requests,MaintenanceAttachmentRepository attachments,
                                        MaintenanceAttachmentContentRepository contents,MaintenanceFileReader files,AuditLogService auditLog) {
        this.auditLog=auditLog;
        this.requests=requests;
        this.attachments=attachments;
        this.contents=contents;
        this.files=files;
    }

    public Page<MaintenanceAttachmentResponseDTO> list(long id,MaintenanceActor actor,int page,int size) {
        if (page<0 || size<1 || size>100) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Invalid pagination parameters");
        requests.readable(id,actor);
        return attachments.findByRequestIdAndDeletedAtIsNull(id,PageRequest.of(page,size,
                Sort.by(Sort.Order.desc("createdAt"),Sort.Order.desc("id")))).map(MaintenanceAttachmentResponseDTO::from);
    }

    @Transactional
    public MaintenanceAttachmentResponseDTO upload(long id,MaintenanceActor actor,MultipartFile file) {
        var request=requests.locked(id,actor);
        var before=auditLog.snapshot(request);
        requests.checkAttachmentWrite(request,actor);
        var data=files.read(file);
        var attachment=attachments.saveAndFlush(new MaintenanceAttachment(request,actor.userId(),data.name(),data.mimeType(),data.bytes().length));
        contents.saveAndFlush(new MaintenanceAttachmentContent(attachment,data.bytes()));
        auditLog.record(request,before,"Tải tệp bằng chứng",actor,AuditLogService.values("Tệp đính kèm",attachment.getFileName(),"Định dạng",data.mimeType()));
        return MaintenanceAttachmentResponseDTO.from(attachment);
    }

    public record Download(String fileName,byte[] bytes) { }
    public Download download(long id,long attachmentId,MaintenanceActor actor) {
        requests.readable(id,actor);
        var attachment=requireAttachment(id,attachmentId);
        var data=contents.findById(attachmentId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,"Attachment content unavailable"));
        return new Download(attachment.getFileName(),data.getContent());
    }

    @Transactional
    public void delete(long id,long attachmentId,MaintenanceActor actor) {
        var request=requests.locked(id,actor);
        var before=auditLog.snapshot(request);
        var attachment=requireAttachment(id,attachmentId);
        requests.checkAttachmentDelete(request,attachment.getUploadedBy(),actor);
        contents.deleteById(attachmentId);
        attachment.softDelete();
        attachments.saveAndFlush(attachment);
        auditLog.record(request,before,"Xóa tệp đính kèm",actor,AuditLogService.values("Tệp đã xóa",attachment.getFileName()));
    }

    private MaintenanceAttachment requireAttachment(long id,long attachmentId) {
        if (attachmentId<=0) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Invalid attachment id");
        return attachments.findByIdAndRequestIdAndDeletedAtIsNull(attachmentId,id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,"Attachment not found"));
    }
}
