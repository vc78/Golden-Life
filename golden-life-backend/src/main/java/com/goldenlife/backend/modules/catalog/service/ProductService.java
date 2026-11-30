package com.goldenlife.backend.modules.catalog.service;

import com.goldenlife.backend.modules.catalog.dto.request.ProductCreateRequest;
import com.goldenlife.backend.modules.catalog.dto.request.ProductDiscountRequest;
import com.goldenlife.backend.modules.catalog.dto.request.ProductSearchRequest;
import com.goldenlife.backend.modules.catalog.dto.request.ProductUpdateRequest;
import com.goldenlife.backend.modules.catalog.dto.response.CatalogPagedResponse;
import com.goldenlife.backend.modules.catalog.dto.response.ProductResponse;
import com.goldenlife.backend.modules.catalog.dto.response.ProductSummaryResponse;
import com.goldenlife.backend.modules.catalog.enums.ProductStatus;
import org.springframework.data.domain.Pageable;

public interface ProductService {

    ProductResponse createProduct(ProductCreateRequest request);

    ProductResponse updateProduct(Long productId, ProductUpdateRequest request);

    ProductResponse updateProductStatus(Long productId, ProductStatus targetStatus);

    ProductResponse getActiveProductDetail(Long productId);

    ProductResponse getAdminProductDetail(Long productId);

    CatalogPagedResponse<ProductSummaryResponse> searchPublicProducts(ProductSearchRequest filter, Pageable pageable);

    CatalogPagedResponse<ProductSummaryResponse> searchAdminProducts(ProductSearchRequest filter, Pageable pageable);

    void createProductDiscount(Long productId, ProductDiscountRequest request, Long actorUserId);
}
