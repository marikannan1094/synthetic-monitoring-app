package com.synthetic.incident.controller;

import com.synthetic.incident.dto.MonitoringResultDto;
import com.synthetic.incident.entity.Incident;
import com.synthetic.incident.repository.IncidentRepository;
import com.synthetic.incident.service.IncidentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/incidents")
@Tag(name = "Incident Management", description = "Endpoints for analyzing outages, listing active issues, and reviewing history.")
public class IncidentController {

    private static final Logger log = LoggerFactory.getLogger(IncidentController.class);

    private final IncidentService service;
    private final IncidentRepository repository;

    public IncidentController(IncidentService service, IncidentRepository repository) {
        this.service = service;
        this.repository = repository;
    }

    @PostMapping("/evaluate")
    @Operation(summary = "Evaluate a batch of health check pings to discover outages or recoveries")
    public ResponseEntity<Void> evaluateResults(@RequestBody List<MonitoringResultDto> results) {
        log.debug("REST request to evaluate {} health check runs", results.size());
        service.evaluateResults(results);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/active")
    @Operation(summary = "Get list of all ongoing outages")
    public ResponseEntity<List<Incident>> getActiveIncidents() {
        log.debug("REST request for active incidents list");
        return ResponseEntity.ok(repository.findByEndTimeIsNull());
    }

    @GetMapping("/history")
    @Operation(summary = "Get list of all historic resolved outages")
    public ResponseEntity<List<Incident>> getResolvedIncidents() {
        log.debug("REST request for resolved incident history log");
        return ResponseEntity.ok(repository.findByEndTimeIsNotNullOrderByStartTimeDesc());
    }
}
