# Line–Square Intersection API

A Spring Boot REST API that determines whether a line segment intersects a square and returns the intersection point(s). The application also exposes a statistics endpoint that reports the number of requests currently being processed.

---

## Features

* Calculate the intersection points between a line segment and a square
* Returns up to two unique intersection points
* Validates that the supplied square is geometrically valid:

    * Exactly four sides
    * Equal side lengths
    * 90° angles
    * Connected edges
* Validates that input lines are not invalid

---

## Technology Stack

* Java 17+
* Spring Boot
* Maven
* Lombok

---

# API

## Calculate Intersections

**POST**

```text
/api/intersections
```

### Request

```json
{
  "square": {
    "sideA": {
      "startingPoint": {
        "x": 0,
        "y": 0
      },
      "endingPoint": {
        "x": 10, 
        "y": 0
      }
    },
    "sideB": {
      "startingPoint": {
        "x": 10,
        "y": 0
      },
      "endingPoint": {
        "x": 10,
        "y": 10
      }
    },
    "sideC": {
      "startingPoint": {
        "x": 10,
        "y": 10
      },
      "endingPoint": {
        "x": 0,
        "y": 10
      }
    },
    "sideD": {
      "startingPoint": {
        "x": 0,
        "y": 10
      },
      "endingPoint": {
        "x": 0,
        "y": 0
      }
    }
  },
  "line": {
    "startingPoint": {
      "x": -5,
      "y": 5
    },
    "endingPoint": {
      "x": 15,
      "y": 5
    }
  }
}
```

### Example Response

```json
{
  "points": [
    {
      "x": 0.0,
      "y": 5.0
    },
    {
      "x": 10.0,
      "y": 5.0
    }
  ],
  "message": "The line intersects the square in 2 point(s): (0.0, 5.0), (10.0, 5.0)"
}
```

---

## Active Request Statistics

Returns the number of HTTP requests currently being processed by the application.

**GET**

```text
/api/stats
```

### Example Response

```json
{
  "activeRequests": 0
}
```

---

# Running the Application

Clone the repository:

```bash
git clone <repository-url>
cd <repository-name>
```

Build:

```bash
mvn clean install
```

Run:

```bash
mvn spring-boot:run
```

The application starts on:

```text
http://localhost:8080
```

---

# Testing

### Test the intersection endpoint

```bash
curl -X POST http://localhost:8080/api/intersections \
  -H "Content-Type: application/json" \
  -d '{
    "square": {
      "sideA": {"startingPoint": {"x": 0, "y": 0}, "endingPoint": {"x": 10, "y": 0}},
      "sideB": {"startingPoint": {"x": 10, "y": 0}, "endingPoint": {"x": 10, "y": 10}},
      "sideC": {"startingPoint": {"x": 10, "y": 10}, "endingPoint": {"x": 0, "y": 10}},
      "sideD": {"startingPoint": {"x": 0, "y": 10}, "endingPoint": {"x": 0, "y": 0}}
    },
    "line": {"startingPoint": {"x": -5, "y": 5}, "endingPoint": {"x": 15, "y": 5}}
  }'
```

### Check active requests

```bash
curl -i -u User:SecurePassword http://localhost:8080/api/stats
```

---

## Project Structure

```text
src
└── main
    ├── java
    │   └── com.example.deeperjavatask
    │       ├── configurations
    │       │   └── WebConfig
    │       ├── controllers
    │       │   └── Controller
    │       ├── dto
    │       │   ├── IntersectionPointDto
    │       │   ├── IntersectionRequest
    │       │   ├── IntersectionResponse
    │       │   ├── LineDto
    │       │   ├── PointDto
    │       │   └── SquareDto
    │       ├── exceptions
    │       │   └── GlobalExceptionHandler
    │       ├── security
    │       │   └── SecurityConfig
    │       ├── services
    │       │   ├── IntersectionService
    │       │   └── IntersectionServiceImpl
    │       ├── tracking
    │       │   ├── RequestCounterInterceptor
    │       │   └── RequestCounterService
    │       ├── utils
    │       │   └── GeometryUtils
    │       └── DeeperJavaTaskApplication
    └── resources
```

---

# Validation

Before performing the intersection calculation, the application validates that:

* The request body is not null.
* The square is present.
* The line is present.
* Each square side has a positive length.
* All four sides have equal length.
* Adjacent sides are perpendicular.
* Adjacent sides are connected.
* The input line contains two distinct points.

Invalid requests result in an `IllegalArgumentException`.

---

# Request Counter

The application uses a Spring `HandlerInterceptor` to monitor active HTTP requests.

For every incoming request:

1. The request counter is incremented before the request reaches the controller.
2. The request is processed.
3. The counter is decremented after the response has been completed.

The `/api/stats` endpoint exposes the current number of active requests.

---

# Architecture Overview

The application follows a layered architecture to separate responsibilities and keep the codebase maintainable.

```
                    HTTP Request
                          │
                          ▼
                      Controller
                          │
          ┌───────────────┴───────────────┐
          ▼                               ▼
IntersectionService            RequestCounterService
          │
          ▼
     GeometryUtils
```

### Components

| Component | Responsibility |
|-----------|----------------|
| **Controller** | Exposes REST endpoints and delegates business logic to the service layer. |
| **IntersectionService** | Validates incoming requests, coordinates the intersection calculation, and builds the response. |
| **GeometryUtils** | Contains reusable geometric algorithms such as line intersection and point comparison. |
| **RequestCounterInterceptor** | Intercepts every HTTP request to keep track of currently active requests. |
| **RequestCounterService** | Maintains a thread-safe counter using `AtomicInteger`. |
| **GlobalExceptionHandler** | Converts application exceptions into meaningful HTTP responses. |
| **SecurityConfig** | Configures HTTP Basic authentication for protected endpoints. |

The application intentionally separates business logic from utility methods and HTTP-specific concerns to improve readability, maintainability, and testability.

---

# Design Decisions

### Layered Architecture

The project follows the common Spring Boot layered architecture:

- Controller layer for handling HTTP requests.
- Service layer for business logic.
- Utility layer for reusable geometry algorithms.
- Infrastructure layer for request tracking and security.

This keeps each class focused on a single responsibility.

### Geometry Utilities

The geometric calculations are isolated inside `GeometryUtils` rather than being embedded in the service layer. This makes the algorithms reusable and keeps the service focused on orchestration and validation.

### Request Tracking

Request tracking is implemented using a Spring `HandlerInterceptor`.

Using an interceptor allows request counting to happen transparently before and after controller execution without introducing tracking logic into the controller or service classes.

### Validation

The service validates that the supplied square is geometrically correct before performing any calculations. This prevents invalid inputs from producing misleading results.

Validation includes:

- Equal side lengths
- Connected sides
- Right angles
- Non-zero length line segments

---

# Motivation Behind Libraries

| Library | Reason |
|----------|--------|
| **Spring Boot** | Provides a mature framework for building RESTful applications with minimal configuration. |
| **Spring MVC** | Used for implementing REST controllers and request handling. |
| **Spring Security** | Secures the statistics endpoint using HTTP Basic authentication. |
| **Lombok** | Reduces boilerplate code by generating constructors and getters automatically. |

---

