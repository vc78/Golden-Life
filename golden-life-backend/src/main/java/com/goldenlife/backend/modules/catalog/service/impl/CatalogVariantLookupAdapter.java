package com.goldenlife.backend.modules.catalog.service.impl;

import com.goldenlife.backend.integration.contract.catalog.CatalogVariantLookup;
import com.goldenlife.backend.modules.catalog.repository.ProductVariantRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class CatalogVariantLookupAdapter implements CatalogVariantLookup {

    private final ProductVariantRepository variantRepository;

    public CatalogVariantLookupAdapter(ProductVariantRepository variantRepository) {
        this.variantRepository = variantRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<VariantSnapshot> findVariant(Long variantId) {
        return variantRepository.findById(variantId)
                .filter(v -> v.isActive())
                .map(v -> new VariantSnapshot(
                        v.getVariantId(),
                        v.getProduct().getProductId(),
                        v.getSku(),
                        v.getSellingPrice(),
                        "INR"
                ));
    }
}
