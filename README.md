# ✈️ Spring Boot Flight Booking — Microservices System

A fully working microservices backend for a flight booking platform built with Spring Boot 3, Spring Cloud, Apache Kafka, PostgreSQL, Docker, and Kubernetes.

## Architecture

```
                        ┌─────────────────┐
         Client ───────▶│   API Gateway   │ :8080  (JWT validation, routing)
                        └────────┬────────┘
                                 │
          ┌──────────────────────┼──────────────────────┐
          │                      │                      │
   ┌──────▼──────┐      ┌───────▼──────┐      ┌───────▼──────┐
   │   Booking   │      │    Flight    │      │   Payment    │
   │   Service   │      │   Service   │      │   Service    │
   │   :8081     │      │   :8082     │      │   :8083      │
   └──────┬──────┘      └──────────────┘      └──────┬───────┘
          │  Kafka events                             │
          └──────────────┬────────────────────────────┘
                         ▼
                ┌─────────────────┐     ┌──────────────────┐
                │  Notification   │     │    Discovery     │
                │   Service :8084 │     │  Server (Eureka) │
                └─────────────────┘     │     :8761        │
                                        └──────────────────┘
```

## Services

| Service | Port | Tech | Responsibility |
|---|---|---|---|
| `api-gateway` | 8080 | Spring Cloud Gateway | JWT validation, routing |
| `discovery-server` | 8761 | Netflix Eureka | Service registry |
| `booking-service` | 8081 | Spring Boot + PostgreSQL + Kafka | Booking lifecycle |
| `flight-service` | 8082 | Spring Boot + PostgreSQL | Flight inventory |
| `payment-service` | 8083 | Spring Boot + PostgreSQL + Kafka | Payment processing |
| `notification-service` | 8084 | Spring Boot + Kafka + JavaMail | Email notifications |

## Quick Start

```bash
# 1. Clone the repo
git clone https://github.com/patluri-mahesh/spring-boot-flight-booking.git
cd spring-boot-flight-booking

# 2. Build all services
./mvnw clean package -DskipTests

# 3. Start everything with Docker Compose
docker-compose up --build

# 4. Verify services are up
# Eureka Dashboard:   http://localhost:8761
# API Gateway:        http://localhost:8080
```

## Sample API Calls

```bash
# Search flights
curl "http://localhost:8080/api/flights/search?origin=HYD&destination=BLR&date=2026-07-01T00:00:00&seats=2"

# Create a booking
curl -X POST http://localhost:8080/api/bookings \
  -H "Content-Type: application/json" \
  -d '{
    "flightId": 1,
    "passengerName": "Mahesh Patluri",
    "passengerEmail": "mahesh@example.com",
    "seatCount": 2
  }'

# Process payment
curl -X POST http://localhost:8080/api/payments \
  -H "Content-Type: application/json" \
  -d '{
    "bookingId": 1,
    "amount": 300.00,
    "cardNumber": "4111111111111111",
    "cardHolderName": "Mahesh Patluri",
    "expiryMonth": "12",
    "expiryYear": "2027",
    "cvv": "123"
  }'

# Cancel a booking
curl -X DELETE http://localhost:8080/api/bookings/1/cancel
```

## Key Patterns Implemented

| Pattern | Where |
|---|---|
| **API Gateway + JWT Filter** | `api-gateway/JwtAuthFilter.java` |
| **Service Discovery** | All services register with Eureka |
| **Feign Client + Circuit Breaker** | `booking-service/FlightServiceClient.java` |
| **Fallback on failure** | `FlightServiceClientFallback.java` |
| **Kafka event publishing** | `BookingService`, `PaymentService` |
| **Kafka consumer** | `NotificationService` consumers |
| **Idempotent payment** | `PaymentService.processPayment()` |
| **Global exception handler** | Each service has `GlobalExceptionHandler` |
| **Bean validation** | All request DTOs |
| **Database per service** | 4 separate PostgreSQL instances |
| **Docker Compose** | Full one-command local run |
| **Unit tests** | `BookingServiceTest.java` |

## Project Structure

```
spring-boot-flight-booking/
├── discovery-server/           # Eureka Server
├── api-gateway/                # Spring Cloud Gateway + JWT filter
├── booking-service/            # Full booking lifecycle + Kafka producer
│   └── src/main/java/com/flights/booking/
│       ├── controller/         # REST controllers
│       ├── service/            # Business logic
│       ├── entity/             # JPA entities
│       ├── repository/         # Spring Data JPA
│       ├── dto/                # Request/Response DTOs
│       ├── event/              # Kafka event models
│       ├── client/             # Feign clients
│       ├── exception/          # Global exception handling
│       └── config/             # Kafka + Security config
├── flight-service/             # Flight search + seat management
├── payment-service/            # Payment processing + Kafka producer
├── notification-service/       # Kafka consumer + email sender
├── docker-compose.yml          # Full stack local run
├── k8s/                        # Kubernetes manifests
└── docs/                       # Architecture decision records
```

## Tech Stack

- **Java 17**, **Spring Boot 3.2**, **Spring Cloud 2023**
- **Spring Cloud Gateway** — API gateway with reactive JWT filter
- **Netflix Eureka** — service discovery
- **Apache Kafka** — async event streaming between services
- **PostgreSQL** — one schema per service
- **Spring Data JPA + Hibernate** — ORM
- **Resilience4j** — circuit breaker on Feign clients
- **Spring Validation** — request bean validation
- **Micrometer + Prometheus** — metrics
- **Docker + Docker Compose** — containerization
- **Kubernetes + Helm** — production deployment

## Running Tests

```bash
cd booking-service
mvn test
```
