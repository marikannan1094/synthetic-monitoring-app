package com.synthetic.dashboard.client;

import com.synthetic.dashboard.dto.WebsiteCreateDto;
import com.synthetic.dashboard.dto.WebsiteDto;
import com.synthetic.dashboard.dto.WebsiteUpdateDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

@FeignClient(name = "website-service", url = "${app.services.website-url}")
public interface WebsiteClient {

    @GetMapping("/api/websites")
    List<WebsiteDto> listWebsites();

    @GetMapping("/api/websites/{id}")
    WebsiteDto getWebsiteById(@PathVariable("id") Long id);

    @PostMapping("/api/websites")
    WebsiteDto createWebsite(@RequestBody WebsiteCreateDto createDto);

    @PutMapping("/api/websites/{id}")
    WebsiteDto updateWebsite(@PathVariable("id") Long id, @RequestBody WebsiteUpdateDto updateDto);

    @DeleteMapping("/api/websites/{id}")
    void deleteWebsite(@PathVariable("id") Long id);

    @PatchMapping("/api/websites/{id}/enable")
    WebsiteDto enableMonitoring(@PathVariable("id") Long id);

    @PatchMapping("/api/websites/{id}/disable")
    WebsiteDto disableMonitoring(@PathVariable("id") Long id);
}
