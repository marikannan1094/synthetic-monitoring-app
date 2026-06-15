package com.synthetic.dashboard.dto;

import java.time.LocalDateTime;

public record DashboardSummaryDto(
    Long websiteId,
    String name,
    String url,
    boolean enabled,
    Boolean lastCheckSuccess,
    Integer lastCheckStatusCode,
    LocalDateTime lastCheckTimestamp,
    Double availabilityPercentage,
    Double averageResponseTimeMs
) {}
