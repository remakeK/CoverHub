package com.group.cover_hub.service;

import com.group.cover_hub.model.dto.response.CategoryResponse;
import com.group.cover_hub.repository.CategoryRepository;
import com.group.cover_hub.service.util.CrudLookupService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class CategoryService {
    private final CategoryRepository categoryRepository;
    private final CrudLookupService lookup;

    @Transactional
    public List<CategoryResponse> getAll() {
        return categoryRepository.findAll()
                .stream()
                .map(category -> new CategoryResponse(
                        category.getId(),
                        category.getCategoryTitle()
                ))
                .toList();
    }
}
