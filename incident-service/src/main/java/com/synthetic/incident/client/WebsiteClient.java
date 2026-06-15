package com.synthetic.incident.client;

import com.synthetic.incident.dto.WebsiteDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "website-service", url = "${app.services.website-url}")
public interface WebsiteClient {

    @GetMapping("/api/websites/{id}")
    WebsiteDto getWebsiteById(@PathVariable("id") Long id);
}
