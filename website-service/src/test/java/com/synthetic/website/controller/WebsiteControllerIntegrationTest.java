package com.synthetic.website.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.synthetic.website.dto.WebsiteCreateDto;
import com.synthetic.website.dto.WebsiteUpdateDto;
import com.synthetic.website.entity.Website;
import com.synthetic.website.repository.WebsiteRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class WebsiteControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private WebsiteRepository websiteRepository;

    @Autowired
    private ObjectMapper objectMapper;

    private Website existingWebsite;

    @BeforeEach
    void setUp() {
        websiteRepository.deleteAll();
        
        Website site = Website.builder()
                .name("GitHub")
                .url("https://github.com")
                .enabled(true)
                .build();
        existingWebsite = websiteRepository.save(site);
    }

    @Test
    void createWebsite_WithValidData_ShouldReturnCreated() throws Exception {
        WebsiteCreateDto createDto = new WebsiteCreateDto("Mozilla", "https://mozilla.org", true);

        mockMvc.perform(post("/api/websites")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createDto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id", notNullValue()))
                .andExpect(jsonPath("$.name", is("Mozilla")))
                .andExpect(jsonPath("$.url", is("https://mozilla.org")))
                .andExpect(jsonPath("$.enabled", is(true)));
    }

    @Test
    void createWebsite_WithInvalidData_ShouldReturnBadRequest() throws Exception {
        WebsiteCreateDto createDto = new WebsiteCreateDto("Bad Web", "not-a-valid-url", true);

        mockMvc.perform(post("/api/websites")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createDto)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error", is("Bad Request")))
                .andExpect(jsonPath("$.validationErrors.url", notNullValue()));
    }

    @Test
    void updateWebsite_WithValidData_ShouldReturnOk() throws Exception {
        WebsiteUpdateDto updateDto = new WebsiteUpdateDto("GitHub Main", "https://github.com/main");

        mockMvc.perform(put("/api/websites/" + existingWebsite.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name", is("GitHub Main")))
                .andExpect(jsonPath("$.url", is("https://github.com/main")));
    }

    @Test
    void toggleMonitoring_ShouldUpdateStatus() throws Exception {
        mockMvc.perform(patch("/api/websites/" + existingWebsite.getId() + "/disable"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.enabled", is(false)));

        mockMvc.perform(patch("/api/websites/" + existingWebsite.getId() + "/enable"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.enabled", is(true)));
    }

    @Test
    void getWebsiteById_WhenNotFound_ShouldReturn404() throws Exception {
        mockMvc.perform(get("/api/websites/99999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status", is(404)))
                .andExpect(jsonPath("$.message", containsString("Website not found")));
    }

    @Test
    void deleteWebsite_ShouldRemoveFromDb() throws Exception {
        mockMvc.perform(delete("/api/websites/" + existingWebsite.getId()))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/websites/" + existingWebsite.getId()))
                .andExpect(status().isNotFound());
    }

    @Test
    void getEnabledWebsites_ShouldReturnList() throws Exception {
        mockMvc.perform(get("/api/websites/enabled"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].name", is("GitHub")))
                .andExpect(jsonPath("$[0].enabled", is(true)));
    }
}
