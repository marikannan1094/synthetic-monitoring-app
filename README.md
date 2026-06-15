# Synthetic Monitoring Platform - Phase 1

Welcome to the **Synthetic Monitoring Platform (Phase 1)** codebase! This project is a production-quality, modular monolith built using Java 21 and Spring Boot 3. It automatically tests the health of registered websites at scheduled intervals, aggregates availability statistics, and exposes REST APIs for DevOps dashboards.

This application is designed specifically for your **DevOps and Site Reliability Engineering (SRE)** learning journey. All containerization, deployment, database instances, and orchestrations have been left out of the generation intentionally so you can implement them yourself (Docker, Kubernetes, Prometheus, Grafana, Terraform, etc.).

---

## Tech Stack
* **Runtime**: Java 21 / 25
* **Framework**: Spring Boot 3.3.6 (Spring Web, Spring Data JPA, Spring Validation)
* **Scheduler**: Spring Scheduling
* **Database**: PostgreSQL (Production/Dev), H2 In-memory (Testing)
* **Documentation**: Springdoc OpenAPI (Swagger UI)
* **Build System**: Maven 3.9+

---

## Getting Started

### 1. Database Setup
The application requires a PostgreSQL database to run locally.
- **Database Name**: `synthetic_monitoring`
- **Port**: `5432`
- **Username**: `postgres`
- **Password**: `postgres`

*DevOps Learning Action Item:* You can boot a local PostgreSQL instance via Docker using:
`docker run --name synthetic-db -e POSTGRES_DB=synthetic_monitoring -e POSTGRES_PASSWORD=postgres -p 5432:5432 -d postgres` (Create this container manually as part of your training!).

### 2. Configuration Customization
The configurations are defined in [application.yml](file:///Users/marikannan/Desktop/Learning/antigravity/synthetic-monitoring-platform/src/main/resources/application.yml). You can customize:
- **Scheduler Interval**: Override `APP_MONITORING_INTERVAL_MS` (defaults to 1 minute/`60000` ms).
- **HTTP Check Timeout**: Override `APP_MONITORING_REQUEST_TIMEOUT` and `APP_MONITORING_CONNECT_TIMEOUT` (default to 10 seconds).

### 3. Run the Application
Start the Spring Boot application using Maven:
```bash
mvn spring-boot:run
```
Once booted:
- The APIs will be running at `http://localhost:8080`.
- The interactive Swagger UI documentation is available at: `http://localhost:8080/swagger-ui.html`.

### 4. Running Tests
The automated unit and integration tests run on an in-memory H2 database, requiring no active PostgreSQL instance:
```bash
mvn clean test
```

---

## DevOps & Kubernetes Orchestration Requirements (For Your Future Phases)

As you prepare to containerize and deploy this application in Kubernetes, keep the following architectural bindings in mind:

1. **Environment Variables**:
   Spring Boot automatically maps system environment variables to properties in `application.yml`. When writing your Kubernetes deployment manifests or Docker Compose files, bind the database connection using:
   - `SPRING_DATASOURCE_URL` (e.g. `jdbc:postgresql://postgres-service:5432/synthetic_monitoring`)
   - `SPRING_DATASOURCE_USERNAME`
   - `SPRING_DATASOURCE_PASSWORD`
   - `APP_MONITORING_INTERVAL_MS` (to adjust health checking frequency per environment)

2. **Probes**:
   To set up Liveness and Readiness probes in Kubernetes, you can introduce Spring Boot Actuator in Phase 2, which exposes `/actuator/health/liveness` and `/actuator/health/readiness` automatically.

3. **Horizontal Pod Autoscaling (HPA)**:
   Since the scheduler is embedded within this application instance, running multiple pods in Kubernetes in later phases will result in **duplicate/overlapping health checks** (each pod running its own scheduler). 
   *Future Design recommendation:* In Phase 2, we will introduce Redis-based locking (using Spring Integration/ShedLock) or split the architecture into an API service and a singleton worker service to prevent duplicated checks.
