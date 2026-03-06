# DHS API — Dead Hand Switch Backend

A Spring Boot REST API for the Dead Hand Switch application.

## Tech Stack
- **Java 17** + **Spring Boot 3.3.6**
- **PostgreSQL 16** (primary database)
- **Redis 7** (caching & job queues)
- **Spring Security + JWT** (authentication)
- **Flyway** (database migrations)
- **Quartz Scheduler** (timer/trigger jobs)

## Prerequisites
- Java 17+
- Docker & Docker Compose

## Quick Start

### 1. Start Infrastructure
```bash
docker-compose up -d
```
This starts PostgreSQL, Redis, and MailHog (for email testing).

### 2. Run the API
```bash
./mvnw spring-boot:run
```
Or on Windows:
```bash
mvnw.cmd spring-boot:run
```

### 3. Access
- **API**: http://localhost:8080/api/v1
- **Swagger UI**: http://localhost:8080/api/v1/swagger-ui.html
- **MailHog UI**: http://localhost:8025 (view sent emails)

## API Endpoints

### Auth
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/v1/auth/register` | Register |
| POST | `/api/v1/auth/login` | Login |
| POST | `/api/v1/auth/refresh` | Refresh token |

### Users
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/v1/users/me` | Get profile |
| PUT | `/api/v1/users/me` | Update profile |
| POST | `/api/v1/users/me/check-in` | Manual check-in |

### Contacts
| GET/POST/PUT/DELETE | `/api/v1/contacts` | CRUD |

### Messages
| GET/POST/PUT/DELETE | `/api/v1/messages` | CRUD |

### Switch
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/v1/switch/status` | Timer status |
| PUT | `/api/v1/switch/config` | Update settings |
| POST | `/api/v1/switch/arm` | Arm switch |
| POST | `/api/v1/switch/disarm` | Disarm |
| POST | `/api/v1/switch/trigger` | Manual trigger (24h delay) |
| POST | `/api/v1/switch/cancel-trigger` | Cancel trigger |

## Project Structure
```
src/main/java/com/dhs/api/
├── auth/        → Authentication (JWT, login, register)
├── user/        → User profiles
├── contact/     → Trusted contacts
├── message/     → Encrypted messages/wishes
├── switchengine/ → Dead hand timer logic
├── notification/ → Email delivery
├── storage/     → File uploads (S3)
├── config/      → Security, CORS, Redis configs
└── common/      → Exceptions, DTOs, utilities
```
