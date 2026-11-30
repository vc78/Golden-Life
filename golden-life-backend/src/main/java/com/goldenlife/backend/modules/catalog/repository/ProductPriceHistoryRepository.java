package com.goldenlife.backend.modules.catalog.repository;

import com.goldenlife.backend.modules.catalog.entity.ProductPriceHistory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ProductPriceHistoryRepository extends JpaRepository<ProductPriceHistory, Long> {

    Optional<ProductPriceHistory> findTopByVariant_VariantIdAndEffectiveUntilIsNullOrderByEffectiveFromDesc(Long variantId);

    List<ProductPriceHistory> findByVariant_VariantIdOrderByEffectiveFromDesc(Long variantId);
}
