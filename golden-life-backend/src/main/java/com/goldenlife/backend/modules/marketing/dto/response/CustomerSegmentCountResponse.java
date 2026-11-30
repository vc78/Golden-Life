package com.goldenlife.backend.modules.marketing.dto.response;

public record CustomerSegmentCountResponse(
        long allCustomers,
        long newCustomers,
        long repeatCustomers,
        long highValueCustomers,
        long inactiveCustomers,
        long activeMembers
) {}
