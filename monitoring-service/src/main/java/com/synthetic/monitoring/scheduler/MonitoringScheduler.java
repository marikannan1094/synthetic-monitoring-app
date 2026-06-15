package com.synthetic.monitoring.scheduler;

import com.synthetic.monitoring.client.IncidentClient;
import com.synthetic.monitoring.client.WebsiteClient;
import com.synthetic.monitoring.dto.MonitoringResultDto;
import com.synthetic.monitoring.dto.WebsiteDto;
import com.synthetic.monitoring.entity.MonitoringResult;
import com.synthetic.monitoring.repository.MonitoringResultRepository;
import com.synthetic.monitoring.service.HealthCheckService;
import jakarta.annotation.PreDestroy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

@Component
public class MonitoringScheduler {

    private static final Logger log = LoggerFactory.getLogger(MonitoringScheduler.class);

    private final WebsiteClient websiteClient;
    private final IncidentClient incidentClient;
    private final MonitoringResultRepository monitoringResultRepository;
    private final HealthCheckService healthCheckService;

    private final ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor();

    public MonitoringScheduler(WebsiteClient websiteClient,
                               IncidentClient incidentClient,
                               MonitoringResultRepository monitoringResultRepository,
                               HealthCheckService healthCheckService) {
        this.websiteClient = websiteClient;
        this.incidentClient = incidentClient;
        this.monitoringResultRepository = monitoringResultRepository;
        this.healthCheckService = healthCheckService;
    }

    @Scheduled(fixedDelayString = "${app.monitoring.interval-ms:60000}")
    public void executeHealthChecks() {
        log.info("Starting monitoring check cycle...");
        long startTime = System.currentTimeMillis();

        try {
            List<WebsiteDto> activeWebsites = websiteClient.getEnabledWebsites();
            if (activeWebsites.isEmpty()) {
                log.info("No active websites to check.");
                return;
            }

            log.info("Running health checks for {} active targets...", activeWebsites.size());

            // Concurrent execution on Virtual Threads
            List<CompletableFuture<MonitoringResult>> futures = activeWebsites.stream()
                    .map(website -> CompletableFuture.supplyAsync(
                            () -> healthCheckService.performHealthCheck(website),
                            executor
                    ))
                    .toList();

            CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();

            List<MonitoringResult> results = futures.stream()
                    .map(CompletableFuture::join)
                    .toList();

            List<MonitoringResult> saved = monitoringResultRepository.saveAll(results);

            // Forward pings to incident-service to evaluate outages
            List<MonitoringResultDto> dtos = saved.stream()
                    .map(r -> new MonitoringResultDto(
                            r.getId(),
                            r.getWebsiteId(),
                            r.getTimestamp(),
                            r.getResponseTimeMs(),
                            r.getStatusCode(),
                            r.isSuccess(),
                            r.getErrorMessage()
                    ))
                    .toList();
            
            try {
                log.info("Forwarding health check batch to incident-service...");
                incidentClient.evaluateResults(dtos);
            } catch (Exception e) {
                log.error("Failed to post results batch to incident-service: {}", e.getMessage());
            }

            long failedCount = results.stream().filter(r -> !r.isSuccess()).count();
            log.info("Monitoring check cycle finished. Success: {}, Failed: {}", results.size() - failedCount, failedCount);

        } catch (Exception e) {
            log.error("Unexpected error in monitoring scheduler", e);
        } finally {
            long duration = System.currentTimeMillis() - startTime;
            log.info("Monitoring execution loop duration: {} ms.", duration);
        }
    }

    @PreDestroy
    public void shutdownExecutor() {
        log.info("Shutting down health check scheduler executor...");
        executor.shutdown();
        try {
            if (!executor.awaitTermination(5, TimeUnit.SECONDS)) {
                executor.shutdownNow();
            }
        } catch (InterruptedException e) {
            executor.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }
}
