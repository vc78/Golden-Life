package com.goldenlife.backend.modules.catalog.repository;

import com.goldenlife.backend.modules.catalog.entity.ProductDiscount;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface ProductDiscountRepository extends JpaRepository<ProductDiscount, Long> {

    @Query("""
            SELECT d FROM ProductDiscount d
            WHERE d.active = true
              AND d.product.productId = :productId
              AND (d.variant IS NULL OR d.variant.variantId = :variantId)
              AND d.startDate <= :now
              AND d.endDate > :now
            """)
    List<ProductDiscount> findActiveDiscountsForProductOrVariant(
            @Param("productId") Long productId,
            @Param("variantId") Long variantId,
            @Param("now") LocalDateTime now
    );
}
