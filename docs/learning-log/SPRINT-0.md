# Sprint 0 — Foundation and Architecture

## Status

Complete: the learner passed the Sprint 0 scenario-based quiz with 9/10. Sprint 1 may begin.

## Goal

Define a production scenario and establish the project structure before application code is written.

## Curriculum reference

The full internal topic sequence is maintained in the
[RelayOps AI Learning Roadmap](../LEARNING-ROADMAP.md).

## Scenario

RelayOps AI accepts webhook events from external systems. It must validate the sender, avoid duplicate processing, preserve accepted events, process costly work asynchronously, and provide operators with event status.

## Initial production constraints

- Average target traffic: one million events per hour.
- Burst target: two thousand events per second.
- Acknowledgement target: p95 under 200 ms.
- An accepted event must be durable before acknowledgement.
- Tenants must be isolated from each other.

## Decisions recorded so far

- The core application will use Java and Maven.
- Python remains available for a later, separate AI/ML workload.
- We start as a modular monolith and introduce distributed components only after reproducing the problem they solve.

## Lesson 2 — Durable acceptance and asynchronous processing

### The production scenario

A deployment provider sends `deployment.failed` to RelayOps. It needs a fast answer, but processing may involve classification, notification, retries, and an operator-facing status update. A network timeout can cause the provider to send the same event again.

### Received is not accepted

The API can *receive* an HTTP request without being able to safely promise that the event will be processed. RelayOps may acknowledge success only after it has validated the event and stored it durably. Otherwise, a process crash after a successful response can silently lose work.

```text
Provider -> API validates sender and payload -> durable event record -> acknowledgement
                                                        |
                                                        v
                                              later background processing
```

An acknowledgement means: “RelayOps has taken responsibility for this event.” It does not mean that a notification has already been delivered or that the event is complete.

### Why the inbound path stays short

The inbound request path should do only the work needed to make the durability promise: validate, apply idempotency, persist, and acknowledge. Calling a notification destination during that request would make acknowledgement latency depend on an unreliable downstream system. Under an incident burst, blocked request threads would make the API unavailable precisely when it is needed.

Background processing separates the responsibilities:

| Ingress API | Later worker |
| --- | --- |
| Validates the request and source | Performs slower classification and delivery |
| Enforces the idempotency key | Retries transient failures with backoff |
| Stores the accepted event | Marks terminal failures for investigation or replay |
| Returns a fast acknowledgement | Updates lifecycle status |

Sprint 1 implements only the ingress API shape and health endpoint. Sprint 2 makes event records durable. Sprint 4 introduces the queue and worker boundary after the project has established why asynchronous processing is needed.

### Idempotency is part of the promise

If the provider retries because it did not receive the acknowledgement, RelayOps must recognize the same tenant and idempotency key and avoid creating a second accepted event. The eventual database constraint is the final authority; an in-memory check alone would fail after a restart or when multiple application instances receive requests. Avoiding duplicate notifications requires separate delivery safeguards and depends on the destination.

## Sprint 0 study guide — scenarios and concepts

### RelayOps and its users

RelayOps is an event-operations platform. External providers send events, such as a deployment failure. Integrators configure event sources; operations engineers investigate events and failures; tenant administrators manage access and configuration. Webhook ingestion is one API use case; operations, administration, and health endpoints serve other needs.

### Receiving, accepting, and processing

Receiving means a request reached the API. Acceptance means RelayOps validated it and durably stored it, taking responsibility for subsequent processing. A successful acknowledgement does not mean a notification has been delivered. If storage fails, RelayOps must not claim successful acceptance. A later worker handles slower work and updates status.

### Why asynchronous processing matters

If the API waits for a slow notification service, the response is delayed and request capacity stays occupied. During a burst, many waiting requests can exhaust capacity. The ingress path validates, checks idempotency, stores, and acknowledges; background processing handles classification and delivery. A queue helps decouple these later, but it does not make capacity unlimited.

### Retries, idempotency, and failure

A provider may retry when a response is lost even though the event was saved. An idempotency key lets RelayOps recognize the repeated request for the same tenant and avoid another accepted record. Concurrent requests can reach different API instances, so an in-memory check is insufficient; a database uniqueness constraint provides a shared enforcement point. Preventing duplicate event records alone does not guarantee a notification is delivered exactly once.

For temporary delivery failures, a worker can retry with backoff: wait longer between attempts to avoid repeatedly overwhelming a failing destination. After automatic attempts are exhausted, failed work is made available for investigation and possible replay. A retry should be safe if earlier work may have succeeded.

### Event lifecycle

The blueprint describes RECEIVED (untrusted request), VALIDATED (checks passed), ACCEPTED (durably stored), QUEUED, PROCESSING, COMPLETED, RETRYING, and DEAD_LETTERED. A rejected request is not an accepted event. The exact state transitions will be refined during implementation; do not assume every request reaches every state.

### Latency, throughput, and targets

Latency is the time for one request, for example 150 milliseconds from arrival to durable acknowledgement. Throughput is work per time, for example 500 accepted events per second. The initial learning targets are an average of 1,000,000 events per hour, a burst of 2,000 per second, and acknowledgement p95 below 200 milliseconds. These are targets, not proven guarantees.

P95 means 95% of measured requests finished at or below the reported duration; a small fraction may be slower. A measured p95 of 180 ms meets the under-200-ms target for that measurement; 240 ms misses it. Neither value says every request had that duration or proves there were no failures.

### Security and tenant isolation

A webhook signature helps verify that a request came from an authorized source and that signed content was not changed. Human authentication establishes identity; authorization determines what that identity may do. Tenant isolation requires tenant-aware authorization and tenant-scoped database queries, not merely hard-to-guess IDs. Secrets belong outside version control.

### Architecture and AI boundaries

A modular monolith starts as one deployable application with clear internal boundaries. Extract a service when a measurable scaling, ownership, deployment, isolation, or technology need justifies the added complexity. Later infrastructure includes PostgreSQL, RabbitMQ, Redis, containers, and cloud services when their respective problems justify them.

The planned AI assistant may use approved runbook material to recommend actions and cite sources. A human reviews actions; automatic production remediation is outside the initial scope. Retrieved text is not authorization to perform a production change.

### Quiz review

The learner passed with 9/10 after earlier attempts. Review point: if a worker sends a notification and crashes before recording the result, the destination may already have received it; a retry can cause a duplicate. A crash does not prove delivery failed.

## Current blockers

- No product or technical-design blockers are recorded for Sprint 0.

## Sprint 0 deliverables

- [x] Project repository and documentation structure
- [x] Initial technology and language decision
- [x] Product requirements, architecture, failure scenarios, and operational targets documented
- [x] Sprint 0 learner quiz passed with at least 90% (9/10)

