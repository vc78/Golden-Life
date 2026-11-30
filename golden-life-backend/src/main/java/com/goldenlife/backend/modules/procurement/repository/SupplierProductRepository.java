package com.goldenlife.backend.modules.procurement.repository;

import com.goldenlife.backend.modules.procurement.entity.SupplierProduct;
import com.goldenlife.backend.modules.procurement.enums.SupplyStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface SupplierProductRepository extends JpaRepository<SupplierProduct, Long> {

    boolean existsBySupplier_SupplierIdAndVariant_VariantId(Long supplierId, Long variantId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT sp FROM SupplierProduct sp
            JOIN FETCH sp.supplier s
            JOIN FETCH sp.variant v
            WHERE sp.supplierProductId = :supplierProductId
            """)
    Optional<SupplierProduct> findWithLockById(@Param("supplierProductId") Long supplierProductId);

    Optional<SupplierProduct> findBySupplier_SupplierIdAndVariant_VariantId(Long supplierId, Long variantId);

    @Query(
            value = """
                    SELECT sp FROM SupplierProduct sp
                    JOIN FETCH sp.supplier s
                    JOIN FETCH sp.variant v
                    WHERE s.supplierId = :supplierId
                      AND (:status IS NULL OR sp.supplyStatus = :status)
                    """,
            countQuery = """
                    SELECT COUNT(sp) FROM SupplierProduct sp
                    JOIN sp.supplier s
                    WHERE s.supplierId = :supplierId
                      AND (:status IS NULL OR sp.supplyStatus = :status)
                    """
    )
    Page<SupplierProduct> findBySupplierId(
            @Param("supplierId") Long supplierId,
            @Param("status") SupplyStatus status,
            Pageable pageable
    );

    @Query("""
            SELECT sp FROM SupplierProduct sp
            JOIN FETCH sp.supplier s
            JOIN FETCH sp.variant v
            WHERE v.variantId = :variantId
              AND (:status IS NULL OR sp.supplyStatus = :status)
            ORDER BY sp.preferred DESC, sp.purchasePrice ASC, sp.supplierProductId ASC
            """)
    List<SupplierProduct> findSuppliersForVariant(
            @Param("variantId") Long variantId,
            @Param("status") SupplyStatus status
    );
}
