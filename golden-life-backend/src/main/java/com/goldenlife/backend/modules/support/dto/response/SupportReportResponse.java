package com.goldenlife.backend.modules.support.dto.response;

import java.util.Map;

public record SupportReportResponse(long totalTickets, Map<String, Long> byStatus, Map<String, Long> byCategory,
        Map<String, Long> byPriority, long openTickets, long overdueTickets, long resolvedTickets) {
}
