package com.synthetic.dashboard.controller;

import com.synthetic.dashboard.client.IncidentClient;
import com.synthetic.dashboard.client.MonitoringClient;
import com.synthetic.dashboard.client.WebsiteClient;
import com.synthetic.dashboard.dto.MonitoringResultDto;
import com.synthetic.dashboard.dto.WebsiteDto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;

import static org.hamcrest.Matchers.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class DashboardControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private WebsiteClient websiteClient;

    @MockBean
    private MonitoringClient monitoringClient;

    @MockBean
    private IncidentClient incidentClient;

    private WebsiteDto mockSite;

    @BeforeEach
    void setUp() {
        mockSite = new WebsiteDto(1L, "Google", "https://google.com", true, LocalDateTime.now(), LocalDateTime.now());
        
        when(websiteClient.listWebsites()).thenReturn(List.of(mockSite));
        when(websiteClient.getWebsiteById(1L)).thenReturn(mockSite);

        // Mock latest results
        MonitoringResultDto latestResult = new MonitoringResultDto(10L, 1L, LocalDateTime.now(), 150L, 200, true, null);
        when(monitoringClient.getLatestResult(1L)).thenReturn(latestResult);

        // Mock history pings
        when(monitoringClient.getHistory(eq(1L), anyString())).thenReturn(List.of(latestResult));

        // Mock stats: websiteId, totalChecks, successChecks, avgResponseTime
        Object[] statsRow = new Object[]{1L, 1L, 1.0, 150.0};
        when(monitoringClient.getStats(anyString())).thenReturn(List.<Object[]>of(statsRow));
    }

    @Test
    void getDashboardSummary_ShouldReturnMergedMetrics() throws Exception {
        mockMvc.perform(get("/api/dashboard/summary"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].websiteId", is(1)))
                .andExpect(jsonPath("$[0].name", is("Google")))
                .andExpect(jsonPath("$[0].lastCheckSuccess", is(true)))
                .andExpect(jsonPath("$[0].availabilityPercentage", closeTo(100.0, 0.01)))
                .andExpect(jsonPath("$[0].averageResponseTimeMs", closeTo(150.0, 0.01)));
    }

    @Test
    void getWebsiteDetails_ShouldReturnAnalyticMetrics() throws Exception {
        mockMvc.perform(get("/api/dashboard/websites/1/details"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.website.id", is(1)))
                .andExpect(jsonPath("$.latestResult.id", is(10)))
                .andExpect(jsonPath("$.availabilityPercentage", closeTo(100.0, 0.01)))
                .andExpect(jsonPath("$.recentHistory", hasSize(1)));
    }
}
