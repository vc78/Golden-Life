package com.goldenlife.backend.modules.catalog.service;

import com.goldenlife.backend.modules.catalog.dto.request.BrandRequest;
import com.goldenlife.backend.modules.catalog.dto.response.BrandResponse;

import java.util.List;

public interface BrandService {

    BrandResponse createBrand(BrandRequest request);

    BrandResponse updateBrand(Long brandId, BrandRequest request);

    BrandResponse setBrandActive(Long brandId, boolean active);

    BrandResponse getBrandById(Long brandId);

    List<BrandResponse> getActiveBrands();

    List<BrandResponse> getAllBrands();
}
