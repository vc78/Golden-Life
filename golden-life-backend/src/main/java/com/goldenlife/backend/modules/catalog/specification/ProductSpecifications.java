package com.goldenlife.backend.modules.catalog.specification;

import com.goldenlife.backend.modules.catalog.dto.request.ProductSearchRequest;
import com.goldenlife.backend.modules.catalog.entity.Product;
import com.goldenlife.backend.modules.catalog.entity.ProductAttributeValue;
import com.goldenlife.backend.modules.catalog.entity.ProductReview;
import com.goldenlife.backend.modules.catalog.entity.ProductTagMapping;
import com.goldenlife.backend.modules.catalog.entity.ProductVariant;
import com.goldenlife.backend.modules.catalog.enums.ProductStatus;
import com.goldenlife.backend.modules.catalog.enums.ReviewStatus;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

public final class ProductSpecifications {

    private ProductSpecifications() {
    }

    public static Specification<Product> withFilter(ProductSearchRequest filter, boolean enforceActiveForPublic) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (enforceActiveForPublic) {
                predicates.add(cb.equal(root.get("productStatus"), ProductStatus.ACTIVE));
            } else if (filter != null && filter.productStatus() != null) {
                predicates.add(cb.equal(root.get("productStatus"), filter.productStatus()));
            }

            if (filter == null) {
                return cb.and(predicates.toArray(Predicate[]::new));
            }

            if (filter.categoryId() != null) {
                predicates.add(cb.equal(root.get("category").get("categoryId"), filter.categoryId()));
            }

            if (filter.brandId() != null) {
                predicates.add(cb.equal(root.get("brand").get("brandId"), filter.brandId()));
            }

            if (filter.productType() != null) {
                predicates.add(cb.equal(root.get("productType"), filter.productType()));
            }

            if (filter.query() != null && !filter.query().isBlank()) {
                String pattern = "%" + filter.query().trim().toLowerCase() + "%";
                Subquery<Long> skuSubquery = query.subquery(Long.class);
                Root<ProductVariant> vRoot = skuSubquery.from(ProductVariant.class);
                skuSubquery.select(vRoot.get("product").get("productId"))
                        .where(cb.and(
                                cb.equal(vRoot.get("product").get("productId"), root.get("productId")),
                                cb.or(
                                        cb.like(cb.lower(vRoot.get("sku")), pattern),
                                        cb.like(cb.lower(vRoot.get("variantName")), pattern)
                                )
                        ));

                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("productName")), pattern),
                        cb.like(cb.lower(root.get("productShortDescription")), pattern),
                        cb.like(cb.lower(root.get("manufacturerName")), pattern),
                        cb.exists(skuSubquery)
                ));
            }

            if (filter.minPrice() != null || filter.maxPrice() != null) {
                Subquery<Long> priceSubquery = query.subquery(Long.class);
                Root<ProductVariant> vRoot = priceSubquery.from(ProductVariant.class);
                List<Predicate> pricePreds = new ArrayList<>();
                pricePreds.add(cb.equal(vRoot.get("product").get("productId"), root.get("productId")));
                pricePreds.add(cb.isTrue(vRoot.get("active")));
                if (filter.minPrice() != null) {
                    pricePreds.add(cb.greaterThanOrEqualTo(vRoot.get("sellingPrice"), filter.minPrice()));
                }
                if (filter.maxPrice() != null) {
                    pricePreds.add(cb.lessThanOrEqualTo(vRoot.get("sellingPrice"), filter.maxPrice()));
                }
                priceSubquery.select(vRoot.get("product").get("productId"))
                        .where(pricePreds.toArray(Predicate[]::new));
                predicates.add(cb.exists(priceSubquery));
            }

            if (filter.tagSlug() != null && !filter.tagSlug().isBlank()) {
                Subquery<Long> tagSubquery = query.subquery(Long.class);
                Root<ProductTagMapping> tmRoot = tagSubquery.from(ProductTagMapping.class);
                tagSubquery.select(tmRoot.get("product").get("productId"))
                        .where(cb.and(
                                cb.equal(tmRoot.get("product").get("productId"), root.get("productId")),
                                cb.equal(cb.lower(tmRoot.get("tag").get("tagSlug")), filter.tagSlug().trim().toLowerCase()),
                                cb.isTrue(tmRoot.get("tag").get("active"))
                        ));
                predicates.add(cb.exists(tagSubquery));
            }

            if (filter.attributeCode() != null && !filter.attributeCode().isBlank()) {
                Subquery<Long> attrSubquery = query.subquery(Long.class);
                Root<ProductAttributeValue> pavRoot = attrSubquery.from(ProductAttributeValue.class);
                List<Predicate> attrPreds = new ArrayList<>();
                attrPreds.add(cb.equal(pavRoot.get("product").get("productId"), root.get("productId")));
                attrPreds.add(cb.equal(cb.upper(pavRoot.get("attribute").get("attributeCode")), filter.attributeCode().trim().toUpperCase()));
                if (filter.attributeValue() != null && !filter.attributeValue().isBlank()) {
                    attrPreds.add(cb.like(cb.lower(pavRoot.get("valueText")), "%" + filter.attributeValue().trim().toLowerCase() + "%"));
                }
                attrSubquery.select(pavRoot.get("product").get("productId"))
                        .where(attrPreds.toArray(Predicate[]::new));
                predicates.add(cb.exists(attrSubquery));
            }

            if (filter.minRating() != null) {
                Subquery<Double> ratingSubquery = query.subquery(Double.class);
                Root<ProductReview> rRoot = ratingSubquery.from(ProductReview.class);
                ratingSubquery.select(cb.avg(rRoot.get("rating")))
                        .where(cb.and(
                                cb.equal(rRoot.get("product").get("productId"), root.get("productId")),
                                cb.equal(rRoot.get("reviewStatus"), ReviewStatus.APPROVED)
                        ));
                predicates.add(cb.greaterThanOrEqualTo(ratingSubquery, filter.minRating()));
            }

            return cb.and(predicates.toArray(Predicate[]::new));
        };
    }
}
