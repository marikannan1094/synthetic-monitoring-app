package com.synthetic.monitoring.client;

import com.synthetic.monitoring.dto.WebsiteDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@FeignClient(name = "website-service", url = "${app.services.website-url}")
public interface WebsiteClient {

    @GetMapping("/api/websites/enabled")
    List<WebsiteDto> getEnabledWebsites();
}
