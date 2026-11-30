package com.goldenlife.backend.modules.procurement.repository;

import com.goldenlife.backend.modules.procurement.entity.Supplier;
import com.goldenlife.backend.modules.procurement.enums.SupplierStatus;
import com.goldenlife.backend.modules.procurement.enums.SupplierType;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface SupplierRepository extends JpaRepository<Supplier, Long> {

    boolean existsBySupplierCodeIgnoreCase(String supplierCode);

    boolean existsBySupplierCodeIgnoreCaseAndSupplierIdNot(String supplierCode, Long supplierId);

    boolean existsByGstinIgnoreCase(String gstin);

    boolean existsByGstinIgnoreCaseAndSupplierIdNot(String gstin, Long supplierId);

    boolean existsByPanNumberIgnoreCase(String panNumber);

    boolean existsByPanNumberIgnoreCaseAndSupplierIdNot(String panNumber, Long supplierId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT s FROM Supplier s WHERE s.supplierId = :supplierId")
    Optional<Supplier> findWithLockById(@Param("supplierId") Long supplierId);

    @Query("""
            SELECT s FROM Supplier s
            WHERE (:status IS NULL OR s.supplierStatus = :status)
              AND (:type IS NULL OR s.supplierType = :type)
              AND (:keyword IS NULL
                   OR LOWER(s.legalName) LIKE LOWER(CONCAT('%', :keyword, '%'))
                   OR LOWER(s.supplierCode) LIKE LOWER(CONCAT('%', :keyword, '%'))
                   OR LOWER(COALESCE(s.displayName, '')) LIKE LOWER(CONCAT('%', :keyword, '%')))
              AND (:city IS NULL OR LOWER(s.city) = LOWER(:city))
            """)
    Page<Supplier> searchSuppliers(
            @Param("status") SupplierStatus status,
            @Param("type") SupplierType type,
            @Param("keyword") String keyword,
            @Param("city") String city,
            Pageable pageable
    );
}
