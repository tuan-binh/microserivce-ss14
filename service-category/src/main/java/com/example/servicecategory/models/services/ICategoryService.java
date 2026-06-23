package com.example.servicecategory.models.services;

import com.example.servicecategory.models.dtos.req.CreateCategoryRequest;
import com.example.servicecategory.models.dtos.req.UpdateCategoryRequest;
import com.example.servicecategory.models.dtos.res.CategoryResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ICategoryService {
    CategoryResponse createCategory(CreateCategoryRequest request);

    Page<CategoryResponse> searchCategories(String keyword, Pageable pageable);

    Page<CategoryResponse> getAllCategories(Pageable pageable);

    CategoryResponse getCategoryById(Long id);

    CategoryResponse updateCategory(UpdateCategoryRequest request);

    void deleteCategory(Long id);
}
