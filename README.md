# land-router

A Spring Boot service that calculates any possible land route from one country to another. It consumes the
[mledoze/countries](https://raw.githubusercontent.com/mledoze/countries/master/countries.json) dataset and computes the
shortest path between an origin and destination country using their land border relationships.

## Prerequisites

- Java 21+
- Docker (optional, for containerized deployment)

> Gradle wrapper is included in the repository — no separate Gradle installation is required.

## Build

```bash
./gradlew clean build
```

This compiles the source code, generates the OpenAPI interfaces, and runs all tests.

## Run

### Option A — Gradle

```bash
./gradlew bootRun
```

### Option B — Executable JAR

```bash
./gradlew build
java -jar build/libs/land-router-0.0.1-SNAPSHOT.jar
```

### Option C — Docker

```bash
docker build -t land-router .
docker run -p 8080:8080 land-router
```

The application starts on port `8080` by default.

## Endpoints

`GET /api/v1/routing/{origin}/{destination}` — calculate the shortest land route.

Countries are identified by CCA3 codes (`CZE`, `ITA`, `USA`). Input is case-insensitive.

Swagger UI is available at `/swagger-ui.html`, OpenAPI spec at `/api-docs`.

## Configuration

- `SERVER_PORT` — server port (default `8080`)
- `MLEDOZE_COUNTRIES_API-ENDPOINT` — country data source base URL (default `https://raw.githubusercontent.com/mledoze/countries`)

Docker example with custom port:

```bash
docker run -p 9090:9090 -e SERVER_PORT=9090 land-router
```

## Examples

### Successful route — CZE to ITA

```bash
curl -i localhost:8080/api/v1/routing/CZE/ITA
```

```
HTTP/1.1 200
Content-Type: application/json

{"route":["CZE","AUT","ITA"]}
```

### Unknown country code

```bash
curl -i localhost:8080/api/v1/routing/CZE/XXX
```

```
HTTP/1.1 400
Content-Type: application/json

{
  "timestamp": "2026-02-16T12:00:00.000+00:00",
  "status": 400,
  "error": "Bad Request",
  "message": "Unknown destination country XXX",
  "path": "/api/v1/routing/CZE/XXX"
}
```

### Isolated country (no land borders)

```bash
curl -i localhost:8080/api/v1/routing/AUS/CZE
```

```
HTTP/1.1 400
Content-Type: application/json

{
  "timestamp": "2026-02-16T12:00:00.000+00:00",
  "status": 400,
  "error": "Bad Request",
  "message": "Origin AUS is isolated",
  "path": "/api/v1/routing/AUS/CZE"
}
```

### Disconnected regions (no land crossing between continents)

```bash
curl -i localhost:8080/api/v1/routing/USA/CZE
```

```
HTTP/1.1 400
Content-Type: application/json

{
  "timestamp": "2026-02-16T12:00:00.000+00:00",
  "status": 400,
  "error": "Bad Request",
  "message": "Americas (USA) is not connected with Europe (CZE) by land",
  "path": "/api/v1/routing/USA/CZE"
}
```

## Testing

```bash
./gradlew test
```

The test suite includes:

- **Unit tests** — BFS routing engine, service layer validation and orchestration
- **Integration tests** — full HTTP round-trip with embedded server and WireMock for external API stubbing

## Tech Stack

- **Language:** Java 21
- **Framework:** Spring Boot 4.0.2
- **Build:** Gradle 9.x
- **HTTP Client:** Spring Cloud OpenFeign
- **Cache:** Caffeine
- **Routing algorithm:** BFS
- **API docs:** OpenAPI 3.0 / Swagger UI
- **Testing:** JUnit 5, WireMock, TestRestTemplate

## Architecture

```
Request  ->  RoutingController  ->  RoutingService  ->  BfsRoutingEngine
                                       |
                                 CountryDataGateway  ->  Feign Client  ->  mledoze/countries
                                    (Caffeine cache, 1h TTL)
```

Country data is fetched once via Feign, cached, and reused for subsequent requests.
Routes are computed with BFS over the border adjacency graph.
