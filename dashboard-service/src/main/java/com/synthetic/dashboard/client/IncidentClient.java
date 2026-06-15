package com.synthetic.dashboard.client;

import com.synthetic.dashboard.dto.IncidentDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@FeignClient(name = "incident-service", url = "${app.services.incident-url}")
public interface IncidentClient {

    @GetMapping("/api/incidents/active")
    List<IncidentDto> getActiveIncidents();

    @GetMapping("/api/incidents/history")
    List<IncidentDto> getResolvedIncidents();
}
