# Architectural Documentation - Synthetic Monitoring Platform

This document describes the architectural layout, concurrency patterns, SRE math, and design decisions for Phase 1 of the Synthetic Monitoring Platform.

---

## 1. Monolithic Architecture Overview

The system is configured as a **Modular Monolith** using standard Spring Boot layered layout. It separates concerns cleanly between web controllers, business logic, persistence layers, and scheduling mechanics:

```
                  ┌──────────────────────────────┐
                  │      Swagger UI / Clients    │
                  └──────────────┬───────────────┘
                                 │ HTTP REST
                  ┌──────────────▼───────────────┐
                  │     Controllers (API)        │
                  └──────────────┬───────────────┘
                                 │ 
                  ┌──────────────▼───────────────┐
                  │      Services (Business)     │◄─── Scheduled Checks Trigger
                  └──────────────┬───────────────┘
                                 │
                  ┌──────────────▼───────────────┐
                  │   Repositories (Data Access) │
                  └──────────────┬───────────────┘
                                 │ JPA/SQL
                  ┌──────────────▼───────────────┐
                  │     PostgreSQL Database      │
                  └──────────────────────────────┘
```

---

## 2. Health Check Workflow

The health checking engine follows a strict scheduled loop. The `MonitoringScheduler` initiates the cycle, executes checks concurrently, logs diagnostic telemetry, and bulk-persists the results.

```mermaid
sequenceDiagram
    autonumber
    participant Scheduler as MonitoringScheduler
    participant DB as PostgreSQL
    participant Worker as Virtual Threads
    participant Target as Target Website

    Scheduler->>DB: Fetch all enabled websites (findByEnabledTrue)
    DB-->>Scheduler: Return List<Website>
    
    loop For each active website
        Scheduler->>Worker: Dispatch health check (performHealthCheck)
        activate Worker
        Worker->>Target: HTTP GET Request (with timeout limits)
        Target-->>Worker: HTTP Response / Timeout / Error
        Note over Worker: Measure latency (System.nanoTime)<br/>Log result status
        Worker-->>Scheduler: Return MonitoringResult
        deactivate Worker
    end

    Scheduler->>DB: Bulk Save all results (saveAll)
    Note over Scheduler: Log cycle completion stats & failures
```

---

## 3. Concurrency Design: Java 21 Virtual Threads

To achieve SRE production grade throughput, the platform utilizes Java 21's new **Virtual Threads** via `Executors.newVirtualThreadPerTaskExecutor()`.

### Why Virtual Threads?
* **Blocking I/O Efficiency**: Health checking is heavily network I/O-bound. Under traditional threads, each request blocks an operating system thread. If you monitor 500 websites with 10-second timeouts, you would either require 500 OS threads (expensive memory overhead) or block a thread pool, backing up the scheduler.
* **Lightweight**: Virtual threads are managed by the JVM and run on top of carrier threads. They are extremely lightweight, enabling thousands of concurrent HTTP requests to run in parallel without memory bottlenecks or OS context-switching overhead.
* **Resilient Shutting Down**: The scheduler implements a `@PreDestroy` method that gracefully shuts down the virtual thread executor, giving ongoing checks up to 5 seconds to complete before termination.

---

## 4. SRE Analytics & Database Metrics Compilation

Aggregating availability and response time calculations is handled at the **database layer** to prevent memory congestion and N+1 query bottlenecks:

### Bulk Metrics Extraction
Rather than querying results sequentially for each website, the `MonitoringResultRepository` runs a unified group-by query to retrieve last 24h metrics for all sites:
```sql
SELECT mr.website.id, COUNT(mr), SUM(CASE WHEN mr.success = true THEN 1.0 ELSE 0.0 END), AVG(mr.responseTimeMs)
FROM MonitoringResult mr
WHERE mr.timestamp >= :since
GROUP BY mr.website.id
```
- **Availability %**: Calculated as `(successCount / totalCount) * 100.0`.
- **Response Time Latency**: Computed natively as `AVG(responseTimeMs)` across all runs (success and failure).

---

## 5. Architectural Roadmap to Future Phases

This Phase 1 design simplifies scaling in future DevOps learning modules:

* **Redis Integration**:
  To prevent duplicate checks when running multiple app instances in Kubernetes, we will add a Redis-backed scheduler locking mechanism (e.g., `ShedLock`), ensuring only one pod runs the monitoring cycle.
* **API/Worker Split**:
  We can separate the `MonitoringScheduler` and `HealthCheckService` into a background worker container, leaving this monolith as a stateless API service for dashboards.
* **Prometheus & Grafana**:
  Spring Boot Actuator can export core JVM metrics. In Phase 2, we will write a custom Prometheus exporter bean that translates `MonitoringResult` updates into Prometheus gauge metrics (e.g., `synthetic_check_success`, `synthetic_check_latency_ms`), scraping them directly into Grafana dashboard pipelines.
