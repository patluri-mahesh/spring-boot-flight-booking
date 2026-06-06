# Architecture Decision Records

## ADR-001: Database per Service

**Status:** Accepted

**Context:** Services need to evolve independently.

**Decision:** Each service has its own PostgreSQL database. Cross-service data queries happen through APIs or events, never direct DB calls.

**Consequence:** Eventual consistency. Requires saga pattern for distributed transactions.

---

## ADR-002: Choreography Saga for Booking

**Status:** Accepted

**Flow:**
1. `booking-service` creates booking → publishes `BOOKING_CREATED` to Kafka
2. `payment-service` processes payment → publishes `PAYMENT_SUCCESS` or `PAYMENT_FAILED`
3. `booking-service` listens and confirms or cancels booking
4. `notification-service` listens to all events and sends emails

No central orchestrator — each service reacts to events it cares about.

---

## ADR-003: JWT Validation at Gateway

**Status:** Accepted

**Decision:** API Gateway validates JWT on every inbound request. Downstream services receive user identity via `X-User-Name` and `X-User-Role` headers. They trust the gateway — no duplicate auth logic.

---

## ADR-004: Resilience4j Circuit Breaker on Feign Clients

**Status:** Accepted

**Decision:** `booking-service` calls `flight-service` via Feign. A fallback is registered — if flight-service is down, the booking fails fast with a clear error instead of hanging. Circuit opens after 50% failure rate over 10 calls.
