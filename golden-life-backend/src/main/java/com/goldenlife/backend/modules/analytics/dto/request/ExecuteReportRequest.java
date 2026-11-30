package com.goldenlife.backend.modules.analytics.dto.request;

import com.goldenlife.backend.modules.analytics.enums.ReportOutputFormat;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record ExecuteReportRequest(
        @NotNull(message = "Output format is required")
        ReportOutputFormat outputFormat,

        LocalDate fromDate,
        LocalDate toDate,
        String filterParametersJson
) {
}
