package com.synthetic.notification.controller;

import com.synthetic.notification.dto.NotificationRequest;
import com.synthetic.notification.entity.NotificationLog;
import com.synthetic.notification.repository.NotificationLogRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/notifications")
@Tag(name = "Notification Dispatcher", description = "Endpoints for simulating alerts and logging email/slack notification audit trails.")
public class NotificationController {

    private static final Logger log = LoggerFactory.getLogger(NotificationController.class);

    private final NotificationLogRepository repository;

    public NotificationController(NotificationLogRepository repository) {
        this.repository = repository;
    }

    @PostMapping
    @Operation(summary = "Dispatch and log alert simulation notifications")
    public ResponseEntity<Void> sendNotification(@RequestBody NotificationRequest request) {
        log.info("Processing notification request: eventType={}, website={}", request.eventType(), request.websiteName());
        
        // Log Simulated Email Alert
        log.info("[SIMULATION EMAIL] Sending notification to SRE On-Call (sre-alerts@example.com)");
        log.info("[SIMULATION EMAIL MESSAGE] {}", request.message());
        
        NotificationLog emailLog = NotificationLog.builder()
                .incidentId(request.incidentId())
                .websiteName(request.websiteName())
                .notificationType("EMAIL")
                .recipient("sre-alerts@example.com")
                .status("SENT")
                .sentAt(LocalDateTime.now())
                .logMessage(request.message())
                .build();
        repository.save(emailLog);

        // Log Simulated Slack Alert
        log.info("[SIMULATION SLACK] Posting alert to #sre-incidents Slack channel");
        log.info("[SIMULATION SLACK MESSAGE] {}", request.message());

        NotificationLog slackLog = NotificationLog.builder()
                .incidentId(request.incidentId())
                .websiteName(request.websiteName())
                .notificationType("SLACK")
                .recipient("#sre-incidents")
                .status("SENT")
                .sentAt(LocalDateTime.now())
                .logMessage(request.message())
                .build();
        repository.save(slackLog);

        return ResponseEntity.ok().build();
    }
}
