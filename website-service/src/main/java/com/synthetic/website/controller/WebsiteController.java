package com.synthetic.website.controller;

import com.synthetic.website.dto.WebsiteCreateDto;
import com.synthetic.website.dto.WebsiteDto;
import com.synthetic.website.dto.WebsiteUpdateDto;
import com.synthetic.website.service.WebsiteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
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
@Tag(name = "Website Management", description = "Endpoints for configuring and managing websites under monitoring")
public class WebsiteController {

    private static final Logger log = LoggerFactory.getLogger(WebsiteController.class);

    private final WebsiteService websiteService;

    public WebsiteController(WebsiteService websiteService) {
        this.websiteService = websiteService;
    }

    @PostMapping
    @Operation(summary = "Register a new website", description = "Adds a website metadata entry and defaults monitoring config to enabled.")
    public ResponseEntity<WebsiteDto> createWebsite(@Valid @RequestBody WebsiteCreateDto createDto) {
        log.info("REST request to register website: {}", createDto.name());
        WebsiteDto result = websiteService.createWebsite(createDto);
        return new ResponseEntity<>(result, HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update website configurations", description = "Updates details like website name and URL check parameters.")
    public ResponseEntity<WebsiteDto> updateWebsite(@PathVariable Long id, @Valid @RequestBody WebsiteUpdateDto updateDto) {
        log.info("REST request to update website configuration ID: {}", id);
        WebsiteDto result = websiteService.updateWebsite(id, updateDto);
        return ResponseEntity.ok(result);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Remove a website registration", description = "Deletes the website config.")
    public ResponseEntity<Void> deleteWebsite(@PathVariable Long id) {
        log.info("REST request to delete website ID: {}", id);
        websiteService.deleteWebsite(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/enable")
    @Operation(summary = "Resume monitoring", description = "Resumes automated synthetic health checks for this website.")
    public ResponseEntity<WebsiteDto> enableMonitoring(@PathVariable Long id) {
        log.info("REST request to enable checks for website ID: {}", id);
        WebsiteDto result = websiteService.toggleMonitoring(id, true);
        return ResponseEntity.ok(result);
    }

    @PatchMapping("/{id}/disable")
    @Operation(summary = "Pause monitoring", description = "Stops automatic health checks.")
    public ResponseEntity<WebsiteDto> disableMonitoring(@PathVariable Long id) {
        log.info("REST request to disable checks for website ID: {}", id);
        WebsiteDto result = websiteService.toggleMonitoring(id, false);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Fetch specific website details", description = "Retrieve configured metadata for a single website ID.")
    public ResponseEntity<WebsiteDto> getWebsiteById(@PathVariable Long id) {
        log.info("REST request to fetch website metadata ID: {}", id);
        WebsiteDto result = websiteService.getWebsiteDtoById(id);
        return ResponseEntity.ok(result);
    }

    @GetMapping
    @Operation(summary = "List all registered websites", description = "Retrieves a flat list of all configured websites and their current active statuses.")
    public ResponseEntity<List<WebsiteDto>> listWebsites() {
        log.info("REST request to list all registered websites");
        List<WebsiteDto> result = websiteService.listWebsites();
        return ResponseEntity.ok(result);
    }

    @GetMapping("/enabled")
    @Operation(summary = "List enabled websites for checking", description = "Retrieves only websites whose monitoring checks are active.")
    public ResponseEntity<List<WebsiteDto>> getEnabledWebsites() {
        log.info("REST request to list enabled websites");
        List<WebsiteDto> result = websiteService.getEnabledWebsites();
        return ResponseEntity.ok(result);
    }
}
