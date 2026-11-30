package com.goldenlife.backend.modules.catalog.service.impl;

import com.goldenlife.backend.modules.catalog.dto.request.ProductTagRequest;
import com.goldenlife.backend.modules.catalog.dto.response.ProductTagResponse;
import com.goldenlife.backend.modules.catalog.entity.Product;
import com.goldenlife.backend.modules.catalog.entity.ProductTag;
import com.goldenlife.backend.modules.catalog.entity.ProductTagMapping;
import com.goldenlife.backend.modules.catalog.exception.DuplicateProductException;
import com.goldenlife.backend.modules.catalog.exception.ProductNotFoundException;
import com.goldenlife.backend.modules.catalog.exception.ProductValidationException;
import com.goldenlife.backend.modules.catalog.mapper.CatalogMapper;
import com.goldenlife.backend.modules.catalog.repository.ProductRepository;
import com.goldenlife.backend.modules.catalog.repository.ProductTagMappingRepository;
import com.goldenlife.backend.modules.catalog.repository.ProductTagRepository;
import com.goldenlife.backend.modules.catalog.service.ProductTagService;
import com.goldenlife.backend.modules.catalog.validation.CatalogSlugHelper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProductTagServiceImpl implements ProductTagService {

    private final ProductRepository productRepository;
    private final ProductTagRepository tagRepository;
    private final ProductTagMappingRepository tagMappingRepository;
    private final CatalogMapper catalogMapper;

    public ProductTagServiceImpl(
            ProductRepository productRepository,
            ProductTagRepository tagRepository,
            ProductTagMappingRepository tagMappingRepository,
            CatalogMapper catalogMapper
    ) {
        this.productRepository = productRepository;
        this.tagRepository = tagRepository;
        this.tagMappingRepository = tagMappingRepository;
        this.catalogMapper = catalogMapper;
    }

    @Override
    @Transactional
    public ProductTagResponse createTag(ProductTagRequest request) {
        String name = request.tagName().trim();
        String slug = CatalogSlugHelper.toSlug(request.tagSlug(), name, 120);
        if (slug.isBlank()) {
            throw new ProductValidationException("Tag slug cannot be blank");
        }
        if (tagRepository.existsByTagNameIgnoreCase(name)) {
            throw new DuplicateProductException("Tag name already exists: " + name);
        }
        if (tagRepository.existsByTagSlugIgnoreCase(slug)) {
            throw new DuplicateProductException("Tag slug already exists: " + slug);
        }

        ProductTag tag = new ProductTag();
        tag.setTagName(name);
        tag.setTagSlug(slug);
        tag.setTagDescription(CatalogSlugHelper.trimToNull(request.tagDescription()));
        tag.setActive(request.active() == null || request.active());
        return catalogMapper.toTagResponse(tagRepository.save(tag));
    }

    @Override
    @Transactional
    public ProductTagResponse updateTag(Long tagId, ProductTagRequest request) {
        ProductTag tag = tagRepository.findById(tagId)
                .orElseThrow(() -> new ProductValidationException("Tag not found with id: " + tagId));
        String name = request.tagName().trim();
        String slug = CatalogSlugHelper.toSlug(request.tagSlug(), name, 120);
        tag.setTagName(name);
        tag.setTagSlug(slug);
        tag.setTagDescription(CatalogSlugHelper.trimToNull(request.tagDescription()));
        if (request.active() != null) {
            tag.setActive(request.active());
        }
        return catalogMapper.toTagResponse(tagRepository.save(tag));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductTagResponse> getActiveTags() {
        return tagRepository.findByActiveTrueOrderByTagNameAsc().stream()
                .map(catalogMapper::toTagResponse)
                .toList();
    }

    @Override
    @Transactional
    public List<ProductTagResponse> assignTagToProduct(Long productId, Long tagId) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ProductNotFoundException("Product not found with id: " + productId));
        ProductTag tag = tagRepository.findById(tagId)
                .orElseThrow(() -> new ProductValidationException("Tag not found with id: " + tagId));

        if (!tagMappingRepository.existsByProduct_ProductIdAndTag_TagId(productId, tagId)) {
            tagMappingRepository.save(new ProductTagMapping(product, tag));
        }
        return getProductTags(productId);
    }

    @Override
    @Transactional
    public void removeTagFromProduct(Long productId, Long tagId) {
        ProductTagMapping mapping = tagMappingRepository.findByProduct_ProductIdAndTag_TagId(productId, tagId)
                .orElseThrow(() -> new ProductValidationException("Tag is not assigned to this product"));
        tagMappingRepository.delete(mapping);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductTagResponse> getProductTags(Long productId) {
        if (!productRepository.existsById(productId)) {
            throw new ProductNotFoundException("Product not found with id: " + productId);
        }
        return tagMappingRepository.findActiveTagsByProductId(productId).stream()
                .map(m -> catalogMapper.toTagResponse(m.getTag()))
                .toList();
    }
}
