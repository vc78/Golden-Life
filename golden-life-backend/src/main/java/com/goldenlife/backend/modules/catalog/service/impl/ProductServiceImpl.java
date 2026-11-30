package com.goldenlife.backend.modules.catalog.service.impl;

import com.goldenlife.backend.modules.catalog.constants.CatalogConstants;
import com.goldenlife.backend.modules.catalog.dto.request.ProductCreateRequest;
import com.goldenlife.backend.modules.catalog.dto.request.ProductDiscountRequest;
import com.goldenlife.backend.modules.catalog.dto.request.ProductSearchRequest;
import com.goldenlife.backend.modules.catalog.dto.request.ProductUpdateRequest;
import com.goldenlife.backend.modules.catalog.dto.response.CatalogPagedResponse;
import com.goldenlife.backend.modules.catalog.dto.response.ProductAttributeResponse;
import com.goldenlife.backend.modules.catalog.dto.response.ProductImageResponse;
import com.goldenlife.backend.modules.catalog.dto.response.ProductRatingSummaryResponse;
import com.goldenlife.backend.modules.catalog.dto.response.ProductResponse;
import com.goldenlife.backend.modules.catalog.dto.response.ProductSummaryResponse;
import com.goldenlife.backend.modules.catalog.dto.response.ProductTagResponse;
import com.goldenlife.backend.modules.catalog.dto.response.ProductVariantResponse;
import com.goldenlife.backend.modules.catalog.entity.Brand;
import com.goldenlife.backend.modules.catalog.entity.Product;
import com.goldenlife.backend.modules.catalog.entity.ProductCategory;
import com.goldenlife.backend.modules.catalog.entity.ProductDiscount;
import com.goldenlife.backend.modules.catalog.entity.ProductImage;
import com.goldenlife.backend.modules.catalog.entity.ProductVariant;
import com.goldenlife.backend.modules.catalog.enums.DiscountType;
import com.goldenlife.backend.modules.catalog.enums.ProductStatus;
import com.goldenlife.backend.modules.catalog.enums.ProductType;
import com.goldenlife.backend.modules.catalog.exception.BrandNotFoundException;
import com.goldenlife.backend.modules.catalog.exception.CategoryNotFoundException;
import com.goldenlife.backend.modules.catalog.exception.DuplicateProductException;
import com.goldenlife.backend.modules.catalog.exception.ProductNotAvailableException;
import com.goldenlife.backend.modules.catalog.exception.ProductNotFoundException;
import com.goldenlife.backend.modules.catalog.exception.ProductValidationException;
import com.goldenlife.backend.modules.catalog.exception.ProductVariantNotFoundException;
import com.goldenlife.backend.modules.catalog.mapper.CatalogMapper;
import com.goldenlife.backend.modules.catalog.pricing.CatalogPricingService;
import com.goldenlife.backend.modules.catalog.repository.BrandRepository;
import com.goldenlife.backend.modules.catalog.repository.ProductAttributeValueRepository;
import com.goldenlife.backend.modules.catalog.repository.ProductCategoryRepository;
import com.goldenlife.backend.modules.catalog.repository.ProductDiscountRepository;
import com.goldenlife.backend.modules.catalog.repository.ProductImageRepository;
import com.goldenlife.backend.modules.catalog.repository.ProductRepository;
import com.goldenlife.backend.modules.catalog.repository.ProductReviewRepository;
import com.goldenlife.backend.modules.catalog.repository.ProductTagMappingRepository;
import com.goldenlife.backend.modules.catalog.repository.ProductVariantRepository;
import com.goldenlife.backend.modules.catalog.service.ProductService;
import com.goldenlife.backend.modules.catalog.specification.ProductSpecifications;
import com.goldenlife.backend.modules.catalog.validation.CatalogSlugHelper;
import com.goldenlife.backend.modules.user.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ProductServiceImpl implements ProductService {

    private static final BigDecimal HUNDRED = new BigDecimal("100.00");

    private final ProductRepository productRepository;
    private final ProductCategoryRepository categoryRepository;
    private final BrandRepository brandRepository;
    private final ProductVariantRepository variantRepository;
    private final ProductImageRepository imageRepository;
    private final ProductAttributeValueRepository attributeValueRepository;
    private final ProductTagMappingRepository tagMappingRepository;
    private final ProductReviewRepository reviewRepository;
    private final ProductDiscountRepository discountRepository;
    private final UserRepository userRepository;
    private final CatalogPricingService pricingService;
    private final CatalogMapper catalogMapper;

    public ProductServiceImpl(
            ProductRepository productRepository,
            ProductCategoryRepository categoryRepository,
            BrandRepository brandRepository,
            ProductVariantRepository variantRepository,
            ProductImageRepository imageRepository,
            ProductAttributeValueRepository attributeValueRepository,
            ProductTagMappingRepository tagMappingRepository,
            ProductReviewRepository reviewRepository,
            ProductDiscountRepository discountRepository,
            UserRepository userRepository,
            CatalogPricingService pricingService,
            CatalogMapper catalogMapper) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
        this.brandRepository = brandRepository;
        this.variantRepository = variantRepository;
        this.imageRepository = imageRepository;
        this.attributeValueRepository = attributeValueRepository;
        this.tagMappingRepository = tagMappingRepository;
        this.reviewRepository = reviewRepository;
        this.discountRepository = discountRepository;
        this.userRepository = userRepository;
        this.pricingService = pricingService;
        this.catalogMapper = catalogMapper;
    }

    @Override
    @Transactional
    public ProductResponse createProduct(ProductCreateRequest request) {
        ProductCategory category = categoryRepository.findById(request.categoryId())
                .orElseThrow(
                        () -> new CategoryNotFoundException("Category not found with id: " + request.categoryId()));
        if (!category.isActive()) {
            throw new ProductValidationException("Cannot create product under inactive category");
        }

        Brand brand = null;
        if (request.brandId() != null) {
            brand = brandRepository.findById(request.brandId())
                    .orElseThrow(() -> new BrandNotFoundException("Brand not found with id: " + request.brandId()));
            if (!brand.isActive()) {
                throw new ProductValidationException("Cannot assign inactive brand to product");
            }
        }

        String name = request.productName().trim();
        String slug = CatalogSlugHelper.toSlug(request.productSlug(), name, 220);
        if (slug.isBlank()) {
            throw new ProductValidationException("Product slug cannot be blank");
        }
        if (productRepository.existsByProductSlugIgnoreCase(slug)) {
            throw new DuplicateProductException("Product slug already exists: " + slug);
        }

        Product product = new Product();
        product.setCategory(category);
        product.setBrand(brand);
        product.setProductName(name);
        product.setProductSlug(slug);
        product.setProductDescription(CatalogSlugHelper.trimToNull(request.productDescription()));
        product.setProductShortDescription(CatalogSlugHelper.trimToNull(request.productShortDescription()));
        product.setManufacturerName(CatalogSlugHelper.trimToNull(request.manufacturerName()));
        product.setProductType(request.productType() != null ? request.productType() : ProductType.OTHER);
        product.setGstRate(request.gstRate().setScale(2, RoundingMode.HALF_UP));
        product.setHsnCode(CatalogSlugHelper.trimToNull(request.hsnCode()));
        product.setCountryOfOrigin(request.countryOfOrigin() != null && !request.countryOfOrigin().isBlank()
                ? request.countryOfOrigin().trim()
                : CatalogConstants.DEFAULT_COUNTRY_OF_ORIGIN);
        product.setReturnable(request.returnable() == null || request.returnable());
        product.setProductStatus(request.productStatus() != null ? request.productStatus() : ProductStatus.DRAFT);

        Product saved = productRepository.save(product);
        return buildProductDetail(saved, false);
    }

    @Override
    @Transactional
    public ProductResponse updateProduct(Long productId, ProductUpdateRequest request) {
        Product product = productRepository.findWithCategoryAndBrandById(productId)
                .orElseThrow(() -> new ProductNotFoundException("Product not found with id: " + productId));

        if (product.getProductStatus() == ProductStatus.ARCHIVED) {
            throw new ProductValidationException("Archived products cannot be modified");
        }

        if (request.categoryId() != null) {
            ProductCategory category = categoryRepository.findById(request.categoryId())
                    .orElseThrow(
                            () -> new CategoryNotFoundException("Category not found with id: " + request.categoryId()));
            product.setCategory(category);
        }

        if (request.brandId() != null) {
            Brand brand = brandRepository.findById(request.brandId())
                    .orElseThrow(() -> new BrandNotFoundException("Brand not found with id: " + request.brandId()));
            product.setBrand(brand);
        }

        if (request.productName() != null) {
            product.setProductName(request.productName().trim());
        }

        if (request.productSlug() != null) {
            String slug = CatalogSlugHelper.toSlug(request.productSlug(), product.getProductName(), 220);
            if (slug.isBlank()) {
                throw new ProductValidationException("Product slug cannot be blank");
            }
            if (productRepository.existsByProductSlugIgnoreCaseAndProductIdNot(slug, productId)) {
                throw new DuplicateProductException("Product slug already exists: " + slug);
            }
            product.setProductSlug(slug);
        }

        if (request.productDescription() != null) {
            product.setProductDescription(CatalogSlugHelper.trimToNull(request.productDescription()));
        }
        if (request.productShortDescription() != null) {
            product.setProductShortDescription(CatalogSlugHelper.trimToNull(request.productShortDescription()));
        }
        if (request.manufacturerName() != null) {
            product.setManufacturerName(CatalogSlugHelper.trimToNull(request.manufacturerName()));
        }
        if (request.productType() != null) {
            product.setProductType(request.productType());
        }
        if (request.gstRate() != null) {
            product.setGstRate(request.gstRate().setScale(2, RoundingMode.HALF_UP));
        }
        if (request.hsnCode() != null) {
            product.setHsnCode(CatalogSlugHelper.trimToNull(request.hsnCode()));
        }
        if (request.countryOfOrigin() != null) {
            product.setCountryOfOrigin(CatalogSlugHelper.trimToNull(request.countryOfOrigin()));
        }
        if (request.returnable() != null) {
            product.setReturnable(request.returnable());
        }

        Product saved = productRepository.save(product);
        return buildProductDetail(saved, false);
    }

    @Override
    @Transactional
    public ProductResponse updateProductStatus(Long productId, ProductStatus targetStatus) {
        Product product = productRepository.findWithCategoryAndBrandById(productId)
                .orElseThrow(() -> new ProductNotFoundException("Product not found with id: " + productId));

        ProductStatus current = product.getProductStatus();
        if (current == targetStatus) {
            throw new ProductValidationException("Product is already in status: " + targetStatus);
        }
        if (current == ProductStatus.ARCHIVED) {
            throw new ProductValidationException("Archived products cannot transition to another status");
        }

        product.setProductStatus(targetStatus);
        Product saved = productRepository.save(product);
        return buildProductDetail(saved, false);
    }

    @Override
    @Transactional(readOnly = true)
    public ProductResponse getActiveProductDetail(Long productId) {
        Product product = productRepository.findWithCategoryAndBrandById(productId)
                .orElseThrow(() -> new ProductNotFoundException("Product not found with id: " + productId));
        if (product.getProductStatus() != ProductStatus.ACTIVE) {
            throw new ProductNotFoundException("Product is not currently active");
        }
        return buildProductDetail(product, true);
    }

    @Override
    @Transactional(readOnly = true)
    public ProductResponse getAdminProductDetail(Long productId) {
        Product product = productRepository.findWithCategoryAndBrandById(productId)
                .orElseThrow(() -> new ProductNotFoundException("Product not found with id: " + productId));
        return buildProductDetail(product, false);
    }

    @Override
    @Transactional(readOnly = true)
    public CatalogPagedResponse<ProductSummaryResponse> searchPublicProducts(
            ProductSearchRequest filter,
            Pageable pageable) {
        return executeSearch(filter, pageable, true);
    }

    @Override
    @Transactional(readOnly = true)
    public CatalogPagedResponse<ProductSummaryResponse> searchAdminProducts(
            ProductSearchRequest filter,
            Pageable pageable) {
        return executeSearch(filter, pageable, false);
    }

    @Override
    @Transactional
    public void createProductDiscount(Long productId, ProductDiscountRequest request, Long actorUserId) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ProductNotFoundException("Product not found with id: " + productId));

        if (!request.endDate().isAfter(request.startDate())) {
            throw new ProductValidationException("Discount end date must be after start date");
        }
        if (request.discountType() == DiscountType.PERCENTAGE
                && request.discountValue().compareTo(HUNDRED) > 0) {
            throw new ProductValidationException("Percentage discount cannot exceed 100");
        }

        ProductVariant variant = null;
        if (request.variantId() != null) {
            variant = variantRepository.findById(request.variantId())
                    .orElseThrow(() -> new ProductVariantNotFoundException(
                            "Variant not found with id: " + request.variantId()));
            if (!variant.getProduct().getProductId().equals(productId)) {
                throw new ProductValidationException("Variant does not belong to the specified product");
            }
        }

        ProductDiscount discount = new ProductDiscount();
        discount.setProduct(product);
        discount.setVariant(variant);
        discount.setDiscountName(request.discountName().trim());
        discount.setDiscountType(request.discountType());
        discount.setDiscountValue(request.discountValue().setScale(2, RoundingMode.HALF_UP));
        discount.setMinimumQuantity(request.minimumQuantity() != null ? request.minimumQuantity().intValue() : 1);
        discount.setMaximumDiscountAmount(request.maximumDiscountAmount() != null
                ? request.maximumDiscountAmount().setScale(2, RoundingMode.HALF_UP)
                : null);
        discount.setStartDate(request.startDate());
        discount.setEndDate(request.endDate());
        discount.setActive(request.active() == null || request.active());
        if (actorUserId != null && userRepository.existsById(actorUserId)) {
            discount.setCreatedBy(userRepository.getReferenceById(actorUserId));
        }

        discountRepository.save(discount);
    }

    private CatalogPagedResponse<ProductSummaryResponse> executeSearch(
            ProductSearchRequest filter,
            Pageable pageable,
            boolean publicOnly) {
        Pageable bounded = normalizePageable(pageable);
        Page<Product> productPage = productRepository.findAll(
                ProductSpecifications.withFilter(filter, publicOnly),
                bounded);

        List<Long> productIds = productPage.getContent().stream().map(Product::getProductId).toList();
        Map<Long, List<ProductVariant>> variantsByProduct = productIds.isEmpty()
                ? Map.of()
                : variantRepository.findByProduct_ProductIdInAndActiveTrue(productIds).stream()
                        .collect(Collectors.groupingBy(v -> v.getProduct().getProductId()));

        Page<ProductSummaryResponse> mapped = productPage.map(product -> {
            List<ProductVariant> variants = variantsByProduct.getOrDefault(product.getProductId(), List.of());
            ProductVariant cheapest = variants.stream()
                    .min(Comparator.comparing(ProductVariant::getSellingPrice))
                    .orElse(null);

            String primaryImage = imageRepository
                    .findByProduct_ProductIdOrderByPrimaryImageDescDisplayOrderAscImageIdAsc(product.getProductId())
                    .stream()
                    .findFirst()
                    .map(ProductImage::getImageUrl)
                    .orElse(null);

            return catalogMapper.toSummaryResponse(
                    product,
                    cheapest != null ? cheapest.getMrp() : null,
                    cheapest != null ? cheapest.getSellingPrice() : null,
                    primaryImage);
        });

        return catalogMapper.toPagedResponse(mapped);
    }

    private ProductResponse buildProductDetail(Product product, boolean activeVariantsOnly) {
        LocalDateTime now = LocalDateTime.now();
        List<ProductVariant> variants = activeVariantsOnly
                ? variantRepository.findByProduct_ProductIdAndActiveTrueOrderByVariantIdAsc(product.getProductId())
                : variantRepository.findByProduct_ProductIdOrderByVariantIdAsc(product.getProductId());

        List<ProductVariantResponse> variantResponses = variants.stream()
                .map(v -> {
                    List<ProductDiscount> discounts = discountRepository.findActiveDiscountsForProductOrVariant(
                            product.getProductId(),
                            v.getVariantId(),
                            now);
                    return catalogMapper.toVariantResponse(v, pricingService.calculatePrice(v, discounts, 1L));
                })
                .toList();

        List<ProductImageResponse> images = imageRepository
                .findByProduct_ProductIdOrderByPrimaryImageDescDisplayOrderAscImageIdAsc(product.getProductId())
                .stream()
                .map(catalogMapper::toImageResponse)
                .toList();

        List<ProductAttributeResponse> attributes = attributeValueRepository
                .findWithAttributeByProductId(product.getProductId())
                .stream()
                .map(catalogMapper::toAttributeResponse)
                .toList();

        List<ProductTagResponse> tags = tagMappingRepository
                .findActiveTagsByProductId(product.getProductId())
                .stream()
                .map(m -> catalogMapper.toTagResponse(m.getTag()))
                .toList();

        Object[] ratingRow = reviewRepository.findApprovedRatingSummary(product.getProductId());
        BigDecimal avgRating = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        long reviewCount = 0L;
        if (ratingRow != null && ratingRow.length >= 2) {
            if (ratingRow[0] instanceof Number n) {
                avgRating = BigDecimal.valueOf(n.doubleValue()).setScale(2, RoundingMode.HALF_UP);
            }
            if (ratingRow[1] instanceof Number c) {
                reviewCount = c.longValue();
            }
        }
        ProductRatingSummaryResponse ratingSummary = new ProductRatingSummaryResponse(
                product.getProductId(),
                avgRating,
                reviewCount);

        return catalogMapper.toProductResponse(product, variantResponses, images, attributes, tags, ratingSummary);
    }

    private Pageable normalizePageable(Pageable pageable) {
        if (pageable == null) {
            return PageRequest.of(0, 20, Sort.by(Sort.Direction.DESC, "createdAt"));
        }
        int page = Math.max(0, pageable.getPageNumber());
        int size = Math.min(Math.max(1, pageable.getPageSize()), CatalogConstants.MAX_PAGE_SIZE);
        Sort sort = pageable.getSort().isSorted() ? pageable.getSort() : Sort.by(Sort.Direction.DESC, "createdAt");
        return PageRequest.of(page, size, sort);
    }
}
