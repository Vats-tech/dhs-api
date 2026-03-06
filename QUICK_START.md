# DHS API — Quick Reference Guide

**For:** Developers starting on this project  
**Length:** 10-15 minutes to read  
**Last Updated:** March 1, 2026

---

## What is DHS?

**Dead Hand Switch** - A safety app that delivers encrypted messages to loved ones if the user doesn't check in for a configurable period (default: 30 days).

### Simple Flow

```
User creates message + designates contacts
    ↓
User arms the switch + logs in regularly (check-in)
    ↓
If user doesn't log in for 30 days:
  - System sends warning email (5 days before deadline)
  - At deadline: Delivers encrypted messages to all contacts
    ↓
User can manually trigger (with 24-hour safety delay)
```

---

## Technology Stack (Quick)

| Layer          | Technology                              |
| -------------- | --------------------------------------- |
| **Backend**    | Java 17 + Spring Boot 3.3.6             |
| **Database**   | PostgreSQL 16                           |
| **Cache**      | Redis 7                                 |
| **Auth**       | JWT + Spring Security                   |
| **Scheduling** | Quartz (hourly jobs)                    |
| **Encryption** | AES-256 (messages) + bcrypt (passwords) |
| **Email**      | SendGrid / SMTP                         |
| **API Docs**   | Swagger / OpenAPI                       |

---

## Project Structure

```
dhs-api/
├── config/              → Security, CORS, Redis, Quartz configs
├── auth/                → Login, register, JWT logic
├── user/                → User profile, check-in
├── contact/             → Trusted contacts management
├── message/             → Encrypted messages, storage
├── switchengine/        → Dead hand switch logic & state machine
├── notification/        → Email delivery, notification templates
├── common/              → Shared DTOs, exceptions, utilities
└── resources/
    ├── application.yml  → Main config (ports, JWT, etc.)
    ├── application-dev.yml
    ├── application-prod.yml
    └── db/migration/    → Flyway SQL scripts (V1-V5)
```

---

## Key Concepts

### 1. User Registration & Authentication

- **Endpoint:** POST `/auth/register`
- **Returns:** JWT access token + refresh token
- **Side effect:** Auto-creates `switch_config` with defaults (30-day timer)
- **Security:** Password must be 8+ chars with uppercase, lowercase, digit, special char

### 2. Check-in Mechanism

- **Happens:** On login OR manual `POST /users/me/check-in`
- **Updates:** `users.last_check_in` timestamp
- **Recalculates:** `switch_config.next_deadline`
- **Example:** If you check-in on March 1, deadline = March 31

### 3. Dead Hand Switch Engine

- **States:** DISARMED → ARMED → WARNING_SENT → TRIGGERED (or PENDING_TRIGGER for manual)
- **Monitoring:** Quartz job runs hourly to check deadlines
- **Warning:** Sent 5 days before deadline
- **Trigger:** At deadline (automatic) OR manual with 24-hour delay
- **Safety:** Manual trigger can be cancelled anytime within 24h

### 4. Messages & Encryption

- **Storage:** Text encrypted with AES-256 at rest
- **Encryption Key:** Derived from user's password + user ID
- **Decryption:** Only owner can read before trigger; contacts read after trigger
- **Recipients:** Each message can have multiple contacts
- **Status:** Messages marked as `is_enabled` (can disable before trigger)

### 5. Email Notifications

- **Templates:** 8 types (welcome, warning, trigger-confirm, delivery, etc.)
- **Service:** SendGrid (production) or MailHog (dev)
- **Retries:** Failed emails retry 3 times (every 15 min)
- **Tracking:** Every delivery logged with status + timestamp

### 6. Database Schema (7 Tables)

| Table                | Purpose                                       |
| -------------------- | --------------------------------------------- |
| `users`              | User profiles, credentials, last_check_in     |
| `switch_config`      | Timer settings, status, deadlines             |
| `contacts`           | Trusted contacts (name, email, relationship)  |
| `messages`           | Encrypted message content, metadata           |
| `message_recipients` | Maps messages to contacts (many-to-many)      |
| `delivery_log`       | Tracks email delivery per message per contact |
| `activity_log`       | Audit trail (logins, actions, IP)             |

---

## Core API Endpoints (Quick Reference)

### Authentication

```
POST   /auth/register          → Create account
POST   /auth/login             → Get JWT tokens
POST   /auth/refresh           → New access token
POST   /auth/forgot-password   → Password reset email
POST   /auth/reset-password    → Complete password reset
```

### User Profile

```
GET    /users/me               → Get profile
PUT    /users/me               → Update profile
POST   /users/me/check-in      → Manual check-in
DELETE /users/me               → Delete account
```

### Contacts

```
GET    /contacts               → List your contacts
POST   /contacts               → Add contact
PUT    /contacts/{id}          → Update contact
DELETE /contacts/{id}          → Remove contact
```

### Messages

```
GET    /messages               → List your messages
POST   /messages               → Create encrypted message
GET    /messages/{id}          → Read message (decrypted)
PUT    /messages/{id}          → Update message
DELETE /messages/{id}          → Delete message
POST   /messages/{id}/recipients → Assign recipients
```

### Switch Control

```
GET    /switch/status          → Current timer status
PUT    /switch/config          → Change inactivity days (7-365)
POST   /switch/arm             → Start monitoring
POST   /switch/disarm          → Stop monitoring
POST   /switch/trigger         → Manual trigger (24h delay)
POST   /switch/cancel-trigger  → Cancel pending trigger
```

---

## Security Essentials

### JWT Tokens

- **Access Token:** Valid 15 minutes (for API requests)
- **Refresh Token:** Valid 7 days (to get new access token)
- **Header:** `Authorization: Bearer <token>`
- **Validation:** Signature, expiration, issuer check

### Password Storage

- **Algorithm:** bcrypt (12 rounds)
- **Reset:** 1-hour token, single-use, emailed
- **Strength:** 8+ chars, mixed case, digit, special char

### Message Encryption

```
Plaintext → AES-256-CBC(key = SHA256(password + userId), IV = random) → Ciphertext
```

### Best Practices

- ✅ Verify ownership before allowing access
- ✅ Hash sensitive data in logs
- ✅ Validate all input (size, type, format)
- ✅ Use HTTPS in production (TLS 1.3)
- ✅ Rotate secrets periodically

---

## Development Workflow

### 1. Start Services

```bash
# Start PostgreSQL, Redis, MailHog (local dev)
docker-compose up -d

# Verify services
docker-compose ps
```

### 2. Run API

```bash
# Option A: Via Maven
./mvnw spring-boot:run

# Option B: Build and run jar
./mvnw clean package
java -jar target/dhs-api-0.0.1-SNAPSHOT.jar
```

### 3. Access UI

- **API:** http://localhost:8080/api/v1
- **Swagger:** http://localhost:8080/api/v1/swagger-ui.html
- **MailHog:** http://localhost:8025 (see test emails)
- **Database:** localhost:5432 (dhs_user / dhs_password)

### 4. Test Auth Flow

```bash
# Register
curl -X POST http://localhost:8080/api/v1/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "email": "test@example.com",
    "password": "SecurePass123!",
    "fullName": "Test User"
  }'

# Login
curl -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "test@example.com",
    "password": "SecurePass123!"
  }'

# Use access token for subsequent requests
curl -X GET http://localhost:8080/api/v1/users/me \
  -H "Authorization: Bearer <token>"
```

---

## Quartz Jobs

### Job 1: Deadline Check (Every Hour)

```
Triggered: "0 0 * * * ?" (hourly at :00)
Does:
  - Check for users with expired deadlines
  - Send warning emails (5 days before)
  - Trigger message delivery (at deadline)
  - Update switch status
```

### Job 2: Retry Failed Emails (Every 15 Minutes)

```
Triggered: "0 */15 * * * ?" (every 15 minutes)
Does:
  - Find failed deliveries (status = FAILED, retry_count < 3)
  - Attempt resend
  - Update retry count
```

### Job 3: Cleanup (Daily at 2 AM)

```
Triggered: "0 0 2 * * ?" (daily at 02:00)
Does:
  - Delete activity logs older than 90 days
  - Clear old Redis sessions
  - Vacuum database
```

---

## Common Scenarios & Solutions

### Scenario 1: User Wants to Change Timer (30 days → 45 days)

```
PUT /switch/config
{
  "inactivityDays": 45,
  "warningDaysBefore": 5
}
```

✓ Auto-recalculates `next_deadline`

### Scenario 2: User Manually Triggers Switch

```
POST /switch/trigger
{
  "password": "SecurePass123!",
  "reason": "Personal emergency"
}
```

- Status = PENDING_TRIGGER
- Quartz job runs after 24 hours
- User can cancel within 24h window
- ✓ 24-hour safety buffer

### Scenario 3: User Cancels Pending Trigger

```
POST /switch/cancel-trigger
{
  "password": "SecurePass123!"
}
```

✓ Status reverts to ARMED, no messages sent

### Scenario 4: User Creates Multi-Recipient Message

```
POST /messages
{
  "title": "My Will",
  "content": "This will be encrypted...",
  "recipients": ["contact-id-1", "contact-id-2", "contact-id-3"]
}
```

✓ All contacts receive message at trigger time

### Scenario 5: Email Delivery Fails

- First retry: 15 minutes later
- Second retry: 30 minutes later
- Third retry: 45 minutes later
- After 3 failures: status = FAILED
- Admin alert sent

---

## Important Constraints

### User Limits

- Max 50 contacts per user
- Max 500 messages per user
- Max 100MB file (per file, v2 feature)
- Max 500MB total (per user, v2 feature)

### Timer Limits

- Minimum: 7 days
- Maximum: 365 days
- Default: 30 days

### Message Limits

- Max 50,000 characters per message
- MVP: Text only
- v2: Attachments + video

### Email Retry Policy

- Max 3 retry attempts
- Delay: 15 minutes between retries
- Final failure: manual intervention needed

---

## Testing Your Code

### Unit Tests

```bash
./mvnw test
```

### Specific Test Class

```bash
./mvnw test -Dtest=UserServiceTest
```

### With Coverage Report

```bash
./mvnw test jacoco:report
# Report: target/site/jacoco/index.html
```

### Key Test Patterns

- Mock repositories with `@MockBean`
- Use `@Transactional` for integration tests
- Test both happy path + error cases
- Verify state changes (database, objects)

---

## Common Errors & Solutions

| Error                                | Cause                                | Solution                                            |
| ------------------------------------ | ------------------------------------ | --------------------------------------------------- |
| `Connection refused: localhost:5432` | PostgreSQL not running               | `docker-compose up -d postgres`                     |
| `Invalid JWT token`                  | Token expired or malformed           | Use refresh endpoint or login again                 |
| `Password must contain uppercase`    | Weak password                        | Use 8+ chars with mixed case + digit + special char |
| `Contact not found`                  | Wrong contact ID or not your contact | Verify ID and ownership                             |
| `Switch already armed`               | Already in ARMED state               | Disarm first, then re-arm                           |
| `Cannot cancel trigger`              | Trigger already expired (>24h)       | Manual trigger can only be cancelled within 24h     |

---

## Files to Know

### Configuration Files

- `pom.xml` - Maven dependencies
- `application.yml` - Base config (ports, JPA, Flyway)
- `application-dev.yml` - Dev-specific (local DB)
- `application-prod.yml` - Prod-specific (env vars)

### Migrations (Order Matters)

- `V1__create_users_table.sql`
- `V2__create_contacts_table.sql`
- `V3__create_messages_table.sql`
- `V4__create_switch_config_table.sql`
- `V5__create_delivery_and_activity_log.sql`

### Key Classes

- `DhsApplication.java` - Entry point
- `SecurityConfig.java` - Auth configuration
- `JwtTokenProvider.java` - JWT logic
- `UserService.java` - User business logic
- `SwitchService.java` - Switch engine logic
- `NotificationService.java` - Email handling

---

## Environment Variables (Production)

```bash
# Database
DB_HOST=postgres.example.com
DB_PORT=5432
DB_NAME=deadhandswitch
DB_USER=dhs_user
DB_PASSWORD=<secure>

# JWT & Security
JWT_SECRET=<256-bit-base64-key>
ENCRYPTION_SECRET=<256-bit-key>

# Email
SENDGRID_API_KEY=<sendgrid-key>

# Redis
REDIS_HOST=redis.example.com
REDIS_PORT=6379

# Application
APP_ENV=production
CORS_ORIGINS=https://app.deadhandswitch.com
```

---

## Next Steps

1. **Read:** `MVP_SPECIFICATION.md` (comprehensive docs)
2. **Setup:** Run Docker Compose + start API
3. **Test:** Use Swagger UI to test endpoints
4. **Code:** Follow development phases (Phase 2 next: Auth)
5. **Deploy:** Use Dockerfile + Docker Compose for dev/prod

---

## Key Contacts & Resources

- **Documentation:** See `README.md` and `MVP_SPECIFICATION.md`
- **Architecture:** Check diagrams in specification
- **Troubleshooting:** See "Common Errors" section above
- **Security Issues:** Report responsibly to security@deadhandswitch.com

---

**Happy coding! 🚀**
