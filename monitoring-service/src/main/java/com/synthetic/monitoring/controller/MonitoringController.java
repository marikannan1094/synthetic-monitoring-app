package com.synthetic.monitoring.controller;

import com.synthetic.monitoring.entity.MonitoringResult;
import com.synthetic.monitoring.repository.MonitoringResultRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/monitoring")
@Tag(name = "Monitoring Metrics", description = "Endpoints for retrieving raw check runs, historical stats, and latencies.")
public class MonitoringController {

    private static final Logger log = LoggerFactory.getLogger(MonitoringController.class);

    private final MonitoringResultRepository repository;

    public MonitoringController(MonitoringResultRepository repository) {
        this.repository = repository;
    }

    @GetMapping("/websites/{websiteId}/latest")
    @Operation(summary = "Get latest check result for a website")
    public ResponseEntity<MonitoringResult> getLatestResult(@PathVariable Long websiteId) {
        log.debug("API request for latest run website ID: {}", websiteId);
        return repository.findFirstByWebsiteIdOrderByTimestampDesc(websiteId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/websites/{websiteId}/history")
    @Operation(summary = "Get last 24 hours history of checks for a website")
    public ResponseEntity<List<MonitoringResult>> getHistory(
            @PathVariable Long websiteId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime since) {
        
        LocalDateTime timeLimit = (since != null) ? since : LocalDateTime.now().minusHours(24);
        log.debug("API request for check history since {} website ID: {}", timeLimit, websiteId);
        return ResponseEntity.ok(repository.findByWebsiteIdAndTimestampAfterOrderByTimestampAsc(websiteId, timeLimit));
    }

    @GetMapping("/stats")
    @Operation(summary = "Get metrics stats aggregated for all websites since a timestamp")
    public ResponseEntity<List<Object[]>> getStats(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime since) {
        
        log.debug("API request for metrics statistics since {}", since);
        return ResponseEntity.ok(repository.findStatsForAllWebsites(since));
    }
}
