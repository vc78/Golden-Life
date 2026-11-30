package com.goldenlife.backend.modules.catalog.service;

import com.goldenlife.backend.modules.catalog.dto.request.ProductAttributeValueRequest;
import com.goldenlife.backend.modules.catalog.dto.response.ProductAttributeResponse;

import java.util.List;

public interface ProductAttributeService {

    ProductAttributeResponse assignAttributeValue(Long productId, ProductAttributeValueRequest request);

    List<ProductAttributeResponse> getProductAttributes(Long productId);
}
