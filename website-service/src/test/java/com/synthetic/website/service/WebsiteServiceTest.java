package com.synthetic.website.service;

import com.synthetic.website.dto.WebsiteCreateDto;
import com.synthetic.website.dto.WebsiteDto;
import com.synthetic.website.dto.WebsiteUpdateDto;
import com.synthetic.website.entity.Website;
import com.synthetic.website.exception.ResourceNotFoundException;
import com.synthetic.website.repository.WebsiteRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class WebsiteServiceTest {

    @Mock
    private WebsiteRepository websiteRepository;

    @InjectMocks
    private WebsiteService websiteService;

    private Website googleWebsite;

    @BeforeEach
    void setUp() {
        googleWebsite = Website.builder()
                .id(1L)
                .name("Google")
                .url("https://google.com")
                .enabled(true)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
    }

    @Test
    void createWebsite_ShouldReturnSavedWebsiteDto() {
        WebsiteCreateDto createDto = new WebsiteCreateDto("Google", "https://google.com", true);
        
        when(websiteRepository.save(any(Website.class))).thenReturn(googleWebsite);

        WebsiteDto result = websiteService.createWebsite(createDto);

        assertNotNull(result);
        assertEquals(1L, result.id());
        assertEquals("Google", result.name());
        assertEquals("https://google.com", result.url());
        assertTrue(result.enabled());
        verify(websiteRepository, times(1)).save(any(Website.class));
    }

    @Test
    void updateWebsite_WhenExists_ShouldReturnUpdatedWebsiteDto() {
        WebsiteUpdateDto updateDto = new WebsiteUpdateDto("Google US", "https://google.com/us");
        
        when(websiteRepository.findById(1L)).thenReturn(Optional.of(googleWebsite));
        
        Website updatedMock = Website.builder()
                .id(1L)
                .name("Google US")
                .url("https://google.com/us")
                .enabled(true)
                .build();
        when(websiteRepository.save(any(Website.class))).thenReturn(updatedMock);

        WebsiteDto result = websiteService.updateWebsite(1L, updateDto);

        assertNotNull(result);
        assertEquals("Google US", result.name());
        assertEquals("https://google.com/us", result.url());
        verify(websiteRepository, times(1)).findById(1L);
        verify(websiteRepository, times(1)).save(any(Website.class));
    }

    @Test
    void updateWebsite_WhenNotExists_ShouldThrowResourceNotFound() {
        WebsiteUpdateDto updateDto = new WebsiteUpdateDto("Google US", "https://google.com/us");
        when(websiteRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> websiteService.updateWebsite(99L, updateDto));
        verify(websiteRepository, never()).save(any(Website.class));
    }

    @Test
    void deleteWebsite_WhenExists_ShouldCallDelete() {
        when(websiteRepository.existsById(1L)).thenReturn(true);

        assertDoesNotThrow(() -> websiteService.deleteWebsite(1L));
        verify(websiteRepository, times(1)).deleteById(1L);
    }

    @Test
    void deleteWebsite_WhenNotExists_ShouldThrowResourceNotFound() {
        when(websiteRepository.existsById(99L)).thenReturn(false);

        assertThrows(ResourceNotFoundException.class, () -> websiteService.deleteWebsite(99L));
        verify(websiteRepository, never()).deleteById(anyLong());
    }

    @Test
    void toggleMonitoring_ShouldFlipEnabledFlag() {
        when(websiteRepository.findById(1L)).thenReturn(Optional.of(googleWebsite));
        
        googleWebsite.setEnabled(false);
        when(websiteRepository.save(any(Website.class))).thenReturn(googleWebsite);

        WebsiteDto result = websiteService.toggleMonitoring(1L, false);

        assertNotNull(result);
        assertFalse(result.enabled());
        verify(websiteRepository, times(1)).save(googleWebsite);
    }

    @Test
    void listWebsites_ShouldReturnAllEntries() {
        when(websiteRepository.findAll()).thenReturn(List.of(googleWebsite));

        List<WebsiteDto> list = websiteService.listWebsites();

        assertEquals(1, list.size());
        assertEquals("Google", list.get(0).name());
    }

    @Test
    void getEnabledWebsites_ShouldReturnOnlyEnabled() {
        when(websiteRepository.findByEnabledTrue()).thenReturn(List.of(googleWebsite));

        List<WebsiteDto> list = websiteService.getEnabledWebsites();

        assertEquals(1, list.size());
        assertTrue(list.get(0).enabled());
    }
}
