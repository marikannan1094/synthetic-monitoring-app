package com.synthetic.monitoring.controller;

import com.synthetic.monitoring.client.IncidentClient;
import com.synthetic.monitoring.client.WebsiteClient;
import com.synthetic.monitoring.entity.MonitoringResult;
import com.synthetic.monitoring.repository.MonitoringResultRepository;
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
class MonitoringControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private MonitoringResultRepository repository;

    @MockBean
    private WebsiteClient websiteClient;

    @MockBean
    private IncidentClient incidentClient;

    @BeforeEach
    void setUp() {
        repository.deleteAll();

        // Save some test check results
        repository.save(MonitoringResult.builder()
                .websiteId(1L)
                .timestamp(LocalDateTime.now().minusMinutes(30))
                .responseTimeMs(120L)
                .statusCode(200)
                .success(true)
                .build());

        repository.save(MonitoringResult.builder()
                .websiteId(1L)
                .timestamp(LocalDateTime.now().minusMinutes(10))
                .responseTimeMs(95L)
                .statusCode(200)
                .success(true)
                .build());
    }

    @Test
    void getLatestResult_ShouldReturnRecentCheck() throws Exception {
        mockMvc.perform(get("/api/monitoring/websites/1/latest"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.websiteId", is(1)))
                .andExpect(jsonPath("$.responseTimeMs", is(95)))
                .andExpect(jsonPath("$.success", is(true)));
    }

    @Test
    void getHistory_ShouldReturnTimeline() throws Exception {
        mockMvc.perform(get("/api/monitoring/websites/1/history"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].responseTimeMs", is(120)))
                .andExpect(jsonPath("$[1].responseTimeMs", is(95)));
    }

    @Test
    void getStats_ShouldReturnAggregates() throws Exception {
        LocalDateTime since = LocalDateTime.now().minusHours(1);
        mockMvc.perform(get("/api/monitoring/stats?since=" + since))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0][0]", is(1))) // websiteId
                .andExpect(jsonPath("$[0][1]", is(2))) // totalCount
                .andExpect(jsonPath("$[0][2]", closeTo(2.0, 0.01))) // successCount
                .andExpect(jsonPath("$[0][3]", closeTo(107.5, 0.01))); // avgResponseTime
    }
}
