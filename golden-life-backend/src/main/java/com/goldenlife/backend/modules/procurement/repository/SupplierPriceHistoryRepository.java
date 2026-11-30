package com.goldenlife.backend.modules.procurement.repository;

import com.goldenlife.backend.modules.procurement.entity.SupplierPriceHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface SupplierPriceHistoryRepository extends JpaRepository<SupplierPriceHistory, Long> {

    List<SupplierPriceHistory> findBySupplierProduct_SupplierProductIdAndEffectiveUntilIsNull(Long supplierProductId);

    @Query("""
            SELECT h FROM SupplierPriceHistory h
            JOIN FETCH h.changedBy u
            WHERE h.supplierProduct.supplierProductId = :supplierProductId
            ORDER BY h.effectiveFrom DESC, h.priceHistoryId DESC
            """)
    List<SupplierPriceHistory> findHistoryBySupplierProductId(@Param("supplierProductId") Long supplierProductId);
}
