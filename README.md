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
* Validates that every point supplied in the request has both `x` and `y` present

---

## Technology Stack

* Java 17
* Spring Boot
* Maven
* Lombok

---

## API

### Calculate Intersections

**POST**

```text
/api/intersections
```

#### Request

```json
{
  "square": {
    "sideA": {
      "startingPoint": { "x": 0, "y": 0 },
      "endingPoint": { "x": 10, "y": 0 }
    },
    "sideB": {
      "startingPoint": { "x": 10, "y": 0 },
      "endingPoint": { "x": 10, "y": 10 }
    },
    "sideC": {
      "startingPoint": { "x": 10, "y": 10 },
      "endingPoint": { "x": 0, "y": 10 }
    },
    "sideD": {
      "startingPoint": { "x": 0, "y": 10 },
      "endingPoint": { "x": 0, "y": 0 }
    }
  },
  "line": {
    "startingPoint": { "x": -5, "y": 5 },
    "endingPoint": { "x": 15, "y": 5 }
  }
}
```

#### Example Response

```json
{
  "points": [
    { "x": 0.0, "y": 5.0 },
    { "x": 10.0, "y": 5.0 }
  ],
  "message": "The line intersects the square in 2 point(s): (0.00, 5.00), (10.00, 5.00)"
}
```

### Active Request Statistics

Returns the number of HTTP requests currently being processed by the application. Requires HTTP Basic authentication.

**GET**

```text
/api/stats
```

#### Example Response

```json
{
  "activeRequests": 0
}
```

---

## Running the Application

### Prerequisites

* Java 17 or later
* Maven 3.9+ (or use the included `./mvnw` wrapper)

### Steps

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

## Testing

### Run the automated test suite

```bash
mvn test
```

This runs the unit tests (geometry, validation, request counter concurrency) and the `@WebMvcTest` slice covering both endpoints.

### Manually test the intersection endpoint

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
    │       │   └── IntersectionController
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

## Validation

Two layers of validation run before an intersection is calculated:

**Field-level (Bean Validation)** — enforced via `@NotNull`/`@Valid` on the DTOs themselves, so a malformed request (e.g. a point missing its `y` field) is rejected before it ever reaches the service layer.

**Business-rule (service-level)** — the service additionally checks that:

* The request body is not null.
* The square is present.
* The line is present.
* Each square side has a positive length.
* All four sides have equal length.
* Adjacent sides are perpendicular.
* Adjacent sides are connected.
* The input line contains two distinct points.

Business-rule violations raise an `InvalidGeometryException`, mapped to a `400 Bad Request`. This is kept distinct from a generic `IllegalArgumentException` so that an accidental bug elsewhere in the app can't be mistaken for a caller input error — only `InvalidGeometryException` means "the request was invalid"; anything else is treated as an unexpected server error (`500`).

---

## Known Limitations

* **Collinear/overlapping segments.** If the input line runs exactly along one of the square's edges, the API reports "no intersection" rather than describing the overlapping segment. This is a deliberate simplification, not an oversight — see `GeometryUtilsTest` for the case this covers.
* **Square side order matters.** `sideA` → `sideB` → `sideC` → `sideD` must be supplied in order, each ending where the next one starts (clockwise or counter-clockwise, either is fine, but consistently). A geometrically identical square described out of order or with reversed winding will be rejected.

---

## Request Counter

The application uses a Spring `HandlerInterceptor` to monitor active HTTP requests:

1. The request counter is incremented before the request reaches the controller.
2. The request is processed.
3. The counter is decremented after the response has been completed.

The counter is a thread-safe `AtomicInteger`, and `/api/stats` exposes its current value.

---

## Architecture Overview

The application follows a layered architecture to separate responsibilities and keep the codebase maintainable.

```
                      HTTP Request
                            │
                            ▼
                        IntersectionController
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
| **IntersectionController** | Exposes REST endpoints and delegates business logic to the service layer. |
| **IntersectionService** | Validates incoming requests, coordinates the intersection calculation, and builds the response. |
| **GeometryUtils** | Contains reusable geometric algorithms such as line intersection and point comparison. |
| **RequestCounterInterceptor** | Intercepts every HTTP request to keep track of currently active requests. |
| **RequestCounterService** | Maintains a thread-safe counter using `AtomicInteger`. |
| **GlobalExceptionHandler** | Converts application exceptions into meaningful HTTP responses. |
| **SecurityConfig** | Configures HTTP Basic authentication for protected endpoints. |

---

## Design Decisions

### Layered Architecture

The project follows the common Spring Boot layered architecture — controller, service, utility, and infrastructure (request tracking, security) — so each class stays focused on a single responsibility. See [Architecture Overview](#architecture-overview) for what each layer contains.

### Geometry Utilities

The geometric calculations are isolated inside `GeometryUtils` rather than being embedded in the service layer. This makes the algorithms reusable and keeps the service focused on orchestration and validation.

### Request Tracking

Request tracking uses a Spring `HandlerInterceptor` rather than logic embedded in the controller or service, so counting happens transparently and can't be accidentally bypassed by a future endpoint. See [Request Counter](#request-counter) for the mechanism.

### Validation

Validating the square's geometry before attempting any calculation means an invalid input fails fast with a clear reason, rather than producing a misleading or silently-wrong result. See [Validation](#validation) for the specific rules enforced.

---

## Motivation Behind Libraries

| Library | Reason |
|----------|--------|
| **Spring Boot** | Provides a mature framework for building RESTful applications with minimal configuration. |
| **Spring MVC** | Used for implementing REST controllers and request handling. |
| **Spring Security** | Secures the statistics endpoint using HTTP Basic authentication. |
| **Spring Validation** | Powers the field-level `@NotNull`/`@Valid` checks on the request DTOs, so malformed input is rejected before it reaches business logic. |
| **Lombok** | Reduces boilerplate code by generating constructors and getters automatically. |
| **JUnit 5 / AssertJ / Mockito** (via `spring-boot-starter-test`) | Used for unit and slice tests — AssertJ's fluent assertions for readability, Mockito for isolating the service from `GeometryUtils` in interaction tests. |