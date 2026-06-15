package com.synthetic.monitoring.client;

import com.synthetic.monitoring.dto.MonitoringResultDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

@FeignClient(name = "incident-service", url = "${app.services.incident-url}")
public interface IncidentClient {

    @PostMapping("/api/incidents/evaluate")
    void evaluateResults(@RequestBody List<MonitoringResultDto> results);
}
