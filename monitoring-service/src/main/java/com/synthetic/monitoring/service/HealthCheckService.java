package com.synthetic.monitoring.service;

import com.synthetic.monitoring.dto.WebsiteDto;
import com.synthetic.monitoring.entity.MonitoringResult;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.net.ConnectException;
import java.net.URI;
import java.net.UnknownHostException;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpTimeoutException;
import java.time.Duration;
import java.time.LocalDateTime;

@Service
public class HealthCheckService {

    private static final Logger log = LoggerFactory.getLogger(HealthCheckService.class);

    private HttpClient httpClient;

    @Value("${app.monitoring.connect-timeout-seconds:10}")
    private int connectTimeoutSeconds;

    @Value("${app.monitoring.request-timeout-seconds:10}")
    private int requestTimeoutSeconds;

    @PostConstruct
    public void init() {
        log.info("Initializing HttpClient with connection timeout: {}s", connectTimeoutSeconds);
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(connectTimeoutSeconds))
                .followRedirects(HttpClient.Redirect.NORMAL)
                .build();
    }

    /**
     * Perform an HTTP GET check against the website's URL.
     * Captures response time, status code, success metrics, and reports errors.
     */
    public MonitoringResult performHealthCheck(WebsiteDto website) {
        log.debug("Starting health check for website: {} ({})", website.name(), website.url());
        
        long startTime = System.nanoTime();
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(website.url()))
                    .timeout(Duration.ofSeconds(requestTimeoutSeconds))
                    .header("User-Agent", "SyntheticMonitoringPlatform/1.0 (MonitoringService)")
                    .GET()
                    .build();

            HttpResponse<Void> response = httpClient.send(request, HttpResponse.BodyHandlers.discarding());
            long durationMs = (System.nanoTime() - startTime) / 1_000_000;
            
            int statusCode = response.statusCode();
            boolean success = statusCode >= 200 && statusCode < 300;

            log.debug("Health check finished for {}. Status: {}, ResponseTime: {}ms, Success: {}", 
                    website.name(), statusCode, durationMs, success);

            return MonitoringResult.builder()
                    .websiteId(website.id())
                    .timestamp(LocalDateTime.now())
                    .responseTimeMs(durationMs)
                    .statusCode(statusCode)
                    .success(success)
                    .errorMessage(success ? null : "HTTP Error Status: " + statusCode)
                    .build();

        } catch (HttpTimeoutException e) {
            long durationMs = (System.nanoTime() - startTime) / 1_000_000;
            log.warn("Health check timeout for {} ({}): {}", website.name(), website.url(), e.getMessage());
            return createFailedResult(website, durationMs, null, "Timeout failure: " + e.getMessage());
        } catch (ConnectException | UnknownHostException e) {
            long durationMs = (System.nanoTime() - startTime) / 1_000_000;
            log.warn("Health check connection failure for {} ({}): {}", website.name(), website.url(), e.getMessage());
            return createFailedResult(website, durationMs, null, "Connection failure: " + e.getMessage());
        } catch (IOException e) {
            long durationMs = (System.nanoTime() - startTime) / 1_000_000;
            log.error("Health check I/O exception for {} ({}): {}", website.name(), website.url(), e.getMessage());
            return createFailedResult(website, durationMs, null, "I/O failure: " + e.getMessage());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            long durationMs = (System.nanoTime() - startTime) / 1_000_000;
            log.error("Health check interrupted for {} ({})", website.name(), website.url(), e.getMessage());
            return createFailedResult(website, durationMs, null, "Interrupted: " + e.getMessage());
        } catch (Exception e) {
            long durationMs = (System.nanoTime() - startTime) / 1_000_000;
            log.error("Unexpected error checking {} ({}): {}", website.name(), website.url(), e.getMessage(), e);
            return createFailedResult(website, durationMs, null, "Unexpected error: " + e.getMessage());
        }
    }

    private MonitoringResult createFailedResult(WebsiteDto website, long responseTimeMs, Integer statusCode, String errorMsg) {
        return MonitoringResult.builder()
                .websiteId(website.id())
                .timestamp(LocalDateTime.now())
                .responseTimeMs(responseTimeMs)
                .statusCode(statusCode)
                .success(false)
                .errorMessage(errorMsg)
                .build();
    }
}
