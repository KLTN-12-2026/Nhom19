package com.example.device_maintenance_backend.repository;

import com.example.device_maintenance_backend.entity.AiMessage;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AiMessageRepository extends JpaRepository<AiMessage, Long> {
    @org.springframework.data.jpa.repository.Query("select m from AiMessage m where m.session.user.userId=:userId "
            + "and m.session.device is null and m.sender=com.example.device_maintenance_backend.entity.AiMessage.Sender.USER "
            + "and (lower(m.content) like '%tên%' or lower(m.content) like '%name%') order by m.createdAt desc,m.id desc")
    java.util.List<AiMessage> findNameDeclarations(@org.springframework.data.repository.query.Param("userId") long userId,Pageable page);

    Page<AiMessage> findBySession_Id(long sessionId, Pageable pageable);
}
