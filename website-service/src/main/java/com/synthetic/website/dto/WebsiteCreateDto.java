package com.synthetic.website.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.hibernate.validator.constraints.URL;

public record WebsiteCreateDto(
    @NotBlank(message = "Website name is required")
    @Size(max = 255, message = "Website name must not exceed 255 characters")
    String name,

    @NotBlank(message = "URL is required")
    @URL(message = "Must be a valid URL")
    @Size(max = 2000, message = "URL must not exceed 2000 characters")
    String url,

    Boolean enabled
) {
    public WebsiteCreateDto {
        if (enabled == null) {
            enabled = true;
        }
    }
}
