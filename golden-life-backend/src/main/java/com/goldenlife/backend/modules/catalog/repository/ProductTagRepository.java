package com.goldenlife.backend.modules.catalog.repository;

import com.goldenlife.backend.modules.catalog.entity.ProductTag;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ProductTagRepository extends JpaRepository<ProductTag, Long> {

    Optional<ProductTag> findByTagSlugIgnoreCase(String tagSlug);

    boolean existsByTagNameIgnoreCase(String tagName);

    boolean existsByTagSlugIgnoreCase(String tagSlug);

    List<ProductTag> findByActiveTrueOrderByTagNameAsc();
}
