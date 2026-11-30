package com.goldenlife.backend.modules.catalog.service.impl;

import com.goldenlife.backend.modules.catalog.constants.CatalogConstants;
import com.goldenlife.backend.modules.catalog.dto.request.ProductImageRequest;
import com.goldenlife.backend.modules.catalog.dto.response.ProductImageResponse;
import com.goldenlife.backend.modules.catalog.entity.Product;
import com.goldenlife.backend.modules.catalog.entity.ProductImage;
import com.goldenlife.backend.modules.catalog.entity.ProductVariant;
import com.goldenlife.backend.modules.catalog.enums.ImageType;
import com.goldenlife.backend.modules.catalog.exception.ProductNotFoundException;
import com.goldenlife.backend.modules.catalog.exception.ProductValidationException;
import com.goldenlife.backend.modules.catalog.exception.ProductVariantNotFoundException;
import com.goldenlife.backend.modules.catalog.integration.MediaStoragePort;
import com.goldenlife.backend.modules.catalog.mapper.CatalogMapper;
import com.goldenlife.backend.modules.catalog.repository.ProductImageRepository;
import com.goldenlife.backend.modules.catalog.repository.ProductRepository;
import com.goldenlife.backend.modules.catalog.repository.ProductVariantRepository;
import com.goldenlife.backend.modules.catalog.service.ProductImageService;
import com.goldenlife.backend.modules.catalog.validation.CatalogSlugHelper;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProductImageServiceImpl implements ProductImageService {

    private final ProductRepository productRepository;
    private final ProductVariantRepository variantRepository;
    private final ProductImageRepository imageRepository;
    private final CatalogMapper catalogMapper;
    private final ObjectProvider<MediaStoragePort> mediaStoragePortProvider;

    public ProductImageServiceImpl(
            ProductRepository productRepository,
            ProductVariantRepository variantRepository,
            ProductImageRepository imageRepository,
            CatalogMapper catalogMapper,
            ObjectProvider<MediaStoragePort> mediaStoragePortProvider
    ) {
        this.productRepository = productRepository;
        this.variantRepository = variantRepository;
        this.imageRepository = imageRepository;
        this.catalogMapper = catalogMapper;
        this.mediaStoragePortProvider = mediaStoragePortProvider;
    }

    @Override
    @Transactional
    public ProductImageResponse addImage(Long productId, ProductImageRequest request) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ProductNotFoundException("Product not found with id: " + productId));

        long existingCount = imageRepository.countByProduct_ProductId(productId);
        if (existingCount >= CatalogConstants.MAX_IMAGES_PER_PRODUCT) {
            throw new ProductValidationException("Maximum number of images reached for this product");
        }

        String url = request.imageUrl().trim();
        validateMediaReference(url);

        ProductVariant variant = resolveOwnedVariant(productId, request.variantId());

        boolean primary = existingCount == 0 || Boolean.TRUE.equals(request.primaryImage());
        if (primary && existingCount > 0) {
            imageRepository.clearPrimaryImageForProduct(productId);
        }

        ProductImage image = new ProductImage();
        image.setProduct(product);
        image.setVariant(variant);
        image.setImageUrl(url);
        image.setImageAltText(CatalogSlugHelper.trimToNull(request.imageAltText()));
        image.setImageType(request.imageType() != null ? request.imageType() : (primary ? ImageType.MAIN : ImageType.GALLERY));
        image.setDisplayOrder(request.displayOrder() != null ? request.displayOrder() : (int) existingCount);
        image.setPrimaryImage(primary);

        return catalogMapper.toImageResponse(imageRepository.save(image));
    }

    @Override
    @Transactional
    public ProductImageResponse updateImage(Long productId, Long imageId, ProductImageRequest request) {
        ProductImage image = findOwnedImage(productId, imageId);
        String url = request.imageUrl().trim();
        validateMediaReference(url);

        ProductVariant variant = resolveOwnedVariant(productId, request.variantId());
        image.setVariant(variant);
        image.setImageUrl(url);
        image.setImageAltText(CatalogSlugHelper.trimToNull(request.imageAltText()));
        if (request.imageType() != null) {
            image.setImageType(request.imageType());
        }
        if (request.displayOrder() != null) {
            image.setDisplayOrder(request.displayOrder());
        }
        if (Boolean.TRUE.equals(request.primaryImage()) && !image.isPrimaryImage()) {
            imageRepository.clearPrimaryImageForProduct(productId);
            image = findOwnedImage(productId, imageId);
            image.setVariant(variant);
            image.setImageUrl(url);
            image.setImageAltText(CatalogSlugHelper.trimToNull(request.imageAltText()));
            if (request.imageType() != null) {
                image.setImageType(request.imageType());
            }
            if (request.displayOrder() != null) {
                image.setDisplayOrder(request.displayOrder());
            }
            image.setPrimaryImage(true);
        }
        return catalogMapper.toImageResponse(imageRepository.save(image));
    }

    @Override
    @Transactional
    public ProductImageResponse setPrimaryImage(Long productId, Long imageId) {
        ProductImage image = findOwnedImage(productId, imageId);
        if (!image.isPrimaryImage()) {
            imageRepository.clearPrimaryImageForProduct(productId);
            image = findOwnedImage(productId, imageId);
            image.setPrimaryImage(true);
            image = imageRepository.save(image);
        }
        return catalogMapper.toImageResponse(image);
    }

    @Override
    @Transactional
    public void deleteImage(Long productId, Long imageId) {
        ProductImage image = findOwnedImage(productId, imageId);
        boolean wasPrimary = image.isPrimaryImage();
        imageRepository.delete(image);

        if (wasPrimary) {
            imageRepository.findByProduct_ProductIdOrderByPrimaryImageDescDisplayOrderAscImageIdAsc(productId)
                    .stream()
                    .findFirst()
                    .ifPresent(next -> {
                        next.setPrimaryImage(true);
                        imageRepository.save(next);
                    });
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductImageResponse> getProductImages(Long productId) {
        if (!productRepository.existsById(productId)) {
            throw new ProductNotFoundException("Product not found with id: " + productId);
        }
        return imageRepository
                .findByProduct_ProductIdOrderByPrimaryImageDescDisplayOrderAscImageIdAsc(productId)
                .stream()
                .map(catalogMapper::toImageResponse)
                .toList();
    }

    private ProductVariant resolveOwnedVariant(Long productId, Long variantId) {
        if (variantId == null) {
            return null;
        }
        ProductVariant variant = variantRepository.findById(variantId)
                .orElseThrow(() -> new ProductVariantNotFoundException("Variant not found with id: " + variantId));
        if (!variant.getProduct().getProductId().equals(productId)) {
            throw new ProductValidationException("Image variant does not belong to product " + productId);
        }
        return variant;
    }

    private ProductImage findOwnedImage(Long productId, Long imageId) {
        ProductImage image = imageRepository.findById(imageId)
                .orElseThrow(() -> new ProductNotFoundException("Product image not found with id: " + imageId));
        if (!image.getProduct().getProductId().equals(productId)) {
            throw new ProductValidationException("Image does not belong to product " + productId);
        }
        return image;
    }

    private void validateMediaReference(String imageUrl) {
        MediaStoragePort port = mediaStoragePortProvider.getIfAvailable();
        if (port != null && !port.isValidMediaReference(imageUrl)) {
            throw new ProductValidationException("Invalid media storage reference URL");
        }
        if (!(imageUrl.startsWith("https://") || imageUrl.startsWith("http://") || imageUrl.startsWith("/"))) {
            throw new ProductValidationException("Image URL must be an HTTP(S) URL or relative media path");
        }
    }
}
