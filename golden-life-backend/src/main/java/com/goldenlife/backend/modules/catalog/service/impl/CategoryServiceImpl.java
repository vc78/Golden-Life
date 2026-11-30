package com.goldenlife.backend.modules.catalog.service.impl;

import com.goldenlife.backend.modules.catalog.dto.request.CategoryRequest;
import com.goldenlife.backend.modules.catalog.dto.response.CategoryResponse;
import com.goldenlife.backend.modules.catalog.entity.ProductCategory;
import com.goldenlife.backend.modules.catalog.exception.CategoryNotFoundException;
import com.goldenlife.backend.modules.catalog.exception.DuplicateProductException;
import com.goldenlife.backend.modules.catalog.exception.ProductValidationException;
import com.goldenlife.backend.modules.catalog.mapper.CatalogMapper;
import com.goldenlife.backend.modules.catalog.repository.ProductCategoryRepository;
import com.goldenlife.backend.modules.catalog.service.CategoryService;
import com.goldenlife.backend.modules.catalog.validation.CatalogSlugHelper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class CategoryServiceImpl implements CategoryService {

    private final ProductCategoryRepository categoryRepository;
    private final CatalogMapper catalogMapper;

    public CategoryServiceImpl(ProductCategoryRepository categoryRepository, CatalogMapper catalogMapper) {
        this.categoryRepository = categoryRepository;
        this.catalogMapper = catalogMapper;
    }

    @Override
    @Transactional
    public CategoryResponse createCategory(CategoryRequest request) {
        String slug = CatalogSlugHelper.toSlug(request.categorySlug(), request.categoryName(), 180);
        if (slug.isBlank()) {
            throw new ProductValidationException("Category slug cannot be blank");
        }
        if (categoryRepository.existsByCategorySlugIgnoreCase(slug)) {
            throw new DuplicateProductException("Category slug already exists: " + slug);
        }

        ProductCategory category = new ProductCategory();
        category.setCategoryName(request.categoryName().trim());
        category.setCategorySlug(slug);
        category.setCategoryDescription(CatalogSlugHelper.trimToNull(request.categoryDescription()));
        category.setCategoryImageUrl(CatalogSlugHelper.trimToNull(request.categoryImageUrl()));
        category.setDisplayOrder(request.displayOrder() != null ? request.displayOrder() : 0);
        category.setActive(request.active() == null || request.active());

        if (request.parentCategoryId() != null) {
            ProductCategory parent = categoryRepository.findById(request.parentCategoryId())
                    .orElseThrow(() -> new CategoryNotFoundException(
                            "Parent category not found with id: " + request.parentCategoryId()
                    ));
            category.setParentCategory(parent);
        }

        return catalogMapper.toCategoryResponse(categoryRepository.save(category));
    }

    @Override
    @Transactional
    public CategoryResponse updateCategory(Long categoryId, CategoryRequest request) {
        ProductCategory category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new CategoryNotFoundException("Category not found with id: " + categoryId));

        String slug = CatalogSlugHelper.toSlug(request.categorySlug(), request.categoryName(), 180);
        if (slug.isBlank()) {
            throw new ProductValidationException("Category slug cannot be blank");
        }
        if (categoryRepository.existsByCategorySlugIgnoreCaseAndCategoryIdNot(slug, categoryId)) {
            throw new DuplicateProductException("Category slug already exists: " + slug);
        }

        if (request.parentCategoryId() != null) {
            if (request.parentCategoryId().equals(categoryId)) {
                throw new ProductValidationException("A category cannot be its own parent");
            }
            ProductCategory parent = categoryRepository.findById(request.parentCategoryId())
                    .orElseThrow(() -> new CategoryNotFoundException(
                            "Parent category not found with id: " + request.parentCategoryId()
                    ));
            ensureNoHierarchyCycle(categoryId, parent);
            category.setParentCategory(parent);
        } else {
            category.setParentCategory(null);
        }

        category.setCategoryName(request.categoryName().trim());
        category.setCategorySlug(slug);
        category.setCategoryDescription(CatalogSlugHelper.trimToNull(request.categoryDescription()));
        category.setCategoryImageUrl(CatalogSlugHelper.trimToNull(request.categoryImageUrl()));
        if (request.displayOrder() != null) {
            category.setDisplayOrder(request.displayOrder());
        }
        if (request.active() != null) {
            category.setActive(request.active());
        }

        return catalogMapper.toCategoryResponse(categoryRepository.save(category));
    }

    @Override
    @Transactional
    public CategoryResponse setCategoryActive(Long categoryId, boolean active) {
        ProductCategory category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new CategoryNotFoundException("Category not found with id: " + categoryId));
        category.setActive(active);
        return catalogMapper.toCategoryResponse(categoryRepository.save(category));
    }

    @Override
    @Transactional(readOnly = true)
    public CategoryResponse getCategoryById(Long categoryId) {
        ProductCategory category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new CategoryNotFoundException("Category not found with id: " + categoryId));
        return catalogMapper.toCategoryResponse(category);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CategoryResponse> getActiveCategories() {
        return categoryRepository.findByActiveTrueOrderByDisplayOrderAscCategoryNameAsc().stream()
                .map(catalogMapper::toCategoryResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<CategoryResponse> getAllCategories() {
        return categoryRepository.findAllByOrderByDisplayOrderAscCategoryNameAsc().stream()
                .map(catalogMapper::toCategoryResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<CategoryResponse> getChildCategories(Long parentCategoryId) {
        if (!categoryRepository.existsById(parentCategoryId)) {
            throw new CategoryNotFoundException("Category not found with id: " + parentCategoryId);
        }
        return categoryRepository.findByParentCategory_CategoryIdOrderByDisplayOrderAscCategoryNameAsc(parentCategoryId)
                .stream()
                .map(catalogMapper::toCategoryResponse)
                .toList();
    }

    private void ensureNoHierarchyCycle(Long targetCategoryId, ProductCategory candidateParent) {
        Set<Long> visited = new HashSet<>();
        ProductCategory cursor = candidateParent;
        while (cursor != null) {
            if (cursor.getCategoryId().equals(targetCategoryId)) {
                throw new ProductValidationException("Circular category hierarchy detected");
            }
            if (!visited.add(cursor.getCategoryId())) {
                throw new ProductValidationException("Circular category hierarchy detected");
            }
            cursor = cursor.getParentCategory();
        }
    }
}
