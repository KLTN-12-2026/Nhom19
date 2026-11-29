package com.example.device_maintenance_backend.service;

import com.example.device_maintenance_backend.dto.response.TechnicalDocumentResponseDTO;
import com.example.device_maintenance_backend.entity.TechnicalDocument;
import com.example.device_maintenance_backend.repository.TechnicalDocumentRepository;
import com.example.device_maintenance_backend.repository.UserRepository;
import org.springframework.data.domain.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import java.io.IOException;
import java.util.Locale;
import java.util.Map;

@Service
@Transactional(readOnly = true)
public class TechnicalDocumentService {
    private static final long MAX_FILE_SIZE = 10L * 1024 * 1024;
    private static final Map<String, String> TYPES = Map.of(
            "pdf", "application/pdf", "doc", "application/msword",
            "docx", "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
            "txt", "text/plain", "png", "image/png", "jpg", "image/jpeg", "jpeg", "image/jpeg");
    private final DeviceService devices;
    private final TechnicalDocumentRepository documents;
    private final UserRepository users;

    public TechnicalDocumentService(DeviceService devices, TechnicalDocumentRepository documents, UserRepository users) {
        this.devices = devices;
        this.documents = documents;
        this.users = users;
    }

    public Page<TechnicalDocumentResponseDTO> list(long deviceId, int page, int size) {
        if (page < 0 || size < 1 || size > 100) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid pagination parameters");
        }
        devices.requireDevice(deviceId);
        return documents.listMetadata(deviceId, PageRequest.of(page, size,
                Sort.by(Sort.Order.desc("createdAt"), Sort.Order.desc("id"))));
    }

    @Transactional
    public TechnicalDocumentResponseDTO upload(long deviceId, long userId, MultipartFile file) {
        var device = devices.requireDeviceForUpdate(deviceId);
        if (file.isEmpty()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "File is empty");
        if (file.getSize() > MAX_FILE_SIZE) {
            throw new ResponseStatusException(HttpStatus.PAYLOAD_TOO_LARGE, "File must be at most 10 MB");
        }
        String name = file.getOriginalFilename();
        if (name == null || name.isBlank() || name.length() > 255 || name.contains("/") || name.contains("\\")
                || name.chars().anyMatch(Character::isISOControl)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid file name");
        }
        name = name.strip();
        String extension = name.substring(name.lastIndexOf('.') + 1).toLowerCase(Locale.ROOT);
        String mimeType = TYPES.get(extension);
        if (mimeType == null) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unsupported document type");
        var uploader = users.findById(userId).filter(user -> user.isActive() && !user.isDeleted())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Account unavailable"));
        try (var stream = file.getInputStream()) {
            byte[] bytes = stream.readNBytes((int) MAX_FILE_SIZE + 1);
            if (bytes.length > MAX_FILE_SIZE) throw new ResponseStatusException(HttpStatus.PAYLOAD_TOO_LARGE, "File must be at most 10 MB");
            if (bytes.length == 0) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "File is empty");
            return TechnicalDocumentResponseDTO.from(documents.saveAndFlush(
                    new TechnicalDocument(device, uploader, name, mimeType, bytes)));
        } catch (IOException exception) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Cannot read uploaded file");
        }
    }

    public record DocumentDownload(String fileName, byte[] content) { }

    public DocumentDownload download(long deviceId, long documentId) {
        devices.requireDevice(deviceId);
        var document = requireDocument(deviceId, documentId);
        return new DocumentDownload(document.getFileName(), document.getContent());
    }

    @Transactional
    public void delete(long deviceId, long documentId) {
        devices.requireDeviceForUpdate(deviceId);
        documents.delete(requireDocument(deviceId, documentId));
        documents.flush();
    }

    private TechnicalDocument requireDocument(long deviceId, long documentId) {
        if (documentId <= 0) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid document id");
        return documents.findByIdAndDeviceId(documentId, deviceId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Document not found"));
    }
}
