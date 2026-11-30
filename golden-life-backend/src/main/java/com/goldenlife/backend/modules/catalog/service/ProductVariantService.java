package com.goldenlife.backend.modules.catalog.service;

import com.goldenlife.backend.modules.catalog.dto.request.ProductVariantRequest;
import com.goldenlife.backend.modules.catalog.dto.response.ProductVariantResponse;

import java.util.List;

public interface ProductVariantService {

    ProductVariantResponse createVariant(Long productId, ProductVariantRequest request, Long actorUserId);

    ProductVariantResponse updateVariant(Long productId, Long variantId, ProductVariantRequest request, Long actorUserId);

    ProductVariantResponse setVariantActive(Long productId, Long variantId, boolean active);

    ProductVariantResponse getVariantById(Long variantId);

    ProductVariantResponse getVariantBySku(String sku);

    List<ProductVariantResponse> getActiveVariantsByProduct(Long productId);

    List<ProductVariantResponse> getAllVariantsByProduct(Long productId);
}
