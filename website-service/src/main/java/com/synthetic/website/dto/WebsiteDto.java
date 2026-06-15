package com.synthetic.website.dto;

import java.time.LocalDateTime;

public record WebsiteDto(
    Long id,
    String name,
    String url,
    boolean enabled,
    LocalDateTime createdAt,
    LocalDateTime updatedAt
) {}
