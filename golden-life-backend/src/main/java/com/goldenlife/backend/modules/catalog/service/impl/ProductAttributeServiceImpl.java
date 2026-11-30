package com.goldenlife.backend.modules.catalog.service.impl;

import com.goldenlife.backend.modules.catalog.dto.request.ProductAttributeValueRequest;
import com.goldenlife.backend.modules.catalog.dto.response.ProductAttributeResponse;
import com.goldenlife.backend.modules.catalog.entity.Product;
import com.goldenlife.backend.modules.catalog.entity.ProductAttribute;
import com.goldenlife.backend.modules.catalog.entity.ProductAttributeValue;
import com.goldenlife.backend.modules.catalog.entity.ProductVariant;
import com.goldenlife.backend.modules.catalog.exception.ProductNotFoundException;
import com.goldenlife.backend.modules.catalog.exception.ProductValidationException;
import com.goldenlife.backend.modules.catalog.exception.ProductVariantNotFoundException;
import com.goldenlife.backend.modules.catalog.mapper.CatalogMapper;
import com.goldenlife.backend.modules.catalog.repository.ProductAttributeRepository;
import com.goldenlife.backend.modules.catalog.repository.ProductAttributeValueRepository;
import com.goldenlife.backend.modules.catalog.repository.ProductRepository;
import com.goldenlife.backend.modules.catalog.repository.ProductVariantRepository;
import com.goldenlife.backend.modules.catalog.service.ProductAttributeService;
import com.goldenlife.backend.modules.catalog.validation.CatalogSlugHelper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class ProductAttributeServiceImpl implements ProductAttributeService {

    private final ProductRepository productRepository;
    private final ProductVariantRepository variantRepository;
    private final ProductAttributeRepository attributeRepository;
    private final ProductAttributeValueRepository attributeValueRepository;
    private final CatalogMapper catalogMapper;

    public ProductAttributeServiceImpl(
            ProductRepository productRepository,
            ProductVariantRepository variantRepository,
            ProductAttributeRepository attributeRepository,
            ProductAttributeValueRepository attributeValueRepository,
            CatalogMapper catalogMapper
    ) {
        this.productRepository = productRepository;
        this.variantRepository = variantRepository;
        this.attributeRepository = attributeRepository;
        this.attributeValueRepository = attributeValueRepository;
        this.catalogMapper = catalogMapper;
    }

    @Override
    @Transactional
    public ProductAttributeResponse assignAttributeValue(Long productId, ProductAttributeValueRequest request) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ProductNotFoundException("Product not found with id: " + productId));

        ProductAttribute attribute = attributeRepository.findById(request.attributeId())
                .orElseThrow(() -> new ProductValidationException("Product attribute not found with id: " + request.attributeId()));
        if (!attribute.isActive()) {
            throw new ProductValidationException("Cannot assign inactive product attribute: " + attribute.getAttributeCode());
        }

        ProductVariant variant = null;
        if (request.variantId() != null) {
            variant = variantRepository.findById(request.variantId())
                    .orElseThrow(() -> new ProductVariantNotFoundException("Variant not found with id: " + request.variantId()));
            if (!variant.getProduct().getProductId().equals(productId)) {
                throw new ProductValidationException("Variant does not belong to product " + productId);
            }
        }

        validateValueMatchesDataType(attribute, request);

        Optional<ProductAttributeValue> existingOpt = request.variantId() != null
                ? attributeValueRepository.findByProduct_ProductIdAndVariant_VariantIdAndAttribute_AttributeId(
                        productId, request.variantId(), request.attributeId())
                : attributeValueRepository.findByProduct_ProductIdAndVariantIsNullAndAttribute_AttributeId(
                        productId, request.attributeId());

        ProductAttributeValue pav = existingOpt.orElseGet(ProductAttributeValue::new);
        pav.setProduct(product);
        pav.setVariant(variant);
        pav.setAttribute(attribute);
        pav.setValueText(CatalogSlugHelper.trimToNull(request.valueText()));
        pav.setValueNumber(request.valueNumber());
        pav.setValueBoolean(request.valueBoolean());
        pav.setValueDate(request.valueDate());

        return catalogMapper.toAttributeResponse(attributeValueRepository.save(pav));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductAttributeResponse> getProductAttributes(Long productId) {
        if (!productRepository.existsById(productId)) {
            throw new ProductNotFoundException("Product not found with id: " + productId);
        }
        return attributeValueRepository.findWithAttributeByProductId(productId).stream()
                .map(catalogMapper::toAttributeResponse)
                .toList();
    }

    private void validateValueMatchesDataType(ProductAttribute attribute, ProductAttributeValueRequest request) {
        switch (attribute.getDataType()) {
            case TEXT -> {
                if (request.valueText() == null || request.valueText().isBlank()) {
                    throw new ProductValidationException("valueText is required for TEXT attribute " + attribute.getAttributeCode());
                }
            }
            case NUMBER, DECIMAL -> {
                if (request.valueNumber() == null) {
                    throw new ProductValidationException("valueNumber is required for numeric attribute " + attribute.getAttributeCode());
                }
            }
            case BOOLEAN -> {
                if (request.valueBoolean() == null) {
                    throw new ProductValidationException("valueBoolean is required for BOOLEAN attribute " + attribute.getAttributeCode());
                }
            }
            case DATE -> {
                if (request.valueDate() == null) {
                    throw new ProductValidationException("valueDate is required for DATE attribute " + attribute.getAttributeCode());
                }
            }
        }
    }
}
