# Grievance API

A small Spring Boot service for filing and tracking civic grievances, with the pipeline that tests, packages and deploys it.

I first set this project up in January 2025, during my internship at the National Institute of Urban Affairs, to learn how a Spring Boot service moves through Jenkins and Docker. In December 2026 I replaced the empty starter app with a working API and fixed the build. It is a demo inspired by the grievance module in UPYOG. It is not NIUA code.

## Run it

```bash
./mvnw spring-boot:run
```

or in Docker:

```bash
docker build -t spring-boot-project:local .
docker run --rm -p 8080:8080 spring-boot-project:local
```

File a grievance:

```bash
curl -s localhost:8080/api/grievances -H 'Content-Type: application/json' \
  -d '{"category":"Streetlight","description":"Not working since Monday","ward":"Ward 4"}'
```

## API

| Method | Path | What it does |
|---|---|---|
| `POST` | `/api/grievances` | File a grievance |
| `GET` | `/api/grievances/{id}` | Get one |
| `GET` | `/api/grievances?status=OPEN&page=0&size=20` | List, newest first |
| `PATCH` | `/api/grievances/{id}/status` | Move it to another status |
| `GET` | `/actuator/health`, `/actuator/prometheus` | Health and metrics |

```mermaid
stateDiagram-v2
    [*] --> OPEN
    OPEN --> ASSIGNED
    OPEN --> REJECTED
    ASSIGNED --> RESOLVED
    ASSIGNED --> REJECTED
    RESOLVED --> CLOSED
    RESOLVED --> OPEN: reopened
    REJECTED --> CLOSED
    REJECTED --> OPEN: reopened
    CLOSED --> [*]
```

A move that is not in the diagram returns `409 Conflict`, and so does an update that loses a race with another one. Errors use the standard problem format (RFC 9457).

## Data

The default database is in-memory H2, so data is lost on restart. For PostgreSQL, set `DB_URL`, `DB_USERNAME` and `DB_PASSWORD`.

## Pipeline

`Jenkinsfile` runs the tests, builds the image, smoke-tests the running container and pushes it to Docker Hub from `master`. GitHub Actions runs the same checks without the push.

To deploy to a local k3d cluster:

```bash
k3d image import spring-boot-project:local
kubectl apply -f k8s/
```

There is no authentication, so do not expose it to the internet as is.
