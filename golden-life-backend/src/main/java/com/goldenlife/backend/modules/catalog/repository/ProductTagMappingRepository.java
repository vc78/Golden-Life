package com.goldenlife.backend.modules.catalog.repository;

import com.goldenlife.backend.modules.catalog.entity.ProductTagMapping;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ProductTagMappingRepository extends JpaRepository<ProductTagMapping, Long> {

    @Query("SELECT m FROM ProductTagMapping m JOIN FETCH m.tag t WHERE m.product.productId = :productId AND t.active = true")
    List<ProductTagMapping> findActiveTagsByProductId(@Param("productId") Long productId);

    boolean existsByProduct_ProductIdAndTag_TagId(Long productId, Long tagId);

    Optional<ProductTagMapping> findByProduct_ProductIdAndTag_TagId(Long productId, Long tagId);
}
