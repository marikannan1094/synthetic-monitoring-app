package com.synthetic.dashboard.client;

import com.synthetic.dashboard.dto.MonitoringResultDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDateTime;
import java.util.List;

@FeignClient(name = "monitoring-service", url = "${app.services.monitoring-url}")
public interface MonitoringClient {

    @GetMapping("/api/monitoring/websites/{websiteId}/latest")
    MonitoringResultDto getLatestResult(@PathVariable("websiteId") Long websiteId);

    @GetMapping("/api/monitoring/websites/{websiteId}/history")
    List<MonitoringResultDto> getHistory(
            @PathVariable("websiteId") Long websiteId,
            @RequestParam(name = "since", required = false) String since);

    @GetMapping("/api/monitoring/stats")
    List<Object[]> getStats(@RequestParam(name = "since") String since);
}
