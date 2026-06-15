package com.synthetic.dashboard.dto;

import java.util.List;

public record WebsiteDetailsDto(
    WebsiteDto website,
    MonitoringResultDto latestResult,
    Double availabilityPercentage,
    Double averageResponseTimeMs,
    List<MonitoringResultDto> recentHistory
) {}
