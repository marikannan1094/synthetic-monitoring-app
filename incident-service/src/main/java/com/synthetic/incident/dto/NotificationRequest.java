package com.synthetic.incident.dto;

public record NotificationRequest(
    String incidentId,
    String websiteName,
    String eventType,
    String message
) {}
