package com.goldenlife.backend.modules.catalog.repository;

import com.goldenlife.backend.modules.catalog.entity.ProductVariant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface ProductVariantRepository extends JpaRepository<ProductVariant, Long> {

    @Query("SELECT v FROM ProductVariant v JOIN FETCH v.product p JOIN FETCH p.category LEFT JOIN FETCH p.brand WHERE v.variantId = :variantId")
    Optional<ProductVariant> findWithProductById(@Param("variantId") Long variantId);

    @Query("SELECT v FROM ProductVariant v JOIN FETCH v.product p JOIN FETCH p.category LEFT JOIN FETCH p.brand WHERE v.sku = :sku")
    Optional<ProductVariant> findWithProductBySku(@Param("sku") String sku);

    List<ProductVariant> findByProduct_ProductIdOrderByVariantIdAsc(Long productId);

    List<ProductVariant> findByProduct_ProductIdAndActiveTrueOrderByVariantIdAsc(Long productId);

    List<ProductVariant> findByProduct_ProductIdInAndActiveTrue(Collection<Long> productIds);

    boolean existsBySkuIgnoreCase(String sku);

    boolean existsBySkuIgnoreCaseAndVariantIdNot(String sku, Long variantId);

    boolean existsByBarcodeIgnoreCase(String barcode);

    boolean existsByBarcodeIgnoreCaseAndVariantIdNot(String barcode, Long variantId);
}
