# Sprint 1 — API Foundation

## Status

Complete. The user reported successful manual Postman checks, six passing automated tests, and a 10/10 score on the Sprint 1 quiz. Cloud deployment remains unverified.

## Exercise 1: Receive a request safely

The controller maps `POST /api/v1/events` to a request DTO. Bean validation rejects blank or missing `eventType`, `source`, and `eventId` with HTTP 400 and field errors. A valid request returns HTTP 503 with `EVENT_INGESTION_NOT_AVAILABLE`: no event is stored or durably accepted. No source authentication, signature verification, idempotency, or processing is implemented yet.

Spring Boot Actuator exposes `/actuator/health` for application health. The health check does not establish that durable ingestion works.

The configured default HTTP port is 7070. The user confirmed the health endpoint at `http://localhost:7070/actuator/health` works locally.

The tests cover health, a missing event ID, and the non-acceptance response for a valid request; the user reported all passing. The learner passed the Sprint 1 scenario-based quiz with 10/10.

## Exercise 2: Unreadable request bodies

Spring converts the request body to `EventRequest` before field validation or the controller method runs. A missing, malformed, or incompatible body can raise `HttpMessageNotReadableException`. The exception handler returns HTTP 400 with `INVALID_REQUEST_BODY` and a generic message instead of exposing parsing details. Separate tests cover malformed JSON and an empty body; the user reported them passing as part of the six-test suite.

## Exercise 3: Service boundary and dependency injection

`EventService` reports that ingestion is unavailable until durable storage is implemented. Spring discovers it through `@Service` and supplies it to `EventController` through the controller constructor. The service returns an application-level availability value; the controller translates it into HTTP 503. The service does not process or store the request. A plain JUnit test checks the service result and the existing integration test checks the HTTP response. The user reported 6 tests run, 0 failures, 0 errors, and 0 skipped, and subsequently shared the expected response body from Postman. The Postman status code was not included in the shared result.
