package com.example.device_maintenance_backend.service;
import com.example.device_maintenance_backend.dto.response.AiImageAnalysisResponseDTO;
import com.example.device_maintenance_backend.security.MaintenanceActor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
@Service
public class AiAttachmentService {
    private final AiMessageStore store; private final AiImageReader images; private final GeminiClient gemini;
    public AiAttachmentService(AiMessageStore store,AiImageReader images,GeminiClient gemini){this.store=store;this.images=images;this.gemini=gemini;}
    @Transactional(propagation=Propagation.NOT_SUPPORTED)
    public AiImageAnalysisResponseDTO send(long id,String message,MultipartFile file,MaintenanceActor actor){
        if(message!=null&&message.length()>4000)throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Message must not exceed 4000 characters");
        String text=message==null||message.isBlank()?"Hãy phân tích hình ảnh này, nêu những gì có thể quan sát được và đề xuất các bước kiểm tra an toàn nếu có hư hỏng.":message.strip();
        var turn=store.prepare(id,text,actor);
        try {
            var image=images.read(file);
            var media=new AiMessageStore.ImageData(image.data().getContentType(),image.data().getContent());
            var reply=turn.rememberedName()==null?gemini.reply(turn.equipment(),turn.history(),turn.message(),media)
                    :gemini.replyWithMemory(turn.equipment(),turn.history(),turn.message(),media,turn.rememberedName());
            return store.completeImage(turn,reply,image);
        } finally {
            try { store.release(turn); } catch(RuntimeException failure) {
                org.slf4j.LoggerFactory.getLogger(AiAttachmentService.class).warn("Could not release AI reservation for session {}",id);
            }
        }
    }
}
