package com.example.device_maintenance_backend.service;

import com.example.device_maintenance_backend.dto.request.ChecklistTemplateRequestDTO;
import com.example.device_maintenance_backend.dto.response.*;
import com.example.device_maintenance_backend.entity.*;
import com.example.device_maintenance_backend.repository.*;
import com.example.device_maintenance_backend.security.MaintenanceActor;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.util.*;
import java.util.stream.Collectors;

@Service @Transactional(readOnly=true)
public class ChecklistTemplateService {
    private final ChecklistTemplateRepository templates;
    private final ChecklistTemplateItemRepository items;
    private final MaintenanceChecklistItemRepository snapshots;
    private final EquipmentCategoryRepository categories;
    private final MaintenanceScheduleRepository schedules;

    public ChecklistTemplateService(ChecklistTemplateRepository templates,ChecklistTemplateItemRepository items,
            MaintenanceChecklistItemRepository snapshots,EquipmentCategoryRepository categories,MaintenanceScheduleRepository schedules) {
        this.templates=templates; this.items=items; this.snapshots=snapshots; this.categories=categories; this.schedules=schedules;
    }

    public Page<ChecklistTemplateSummaryResponseDTO> list(String search,Long categoryId,Boolean active,int page,int size) {
        if (page<0 || size<1 || size>100 || (categoryId!=null && categoryId<=0) || (search!=null && search.length()>150)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Invalid checklist template search parameters");
        }
        Specification<ChecklistTemplate> filter=(root,query,cb) -> {
            var parts=new ArrayList<Predicate>();
            if (categoryId!=null) parts.add(cb.equal(root.get("category").get("id"),categoryId));
            if (active!=null) parts.add(cb.equal(root.get("active"),active));
            if (search!=null && !search.isBlank()) {
                String term="%"+search.strip().toLowerCase(Locale.ROOT).replace("\\","\\\\").replace("%","\\%").replace("_","\\_")+"%";
                parts.add(cb.like(cb.lower(root.get("name")),term,'\\'));
            }
            return cb.and(parts.toArray(Predicate[]::new));
        };
        var result=templates.findAll(filter,PageRequest.of(page,size,Sort.by("id").descending()));
        var ids=result.getContent().stream().map(ChecklistTemplate::getId).toList();
        Map<Long,Long> counts=ids.isEmpty() ? Map.of() : items.countItems(ids).stream().collect(Collectors.toMap(
                ChecklistTemplateItemRepository.ItemCount::getTemplateId,ChecklistTemplateItemRepository.ItemCount::getItemCount));
        return result.map(t -> ChecklistTemplateSummaryResponseDTO.from(t,counts.getOrDefault(t.getId(),0L)));
    }

    public ChecklistTemplateResponseDTO detail(long id) {
        validateId(id);
        return response(templates.findById(id).orElseThrow(this::missing));
    }

    @Transactional
    public ChecklistTemplateResponseDTO create(ChecklistTemplateRequestDTO input,MaintenanceActor actor) {
        admin(actor); validateOrder(input);
        var template=templates.saveAndFlush(new ChecklistTemplate(category(input.categoryId()),input.name(),
                input.active()==null || input.active(),actor.userId()));
        saveItems(template,input);
        return response(template);
    }

    @Transactional
    public ChecklistTemplateResponseDTO update(long id,ChecklistTemplateRequestDTO input,MaintenanceActor actor) {
        admin(actor); validateOrder(input);
        var template=locked(id);
        if (!template.getCategory().getId().equals(input.categoryId())
                && schedules.existsByTemplateIdAndStatusNot(id,MaintenanceSchedule.Status.INACTIVE)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,"Cannot change category while a running schedule uses this template");
        }
        template.update(category(input.categoryId()),input.name(),input.active());
        templates.saveAndFlush(template);
        var oldIds=items.findByTemplateIdOrderBySortOrderAsc(id).stream().map(ChecklistTemplateItem::getId).toList();
        if (!oldIds.isEmpty()) {
            // Keep historical instruction/result snapshots and detach only their source IDs.
            snapshots.detachSources(oldIds);
            items.deleteItems(id);
            items.flush();
            template=templates.findById(id).orElseThrow(this::missing);
        }
        saveItems(template,input);
        return response(template);
    }

    @Transactional
    public void deactivate(long id,MaintenanceActor actor) {
        admin(actor);
        var template=locked(id);
        template.deactivate();
        templates.saveAndFlush(template);
    }

    private void saveItems(ChecklistTemplate template,ChecklistTemplateRequestDTO input) {
        var rows=input.items().stream().map(i -> new ChecklistTemplateItem(template,i.instruction(),i.sortOrder(),i.required())).toList();
        items.saveAllAndFlush(rows);
    }
    private ChecklistTemplateResponseDTO response(ChecklistTemplate template) {
        return ChecklistTemplateResponseDTO.from(template,items.findByTemplateIdOrderBySortOrderAsc(template.getId()).stream()
                .map(ChecklistTemplateItemResponseDTO::from).toList());
    }
    private EquipmentCategory category(long id) {
        return categories.findById(id).filter(EquipmentCategory::isActive)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST,"Category is missing or inactive"));
    }
    private void validateOrder(ChecklistTemplateRequestDTO input) {
        if (input.items().stream().map(i -> i.sortOrder()).distinct().count()!=input.items().size()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Checklist sortOrder values must be unique");
        }
    }
    private ChecklistTemplate locked(long id) { validateId(id); return templates.findForUpdate(id).orElseThrow(this::missing); }
    private void admin(MaintenanceActor actor) { if (actor.role()!=MaintenanceActor.Role.ADMIN) throw new AccessDeniedException("Forbidden"); }
    private void validateId(long id) { if (id<=0) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Invalid checklist template id"); }
    private ResponseStatusException missing() { return new ResponseStatusException(HttpStatus.NOT_FOUND,"Checklist template not found"); }
}
