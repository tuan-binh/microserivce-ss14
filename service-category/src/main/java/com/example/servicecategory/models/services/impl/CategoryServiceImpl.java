package com.example.servicecategory.models.services.impl;

import com.example.servicecategory.exceptions.CategoryAlreadyExistsException;
import com.example.servicecategory.exceptions.CategoryNotFoundException;
import com.example.servicecategory.models.dtos.req.CreateCategoryRequest;
import com.example.servicecategory.models.dtos.req.UpdateCategoryRequest;
import com.example.servicecategory.models.dtos.res.CategoryResponse;
import com.example.servicecategory.models.entities.Category;
import com.example.servicecategory.models.repositories.CategoryRepository;
import com.example.servicecategory.models.services.ICategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CategoryServiceImpl implements ICategoryService {
    private final CategoryRepository categoryRepository;

    @Override
    @Transactional
    public CategoryResponse createCategory(CreateCategoryRequest request) {
        if (categoryRepository.findByName(request.getName()).isPresent()) {
            throw new CategoryAlreadyExistsException("Danh mục có tên '" + request.getName() + "' đã tồn tại");
        }

        Category category = Category.builder()
                .name(request.getName())
                .description(request.getDescription())
                .build();

        Category saved = categoryRepository.save(category);
        return mapToResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<CategoryResponse> searchCategories(String keyword, Pageable pageable) {
        Page<Category> categories = categoryRepository.searchByName(keyword, pageable);
        return categories.map(this::mapToResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<CategoryResponse> getAllCategories(Pageable pageable) {
        Page<Category> categories = categoryRepository.findAll(pageable);
        return categories.map(this::mapToResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public CategoryResponse getCategoryById(Long id) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new CategoryNotFoundException(id));
        return mapToResponse(category);
    }

    @Override
    @Transactional
    public CategoryResponse updateCategory(UpdateCategoryRequest request) {
        Category category = categoryRepository.findById(request.getId())
                .orElseThrow(() -> new CategoryNotFoundException(request.getId()));

        if (!category.getName().equalsIgnoreCase(request.getName())) {
            if (categoryRepository.findByName(request.getName()).isPresent()) {
                throw new CategoryAlreadyExistsException("Danh mục có tên '" + request.getName() + "' đã tồn tại");
            }
        }

        category.setName(request.getName());
        category.setDescription(request.getDescription());

        Category updated = categoryRepository.save(category);
        return mapToResponse(updated);
    }

    @Override
    @Transactional
    public void deleteCategory(Long id) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new CategoryNotFoundException(id));
        categoryRepository.delete(category);
    }

    private CategoryResponse mapToResponse(Category category) {
        return CategoryResponse.builder()
                .id(category.getId())
                .name(category.getName())
                .description(category.getDescription())
                .createdAt(category.getCreatedAt())
                .updatedAt(category.getUpdatedAt())
                .build();
    }
}
