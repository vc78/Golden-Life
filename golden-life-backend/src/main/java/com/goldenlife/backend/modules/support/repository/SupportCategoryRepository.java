package com.goldenlife.backend.modules.support.repository;

import com.goldenlife.backend.modules.support.entity.SupportCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface SupportCategoryRepository extends JpaRepository<SupportCategory, Long> {
    Optional<SupportCategory> findBySupportCategoryIdAndActiveTrue(Long id);
}
