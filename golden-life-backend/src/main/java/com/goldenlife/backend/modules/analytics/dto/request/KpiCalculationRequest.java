package com.goldenlife.backend.modules.analytics.dto.request;

import com.goldenlife.backend.modules.analytics.enums.AggregationPeriod;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record KpiCalculationRequest(
        @NotBlank(message = "KPI code is required")
        String kpiCode,

        @NotNull(message = "Measurement period is required")
        AggregationPeriod period,

        @NotNull(message = "Period start date is required")
        LocalDate startDate,

        @NotNull(message = "Period end date is required")
        LocalDate endDate
) {
}
