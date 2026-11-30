package com.example.device_maintenance_backend.service;
import com.example.device_maintenance_backend.dto.response.*;
import com.example.device_maintenance_backend.dto.request.CreateMaintenanceRequestDTO;
import com.example.device_maintenance_backend.entity.AiSession;
import com.example.device_maintenance_backend.exception.AiProviderException;
import com.example.device_maintenance_backend.repository.*;
import com.example.device_maintenance_backend.security.MaintenanceActor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.multipart.MultipartFile;
@Service
@Transactional
public class AiRepairWorkflowService {
    private final AiMessageStore store; private final GeminiClient gemini; private final AiImageReader images;
    private final AiSessionRepository sessions; private final MaintenanceRequestService requests; private final MaintenanceRequestRepository repairs;
    private final tools.jackson.databind.ObjectMapper json=new tools.jackson.databind.ObjectMapper();
    public AiRepairWorkflowService(AiMessageStore store,GeminiClient gemini,AiImageReader images,AiSessionRepository sessions,
            MaintenanceRequestService requests,MaintenanceRequestRepository repairs){this.store=store;this.gemini=gemini;this.images=images;this.sessions=sessions;this.requests=requests;this.repairs=repairs;}
    @Transactional(propagation=Propagation.NOT_SUPPORTED)
    public AiDiagnosisResponseDTO diagnose(long id,String description,MultipartFile file,MaintenanceActor actor){
        return diagnoseImages(id,description,file==null?java.util.List.of():java.util.List.of(file),actor);
    }
    @Transactional(propagation=Propagation.NOT_SUPPORTED)
    public AiDiagnosisResponseDTO diagnoseImages(long id,String description,java.util.List<MultipartFile> files,MaintenanceActor actor){
        var selected=files==null?java.util.List.<MultipartFile>of():files;
        if(selected.size()>5)throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Choose at most 5 images");
        if(description==null||description.length()>3500||(description.isBlank()&&selected.isEmpty()))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Provide a description up to 3500 characters or an image");
        var turn=store.prepare(id,"Mô tả người dùng: "+description,actor);
        try{
            if(turn.equipment()==null)throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Choose equipment for diagnosis");
            var uploaded=selected.stream().map(images::read).toList();
            var media=uploaded.stream().map(image->new AiMessageStore.ImageData(image.data().getContentType(),image.data().getContent())).toList();
            var reply=gemini.replyDiagnosisImages(turn.equipment(),turn.history(),turn.message(),media);
            var draft=parse(reply.content());
            String content=draft.guidance()+(draft.question().isBlank()?"":"\n\n"+draft.question());
            return store.completeDiagnosisImages(turn,new GeminiClient.Reply(content,reply.model()),draft,uploaded);
        }finally{try{store.release(turn);}catch(RuntimeException ignored){org.slf4j.LoggerFactory.getLogger(getClass()).warn("Could not release diagnosis reservation for session {}",id);}}
    }
    AiDiagnosisResponseDTO parse(String content){
        try{
            String value=content.strip();if(value.startsWith("```"))value=value.replaceFirst("^```(?:json)?\\s*","").replaceFirst("\\s*```$","");
            var node=json.readTree(value);

            var draft=new AiDiagnosisResponseDTO(null,node.path("ready").asBoolean(false),node.path("title").asText(""),
                    node.path("guidance").asText(""),node.path("guidance").asText(""),node.path("question").asText(""));

            if(draft.guidance()==null||(draft.ready()&&draft.guidance().isBlank())||draft.guidance().length()>10000||draft.question()==null||draft.question().length()>1000
                    ||draft.title()==null||draft.description()==null||draft.title().length()>200||draft.description().length()>10000
                    ||(draft.ready()&&(draft.title().isBlank()||draft.description().isBlank()))||(!draft.ready()&&draft.question().isBlank()))throw new IllegalArgumentException();
            return new AiDiagnosisResponseDTO(null,draft.ready(),draft.ready()?draft.title():"",draft.ready()?draft.description():"",draft.guidance(),draft.question());
        }catch(RuntimeException failure){org.slf4j.LoggerFactory.getLogger(getClass()).warn("Invalid AI diagnosis structure; type={}",failure.getClass().getSimpleName());throw new AiProviderException(HttpStatus.BAD_GATEWAY,"AI returned an invalid diagnosis draft. Please try again");}
    }
    public AiSessionDetailResponseDTO selfResolve(long id,String note,MaintenanceActor actor){
        var session=owned(id,actor);
        if(Boolean.TRUE.equals(session.getSelfResolved()))return AiSessionDetailResponseDTO.from(session);
        writable(session);
        session.selfResolve(note.strip());return AiSessionDetailResponseDTO.from(session);
    }
    public MaintenanceRequestResponseDTO sendRepair(long id,MaintenanceActor actor){
        var session=owned(id,actor);
        if(session.getRequestId()!=null)return requests.detail(session.getRequestId(),actor);
        writable(session);
        if(!session.isRepairReady())throw new ResponseStatusException(HttpStatus.CONFLICT,"Provide more information before creating a repair request");
        var created=requests.create(new CreateMaintenanceRequestDTO(session.getDevice().getId(),session.getRepairTitle(),session.getRepairDescription()),actor);
        session.linkRequest(repairs.getReferenceById(created.id()));return created;
    }
    private AiSession owned(long id,MaintenanceActor actor){
        if(actor.role()!=MaintenanceActor.Role.USER)throw new AccessDeniedException("Only users may confirm repair outcomes");
        var session=sessions.findForUpdate(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"AI session not found"));
        if(session.getUser().getUserId()!=actor.userId())throw new AccessDeniedException("Own sessions only");
        if(session.getDevice()==null)throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Equipment session required");
        return session;
    }
    private void writable(AiSession session){
        if(session.getStatus()!=AiSession.Status.OPEN||session.messageInProgress(java.time.Instant.now()))throw new ResponseStatusException(HttpStatus.CONFLICT,"Session is closed or processing another message");
        if(session.getDevice().isDeleted())throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Device not found");
        if(session.getDevice().getOwner()==null||!java.util.Objects.equals(session.getDevice().getOwner().getUserId(),session.getUser().getUserId()))throw new AccessDeniedException("Equipment ownership changed");
    }
}
