# AI Coding Assistant Instructions for DHS API

**Project:** Dead Hand Switch Backend API  
**Stack:** Spring Boot 3.3.6, Java 17, PostgreSQL, Redis, JWT, Quartz  
**Last Updated:** March 6, 2026

## Architecture Overview

### Layered Structure

```
Controllers (@RestController) → Services (@Service) → Repositories (Spring Data JPA) → Database
```

**Modules** (in `src/main/java/com/dhs/api/`):

- `auth/` — JWT generation, authentication, login/register
- `user/` — User profiles, check-in tracking
- `contact/` — Trusted contacts management
- `message/` — Encrypted message storage
- `switchengine/` — Core inactivity timer & trigger logic
- `notification/` — Email delivery to contacts
- `common/` — Global exception handler, utilities, DTOs

### Key Decision: JWT-Based Email Authentication

**Not** username→password. **Uses email→password** with custom `CustomUserDetailsService`:

- `DaoAuthenticationProvider` delegates to `CustomUserDetailsService.loadUserByUsername(String email)`
- Method name is convention; parameter is actually email
- `JwtTokenProvider` extracts email from token subject, not user ID
- During registration & login, both access (15 min) and refresh (7 days) tokens auto-generated

**See:** `SecurityConfig.java`, `JwtTokenProvider.java`, `CustomUserDetailsService.java`

## Critical Data Flows

### Authentication Flow

1. Register: Create user → encode password (bcrypt) → generate tokens → return tokens
2. Login: Authenticate via `AuthenticationManager` → load user → generate tokens
3. Protected requests: `JwtAuthenticationFilter` extracts token → validates → sets `SecurityContext`

### Dead Hand Switch Engine

1. User logs in → `lastCheckIn` timestamp updated
2. Quartz job runs daily: Check inactive users (lastCheckIn < now - inactivityDays)
3. If inactive: Change status to `PENDING_TRIGGER` → send warning email
4. If not cancelled in 24 hours: Send messages to all contacts, set status to `TRIGGERED`
5. **Critical:** Check inactivity on every login to reset deadline

**See:** `SwitchEngineService`, Quartz jobs in `switchengine/`

### Message Flow

1. User creates encrypted message → AES-256 encrypt → store in DB
2. On trigger: Decrypt → format with user metadata → send via email to contacts
3. Messages viewable by owner anytime; contacts only after trigger

**See:** `MessageService`, `EncryptionService`, `NotificationService`

## Essential Development Patterns

### Entity & DTO Mapping

Always maintain:

- **Entity** (`@Entity`, `@Table`) — JPA-annotated, database model
- **DTO** (no annotations) — JSON serialization, API contracts
- **Mappers/Builders** — Convert entity ↔ DTO

Example: `User` entity → `UserResponse` DTO via `UserResponse.from(user)`

### Service Layer Conventions

- Mark transactional operations with `@Transactional`
- Throw domain exceptions (`BadRequestException`, `EntityNotFoundException`) — global handler converts to HTTP 4xx/5xx
- Log at INFO level for business events, WARN for potential issues (`log.info()`, `log.warn()`)
- Return DTOs, not entities

### Repository Custom Queries

For complex queries beyond `findById()`, use `@Query` with JPQL:

```java
@Query("SELECT u FROM User u WHERE u.email = :email AND u.isActive = true")
Optional<User> findActiveByEmail(@Param("email") String email);
```

**Avoid N+1 queries**: Use `@EntityGraph` or eager loading in queries

### Request Validation

- Use Bean Validation (`@Email`, `@NotBlank`, `@Pattern`) on DTOs
- Custom validators in exception handlers for business rules
- Return `ApiResponse<T>` wrapper with status/message for all endpoints

**See:** `ApiResponse`, `GlobalExceptionHandler`

## Build & Test Execution

### Maven Build

```bash
# Standard build
mvnw clean install

# Skip tests
mvnw clean install -DskipTests

# Run tests only
mvnw test

# Build Spring Boot archive
mvnw clean package spring-boot:repackage
```

### Local Development Setup

```bash
# Start infrastructure (PostgreSQL, Redis, MailHog)
docker-compose up -d

# Run application
mvnw spring-boot:run

# Verify health
curl http://localhost:8080/actuator/health
```

### Testing Strategy

- **Unit tests**: Mock repositories, test service logic in isolation
- **Integration tests**: Use `@SpringBootTest` + test containers
- **JUnit 5 + Mockito** — `mvnw test`
- Test naming: `*Test.java` or `*Tests.java`

**Key test files to examine:**

- `src/test/java/com/dhs/api/auth/service/AuthServiceTest.java`
- `src/test/java/com/dhs/api/auth/jwt/JwtTokenProviderTest.java`
- `src/test/java/com/dhs/api/auth/service/CustomUserDetailsServiceTest.java`
- `src/test/resources/application-test.yml` (test config)

### Running Tests with Coverage

**Run all tests:**

```bash
mvnw test
```

**Run tests with JaCoCo coverage report:**

```bash
mvnw test jacoco:report
```

**View coverage report (HTML):**

- Result: `target/site/jacoco/index.html`
- Open in browser to see coverage breakdown by class/method

**Run specific test class:**

```bash
mvnw test -Dtest=AuthServiceTest
```

**Run specific test method:**

```bash
mvnw test -Dtest=AuthServiceTest#testRegisterSuccess
```

**Generate coverage report and fail if below threshold (>80%):**

```bash
mvnw test jacoco:report jacoco:check
```

**CI/CD Coverage Check** (in pom.xml, already configured):

```xml
<plugin>
  <groupId>org.jacoco</groupId>
  <artifactId>jacoco-maven-plugin</artifactId>
  <executions>
    <execution>
      <goals>
        <goal>prepare-agent</goal>
        <goal>report</goal>
        <goal>check</goal>
      </goals>
    </execution>
  </executions>
</plugin>
```

**Coverage goals per module:**

- `auth/` — 80%+ (critical for security)
- `user/` — 75%+
- `switchengine/` — 80%+ (business logic)
- `notification/` — 70%+ (external dependency issues expected)

## Configuration & Profiles

### Application Properties

Located in `src/main/resources/`:

- `application.yml` — Base config
- `application-dev.yml` — Local (PostgreSQL, Redis @ localhost)
- `application-prod.yml` — Production (env vars: DATABASE_URL, REDIS_HOST, MAIL_HOST, JWT_SECRET)

### Secrets Management

- **JWT Secret:** `${app.jwt.secret}` — Injected from config, NOT hardcoded
- **Database credentials:** Use `spring.datasource.username`, `.password`
- **Environment:** Set via Docker env vars or `.env` file

**Important:** Production secrets from environment variables only, never in version control.

## Database Migrations

**Tool:** Flyway (auto-executes on startup)

Migrations in `src/main/resources/db/migration/`:

- `V1__create_users_table.sql`
- `V2__create_contacts_table.sql`
- `V3__create_messages_table.sql`
- `V4__create_switch_config_table.sql`
- `V5__create_delivery_and_activity_log.sql`
- etc.

**Rules:**

- Version numbers sequential (`V1`, `V2`, ...)
- Use double underscore `__` before description
- Idempotent (safe to re-run)
- Never modify existing scripts; create new version

## External Service Integration

### Email (Spring Mail)

- Configured via `spring.mail.*` properties
- **Dev:** MailHog (localhost:1025), view UI at http://localhost:8025
- **Prod:** Real SMTP (SendGrid, AWS SES, etc.)

### Redis (Caching)

- Session storage (future)
- Quartz job data store (configured in `application.yml`)
- Cache abstraction (optional, not heavily used in MVP)

### Quartz Scheduler

- Jobs in `switchengine/` package
- Triggers daily check for inactive users
- Checks 24-hour trigger window
- Data stored in Redis (dev) or PostgreSQL (prod)

## File Structure Best Practices

New features should follow this tree:

```
feature/
├── controller/
│   └── FeatureController.java
├── dto/
│   ├── CreateFeatureRequest.java
│   └── FeatureResponse.java
├── entity/
│   └── Feature.java
├── repository/
│   └── FeatureRepository.java
├── service/
│   └── FeatureService.java
```

Then register in `SecurityConfig` and `application.yml` if needed.

## Common Gotchas & Solutions

| Gotcha                               | Solution                                                                           |
| ------------------------------------ | ---------------------------------------------------------------------------------- |
| Token doesn't include email subject  | JwtTokenProvider sets `subject(email)`, not userId — this is intentional           |
| User lookup fails after registration | `CustomUserDetailsService.loadUserByUsername()` expects email parameter            |
| Quartz jobs not running              | Ensure Redis is running, check `spring.quartz.properties` in `application-dev.yml` |
| Message encryption fails             | Verify AES-256 key in application properties; key must be exactly 256 bits         |
| Flyway migration conflicts           | Delete conflicting migration file, create new `V(n+1)__.sql` script                |

## Code Review Checklist for PRs

- [ ] DTOs used for API requests/responses (not entities)
- [ ] Services marked `@Transactional` where modifying data
- [ ] Repository queries use `@NamedQuery` or `@Query` JPQL (not SQL)
- [ ] Exceptions thrown are domain-specific (not generic)
- [ ] Logging added for business events (login, registration, trigger)
- [ ] New endpoints documented in comments (`@param`, `@return`)
- [ ] Database migration script added (if schema changes)
- [ ] Test coverage > 80% for service layer

## Reference Documentation

- **Architecture deep-dive:** `TECHNICAL_ARCHITECTURE.md`
- **API contracts:** `MVP_SPECIFICATION.md`
- **Implementation details:** `implementation_plan.md.resolved`
- **Quick commands:** `QUICK_START.md`
- **Swagger UI:** http://localhost:8080/api/v1/swagger-ui.html (after running)

## Git Workflow (As Observed)

```bash
# Create feature branch
git checkout -b <name>/feature-name

# Example branch naming
git checkout -b svats/auth
git checkout -b svats/switch-engine

# Commit with clear messages
git commit -m "feat(auth): implement email-based JWT authentication"

# Follow conventional commits: feat|fix|docs|test|refactor|chore
```
