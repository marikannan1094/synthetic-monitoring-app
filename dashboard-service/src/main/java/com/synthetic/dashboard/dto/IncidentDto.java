package com.synthetic.dashboard.dto;

import java.time.LocalDateTime;

public record IncidentDto(
    String id,
    Long websiteId,
    String websiteName,
    String websiteUrl,
    LocalDateTime startTime,
    LocalDateTime endTime,
    Long durationMs,
    String errorMessage
) {}
