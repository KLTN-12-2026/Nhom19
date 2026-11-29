package com.example.device_maintenance_backend.service;

import com.example.device_maintenance_backend.dto.request.CategoryRequestDTO;
import com.example.device_maintenance_backend.dto.response.CategoryResponseDTO;
import com.example.device_maintenance_backend.entity.EquipmentCategory;
import com.example.device_maintenance_backend.repository.EquipmentCategoryRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional(readOnly = true)
public class CategoryService {
    private final EquipmentCategoryRepository categories;

    public CategoryService(EquipmentCategoryRepository categories) { this.categories = categories; }

    public Page<CategoryResponseDTO> list(Boolean active, int page, int size) {
        if (page < 0 || size < 1 || size > 100) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid pagination parameters");
        }
        var pageable = PageRequest.of(page, size, Sort.by("id").descending());
        var result = active == null ? categories.findAll(pageable) : categories.findByActive(active, pageable);
        return result.map(CategoryResponseDTO::from);
    }

    public CategoryResponseDTO detail(long id) {
        validateId(id);
        return CategoryResponseDTO.from(categories.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Category not found")));
    }

    @Transactional
    public CategoryResponseDTO create(CategoryRequestDTO request) {
        var category = new EquipmentCategory(request.name(), request.description(),
                request.active() == null || request.active());
        return CategoryResponseDTO.from(categories.saveAndFlush(category));
    }

    @Transactional
    public CategoryResponseDTO update(long id, CategoryRequestDTO request) {
        var category = requireForUpdate(id);
        category.update(request.name(), request.description(), request.active());
        return CategoryResponseDTO.from(categories.saveAndFlush(category));
    }

    @Transactional
    public void deactivate(long id) {
        var category = requireForUpdate(id);
        category.deactivate();
        categories.saveAndFlush(category);
    }

    private EquipmentCategory requireForUpdate(long id) {
        validateId(id);
        return categories.findForUpdate(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Category not found"));
    }

    private void validateId(long id) {
        if (id <= 0) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid category id");
    }
}
