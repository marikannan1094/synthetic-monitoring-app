package com.synthetic.incident.service;

import com.synthetic.incident.client.NotificationClient;
import com.synthetic.incident.client.WebsiteClient;
import com.synthetic.incident.dto.MonitoringResultDto;
import com.synthetic.incident.dto.NotificationRequest;
import com.synthetic.incident.dto.WebsiteDto;
import com.synthetic.incident.entity.Incident;
import com.synthetic.incident.repository.IncidentRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class IncidentService {

    private static final Logger log = LoggerFactory.getLogger(IncidentService.class);

    private final IncidentRepository repository;
    private final WebsiteClient websiteClient;
    private final NotificationClient notificationClient;

    public IncidentService(IncidentRepository repository,
                           WebsiteClient websiteClient,
                           NotificationClient notificationClient) {
        this.repository = repository;
        this.websiteClient = websiteClient;
        this.notificationClient = notificationClient;
    }

    @Transactional
    public void evaluateResults(List<MonitoringResultDto> results) {
        for (MonitoringResultDto result : results) {
            Optional<Incident> activeIncidentOpt = repository.findFirstByWebsiteIdAndEndTimeIsNull(result.websiteId());

            if (!result.success()) {
                // Outage detected
                if (activeIncidentOpt.isEmpty()) {
                    log.warn("New outage detected for website ID: {}", result.websiteId());
                    
                    // Fetch website name and url
                    String siteName = "Unknown (" + result.websiteId() + ")";
                    String siteUrl = "Unknown";
                    try {
                        WebsiteDto website = websiteClient.getWebsiteById(result.websiteId());
                        siteName = website.name();
                        siteUrl = website.url();
                    } catch (Exception e) {
                        log.error("Failed to query website details for incident: {}", e.getMessage());
                    }

                    Incident incident = Incident.builder()
                            .id(UUID.randomUUID().toString())
                            .websiteId(result.websiteId())
                            .websiteName(siteName)
                            .websiteUrl(siteUrl)
                            .startTime(result.timestamp())
                            .errorMessage(result.errorMessage())
                            .build();

                    repository.save(incident);

                    // Send alert
                    String message = String.format("ALERT: Website '%s' is DOWN. Error: %s", siteName, result.errorMessage());
                    sendAlert(incident.getId(), siteName, "OUTAGE", message);
                }
            } else {
                // Recovery detected
                if (activeIncidentOpt.isPresent()) {
                    Incident incident = activeIncidentOpt.get();
                    log.info("Recovery detected for website: {}", incident.getWebsiteName());

                    incident.setEndTime(result.timestamp());
                    long durationMs = Duration.between(incident.getStartTime(), result.timestamp()).toMillis();
                    incident.setDurationMs(durationMs);

                    repository.save(incident);

                    // Send recovery
                    String message = String.format("RESOLVED: Website '%s' is back ONLINE. Outage duration: %d seconds.",
                            incident.getWebsiteName(), durationMs / 1000);
                    sendAlert(incident.getId(), incident.getWebsiteName(), "RECOVERY", message);
                }
            }
        }
    }

    private void sendAlert(String incidentId, String siteName, String eventType, String message) {
        try {
            log.info("Sending alert to notification-service: eventType={}, site={}", eventType, siteName);
            notificationClient.sendNotification(new NotificationRequest(incidentId, siteName, eventType, message));
        } catch (Exception e) {
            log.error("Failed to dispatch alert notification: {}", e.getMessage());
        }
    }
}
