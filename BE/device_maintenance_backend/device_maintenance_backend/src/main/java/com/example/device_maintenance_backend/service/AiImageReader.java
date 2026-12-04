package com.example.device_maintenance_backend.service;
import com.example.device_maintenance_backend.entity.UploadedImage;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import java.util.Set;
@Service
public class AiImageReader {
    private final ImageReaderService reader;
    private final long maxBytes;
    public record Image(String fileName,UploadedImage data) { }
    public AiImageReader(ImageReaderService reader,@Value("${app.ai.image-max-bytes:5242880}") long maxBytes){this.reader=reader;this.maxBytes=maxBytes;}
    public Image read(MultipartFile file){
        if(file==null||file.isEmpty())throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Image is required");
        if(file.getSize()>maxBytes)throw new ResponseStatusException(HttpStatus.PAYLOAD_TOO_LARGE,"Image exceeds upload limit");
        if(!Set.of("image/png","image/jpeg").contains(file.getContentType()==null?"":file.getContentType()))
            throw new ResponseStatusException(HttpStatus.UNSUPPORTED_MEDIA_TYPE,"Use PNG or JPEG images");
        String name=file.getOriginalFilename();
        if(name==null||name.isBlank())name="image";
        if(name.length()>255||name.contains("/")||name.contains("\\")||name.contains("..")||name.chars().anyMatch(c->c<32))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Invalid image file name");
        var image=reader.read(file,maxBytes);
        if(image.getContent().length>maxBytes)throw new ResponseStatusException(HttpStatus.PAYLOAD_TOO_LARGE,"Processed image exceeds upload limit");
        return new Image(name,image);
    }
}
