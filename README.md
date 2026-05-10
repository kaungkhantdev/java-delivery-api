# Delivery API

A RESTful food delivery backend built with Spring Boot 3.2 and Java 21. Supports the full delivery lifecycle — from restaurant browsing and order placement through driver assignment and real-time delivery tracking.

## Tech Stack

| Layer | Technology |
|---|---|
| Runtime | Java 21, Spring Boot 3.2 |
| Database | PostgreSQL 16 + Flyway migrations |
| Cache | Redis 7 |
| Security | Spring Security + JWT (JJWT 0.12) |
| Messaging | Spring Application Events |
| Real-time | WebSocket |
| Mail | Spring Mail (MailHog in dev) |
| Docs | SpringDoc OpenAPI / Swagger UI |
| Mapping | MapStruct 1.5 |
| Testing | JUnit 5, Testcontainers |
| Build | Maven 3.9 |
| Container | Docker, Docker Compose |

## Project Structure

```
src/main/java/com/delivery/api/
├── config/          # Security, CORS, app properties
├── domain/
│   ├── auth/        # Login & registration
│   ├── user/        # User entity, roles
│   ├── restaurant/  # Restaurant CRUD
│   ├── menu/        # Menu item management
│   ├── order/       # Order placement & lifecycle
│   ├── driver/      # Driver management & location
│   └── delivery/    # Delivery tracking
├── infrastructure/
│   ├── cache/       # Redis cache service
│   ├── mail/        # Email notifications
│   └── messaging/   # Notification publisher
├── security/jwt/    # JWT filter, provider, properties
└── shared/          # Audit base entity, exceptions, responses, GeoUtils
```

## Roles

| Role | Description |
|---|---|
| `CUSTOMER` | Browse restaurants, place and track orders |
| `RESTAURANT_OWNER` | Manage restaurants/menus, confirm and prepare orders |
| `DRIVER` | Accept deliveries, update pickup and delivery status |
| `ADMIN` | Full access to all resources |

## API Endpoints

All routes are prefixed with `/api/v1`.

### Auth

| Method | Path | Access |
|---|---|---|
| `POST` | `/auth/register` | Public |
| `POST` | `/auth/login` | Public |

### Restaurants

| Method | Path | Access |
|---|---|---|
| `POST` | `/restaurants` | `RESTAURANT_OWNER` |
| `GET` | `/restaurants` | Public |
| `GET` | `/restaurants/{id}` | Public |
| `PUT` | `/restaurants/{id}` | `RESTAURANT_OWNER` |
| `DELETE` | `/restaurants/{id}` | `RESTAURANT_OWNER`, `ADMIN` |

### Menu Items

| Method | Path | Access |
|---|---|---|
| `POST` | `/restaurants/{restaurantId}/menu-items` | `RESTAURANT_OWNER` |
| `GET` | `/restaurants/{restaurantId}/menu-items` | Public |
| `PUT` | `/restaurants/{restaurantId}/menu-items/{id}` | `RESTAURANT_OWNER` |
| `DELETE` | `/restaurants/{restaurantId}/menu-items/{id}` | `RESTAURANT_OWNER` |

### Orders — Customer

| Method | Path | Description |
|---|---|---|
| `POST` | `/orders` | Place an order |
| `GET` | `/orders` | My order history (paginated) |
| `GET` | `/orders/{id}` | Single order detail |
| `PATCH` | `/orders/{id}/cancel` | Cancel an order |

### Orders — Restaurant Owner

| Method | Path | Description |
|---|---|---|
| `GET` | `/restaurant-owner/restaurants/{restaurantId}/orders` | List restaurant orders |
| `PATCH` | `/restaurant-owner/orders/{id}/confirm` | Confirm order |
| `PATCH` | `/restaurant-owner/orders/{id}/preparing` | Mark as preparing |
| `PATCH` | `/restaurant-owner/orders/{id}/ready` | Mark ready for pickup, triggers driver search |

### Orders — Driver

| Method | Path | Description |
|---|---|---|
| `GET` | `/driver/orders` | My assigned orders |
| `PATCH` | `/driver/orders/{id}/picked-up` | Mark picked up |
| `PATCH` | `/driver/orders/{id}/on-the-way` | Mark on the way |
| `PATCH` | `/driver/orders/{id}/delivered` | Mark delivered |

### Orders — Admin

| Method | Path | Description |
|---|---|---|
| `GET` | `/admin/orders` | All orders (paginated) |

### Delivery Tracking

| Method | Path | Access |
|---|---|---|
| `GET` | `/orders/{orderId}/tracking` | `CUSTOMER`, `ADMIN` |

### Drivers

| Method | Path | Access |
|---|---|---|
| `POST` | `/drivers` | `ADMIN` |
| `GET` | `/drivers/{id}` | `ADMIN` |
| `PATCH` | `/drivers/{id}/location` | `DRIVER` |
| `PATCH` | `/drivers/{id}/status` | `DRIVER`, `ADMIN` |

## Order Status Flow

```
PENDING → CONFIRMED → PREPARING → READY_FOR_PICKUP
       → CANCELLED (by customer, before pickup)

READY_FOR_PICKUP → PICKED_UP → ON_THE_WAY → DELIVERED
```

## Delivery Fee Calculation

Fees are calculated using the Haversine formula via `GeoUtils`:

- Base fee: **25 THB**
- Per km: **5 THB**
- Max delivery radius: **20 km**
- Driver search radius: **5 km**

## Getting Started

### Prerequisites

- Java 21
- Maven 3.9+
- Docker & Docker Compose

### 1. Start infrastructure

```bash
docker compose -f docker/docker-compose.yml up -d
```

This starts PostgreSQL (port 5432), Redis (port 6379), and MailHog (SMTP 1025, UI 8025).

### 2. Configure environment

```bash
cp .env.example .env
# Edit .env as needed
```

| Variable | Default | Description |
|---|---|---|
| `DB_USERNAME` | `postgres` | Database username |
| `DB_PASSWORD` | `postgres` | Database password |
| `REDIS_HOST` | `localhost` | Redis hostname |
| `REDIS_PORT` | `6379` | Redis port |
| `JWT_SECRET` | *(see .env.example)* | HS256 signing secret (min 32 bytes) |
| `MAIL_HOST` | `localhost` | SMTP host |
| `MAIL_PORT` | `1025` | SMTP port |
| `CORS_ORIGINS` | `http://localhost:3000` | Allowed CORS origins |

### 3. Run the application

```bash
./mvnw spring-boot:run
```

The API is available at `http://localhost:8080/api/v1`.

### 4. API Documentation

Swagger UI: `http://localhost:8080/api/v1/swagger-ui.html`

MailHog UI: `http://localhost:8025`

## Running Tests

```bash
./mvnw test
```

Tests use Testcontainers to spin up a real PostgreSQL instance — no manual database setup required.

## Docker Build

```bash
docker build -f docker/Dockerfile -t delivery-api .
docker run -p 8080:8080 --env-file .env delivery-api
```

The Dockerfile uses a multi-stage build: Maven compiles in the builder stage, and the final image runs on a minimal `eclipse-temurin:21-jre-alpine` base as a non-root user.
