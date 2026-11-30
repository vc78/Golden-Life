package com.goldenlife.backend.modules.catalog.dto.response;

import com.goldenlife.backend.modules.catalog.enums.ProductAttributeDataType;
import java.math.BigDecimal;
import java.time.LocalDate;

public record ProductAttributeResponse(
        Long attributeValueId,
        Long attributeId,
        String attributeCode,
        String attributeName,
        ProductAttributeDataType dataType,
        String unitOfMeasure,
        Long variantId,
        String valueText,
        BigDecimal valueNumber,
        Boolean valueBoolean,
        LocalDate valueDate
) {
}
