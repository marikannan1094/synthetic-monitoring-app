package com.synthetic.notification.dto;

public record NotificationRequest(
    String incidentId,
    String websiteName,
    String eventType,
    String message
) {}
