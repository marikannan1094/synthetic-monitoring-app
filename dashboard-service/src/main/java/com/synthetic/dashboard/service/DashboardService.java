package com.synthetic.dashboard.service;

import com.synthetic.dashboard.client.IncidentClient;
import com.synthetic.dashboard.client.MonitoringClient;
import com.synthetic.dashboard.client.WebsiteClient;
import com.synthetic.dashboard.dto.DashboardSummaryDto;
import com.synthetic.dashboard.dto.MonitoringResultDto;
import com.synthetic.dashboard.dto.WebsiteDetailsDto;
import com.synthetic.dashboard.dto.WebsiteDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class DashboardService {

    private static final Logger log = LoggerFactory.getLogger(DashboardService.class);

    private final WebsiteClient websiteClient;
    private final MonitoringClient monitoringClient;
    private final IncidentClient incidentClient;

    public DashboardService(WebsiteClient websiteClient,
                            MonitoringClient monitoringClient,
                            IncidentClient incidentClient) {
        this.websiteClient = websiteClient;
        this.monitoringClient = monitoringClient;
        this.incidentClient = incidentClient;
    }

    public List<DashboardSummaryDto> getDashboardSummary() {
        log.debug("Aggregating SRE dashboard summary statistics...");
        
        List<WebsiteDto> websites = websiteClient.listWebsites();
        String sinceStr = LocalDateTime.now().minusHours(24).format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);

        // Fetch stats in bulk
        List<Object[]> statsList;
        try {
            statsList = monitoringClient.getStats(sinceStr);
        } catch (Exception e) {
            log.error("Failed to query aggregates from monitoring-service: {}", e.getMessage());
            statsList = List.of();
        }

        Map<Long, Object[]> statsMap = statsList.stream()
                .collect(Collectors.toMap(row -> Long.valueOf(row[0].toString()), row -> row, (a, b) -> a));

        return websites.stream()
                .map(website -> {
                    Long id = website.id();
                    MonitoringResultDto latest = null;
                    try {
                        latest = monitoringClient.getLatestResult(id);
                    } catch (Exception e) {
                        log.debug("No check runs found for website ID {}: {}", id, e.getMessage());
                    }

                    Object[] stats = statsMap.get(id);
                    Double availability = null;
                    Double avgResponseTime = null;

                    if (stats != null) {
                        long totalChecks = Long.parseLong(stats[1].toString());
                        double successChecks = Double.parseDouble(stats[2].toString());
                        avgResponseTime = Double.parseDouble(stats[3].toString());

                        availability = totalChecks > 0 ? (successChecks * 100.0 / totalChecks) : 100.0;
                    }

                    return new DashboardSummaryDto(
                            website.id(),
                            website.name(),
                            website.url(),
                            website.enabled(),
                            latest != null ? latest.success() : null,
                            latest != null ? latest.statusCode() : null,
                            latest != null ? latest.timestamp() : null,
                            availability,
                            avgResponseTime
                    );
                })
                .collect(Collectors.toList());
    }

    public WebsiteDetailsDto getWebsiteDetails(Long websiteId) {
        log.debug("Aggregating website details for website ID: {}", websiteId);

        WebsiteDto websiteDto = websiteClient.getWebsiteById(websiteId);
        String sinceStr = LocalDateTime.now().minusHours(24).format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);

        List<MonitoringResultDto> history;
        try {
            history = monitoringClient.getHistory(websiteId, sinceStr);
        } catch (Exception e) {
            log.error("Failed to query history log for website ID {}: {}", websiteId, e.getMessage());
            history = List.of();
        }

        MonitoringResultDto latest = null;
        try {
            latest = monitoringClient.getLatestResult(websiteId);
        } catch (Exception e) {
            log.debug("No latest run check exists for website ID {}", websiteId);
        }

        double availability = 0.0;
        double avgResponseTime = 0.0;

        if (!history.isEmpty()) {
            long total = history.size();
            long success = history.stream().filter(MonitoringResultDto::success).count();
            availability = (success * 100.0) / total;
            avgResponseTime = history.stream()
                    .mapToLong(MonitoringResultDto::responseTimeMs)
                    .average()
                    .orElse(0.0);
        } else {
            availability = 100.0;
            avgResponseTime = 0.0;
        }

        return new WebsiteDetailsDto(
                websiteDto,
                latest,
                availability,
                avgResponseTime,
                history
        );
    }
}
