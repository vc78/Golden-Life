package com.goldenlife.backend.modules.catalog.repository;

import com.goldenlife.backend.modules.catalog.entity.ProductCategory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ProductCategoryRepository extends JpaRepository<ProductCategory, Long> {

    Optional<ProductCategory> findByCategorySlug(String categorySlug);

    boolean existsByCategorySlugIgnoreCase(String categorySlug);

    boolean existsByCategorySlugIgnoreCaseAndCategoryIdNot(String categorySlug, Long categoryId);

    List<ProductCategory> findAllByOrderByDisplayOrderAscCategoryNameAsc();

    List<ProductCategory> findByActiveTrueOrderByDisplayOrderAscCategoryNameAsc();

    List<ProductCategory> findByParentCategory_CategoryIdOrderByDisplayOrderAscCategoryNameAsc(Long parentId);
}
