package com.ottnetwork.contentservice.service;

import com.ottnetwork.common.exception.DuplicateResourceException;
import com.ottnetwork.common.exception.ResourceNotFoundException;
import com.ottnetwork.common.util.SlugUtils;
import com.ottnetwork.contentservice.dto.CategoryRequest;
import com.ottnetwork.contentservice.dto.CategoryResponse;
import com.ottnetwork.contentservice.mapper.ContentMapper;
import com.ottnetwork.contentservice.model.Category;
import com.ottnetwork.contentservice.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final ContentMapper contentMapper;

    public CategoryResponse createCategory(CategoryRequest request) {
        log.info("Creating category: {}", request.getName());

        String slug = SlugUtils.toSlug(request.getName());
        categoryRepository.findBySlug(slug).ifPresent(existing -> {
            throw new DuplicateResourceException("Category already exists with name: " + request.getName());
        });

        Category category = Category.builder()
                .name(request.getName())
                .slug(slug)
                .description(request.getDescription())
                .iconUrl(request.getIconUrl())
                .active(request.isActive())
                .displayOrder(request.getDisplayOrder() != null ? request.getDisplayOrder() : 0)
                .build();

        // Set parent category if provided
        if (request.getParentCategoryId() != null) {
            Category parent = categoryRepository.findById(request.getParentCategoryId())
                    .orElseThrow(() -> new ResourceNotFoundException("Category", "id", request.getParentCategoryId()));
            category.setParentCategory(parent);
        }

        Category saved = categoryRepository.save(category);
        log.info("Category created with id: {}", saved.getId());
        return contentMapper.toCategoryResponse(saved);
    }

    public CategoryResponse updateCategory(UUID id, CategoryRequest request) {
        log.info("Updating category: {}", id);

        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category", "id", id));

        category.setName(request.getName());
        category.setSlug(SlugUtils.toSlug(request.getName()));
        category.setDescription(request.getDescription());
        category.setIconUrl(request.getIconUrl());
        category.setActive(request.isActive());
        category.setDisplayOrder(request.getDisplayOrder() != null ? request.getDisplayOrder() : 0);

        // Update parent category
        if (request.getParentCategoryId() != null) {
            Category parent = categoryRepository.findById(request.getParentCategoryId())
                    .orElseThrow(() -> new ResourceNotFoundException("Category", "id", request.getParentCategoryId()));
            category.setParentCategory(parent);
        } else {
            category.setParentCategory(null);
        }

        Category saved = categoryRepository.save(category);
        log.info("Category updated: {}", saved.getId());
        return contentMapper.toCategoryResponse(saved);
    }

    @Transactional(readOnly = true)
    public CategoryResponse getCategory(UUID id) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category", "id", id));
        return contentMapper.toCategoryResponse(category);
    }

    @Transactional(readOnly = true)
    public CategoryResponse getCategoryBySlug(String slug) {
        Category category = categoryRepository.findBySlug(slug)
                .orElseThrow(() -> new ResourceNotFoundException("Category", "slug", slug));
        return contentMapper.toCategoryResponse(category);
    }

    @Transactional(readOnly = true)
    public List<CategoryResponse> getAllCategories() {
        return contentMapper.toCategoryResponseList(categoryRepository.findAll());
    }

    @Transactional(readOnly = true)
    public List<CategoryResponse> getRootCategories() {
        return contentMapper.toCategoryResponseList(categoryRepository.findByParentCategoryIsNull());
    }

    @Transactional(readOnly = true)
    public List<CategoryResponse> getActiveCategories() {
        return contentMapper.toCategoryResponseList(categoryRepository.findByActiveTrue());
    }

    public void deleteCategory(UUID id) {
        log.info("Deleting category: {}", id);

        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category", "id", id));

        categoryRepository.delete(category);
        log.info("Category deleted: {}", id);
    }
}
