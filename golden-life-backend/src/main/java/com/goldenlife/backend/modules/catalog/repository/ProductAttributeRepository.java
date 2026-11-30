package com.goldenlife.backend.modules.catalog.repository;

import com.goldenlife.backend.modules.catalog.entity.ProductAttribute;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ProductAttributeRepository extends JpaRepository<ProductAttribute, Long> {

    Optional<ProductAttribute> findByAttributeCodeIgnoreCase(String attributeCode);

    boolean existsByAttributeCodeIgnoreCase(String attributeCode);

    boolean existsByAttributeNameIgnoreCase(String attributeName);

    List<ProductAttribute> findByActiveTrueOrderByAttributeNameAsc();
}
