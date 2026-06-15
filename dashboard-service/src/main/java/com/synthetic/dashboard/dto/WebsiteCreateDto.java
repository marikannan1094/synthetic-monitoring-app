package com.synthetic.dashboard.dto;

public record WebsiteCreateDto(
    String name,
    String url,
    Boolean enabled
) {
    public WebsiteCreateDto {
        if (enabled == null) {
            enabled = true;
        }
    }
}
