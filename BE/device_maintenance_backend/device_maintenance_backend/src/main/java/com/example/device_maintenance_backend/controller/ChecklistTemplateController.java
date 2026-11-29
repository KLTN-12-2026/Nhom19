package com.example.device_maintenance_backend.controller;

import com.example.device_maintenance_backend.api.ApiPaths;
import com.example.device_maintenance_backend.dto.request.ChecklistTemplateRequestDTO;
import com.example.device_maintenance_backend.dto.response.*;
import com.example.device_maintenance_backend.response.SuccessResponse;
import com.example.device_maintenance_backend.security.MaintenanceActor;
import com.example.device_maintenance_backend.service.ChecklistTemplateService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController @RequestMapping(ApiPaths.V1+"/checklist-templates")
public class ChecklistTemplateController {
    private final ChecklistTemplateService templates;
    public ChecklistTemplateController(ChecklistTemplateService templates) { this.templates=templates; }
    @GetMapping
    public SuccessResponse<List<ChecklistTemplateSummaryResponseDTO>> list(@RequestParam(required=false) String search,
            @RequestParam(required=false) Long categoryId,@RequestParam(required=false) Boolean active,
            @RequestParam(defaultValue="0") int page,@RequestParam(defaultValue="20") int size) {
        return SuccessResponse.paged("Checklist templates retrieved",templates.list(search,categoryId,active,page,size));
    }
    @GetMapping("/{id}")
    public SuccessResponse<ChecklistTemplateResponseDTO> detail(@PathVariable long id) {
        return SuccessResponse.of(HttpStatus.OK,"Checklist template retrieved",templates.detail(id));
    }
    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    public SuccessResponse<ChecklistTemplateResponseDTO> create(@Valid @RequestBody ChecklistTemplateRequestDTO input,Authentication auth) {
        return SuccessResponse.of(HttpStatus.CREATED,"Checklist template created",templates.create(input,MaintenanceActor.from(auth)));
    }
    @PutMapping("/{id}")
    public SuccessResponse<ChecklistTemplateResponseDTO> update(@PathVariable long id,@Valid @RequestBody ChecklistTemplateRequestDTO input,Authentication auth) {
        return SuccessResponse.of(HttpStatus.OK,"Checklist template updated",templates.update(id,input,MaintenanceActor.from(auth)));
    }
    @DeleteMapping("/{id}")
    public SuccessResponse<Void> deactivate(@PathVariable long id,Authentication auth) {
        templates.deactivate(id,MaintenanceActor.from(auth));
        return SuccessResponse.of(HttpStatus.OK,"Checklist template deactivated",null);
    }
}
