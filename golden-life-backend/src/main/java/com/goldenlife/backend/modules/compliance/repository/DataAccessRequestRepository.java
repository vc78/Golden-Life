package com.goldenlife.backend.modules.compliance.repository;

import com.goldenlife.backend.modules.compliance.entity.DataAccessRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DataAccessRequestRepository extends JpaRepository<DataAccessRequest, Long> {
    Page<DataAccessRequest> findByUserIdOrderBySubmittedAtDesc(Long userId, Pageable pageable);
}
