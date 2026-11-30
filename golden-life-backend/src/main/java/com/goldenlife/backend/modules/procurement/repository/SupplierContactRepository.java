package com.goldenlife.backend.modules.procurement.repository;

import com.goldenlife.backend.modules.procurement.entity.SupplierContact;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface SupplierContactRepository extends JpaRepository<SupplierContact, Long> {

    List<SupplierContact> findBySupplier_SupplierIdOrderByPrimaryContactDescContactIdAsc(Long supplierId);

    @Query("""
            SELECT c FROM SupplierContact c
            JOIN FETCH c.supplier s
            WHERE c.contactId = :contactId
              AND s.supplierId = :supplierId
            """)
    Optional<SupplierContact> findByContactIdAndSupplierId(
            @Param("contactId") Long contactId,
            @Param("supplierId") Long supplierId
    );

    List<SupplierContact> findBySupplier_SupplierIdAndPrimaryContactTrue(Long supplierId);
}
