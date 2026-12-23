# RelayOps AI

RelayOps AI is a planned multi-tenant event-operations platform. Its current implementation provides an initial API and health endpoint; durable event ingestion and processing are not implemented yet.

## Project overview

### Primary users

- **Platform integrators** register source systems and send signed events.
- **Operations engineers** investigate event status, failures, retries, and recommended next actions.
- **Tenant administrators** manage organization access, event sources, and notification destinations.

### Planned capabilities

- Versioned REST APIs beginning at `/api/v1`.
- Webhook-style ingestion with request validation, source authentication, signature verification, and idempotency.
- Durable event records before a successful acknowledgement is returned.
- Asynchronous processing, retry, dead-letter, and replay patterns.
- Tenant-aware authorization and operational visibility.
- A later controlled AI assistant that retrieves approved runbook material and never performs automatic production remediation.

### Design principles

- An accepted event must be durable before RelayOps acknowledges it.
- The inbound API path stays short; slower processing and notification delivery occur asynchronously.
- Every record and query is tenant scoped.
- The platform starts as a modular monolith and introduces distributed components only when a measured production need justifies them.
- Secrets are excluded from version control and managed through environment-specific secret storage.

## Technology

| Area | Technology |
| --- | --- |
| Core application | Java and Spring Boot |
| Build | Maven |
| Durable data | PostgreSQL |
| Cache and coordination | Redis |
| Background messaging | RabbitMQ |
| Containers | Docker and Docker Compose |
| Orchestration | Kubernetes |
| Cloud infrastructure | AWS and Terraform |
| AI/ML workloads | Independent Python service when justified |

## Deployment

The application has been run locally and its tests have passed. Java 21 is the project target; the reported local startup used Java 23. Cloud and container deployment have not been verified.

From the project directory, start the application:

```cmd
mvn spring-boot:run
```

The default port is `7070`. Check `http://localhost:7070/actuator/health`; a healthy response contains `{"status":"UP"}`. Stop the application with Ctrl+C in its terminal.

Run the automated tests:

```cmd
mvn test
```

The current `POST /api/v1/events` validates the request but returns HTTP 503 for valid events: events are not stored or accepted. Malformed or invalid requests return HTTP 400. An importable [Postman collection](docs/RelayOps-Sprint-1.postman_collection.json) contains example requests.

The target production topology is:

```text
Webhook provider -> load balancer / gateway -> RelayOps API -> durable event store
                                                       -> queue -> worker -> notifications / AI
```

## Documentation

- [Architecture blueprint](docs/SPRINT-0-ARCHITECTURE.md)
- [Architecture decision records](docs/adr/)

Sprint learning, assessment, and progress-tracking material is kept separately from this README.
