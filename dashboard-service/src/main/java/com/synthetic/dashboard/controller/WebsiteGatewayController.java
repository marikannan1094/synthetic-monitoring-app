package com.synthetic.dashboard.controller;

import com.synthetic.dashboard.client.WebsiteClient;
import com.synthetic.dashboard.dto.WebsiteCreateDto;
import com.synthetic.dashboard.dto.WebsiteDto;
import com.synthetic.dashboard.dto.WebsiteUpdateDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/websites")
@Tag(name = "Website Gateway", description = "Proxy endpoints routing website configuration management through the gateway to the website-service")
public class WebsiteGatewayController {

    private static final Logger log = LoggerFactory.getLogger(WebsiteGatewayController.class);

    private final WebsiteClient websiteClient;

    public WebsiteGatewayController(WebsiteClient websiteClient) {
        this.websiteClient = websiteClient;
    }

    @PostMapping
    @Operation(summary = "Register a new website (Proxied)")
    public ResponseEntity<WebsiteDto> createWebsite(@RequestBody WebsiteCreateDto createDto) {
        log.info("Gateway: Routing request to register website: {}", createDto.name());
        WebsiteDto result = websiteClient.createWebsite(createDto);
        return new ResponseEntity<>(result, HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update website configurations (Proxied)")
    public ResponseEntity<WebsiteDto> updateWebsite(@PathVariable Long id, @RequestBody WebsiteUpdateDto updateDto) {
        log.info("Gateway: Routing request to update website ID: {}", id);
        WebsiteDto result = websiteClient.updateWebsite(id, updateDto);
        return ResponseEntity.ok(result);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Remove a website registration (Proxied)")
    public ResponseEntity<Void> deleteWebsite(@PathVariable Long id) {
        log.info("Gateway: Routing request to delete website ID: {}", id);
        websiteClient.deleteWebsite(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/enable")
    @Operation(summary = "Resume monitoring (Proxied)")
    public ResponseEntity<WebsiteDto> enableMonitoring(@PathVariable Long id) {
        log.info("Gateway: Routing request to enable checks for website ID: {}", id);
        WebsiteDto result = websiteClient.enableMonitoring(id);
        return ResponseEntity.ok(result);
    }

    @PatchMapping("/{id}/disable")
    @Operation(summary = "Pause monitoring (Proxied)")
    public ResponseEntity<WebsiteDto> disableMonitoring(@PathVariable Long id) {
        log.info("Gateway: Routing request to disable checks for website ID: {}", id);
        WebsiteDto result = websiteClient.disableMonitoring(id);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Fetch specific website details (Proxied)")
    public ResponseEntity<WebsiteDto> getWebsiteById(@PathVariable Long id) {
        log.info("Gateway: Routing request to fetch website metadata ID: {}", id);
        WebsiteDto result = websiteClient.getWebsiteById(id);
        return ResponseEntity.ok(result);
    }

    @GetMapping
    @Operation(summary = "List all registered websites (Proxied)")
    public ResponseEntity<List<WebsiteDto>> listWebsites() {
        log.info("Gateway: Routing request to list all registered websites");
        List<WebsiteDto> result = websiteClient.listWebsites();
        return ResponseEntity.ok(result);
    }
}
