package com.goldenlife.backend.modules.catalog.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "product_tag_mapping", uniqueConstraints = {
        @UniqueConstraint(name = "uq_product_tag", columnNames = {"product_id", "tag_id"})
})
public class ProductTagMapping {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "mapping_id")
    private Long mappingId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tag_id", nullable = false)
    private ProductTag tag;

    @Column(name = "assigned_at", insertable = false, updatable = false)
    private LocalDateTime assignedAt;

    public ProductTagMapping() {
    }

    public ProductTagMapping(Product product, ProductTag tag) {
        this.product = product;
        this.tag = tag;
    }

    public Long getMappingId() {
        return mappingId;
    }

    public Product getProduct() {
        return product;
    }

    public void setProduct(Product product) {
        this.product = product;
    }

    public ProductTag getTag() {
        return tag;
    }

    public void setTag(ProductTag tag) {
        this.tag = tag;
    }

    public LocalDateTime getAssignedAt() {
        return assignedAt;
    }
}
