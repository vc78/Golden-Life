package com.goldenlife.backend.modules.compliance.repository;

import com.goldenlife.backend.modules.compliance.entity.DataDeletionRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DataDeletionRequestRepository extends JpaRepository<DataDeletionRequest, Long> {
    Page<DataDeletionRequest> findByUserIdOrderBySubmittedAtDesc(Long userId, Pageable pageable);
}
