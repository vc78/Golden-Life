package com.goldenlife.backend.modules.catalog.repository;

import com.goldenlife.backend.modules.catalog.entity.Brand;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface BrandRepository extends JpaRepository<Brand, Long> {

    Optional<Brand> findByBrandSlug(String brandSlug);

    boolean existsByBrandNameIgnoreCase(String brandName);

    boolean existsByBrandSlugIgnoreCase(String brandSlug);

    boolean existsByBrandNameIgnoreCaseAndBrandIdNot(String brandName, Long brandId);

    boolean existsByBrandSlugIgnoreCaseAndBrandIdNot(String brandSlug, Long brandId);

    List<Brand> findAllByOrderByBrandNameAsc();

    List<Brand> findByActiveTrueOrderByBrandNameAsc();
}
