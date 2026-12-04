package com.example.device_maintenance_backend.repository;
import com.example.device_maintenance_backend.entity.AiAttachment;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface AiAttachmentRepository extends JpaRepository<AiAttachment,Long> {
    Optional<AiAttachment> findByIdAndSession_Id(long id,long sessionId);
    List<AiAttachment> findByMessage_IdIn(Collection<Long> ids);
}
