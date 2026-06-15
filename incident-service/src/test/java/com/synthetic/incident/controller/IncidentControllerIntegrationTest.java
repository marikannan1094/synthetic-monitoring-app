package com.synthetic.incident.controller;

import com.synthetic.incident.client.NotificationClient;
import com.synthetic.incident.client.WebsiteClient;
import com.synthetic.incident.entity.Incident;
import com.synthetic.incident.repository.IncidentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class IncidentControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private IncidentRepository repository;

    @MockBean
    private WebsiteClient websiteClient;

    @MockBean
    private NotificationClient notificationClient;

    @BeforeEach
    void setUp() {
        repository.deleteAll();

        // Save active incident
        repository.save(Incident.builder()
                .id("outage-1")
                .websiteId(1L)
                .websiteName("GitHub")
                .websiteUrl("https://github.com")
                .startTime(LocalDateTime.now().minusHours(2))
                .errorMessage("Connection refused")
                .build());

        // Save resolved incident
        repository.save(Incident.builder()
                .id("outage-2")
                .websiteId(1L)
                .websiteName("GitHub")
                .websiteUrl("https://github.com")
                .startTime(LocalDateTime.now().minusHours(5))
                .endTime(LocalDateTime.now().minusHours(4))
                .durationMs(3600000L)
                .errorMessage("Internal server error")
                .build());
    }

    @Test
    void getActiveIncidents_ShouldReturnUnresolved() throws Exception {
        mockMvc.perform(get("/api/incidents/active"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id", is("outage-1")))
                .andExpect(jsonPath("$[0].endTime", nullValue()));
    }

    @Test
    void getResolvedIncidents_ShouldReturnHistory() throws Exception {
        mockMvc.perform(get("/api/incidents/history"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id", is("outage-2")))
                .andExpect(jsonPath("$[0].endTime", notNullValue()));
    }
}
