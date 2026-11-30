package com.goldenlife.backend.modules.catalog.service;

import com.goldenlife.backend.modules.catalog.dto.request.ProductTagRequest;
import com.goldenlife.backend.modules.catalog.dto.response.ProductTagResponse;

import java.util.List;

public interface ProductTagService {

    ProductTagResponse createTag(ProductTagRequest request);

    ProductTagResponse updateTag(Long tagId, ProductTagRequest request);

    List<ProductTagResponse> getActiveTags();

    List<ProductTagResponse> assignTagToProduct(Long productId, Long tagId);

    void removeTagFromProduct(Long productId, Long tagId);

    List<ProductTagResponse> getProductTags(Long productId);
}
