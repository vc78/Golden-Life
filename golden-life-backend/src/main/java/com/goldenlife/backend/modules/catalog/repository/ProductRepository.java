package com.goldenlife.backend.modules.catalog.repository;

import com.goldenlife.backend.modules.catalog.entity.Product;
import com.goldenlife.backend.modules.catalog.enums.ProductStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface ProductRepository extends JpaRepository<Product, Long>, JpaSpecificationExecutor<Product> {

    @Query("SELECT p FROM Product p JOIN FETCH p.category LEFT JOIN FETCH p.brand WHERE p.productId = :productId")
    Optional<Product> findWithCategoryAndBrandById(@Param("productId") Long productId);

    @Query("SELECT p FROM Product p JOIN FETCH p.category LEFT JOIN FETCH p.brand WHERE p.productSlug = :slug")
    Optional<Product> findWithCategoryAndBrandBySlug(@Param("slug") String slug);

    boolean existsByProductSlugIgnoreCase(String productSlug);

    boolean existsByProductSlugIgnoreCaseAndProductIdNot(String productSlug, Long productId);

    boolean existsByCategory_CategoryId(Long categoryId);

    Page<Product> findByProductStatus(ProductStatus status, Pageable pageable);

    Page<Product> findByCategory_CategoryIdAndProductStatus(Long categoryId, ProductStatus status, Pageable pageable);

    Page<Product> findByBrand_BrandIdAndProductStatus(Long brandId, ProductStatus status, Pageable pageable);
}
