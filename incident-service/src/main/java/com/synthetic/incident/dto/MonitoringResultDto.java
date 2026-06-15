package com.synthetic.incident.dto;

import java.time.LocalDateTime;

public record MonitoringResultDto(
    Long id,
    Long websiteId,
    LocalDateTime timestamp,
    Long responseTimeMs,
    Integer statusCode,
    boolean success,
    String errorMessage
) {}
