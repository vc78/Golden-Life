package com.goldenlife.backend.modules.catalog.service.impl;

import com.goldenlife.backend.modules.catalog.dto.request.BrandRequest;
import com.goldenlife.backend.modules.catalog.dto.response.BrandResponse;
import com.goldenlife.backend.modules.catalog.entity.Brand;
import com.goldenlife.backend.modules.catalog.exception.BrandNotFoundException;
import com.goldenlife.backend.modules.catalog.exception.DuplicateProductException;
import com.goldenlife.backend.modules.catalog.exception.ProductValidationException;
import com.goldenlife.backend.modules.catalog.mapper.CatalogMapper;
import com.goldenlife.backend.modules.catalog.repository.BrandRepository;
import com.goldenlife.backend.modules.catalog.service.BrandService;
import com.goldenlife.backend.modules.catalog.validation.CatalogSlugHelper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class BrandServiceImpl implements BrandService {

    private final BrandRepository brandRepository;
    private final CatalogMapper catalogMapper;

    public BrandServiceImpl(BrandRepository brandRepository, CatalogMapper catalogMapper) {
        this.brandRepository = brandRepository;
        this.catalogMapper = catalogMapper;
    }

    @Override
    @Transactional
    public BrandResponse createBrand(BrandRequest request) {
        String name = request.brandName().trim();
        String slug = CatalogSlugHelper.toSlug(request.brandSlug(), name, 180);
        if (slug.isBlank()) {
            throw new ProductValidationException("Brand slug cannot be blank");
        }
        if (brandRepository.existsByBrandNameIgnoreCase(name)) {
            throw new DuplicateProductException("Brand name already exists: " + name);
        }
        if (brandRepository.existsByBrandSlugIgnoreCase(slug)) {
            throw new DuplicateProductException("Brand slug already exists: " + slug);
        }

        Brand brand = new Brand();
        brand.setBrandName(name);
        brand.setBrandSlug(slug);
        brand.setBrandDescription(CatalogSlugHelper.trimToNull(request.brandDescription()));
        brand.setBrandLogoUrl(CatalogSlugHelper.trimToNull(request.brandLogoUrl()));
        brand.setWebsiteUrl(CatalogSlugHelper.trimToNull(request.websiteUrl()));
        brand.setCountryOfOrigin(CatalogSlugHelper.trimToNull(request.countryOfOrigin()));
        brand.setActive(request.active() == null || request.active());

        return catalogMapper.toBrandResponse(brandRepository.save(brand));
    }

    @Override
    @Transactional
    public BrandResponse updateBrand(Long brandId, BrandRequest request) {
        Brand brand = brandRepository.findById(brandId)
                .orElseThrow(() -> new BrandNotFoundException("Brand not found with id: " + brandId));

        String name = request.brandName().trim();
        String slug = CatalogSlugHelper.toSlug(request.brandSlug(), name, 180);
        if (slug.isBlank()) {
            throw new ProductValidationException("Brand slug cannot be blank");
        }
        if (brandRepository.existsByBrandNameIgnoreCaseAndBrandIdNot(name, brandId)) {
            throw new DuplicateProductException("Brand name already exists: " + name);
        }
        if (brandRepository.existsByBrandSlugIgnoreCaseAndBrandIdNot(slug, brandId)) {
            throw new DuplicateProductException("Brand slug already exists: " + slug);
        }

        brand.setBrandName(name);
        brand.setBrandSlug(slug);
        brand.setBrandDescription(CatalogSlugHelper.trimToNull(request.brandDescription()));
        brand.setBrandLogoUrl(CatalogSlugHelper.trimToNull(request.brandLogoUrl()));
        brand.setWebsiteUrl(CatalogSlugHelper.trimToNull(request.websiteUrl()));
        brand.setCountryOfOrigin(CatalogSlugHelper.trimToNull(request.countryOfOrigin()));
        if (request.active() != null) {
            brand.setActive(request.active());
        }

        return catalogMapper.toBrandResponse(brandRepository.save(brand));
    }

    @Override
    @Transactional
    public BrandResponse setBrandActive(Long brandId, boolean active) {
        Brand brand = brandRepository.findById(brandId)
                .orElseThrow(() -> new BrandNotFoundException("Brand not found with id: " + brandId));
        brand.setActive(active);
        return catalogMapper.toBrandResponse(brandRepository.save(brand));
    }

    @Override
    @Transactional(readOnly = true)
    public BrandResponse getBrandById(Long brandId) {
        Brand brand = brandRepository.findById(brandId)
                .orElseThrow(() -> new BrandNotFoundException("Brand not found with id: " + brandId));
        return catalogMapper.toBrandResponse(brand);
    }

    @Override
    @Transactional(readOnly = true)
    public List<BrandResponse> getActiveBrands() {
        return brandRepository.findByActiveTrueOrderByBrandNameAsc().stream()
                .map(catalogMapper::toBrandResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<BrandResponse> getAllBrands() {
        return brandRepository.findAllByOrderByBrandNameAsc().stream()
                .map(catalogMapper::toBrandResponse)
                .toList();
    }
}
