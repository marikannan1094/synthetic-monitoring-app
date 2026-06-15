# API Documentation - Synthetic Monitoring Platform

This document describes the REST APIs exposed by the Synthetic Monitoring Platform (Phase 1).

The application embeds **Springdoc OpenAPI**, generating interactive documentation.
- **Swagger UI Console**: [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)
- **JSON API Specs**: [http://localhost:8080/api-docs](http://localhost:8080/api-docs)

---

## 1. Website Management API

### Register a Website
* **URL**: `/api/websites`
* **Method**: `POST`
* **Request Body (JSON)**:
```json
{
  "name": "Spring Framework",
  "url": "https://spring.io",
  "enabled": true
}
```
* **Response Status**: `201 Created`
* **Response Body (JSON)**:
```json
{
  "id": 1,
  "name": "Spring Framework",
  "url": "https://spring.io",
  "enabled": true,
  "createdAt": "2026-06-14T14:15:30.123456",
  "updatedAt": "2026-06-14T14:15:30.123456"
}
```

### Update Website Configuration
* **URL**: `/api/websites/{id}`
* **Method**: `PUT`
* **Request Body (JSON)**:
```json
{
  "name": "Spring Homepage",
  "url": "https://spring.io/projects"
}
```
* **Response Status**: `200 OK`
* **Response Body (JSON)**:
```json
{
  "id": 1,
  "name": "Spring Homepage",
  "url": "https://spring.io/projects",
  "enabled": true,
  "createdAt": "2026-06-14T14:15:30.123456",
  "updatedAt": "2026-06-14T14:16:10.987654"
}
```

### Enable/Disable Monitoring Toggles
* **URL**: `/api/websites/{id}/enable` or `/api/websites/{id}/disable`
* **Method**: `PATCH`
* **Response Status**: `200 OK`
* **Response Body (JSON)**:
```json
{
  "id": 1,
  "name": "Spring Homepage",
  "url": "https://spring.io/projects",
  "enabled": false,
  "createdAt": "2026-06-14T14:15:30.123456",
  "updatedAt": "2026-06-14T14:16:45.000000"
}
```

### Delete a Website
* **URL**: `/api/websites/{id}`
* **Method**: `DELETE`
* **Response Status**: `204 No Content`

### List All Configured Websites
* **URL**: `/api/websites`
* **Method**: `GET`
* **Response Status**: `200 OK`
* **Response Body (JSON)**:
```json
[
  {
    "id": 1,
    "name": "Spring Homepage",
    "url": "https://spring.io/projects",
    "enabled": false,
    "createdAt": "2026-06-14T14:15:30.123456",
    "updatedAt": "2026-06-14T14:16:45.0"
  }
]
```

---

## 2. SRE Dashboard APIs

### Get Platform Health Summary
Retrieves an aggregated metric list of all registered websites, including their latest check status, availability rate (last 24 hours), and average response latency.
* **URL**: `/api/dashboard/summary`
* **Method**: `GET`
* **Response Status**: `200 OK`
* **Response Body (JSON)**:
```json
[
  {
    "websiteId": 1,
    "name": "Spring Homepage",
    "url": "https://spring.io/projects",
    "enabled": true,
    "lastCheckSuccess": true,
    "lastCheckStatusCode": 200,
    "lastCheckTimestamp": "2026-06-14T14:16:00.000000",
    "availabilityPercentage": 98.5,
    "averageResponseTimeMs": 142.3
  },
  {
    "websiteId": 2,
    "name": "Broken Web",
    "url": "https://nonexistent-site-error.org",
    "enabled": true,
    "lastCheckSuccess": false,
    "lastCheckStatusCode": null,
    "lastCheckTimestamp": "2026-06-14T14:16:00.000000",
    "availabilityPercentage": 0.0,
    "averageResponseTimeMs": 1005.0
  }
]
```

### Get Detailed Website Analytics
Returns a website's settings combined with its latest result, aggregated availability/latency KPIs, and a full chronological checking history over the last 24 hours.
* **URL**: `/api/dashboard/websites/{id}/details`
* **Method**: `GET`
* **Response Status**: `200 OK`
* **Response Body (JSON)**:
```json
{
  "website": {
    "id": 1,
    "name": "Spring Homepage",
    "url": "https://spring.io/projects",
    "enabled": true,
    "createdAt": "2026-06-14T14:15:30.123456",
    "updatedAt": "2026-06-14T14:16:45.0"
  },
  "latestResult": {
    "id": 142,
    "websiteId": 1,
    "timestamp": "2026-06-14T14:16:00.000",
    "responseTimeMs": 135,
    "statusCode": 200,
    "success": true,
    "errorMessage": null
  },
  "availabilityPercentage": 98.5,
  "averageResponseTimeMs": 142.3,
  "recentHistory": [
    {
      "id": 140,
      "websiteId": 1,
      "timestamp": "2026-06-14T14:14:00.000",
      "responseTimeMs": 144,
      "statusCode": 200,
      "success": true,
      "errorMessage": null
    },
    {
      "id": 141,
      "websiteId": 1,
      "timestamp": "2026-06-14T14:15:00.000",
      "responseTimeMs": 148,
      "statusCode": 200,
      "success": true,
      "errorMessage": null
    },
    {
      "id": 142,
      "websiteId": 1,
      "timestamp": "2026-06-14T14:16:00.000",
      "responseTimeMs": 135,
      "statusCode": 200,
      "success": true,
      "errorMessage": null
    }
  ]
}
```

### Get Website Check History Logs
Fetches a list containing only the raw checks run for the site during the last 24 hours.
* **URL**: `/api/dashboard/websites/{id}/history`
* **Method**: `GET`
* **Response Status**: `200 OK`
* **Response Body (JSON)**:
```json
[
  {
    "id": 140,
    "websiteId": 1,
    "timestamp": "2026-06-14T14:14:00.000",
    "responseTimeMs": 144,
    "statusCode": 200,
    "success": true,
    "errorMessage": null
  },
  {
    "id": 141,
    "websiteId": 1,
    "timestamp": "2026-06-14T14:15:00.000",
    "responseTimeMs": 148,
    "statusCode": 200,
    "success": true,
    "errorMessage": null
  }
]
```

---

## 3. Global Error Responses

If an endpoint fails, the API responds with a standard error template:
* **Resource Not Found (e.g. invalid website ID)** -> `404 Not Found`
```json
{
  "timestamp": "2026-06-14T14:18:22.124567",
  "status": 404,
  "error": "Not Found",
  "message": "Website not found with ID: 99999"
}
```
* **Validation Failure (e.g. malformed URL)** -> `400 Bad Request`
```json
{
  "timestamp": "2026-06-14T14:19:01.987654",
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed for input arguments",
  "validationErrors": {
    "url": "Must be a valid URL"
  }
}
```
