package com.goldenlife.backend.modules.catalog.service;

import com.goldenlife.backend.modules.catalog.dto.request.ProductImageRequest;
import com.goldenlife.backend.modules.catalog.dto.response.ProductImageResponse;

import java.util.List;

public interface ProductImageService {

    ProductImageResponse addImage(Long productId, ProductImageRequest request);

    ProductImageResponse updateImage(Long productId, Long imageId, ProductImageRequest request);

    ProductImageResponse setPrimaryImage(Long productId, Long imageId);

    void deleteImage(Long productId, Long imageId);

    List<ProductImageResponse> getProductImages(Long productId);
}
