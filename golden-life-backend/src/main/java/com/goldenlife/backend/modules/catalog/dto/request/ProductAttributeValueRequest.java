package com.goldenlife.backend.modules.catalog.dto.request;

import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;

public record ProductAttributeValueRequest(

        @NotNull(message = "Attribute ID is required")
        Long attributeId,

        Long variantId,

        String valueText,

        BigDecimal valueNumber,

        Boolean valueBoolean,

        LocalDate valueDate
) {
}
