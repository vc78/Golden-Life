package com.goldenlife.backend.modules.catalog.service;

import com.goldenlife.backend.modules.catalog.dto.request.CategoryRequest;
import com.goldenlife.backend.modules.catalog.dto.response.CategoryResponse;

import java.util.List;

public interface CategoryService {

    CategoryResponse createCategory(CategoryRequest request);

    CategoryResponse updateCategory(Long categoryId, CategoryRequest request);

    CategoryResponse setCategoryActive(Long categoryId, boolean active);

    CategoryResponse getCategoryById(Long categoryId);

    List<CategoryResponse> getActiveCategories();

    List<CategoryResponse> getAllCategories();

    List<CategoryResponse> getChildCategories(Long parentCategoryId);
}
