package com.goldenlife.backend.modules.catalog.repository;

import com.goldenlife.backend.modules.catalog.entity.ProductAttributeValue;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ProductAttributeValueRepository extends JpaRepository<ProductAttributeValue, Long> {

    @Query("SELECT pav FROM ProductAttributeValue pav JOIN FETCH pav.attribute a WHERE pav.product.productId = :productId ORDER BY a.attributeName ASC")
    List<ProductAttributeValue> findWithAttributeByProductId(@Param("productId") Long productId);

    Optional<ProductAttributeValue> findByProduct_ProductIdAndVariant_VariantIdAndAttribute_AttributeId(
            Long productId,
            Long variantId,
            Long attributeId
    );

    Optional<ProductAttributeValue> findByProduct_ProductIdAndVariantIsNullAndAttribute_AttributeId(
            Long productId,
            Long attributeId
    );
}
