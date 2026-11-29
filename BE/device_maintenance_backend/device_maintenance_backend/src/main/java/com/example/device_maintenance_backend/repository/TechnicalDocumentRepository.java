package com.example.device_maintenance_backend.repository;

import com.example.device_maintenance_backend.entity.TechnicalDocument;
import com.example.device_maintenance_backend.dto.response.TechnicalDocumentResponseDTO;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.util.Optional;

public interface TechnicalDocumentRepository extends JpaRepository<TechnicalDocument, Long> {
    // Select metadata explicitly so listing documents never reads their binary content.
    @Query("select new com.example.device_maintenance_backend.dto.response.TechnicalDocumentResponseDTO("
            + "d.id, d.fileName, d.mimeType, d.sizeBytes, d.uploadedBy.userId, d.createdAt) "
            + "from TechnicalDocument d where d.device.id = :deviceId")
    Page<TechnicalDocumentResponseDTO> listMetadata(@Param("deviceId") long deviceId, Pageable pageable);

    Optional<TechnicalDocument> findByIdAndDeviceId(long id, long deviceId);
}
