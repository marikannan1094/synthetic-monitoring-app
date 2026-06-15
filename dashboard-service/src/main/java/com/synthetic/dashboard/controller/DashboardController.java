package com.synthetic.dashboard.controller;

import com.synthetic.dashboard.dto.DashboardSummaryDto;
import com.synthetic.dashboard.dto.MonitoringResultDto;
import com.synthetic.dashboard.dto.WebsiteDetailsDto;
import com.synthetic.dashboard.service.DashboardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/dashboard")
@Tag(name = "SRE Dashboard APIs", description = "Aggregated statistics, health status overview, and time-series historical data")
public class DashboardController {

    private static final Logger log = LoggerFactory.getLogger(DashboardController.class);

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping({"/summary", "/stats"})
    @Operation(summary = "Get platform-wide health summary", description = "Aggregated details for all configured websites including 24h availability rates and average latencies.")
    public ResponseEntity<List<DashboardSummaryDto>> getDashboardSummary() {
        log.info("REST request to fetch SRE platform summary stats.");
        List<DashboardSummaryDto> result = dashboardService.getDashboardSummary();
        return ResponseEntity.ok(result);
    }

    @GetMapping("/websites/{id}/details")
    @Operation(summary = "Get detailed website analytics", description = "Returns core configuration details, latest check results, availability rates, response latency KPIs, and time-series log history.")
    public ResponseEntity<WebsiteDetailsDto> getWebsiteDetails(@PathVariable Long id) {
        log.info("REST request to fetch detailed metrics for website ID: {}", id);
        WebsiteDetailsDto result = dashboardService.getWebsiteDetails(id);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/websites/{id}/history")
    @Operation(summary = "Get raw check history logs", description = "Fetches a chronologically sorted time-series list of all health checks run for the site during the last 24 hours.")
    public ResponseEntity<List<MonitoringResultDto>> getWebsiteHistory(@PathVariable Long id) {
        log.info("REST request to fetch chronological check history logs for website ID: {}", id);
        WebsiteDetailsDto details = dashboardService.getWebsiteDetails(id);
        return ResponseEntity.ok(details.recentHistory());
    }
}
