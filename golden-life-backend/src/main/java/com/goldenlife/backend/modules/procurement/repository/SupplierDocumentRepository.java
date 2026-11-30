package com.goldenlife.backend.modules.procurement.repository;

import com.goldenlife.backend.modules.procurement.entity.SupplierDocument;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface SupplierDocumentRepository extends JpaRepository<SupplierDocument, Long> {

    @Query("""
            SELECT d FROM SupplierDocument d
            JOIN FETCH d.supplier s
            LEFT JOIN FETCH d.verifiedBy v
            WHERE s.supplierId = :supplierId
            ORDER BY d.documentId DESC
            """)
    List<SupplierDocument> findBySupplierIdWithDetails(@Param("supplierId") Long supplierId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT d FROM SupplierDocument d
            JOIN FETCH d.supplier s
            LEFT JOIN FETCH d.verifiedBy v
            WHERE d.documentId = :documentId
            """)
    Optional<SupplierDocument> findWithLockByDocumentId(@Param("documentId") Long documentId);
}
