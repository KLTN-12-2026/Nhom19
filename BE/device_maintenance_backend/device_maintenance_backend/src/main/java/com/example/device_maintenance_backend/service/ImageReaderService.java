package com.example.device_maintenance_backend.service;

import com.example.device_maintenance_backend.entity.UploadedImage;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import javax.imageio.ImageIO;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;

@Service
public class ImageReaderService {
    public UploadedImage read(MultipartFile file) { return read(file,5 * 1024 * 1024); }
    public UploadedImage read(MultipartFile file,long maxBytes) {
        if (file == null || file.isEmpty()) throw invalid();
        if (file.getSize() > maxBytes) {
            throw new ResponseStatusException(HttpStatus.PAYLOAD_TOO_LARGE, "Image must not exceed 5 MB");
        }
        try (var input = ImageIO.createImageInputStream(new ByteArrayInputStream(file.getBytes()))) {
            var readers = ImageIO.getImageReaders(input);
            if (!readers.hasNext()) throw invalid();
            var reader = readers.next();
            try {
                String format = reader.getFormatName().toLowerCase(java.util.Locale.ROOT);
                if (!format.equals("png") && !format.equals("jpeg")) throw invalid();
                String mime = format.equals("png") ? "image/png" : "image/jpeg";
                if (!mime.equals(file.getContentType())) throw invalid();
                reader.setInput(input, true, true);
                int width = reader.getWidth(0), height = reader.getHeight(0);
                if (width < 1 || height < 1 || width > 4096 || height > 4096 || (long) width * height > 16_000_000) throw invalid();
                var image = reader.read(0);
                var output = new ByteArrayOutputStream();
                if (image == null || !ImageIO.write(image, format, output)) throw invalid();
                if (output.size() > maxBytes) {
                    throw new ResponseStatusException(HttpStatus.PAYLOAD_TOO_LARGE, "Processed image must not exceed 5 MB");
                }
                return new UploadedImage(mime, output.toByteArray());
            } finally { reader.dispose(); }
        } catch (IOException | IllegalArgumentException exception) {
            throw invalid();
        }
    }
    private ResponseStatusException invalid() {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, "Upload a valid PNG or JPEG image up to 4096 pixels per side");
    }
}
