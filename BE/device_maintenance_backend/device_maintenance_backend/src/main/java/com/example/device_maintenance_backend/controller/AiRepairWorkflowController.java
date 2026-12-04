package com.example.device_maintenance_backend.controller;
import com.example.device_maintenance_backend.dto.response.*;
import com.example.device_maintenance_backend.response.SuccessResponse;
import com.example.device_maintenance_backend.security.MaintenanceActor;
import com.example.device_maintenance_backend.service.AiRepairWorkflowService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.Authentication;
import org.springframework.http.HttpStatus;
import org.springframework.web.multipart.MultipartFile;
@RestController @RequestMapping("/api/v1/ai/sessions/{id}")
public class AiRepairWorkflowController {
    private final AiRepairWorkflowService workflow;
    public AiRepairWorkflowController(AiRepairWorkflowService workflow){this.workflow=workflow;}
    public record Resolution(@NotBlank @Size(max=10000) String resolution) { }
    @PostMapping(value="/diagnosis",consumes="multipart/form-data")
    public SuccessResponse<AiDiagnosisResponseDTO> diagnose(@PathVariable long id,
            @RequestParam(defaultValue="") String description,@RequestPart(value="file",required=false) java.util.List<MultipartFile> files,Authentication auth){
        return SuccessResponse.of(HttpStatus.OK,"Diagnosis completed",workflow.diagnoseImages(id,description,files,MaintenanceActor.from(auth)));
    }
    @PostMapping("/self-resolve")
    public SuccessResponse<AiSessionDetailResponseDTO> resolve(@PathVariable long id,@Valid @RequestBody Resolution body,Authentication auth){
        return SuccessResponse.of(HttpStatus.OK,"Self resolution recorded",workflow.selfResolve(id,body.resolution(),MaintenanceActor.from(auth)));
    }
    @PostMapping("/repair-request")
    public SuccessResponse<MaintenanceRequestResponseDTO> repair(@PathVariable long id,Authentication auth){
        return SuccessResponse.of(HttpStatus.OK,"Repair request created",workflow.sendRepair(id,MaintenanceActor.from(auth)));
    }
}
