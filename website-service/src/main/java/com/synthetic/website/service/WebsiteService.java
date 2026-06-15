package com.synthetic.website.service;

import com.synthetic.website.dto.WebsiteCreateDto;
import com.synthetic.website.dto.WebsiteDto;
import com.synthetic.website.dto.WebsiteUpdateDto;
import com.synthetic.website.entity.Website;
import com.synthetic.website.exception.ResourceNotFoundException;
import com.synthetic.website.repository.WebsiteRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class WebsiteService {

    private static final Logger log = LoggerFactory.getLogger(WebsiteService.class);

    private final WebsiteRepository websiteRepository;

    public WebsiteService(WebsiteRepository websiteRepository) {
        this.websiteRepository = websiteRepository;
    }

    /**
     * Create a new website metadata entry.
     */
    @Transactional
    public WebsiteDto createWebsite(WebsiteCreateDto createDto) {
        log.info("Creating new website entry: {} - {}", createDto.name(), createDto.url());
        Website website = Website.builder()
                .name(createDto.name())
                .url(createDto.url())
                .enabled(createDto.enabled())
                .build();
        
        Website savedWebsite = websiteRepository.save(website);
        return mapToDto(savedWebsite);
    }

    /**
     * Update an existing website metadata entry.
     */
    @Transactional
    public WebsiteDto updateWebsite(Long id, WebsiteUpdateDto updateDto) {
        log.info("Updating website with ID {}: {} - {}", id, updateDto.name(), updateDto.url());
        Website website = websiteRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Website not found with ID: " + id));

        website.setName(updateDto.name());
        website.setUrl(updateDto.url());

        Website updatedWebsite = websiteRepository.save(website);
        return mapToDto(updatedWebsite);
    }

    /**
     * Delete a website metadata entry.
     */
    @Transactional
    public void deleteWebsite(Long id) {
        log.info("Deleting website with ID {}", id);
        if (!websiteRepository.existsById(id)) {
            throw new ResourceNotFoundException("Website not found with ID: " + id);
        }
        websiteRepository.deleteById(id);
    }

    /**
     * Enable or disable monitoring for a specific website.
     */
    @Transactional
    public WebsiteDto toggleMonitoring(Long id, boolean enabled) {
        log.info("Toggling monitoring status for website with ID {}: enabled={}", id, enabled);
        Website website = websiteRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Website not found with ID: " + id));

        website.setEnabled(enabled);
        Website updatedWebsite = websiteRepository.save(website);
        return mapToDto(updatedWebsite);
    }

    /**
     * Retrieve details of a website by its ID.
     */
    @Transactional(readOnly = true)
    public WebsiteDto getWebsiteDtoById(Long id) {
        Website website = websiteRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Website not found with ID: " + id));
        return mapToDto(website);
    }

    /**
     * Retrieve the raw entity of a website by its ID (for service use).
     */
    @Transactional(readOnly = true)
    public Website getWebsiteEntityById(Long id) {
        return websiteRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Website not found with ID: " + id));
    }

    /**
     * List all website metadata entries.
     */
    @Transactional(readOnly = true)
    public List<WebsiteDto> listWebsites() {
        return websiteRepository.findAll().stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    /**
     * Retrieve all enabled websites for scheduler checks.
     */
    @Transactional(readOnly = true)
    public List<WebsiteDto> getEnabledWebsites() {
        return websiteRepository.findByEnabledTrue().stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    /**
     * Map Website Entity to WebsiteDto Record.
     */
    public WebsiteDto mapToDto(Website website) {
        return new WebsiteDto(
                website.getId(),
                website.getName(),
                website.getUrl(),
                website.isEnabled(),
                website.getCreatedAt(),
                website.getUpdatedAt()
        );
    }
}
