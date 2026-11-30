package com.goldenlife.backend.modules.support.repository;

import com.goldenlife.backend.modules.support.entity.SupportPriority;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface SupportPriorityRepository extends JpaRepository<SupportPriority, Long> {
    Optional<SupportPriority> findByPriorityCodeAndActiveTrue(String code);
}
