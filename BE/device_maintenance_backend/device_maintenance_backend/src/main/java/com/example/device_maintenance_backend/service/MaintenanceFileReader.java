package com.example.device_maintenance_backend.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import java.io.IOException;
import java.util.Locale;
import java.util.Map;

@Component
public class MaintenanceFileReader {
    private static final int MAX_BYTES=10*1024*1024;
    private static final Map<String,String> TYPES=Map.of("pdf","application/pdf","doc","application/msword",
            "docx","application/vnd.openxmlformats-officedocument.wordprocessingml.document","txt","text/plain",
            "png","image/png","jpg","image/jpeg","jpeg","image/jpeg");
    public record UploadedFile(String name,String mimeType,byte[] bytes) { }

    public UploadedFile read(MultipartFile file) {
        if (file.isEmpty()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"File is empty");
        if (file.getSize()>MAX_BYTES) throw new ResponseStatusException(HttpStatus.valueOf(413),"File must be at most 10 MB");
        String name=file.getOriginalFilename();
        if (name==null || name.isBlank() || name.length()>255 || name.contains("/") || name.contains("\\")
                || name.chars().anyMatch(Character::isISOControl)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Invalid file name");
        }
        name=name.strip();
        String mime=TYPES.get(name.substring(name.lastIndexOf('.')+1).toLowerCase(Locale.ROOT));
        if (mime==null) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Unsupported attachment type");
        try(var stream=file.getInputStream()) {
            byte[] bytes=stream.readNBytes(MAX_BYTES+1);
            if (bytes.length>MAX_BYTES) throw new ResponseStatusException(HttpStatus.valueOf(413),"File must be at most 10 MB");
            if (bytes.length==0) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"File is empty");
            return new UploadedFile(name,mime,bytes);
        } catch(IOException exception) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Cannot read uploaded file");
        }
    }
}
