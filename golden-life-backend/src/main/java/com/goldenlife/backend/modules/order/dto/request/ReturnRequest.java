package com.goldenlife.backend.modules.order.dto.request;

import com.goldenlife.backend.modules.order.enums.ReturnCategory;
import com.goldenlife.backend.modules.order.enums.ReturnMethod;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public record ReturnRequest(
        @NotBlank(message = "Return reason is required")
        @Size(max = 500, message = "Return reason cannot exceed 500 characters")
        String returnReason,

        @NotNull(message = "Return category is required")
        ReturnCategory returnCategory,

        ReturnMethod returnMethod,

        @Size(max = 1000, message = "Customer notes cannot exceed 1000 characters")
        String customerNotes,

        @NotEmpty(message = "At least one return item must be specified")
        @Valid
        List<ReturnItemQuantityRequest> items
) {
}
