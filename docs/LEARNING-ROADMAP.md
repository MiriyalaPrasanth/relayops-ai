# RelayOps AI Learning Roadmap

This document is the internal curriculum and progress map for RelayOps AI. It is
separate from the README, which is reserved for the project overview and verified
deployment instructions.

## Learning approach

Each topic follows this sequence:

1. Understand the production problem through a RelayOps scenario.
2. Learn the design decision and its trade-offs.
3. Implement the smallest credible solution.
4. Verify it with tests, metrics, or a deliberate failure scenario.
5. Complete a scenario-based quiz before advancing from the sprint.

### Production-problem learning rule

For each component or pattern, teach its purpose and prerequisites before testing it.
Use a concrete RelayOps failure: establish a baseline, reproduce the problem safely,
inspect evidence (logs, metrics, traces, or tests), identify the bottleneck, explain
candidate fixes and trade-offs, implement the chosen fix, and repeat the measurement.
Record symptoms, cause, solution, verification, limitations, and rollback in the
internal learning log. Quizzes are scenario-based; after a failure, explain gaps and
use new questions. Sprint 0 requires at least 9/10 before Sprint 1 begins.

Production targets are hypotheses until measured. Local exercises simulate failures;
they do not prove production readiness. Cloud exercises must consider cost and access.

### Problem-driven learning map

| Area and concepts | Production problem to reproduce | Response and verification |
| --- | --- | --- |
| Java, Spring Boot, REST, validation and testing | Invalid requests or a code change break ingestion | Validate inputs, return useful errors, and use unit/integration tests to detect regressions. |
| Data structures, algorithms, time and space complexity | Event lookup becomes slower as data grows | Compare linear search and indexed/hash lookup, analyse Big O and memory, then benchmark realistic workloads. Database query plans and network costs also matter. |
| Design patterns and clean boundaries | Provider-specific code spreads through the application | Apply dependency inversion, ports/adapters, strategy for source verification, and factory patterns where justified; test replacing an adapter. Avoid patterns without a need. |
| System design and load balancing | A traffic burst increases latency and exhausts API capacity | Load-test a baseline, inspect CPU, threads, connection pools and database limits; scale instances behind a load balancer, add rate limits/backpressure, then compare p95, errors, throughput and saturation. Scaling alone may move the bottleneck to the database. |
| PostgreSQL, indexes and transactions | Events are lost, duplicated, or slow to query | Use durable transactions and tenant-scoped uniqueness; inspect query plans, test concurrent retries and verify recovery. |
| RabbitMQ, outbox and workers | Notifications block ingress or a crash loses a publication | Use a transactional outbox, queue, worker acknowledgements, retry/backoff with jitter and dead-letter handling; inject failures and reconcile accepted events. |
| Redis caching | Repeated reads overload the database, or stale state is shown | Measure database load, add cache-aside with TTL/invalidation, and test stale-data and cache-outage behavior. |
| Resilience | A failing downstream service consumes all capacity | Exercise timeouts, circuit breakers, bulkheads, bounded retries and backpressure; verify recovery without a retry storm. |
| Observability | An operator cannot identify why processing is slow | Correlate structured logs, metrics and traces; build a dashboard and alert, then investigate an injected fault. |
| Docker and Compose | The application works only in one development setup | Build an image, run containers and dependencies with Compose, inspect logs, restart a container and verify persistence. |
| Kubernetes | A container crashes or traffic exceeds one instance | Learn images, containers, pods, Deployments, ReplicaSets, Services, ingress, ConfigMaps, Secrets, probes, resource limits and HPA; kill a pod, observe replacement, load-test scale-out and check readiness and rollback. A pod can contain one or more containers. |
| CI/CD | A faulty release reaches users | Build, test and publish an image through a pipeline; deploy with health checks and practise rollback. |
| AWS and Terraform | Manual infrastructure is inconsistent or a service fails | Learn VPC/networking, IAM, ECR, EKS, RDS, S3, load balancing, monitoring and secrets; plan infrastructure as code, deploy within an agreed cost budget, and test backup/restore and failure recovery. |
| AI chatbot and RAG | An assistant gives an unsupported incident answer | Build a Python-based assistant with approved runbooks, chunking, embeddings, retrieval, citations, access controls and evaluation; test prompt injection, missing evidence and tenant isolation. No automatic remediation. |
| Small ML model | Operators need help prioritizing incoming events | Build a small supervised event-classification model using suitable labelled or clearly identified synthetic data; separate train/validation/test sets, measure precision/recall and baseline, expose predictions with confidence and human review, and test drift and model versioning. Do not treat synthetic accuracy as production performance. |

The roadmap covers concepts relevant to RelayOps and evaluates adjacent patterns;
no single project can implement every system-design concept or guarantee production
experience. Additional topics can be added as concrete requirements emerge.

## Curriculum

| Stage | Topics | RelayOps outcome |
| --- | --- | --- |
| Sprint 0: foundation | Product requirements, system boundaries, system design basics, modular monolith, synchronous versus asynchronous work, durable acceptance, event lifecycle, idempotency, latency, throughput, tenant isolation, security basics | A documented architecture and vocabulary for building safely |
| Sprint 1: API foundation | Java 21, Spring Boot, Maven, REST design, request/response DTOs, validation, error handling, versioning, health checks, unit and integration testing | A runnable ingress API shape and health endpoint |
| Sprint 2: durable events | PostgreSQL, relational data modeling, transactions, migrations, tenant-scoped queries, unique constraints, durable idempotency | Events are stored before acknowledgement and duplicates are prevented |
| Sprint 3: security | Webhook signatures, shared secrets, authentication versus authorization, OIDC/OAuth 2.0 concepts, roles, tenant context, secret management | Signed requests and tenant-aware access controls |
| Sprint 4: asynchronous processing | RabbitMQ, queues, workers, acknowledgements, retries, backoff, dead-letter queues, replay, backpressure | Slow or failing downstream work no longer blocks ingestion |
| Sprint 5: performance and resilience | Latency, throughput, p95/p99 percentiles, load testing, connection pools, rate limiting, timeouts, circuit breakers, failure drills | Measured behavior under ordinary traffic and bursts |
| Sprint 6: caching and coordination | Redis, cache-aside, TTLs, invalidation, rate-limit counters, distributed coordination trade-offs | Safe use of short-lived shared state where it provides measurable value |
| Sprint 7: observability | Structured logs, correlation IDs, metrics, tracing, dashboards, alerts, SLOs, incident investigation | Operators can detect, diagnose, and explain failures |
| Sprint 8: containers and local operations | Docker, image construction, Docker Compose, environment configuration, local dependency orchestration, container security | Repeatable local application and dependency environment |
| Sprint 9: CI/CD and release safety | Build pipelines, test gates, image publishing, configuration promotion, health probes, rolling deployment, rollback | Automated, verifiable release workflow |
| Sprint 10: Kubernetes | Pods, deployments, services, ingress, ConfigMaps, Secrets, probes, autoscaling, resource requests/limits | A resilient container deployment with controlled scaling |
| Sprint 11: AWS architecture | VPC concepts, IAM, ECR, EKS, RDS, ElastiCache, S3, ALB, WAF, CloudWatch, cost and backup considerations | Production AWS architecture mapped to application needs |
| Sprint 12: infrastructure as code | Terraform state, modules, plans, safe changes, environment separation, least privilege | Reproducible cloud infrastructure |
| Sprint 13: AI-assisted operations | Python service boundary, approved runbook retrieval, embeddings/RAG concepts, evaluation, prompt safety, citations, human approval, no automatic remediation | A constrained assistant that recommends actions without taking production actions |

## Extended production-systems curriculum

The following frequently used concepts are explicitly part of the learning plan.
**Implement** means RelayOps will build and verify the pattern. **Evaluate** means
we will define a production scenario, analyse the trade-off, and document whether
the pattern is justified for RelayOps. **Learn** means the concept is taught with
its operational implications, without forcing an unnecessary production feature.

| Area | Topic | Approach | RelayOps scenario or decision |
| --- | --- | --- | --- |
| Traffic management | Load balancing and scale-out | Implement | Route ingress API traffic across healthy instances. |
| Traffic management | CDN | Evaluate | Determine whether static dashboard assets or public documentation justify edge caching; authenticated event APIs generally do not. |
| Traffic management | Autoscaling | Implement | Scale API and worker capacity from safe load signals. |
| Traffic management | Rate limiting and throttling | Implement | Protect ingestion and administrative APIs from abusive or accidental overload. |
| Performance | Caching and cache invalidation | Implement | Cache appropriate event-read or configuration data with explicit TTL rules. |
| Performance | Semantic caching | Evaluate | Reuse safe, equivalent AI answers without returning stale or cross-tenant content. |
| Reliability | Retries, exponential backoff, and jitter | Implement | Retry transient notification or downstream-delivery failures safely. |
| Reliability | Circuit breakers | Implement | Stop repeatedly calling a failing downstream notification or AI dependency. |
| Reliability | Bulkheads | Implement | Isolate resource pools so a failing dependency cannot consume all application capacity. |
| Reliability | Backpressure | Implement | Slow or reject intake safely when queues, workers, or databases reach defined limits. |
| Reliability | Redundancy and replication | Learn and evaluate | Compare availability and data-loss trade-offs for database and service replicas. |
| Messaging | Message queues | Implement | Decouple accepted-event ingestion from slow processing. |
| Messaging | Outbox pattern | Implement | Publish an event reliably after its database transaction commits. |
| Distributed systems | Idempotency keys | Implement | Prevent a provider retry from creating duplicate accepted events or notifications. |
| Distributed systems | SAGA pattern | Learn and evaluate | Model a multi-service incident workflow and decide whether compensating actions are required. |
| Distributed systems | Distributed workflows | Learn and evaluate | Compare orchestration, choreography, idempotency, and recovery boundaries. |
| Communication | WebSockets | Evaluate | Decide whether operators need real-time status updates beyond polling. |
| Data management | SQL and ACID transactions | Implement | Store tenant-scoped accepted events and enforce idempotency durably. |
| Data management | NoSQL | Learn and evaluate | Compare flexible-schema or high-scale access patterns against PostgreSQL. |
| Data management | Sharding | Learn and evaluate | Analyse tenant-based growth thresholds and the cost of cross-shard operations. |
| Data management | CQRS | Learn and evaluate | Compare separate event-write and operations-read models for dashboard scale. |
| AI/RAG | LLM API gateway | Evaluate | Centralize provider routing, credentials, quotas, and audit controls if multiple models are introduced. |
| AI/RAG | Streaming responses | Implement | Stream an AI recommendation or explanation to an operations user when it improves usability. |
| AI/RAG | Token rate limits and budgets | Implement | Enforce tenant-safe AI cost, rate, and context limits. |
| AI/RAG | Vector databases and indexing | Implement | Store and retrieve approved runbook chunks for semantic retrieval. |
| AI/RAG | Embeddings and chunking | Implement | Transform approved runbooks into traceable retrieval units. |
| AI/RAG | Hybrid search and reranking | Implement | Combine keyword and semantic retrieval, then improve relevance before prompting. |
| AI/RAG | RAG pipeline architecture | Implement | Retrieve approved sources, apply controls, create grounded answers, and cite sources. |
| AI/RAG | Context windows and token budgets | Implement | Select evidence within model limits while preserving critical incident context. |
| Agent systems | Model routing and fallback | Implement | Select an approved model by task and fail safely when a provider is unavailable. |
| Agent systems | Agent orchestration | Evaluate | Determine whether multi-step incident assistance needs an orchestrated agent rather than a bounded workflow. |
| Agent systems | Tool calling and MCP | Implement | Give the assistant narrowly scoped, audited read tools; no automatic remediation. |
| Agent systems | Prompt-injection defence and guardrails | Implement | Treat retrieved and user-provided content as untrusted and prevent unsafe tool use. |
| Agent systems | Agent tracing and observability | Implement | Trace retrieval, model, tool, latency, token, and safety decisions per request. |
| Agent systems | LLM evaluation and testing | Implement | Test relevance, citations, refusal behavior, and regression cases before release. |
| Agent systems | Sandbox execution and tenant isolation | Implement | Isolate any future code/tool execution and enforce tenant boundaries throughout AI workflows. |

## Required trade-off lens

Every pattern is assessed using its benefit, operational cost, failure modes, and
the condition that would justify its adoption. Examples: caches can be stale,
queues add delay and operational overhead, sharding complicates joins and
transactions, and retries can amplify failures without limits, jitter, and
idempotency.

## Cross-cutting subjects

These are revisited whenever relevant rather than treated as one-time topics:

- API and data security
- Tenant isolation
- Idempotency and exactly-once trade-offs
- Latency, throughput, and backpressure
- Testing strategy and test automation
- Cost, reliability, and operational trade-offs
- Documentation and rollback planning

## Current position

Sprint 0 is complete: the learner passed the scenario-based quiz with 9 out of 10.
Sprint 1 is complete: the learner passed its scenario-based quiz with 10 out of 10.
Sprint 2 may begin with teaching durable event storage and its production problem.
