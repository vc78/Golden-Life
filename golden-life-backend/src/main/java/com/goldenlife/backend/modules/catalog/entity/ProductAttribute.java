package com.goldenlife.backend.modules.catalog.entity;

import com.goldenlife.backend.modules.catalog.enums.ProductAttributeDataType;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "product_attributes")
public class ProductAttribute {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "attribute_id")
    private Long attributeId;

    @Column(name = "attribute_name", nullable = false, length = 100, unique = true)
    private String attributeName;

    @Column(name = "attribute_code", nullable = false, length = 100, unique = true)
    private String attributeCode;

    @Column(name = "attribute_description", length = 255)
    private String attributeDescription;

    @Enumerated(EnumType.STRING)
    @Column(name = "data_type", nullable = false)
    private ProductAttributeDataType dataType = ProductAttributeDataType.TEXT;

    @Column(name = "unit_of_measure", length = 30)
    private String unitOfMeasure;

    @Column(name = "is_filterable", nullable = false)
    private boolean filterable = false;

    @Column(name = "is_required", nullable = false)
    private boolean required = false;

    @Column(name = "is_active", nullable = false)
    private boolean active = true;

    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", insertable = false, updatable = false)
    private LocalDateTime updatedAt;

    public ProductAttribute() {
    }

    public Long getAttributeId() {
        return attributeId;
    }

    public String getAttributeName() {
        return attributeName;
    }

    public void setAttributeName(String attributeName) {
        this.attributeName = attributeName;
    }

    public String getAttributeCode() {
        return attributeCode;
    }

    public void setAttributeCode(String attributeCode) {
        this.attributeCode = attributeCode;
    }

    public String getAttributeDescription() {
        return attributeDescription;
    }

    public void setAttributeDescription(String attributeDescription) {
        this.attributeDescription = attributeDescription;
    }

    public ProductAttributeDataType getDataType() {
        return dataType;
    }

    public void setDataType(ProductAttributeDataType dataType) {
        this.dataType = dataType;
    }

    public String getUnitOfMeasure() {
        return unitOfMeasure;
    }

    public void setUnitOfMeasure(String unitOfMeasure) {
        this.unitOfMeasure = unitOfMeasure;
    }

    public boolean isFilterable() {
        return filterable;
    }

    public void setFilterable(boolean filterable) {
        this.filterable = filterable;
    }

    public boolean isRequired() {
        return required;
    }

    public void setRequired(boolean required) {
        this.required = required;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}
