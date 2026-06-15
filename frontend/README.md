# Synthetic Monitoring Dashboard - Frontend

This is the React, TypeScript, and Vite-based SRE dashboard frontend for the Synthetic Monitoring Platform. It provides real-time statistics, registered target list management, latency timelines, pagination history logs, and outage incident reports compiled from check logs.

---

## 1. Frontend Architecture & Folder Structure

The project follows a standard production-grade layout. The files are organized as follows:

```
frontend/src/
├── api/
│   ├── client.ts         # Central Axios client instance with intercepts and error formatting
│   └── api.ts            # REST API service endpoints mapping CRUD and dashboard endpoints
├── components/           # Reusable presentational components
├── layouts/
│   └── MainLayout.tsx    # Persistent dashboard grid layout containing sidebar navigation
├── pages/
│   ├── DashboardPage.tsx # Overview statistics and target health tables
│   ├── WebsitesPage.tsx  # CRUD forms, registry settings, and monitoring toggles
│   ├── WebsiteDetailsPage.tsx # Granular timelines and chronological check listings
│   ├── HistoryPage.tsx   # Paginated time-series log history entries
│   └── IncidentsPage.tsx # Outage history dashboard showing duration & affected targets
├── services/
│   └── incidentService.ts # Client-side algorithm extracting outage blocks from logs
├── types/
│   └── index.ts          # Central TypeScript interface models
├── App.tsx               # Main application routing maps
├── index.css             # Dark mode SRE design system (CSS variables, animations)
└── main.tsx              # DOM root mount entrypoint
```

---

## 2. API Contracts & Expected Backend Endpoints

The frontend assumes the following REST contracts from the Spring Boot backend:

### Website CRUD (`/api/websites`):
* **List Websites**: `GET /api/websites`
  - *Returns*: `Array<Website>`
* **Get Website**: `GET /api/websites/{id}`
  - *Returns*: `Website`
* **Create Website**: `POST /api/websites`
  - *Payload*: `{ name: string, url: string, enabled?: boolean }`
* **Update Website**: `PUT /api/websites/{id}`
  - *Payload*: `{ name: string, url: string }`
* **Delete Website**: `DELETE /api/websites/{id}`
* **Enable Monitoring**: `PATCH /api/websites/{id}/enable`
* **Disable Monitoring**: `PATCH /api/websites/{id}/disable`

### SRE Telemetry (`/api/dashboard`):
* **Dashboard Summary**: `GET /api/dashboard/summary`
  - *Returns*: `Array<DashboardSummary>` (Website metadata + last check success status, 24h availability %, and 24h average response time ms)
* **Website Details**: `GET /api/dashboard/websites/{id}/details`
  - *Returns*: `{ website: Website, latestResult: MonitoringResult, availabilityPercentage: number, averageResponseTimeMs: number, recentHistory: Array<MonitoringResult> }`
* **Website History**: `GET /api/dashboard/websites/{id}/history`
  - *Returns*: `Array<MonitoringResult>` (Last 24h time-series runs)

---

## 3. Development Startup & Configurations

### Prerequisites
* **Node.js**: version 18+ or 20+

### Environment Variables Configuration
Create a `.env` or `.env.local` file in the root of the `frontend/` directory (see `.env.example`):
```env
VITE_API_BASE_URL=http://localhost:8080
```

### Local Dev Startup Commands
To run the local development server:
```bash
# Install dependencies
npm install

# Run the development server (runs on port 3000)
npm run dev
```
Open `http://localhost:3000` in your web browser.

---

## 4. Deployment Information for Docker/Kubernetes

Use this section to construct your own Dockerfile, docker-compose, and Kubernetes manifests (deployments, configmaps, services, ingress).

### 1. Ports
* **Development Server Port**: `3000` (Defined in `vite.config.ts`).
* **Containerized Production Port**: Standard web server ports like **`80`** or **`8080`** (if serving static files via Nginx/Caddy/Apache).

### 2. Build and Start Commands
* **Build Command**: `npm run build`
  - Compiles Typescript files and creates a production-ready folder containing raw static files (`HTML`, `JS`, `CSS`, `SVG`) inside the `frontend/dist/` directory.
* **Start Command (Production)**:
  - *Note*: A React/Vite app is a **Client-side Single Page Application (SPA)**. Once compiled, it contains no node backend process. You **cannot** run it in production using `npm run dev` or `node`.
  - Instead, the build output (`dist/` folder) must be served using a static web server like **Nginx**, Caddy, or Apache.
  - *Command to start web server*: `nginx -g "daemon off;"`

### 3. Environment Variables & Runtime Injection
* **Build-Time Env Variable**: `VITE_API_BASE_URL`
  - *Important SRE/Docker Constraint*: Because React runs *entirely in the user's browser*, Vite embeds environment variables into the compiled JavaScript bundle at **compile time** (when you run `npm run build`).
  - If you compile the image, you must specify the build-time env variable (e.g. using Docker build args `ARG VITE_API_BASE_URL`).
  - *Advanced DevOps approach*: Alternatively, to make the image truly generic and inject variables at container runtime, you can configure your Nginx server to proxy API traffic:
    - Set `VITE_API_BASE_URL` to a relative path: `VITE_API_BASE_URL=/api`
    - Configure Nginx to reverse-proxy `/api` requests to the real backend service url using the Nginx `proxy_pass` directive. The backend URL can then be passed to Nginx as a runtime environment variable in Kubernetes!

### 4. Kubernetes Health Check Recommendation
Since the container runs Nginx serving static files, configure the Kubernetes probes as follows:
* **Liveness Probe**: HTTP GET check on `/index.html` or `/` (checks if Nginx is listening and responding).
* **Readiness Probe**: HTTP GET check on `/index.html` or `/`.

### 5. Resource Recommendations
Static file web servers are extremely lightweight:
* **CPU limits**: `100m` to `200m`
* **Memory limits**: `32Mi` to `64Mi` (serving static files requires minimal memory overhead).

### 6. Networking & CORS Requirements
* **CORS**: If the browser calls the backend directly (e.g. frontend at `http://192.168.64.2:3000` calls backend at `http://192.168.64.2:8080`), you must configure Cross-Origin Resource Sharing (CORS) headers on the backend.
* **Reverse Proxy Ingress (Best Practice)**: In your Kubernetes cluster, configure an **Ingress Controller** that routes:
  - `/api/*` -> backend service port 8080
  - `/*` -> frontend static container port 80
  This places both applications under a single hostname, avoiding CORS issues completely and simplifying network security.
