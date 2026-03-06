# DHS API — Complete MVP Specification Document

**Version:** 1.0  
**Date:** March 1, 2026  
**Status:** Ready for Development  
**Project:** Dead Hand Switch (DHS) Backend API

---

## Table of Contents

1. [Executive Summary](#executive-summary)
2. [Project Overview & Vision](#project-overview--vision)
3. [Technology Stack](#technology-stack)
4. [System Architecture](#system-architecture)
5. [Database Design](#database-design)
6. [API Specification](#api-specification)
7. [Authentication & Security](#authentication--security)
8. [Dead Hand Switch Engine Logic](#dead-hand-switch-engine-logic)
9. [Notification System](#notification-system)
10. [Scheduler & Background Jobs](#scheduler--background-jobs)
11. [File Management & Storage](#file-management--storage)
12. [Error Handling & Logging](#error-handling--logging)
13. [Configuration & Environment](#configuration--environment)
14. [Testing Strategy](#testing-strategy)
15. [Deployment & DevOps](#deployment--devops)
16. [Development Phases](#development-phases)
17. [Future Enhancements (v2+)](#future-enhancements-v2)

---

## Executive Summary

**DHS** is a "dead man's switch" application that enables users to store confidential messages, documents, and wishes. If a user becomes inactive (fails to check-in) for a configurable period (default: 30 days), the system automatically delivers these messages to designated trusted contacts.

### Key Features (MVP)

- ✅ User registration and JWT-based authentication
- ✅ User profile management and check-in tracking
- ✅ Trusted contacts management
- ✅ Text-based encrypted messages
- ✅ Configurable inactivity timer with warning notifications
- ✅ Safe 24-hour trigger delay with password confirmation
- ✅ Email notifications to contacts upon trigger
- ✅ Activity logging and audit trail
- ✅ Comprehensive API documentation (Swagger)
- ✅ Security: AES-256 message encryption, bcrypt password hashing, JWT tokens

### Success Metrics

- API response time: < 200ms (p99)
- Uptime: 99.9%
- Email delivery rate: > 99%
- All critical features covered with unit tests (> 80% coverage)

---

## Project Overview & Vision

### Problem Statement

Users have valuable information, wishes, or digital legacies they want to ensure reach their loved ones in case of unexpected circumstances. Current solutions lack security, transparency, or ease of use.

### Solution

A simple, secure platform where users can:

1. Store encrypted messages/wishes
2. Designate trusted contacts
3. Set up an automatic "dead man's switch" timer
4. Rest assured messages will be delivered if they become inactive

### User Personas

| Persona              | Description                     | Use Case                             |
| -------------------- | ------------------------------- | ------------------------------------ |
| **Individual User**  | Ages 25-65, tech-savvy          | Wants to store wishes for family     |
| **Executor/Contact** | Trusted person (spouse, lawyer) | Receives messages and acts on them   |
| **Administrator**    | System operator                 | Monitors system health, user reports |

### Core Business Rules

| Rule                      | Details                                                    |
| ------------------------- | ---------------------------------------------------------- |
| **Inactivity Period**     | Default: 30 days, configurable (min 7, max 365)            |
| **Check-in Mechanism**    | Automatic on login; manual endpoint available              |
| **Warning Notification**  | Sent 5 days before deadline (configurable)                 |
| **Manual Trigger Safety** | 24-hour delay + password confirmation + cancellable        |
| **Message Encryption**    | AES-256 at rest; decrypted only for owner or after trigger |
| **Contact Verification**  | NOT required (privacy first, v2 may add optional)          |
| **Message Types (MVP)**   | Text only; v2 will add attachments, video                  |

---

## Technology Stack

### Backend

| Component  | Technology            | Version | Purpose                  |
| ---------- | --------------------- | ------- | ------------------------ |
| Runtime    | Java                  | 17 LTS  | Language                 |
| Framework  | Spring Boot           | 3.3.6   | Web framework            |
| ORM        | Hibernate + JPA       | 6.4+    | Database mapping         |
| Security   | Spring Security + JWT | 6.2+    | Authentication           |
| Validation | Bean Validation       | 3.0     | Input validation         |
| Migration  | Flyway                | 10+     | Schema versioning        |
| Scheduler  | Quartz                | 2.5+    | Background jobs          |
| Email      | Spring Mail           | 3.3.6   | Email delivery           |
| Caching    | Redis                 | 7       | Session cache, job queue |

### Data Layer

| Component  | Technology | Version  | Purpose         |
| ---------- | ---------- | -------- | --------------- |
| Primary DB | PostgreSQL | 16       | Relational data |
| Cache      | Redis      | 7-alpine | Session/cache   |
| Migrations | Flyway     | 10+      | DDL tracking    |

### Utilities

| Component | Technology        | Version | Purpose            |
| --------- | ----------------- | ------- | ------------------ |
| Build     | Maven             | 3.9+    | Build automation   |
| JSON      | Jackson           | 2.18+   | Serialization      |
| JWT       | jjwt              | 0.12.6  | Token handling     |
| API Docs  | SpringDoc OpenAPI | 2.7.0   | Swagger UI         |
| Logging   | SLF4J + Logback   | 2.0+    | Structured logging |
| Testing   | JUnit 5           | 5.10+   | Unit tests         |
| Mocking   | Mockito           | 5.2+    | Test mocks         |

### DevOps

| Component        | Technology     | Purpose                    |
| ---------------- | -------------- | -------------------------- |
| Containerization | Docker         | Container images           |
| Orchestration    | Docker Compose | Local development          |
| CI/CD            | GitHub Actions | (Future) Automated testing |
| Monitoring       | (TBD)          | (Future) Health checks     |

---

## System Architecture

### High-Level Architecture Diagram

```
┌─────────────────────────────────────────────────────────────────┐
│                        Frontend (React SPA)                      │
│                    (Future Development - v2)                     │
└────────────────────────┬────────────────────────────────────────┘
                         │
                    HTTP(S) REST
                         │
         ┌───────────────┴───────────────┐
         │                               │
    ┌────▼──────────────────────────────┴─────┐
    │   Spring Boot API (Port 8080)            │
    │  ┌──────────────────────────────────┐   │
    │  │  JWT Authentication Filter       │   │
    │  └────────────────┬─────────────────┘   │
    │                   │                      │
    │  ┌────────────────▼─────────────────┐   │
    │  │    REST Controllers               │   │
    │  │  - Auth                           │   │
    │  │  - User                           │   │
    │  │  - Contact                        │   │
    │  │  - Message                        │   │
    │  │  - Switch                         │   │
    │  │  - File                           │   │
    │  └────────────────┬─────────────────┘   │
    │                   │                      │
    │  ┌────────────────▼─────────────────┐   │
    │  │    Service Layer                  │   │
    │  │  - UserService                    │   │
    │  │  - MessageService                 │   │
    │  │  - SwitchService                  │   │
    │  │  - NotificationService            │   │
    │  │  - EncryptionService              │   │
    │  └────────────────┬─────────────────┘   │
    │                   │                      │
    │  ┌────────────────▼─────────────────┐   │
    │  │    Repository Layer (JPA)         │   │
    │  │  - UserRepository                 │   │
    │  │  - MessageRepository              │   │
    │  │  - ContactRepository              │   │
    │  │  - SwitchConfigRepository         │   │
    │  │  - DeliveryLogRepository          │   │
    │  └────────────────┬─────────────────┘   │
    │                   │                      │
    └───────────────────┼──────────────────────┘
                        │
        ┌───────────────┼───────────────┐
        │               │               │
    ┌───▼───┐       ┌───▼────┐     ┌───▼───┐
    │  PG   │       │ Redis  │     │Quartz │
    │  16   │       │   7    │     │Sched. │
    └───────┘       └───┬────┘     └───┬───┘
                        │              │
                ┌───────▼──────────────▼──┐
                │  Background Jobs        │
                │  - Deadline Scanner     │
                │  - Trigger Executor     │
                │  - Email Sender         │
                └───────────────┬─────────┘
                                │
                        ┌───────▼────────┐
                        │  SendGrid/SMTP │
                        │  Email Service │
                        └────────────────┘
```

### Component Interaction Flow

#### User Registration & Login Flow

```
User → POST /auth/register → AuthController
      → AuthService (validate, hash password, create user)
      → UserRepository (save user)
      → SwitchConfigRepository (create default config)
      → JwtTokenProvider (generate tokens)
      → Response: JWT + Refresh Token
```

#### Check-in & Timer Update Flow

```
User → POST /users/me/check-in OR Login
     → UserService.updateLastCheckIn()
     → UserRepository.save()
     → SwitchService.updateNextDeadline()
     → SwitchConfigRepository.save()
     → Redis cache invalidated
     → Response: Updated switch status
```

#### Dead Hand Switch Trigger Flow

```
[Quartz Job: Runs hourly]
      → SwitchRepository.findAll(status=ARMED, nextDeadline <= now)
      → For each user: Mark status = WARNING_SENT
      → Send warning email to user
      ↓ (5 days later)
      → Status changes to ARMED
      ↓ (At deadline)
      → Status = TRIGGERED
      → Load all messages for user
      → For each message & contact: Create delivery job
      → Send emails with decrypted content
      → Update delivery_log with status=SENT
      → Quartz job completes
```

---

## Database Design

### Entity-Relationship Diagram

```
┌──────────────────┐
│      USERS       │
├──────────────────┤
│ id (PK, UUID)    │
│ email (UK)       │
│ password_hash    │
│ full_name        │
│ phone            │
│ date_of_birth    │
│ country          │
│ last_check_in    │
│ is_active        │
│ created_at       │
│ updated_at       │
└────────┬─────────┘
         │
    ┌────┴────────────────────┬────────────────────┬──────────────┬────────────────┐
    │                         │                    │              │                │
┌───▼──────────────┐ ┌───────▼───────────┐ ┌──────▼──────┐ ┌────▼──────────┐ ┌──▼──────────────┐
│ SWITCH_CONFIG    │ │    CONTACTS       │ │  MESSAGES   │ │DELIVERY_LOG   │ │ ACTIVITY_LOG    │
├──────────────────┤ ├───────────────────┤ ├─────────────┤ ├───────────────┤ ├─────────────────┤
│ id (PK, UUID)    │ │ id (PK, UUID)     │ │ id (PK)     │ │ id (PK)       │ │ id (PK)         │
│ user_id (FK, UK) │ │ user_id (FK)      │ │ user_id (FK)│ │ message_id(FK)│ │ user_id (FK)    │
│ inactivity_days  │ │ name              │ │ title       │ │ contact_id(FK)│ │ action          │
│ warning_days     │ │ email             │ │ encrypted.. │ │ channel       │ │ ip_address      │
│ status           │ │ phone             │ │ msg_type    │ │ status        │ │ created_at      │
│ next_deadline    │ │ relationship      │ │ is_enabled  │ │ error_msg     │ └─────────────────┘
│ warning_sent_at  │ │ created_at        │ │ created_at  │ │ retry_count   │
│ triggered_at     │ └───────────────────┘ │ updated_at  │ │ sent_at       │
└──────────────────┘                       └─────────────┘ │ created_at    │
                                                           └───────────────┘

                    ┌──────────────────────┐
                    │MSG_RECIPIENTS (Join) │
                    ├──────────────────────┤
                    │ id (PK)              │
                    │ message_id (FK)      │
                    │ contact_id (FK)      │
                    └──────────────────────┘
```

### Complete Schema Definition

#### 1. USERS Table

```sql
CREATE TABLE users (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    email VARCHAR(255) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    full_name VARCHAR(255) NOT NULL,
    phone VARCHAR(20),
    date_of_birth DATE,
    country VARCHAR(100),
    last_check_in TIMESTAMP,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_users_email ON users(email);
CREATE INDEX idx_users_last_check_in ON users(last_check_in);
```

**Fields:**

- `id`: Unique identifier (UUID)
- `email`: Login identifier (unique)
- `password_hash`: bcrypt hashed password
- `full_name`: User's full name
- `phone`: Contact phone number
- `date_of_birth`: DOB for age verification (future)
- `country`: User's country
- `last_check_in`: Timestamp of last activity
- `is_active`: Soft delete flag
- `created_at`, `updated_at`: Audit timestamps

#### 2. SWITCH_CONFIG Table

```sql
CREATE TABLE switch_config (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL UNIQUE REFERENCES users(id) ON DELETE CASCADE,
    inactivity_days INT NOT NULL DEFAULT 30,
    warning_days_before INT NOT NULL DEFAULT 5,
    status VARCHAR(20) NOT NULL DEFAULT 'DISARMED',
    next_deadline TIMESTAMP,
    warning_sent_at TIMESTAMP,
    triggered_at TIMESTAMP
);

CREATE INDEX idx_switch_config_user_id ON switch_config(user_id);
CREATE INDEX idx_switch_config_status ON switch_config(status);
CREATE INDEX idx_switch_config_next_deadline ON switch_config(next_deadline);
```

**Fields:**

- `user_id`: Reference to users (1:1)
- `inactivity_days`: Trigger threshold (7-365 days)
- `warning_days_before`: Days before deadline to warn
- `status`: One of: DISARMED, ARMED, WARNING_SENT, PENDING_TRIGGER, TRIGGERED
- `next_deadline`: When the switch should trigger
- `warning_sent_at`: Timestamp when warning was sent
- `triggered_at`: When the switch was actually triggered

**Status Transitions:**

```
DISARMED → ARMED → (hourly check)
        ↓         ↓
        ↓         WARNING_SENT (5 days before deadline)
        ↓         ↓
        ↓         ARMED (wait for deadline)
        ↓         ↓
        ↓         TRIGGERED (messages sent)
        ↓
   (stays DISARMED until armed again)

Manual Trigger Flow:
ARMED → PENDING_TRIGGER (24h delay) → TRIGGERED OR back to ARMED (if cancelled)
```

#### 3. CONTACTS Table

```sql
CREATE TABLE contacts (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    name VARCHAR(255) NOT NULL,
    email VARCHAR(255) NOT NULL,
    phone VARCHAR(20),
    relationship VARCHAR(100),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_contacts_user_id ON contacts(user_id);
```

**Fields:**

- `user_id`: Reference to users
- `name`: Contact's name
- `email`: Contact's email (for delivery)
- `phone`: Optional phone
- `relationship`: Connection type (spouse, parent, lawyer, etc.)

#### 4. MESSAGES Table

```sql
CREATE TABLE messages (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    title VARCHAR(255) NOT NULL,
    encrypted_content TEXT NOT NULL,
    message_type VARCHAR(20) NOT NULL DEFAULT 'TEXT',
    is_enabled BOOLEAN NOT NULL DEFAULT TRUE,
    attachment_url VARCHAR(2048),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_messages_user_id ON messages(user_id);
```

**Fields:**

- `user_id`: Message owner
- `title`: Subject line
- `encrypted_content`: AES-256 encrypted body
- `message_type`: TEXT | ATTACHMENT | VIDEO (MVP: TEXT only)
- `is_enabled`: Active toggle
- `attachment_url`: S3 URL (future)

#### 5. MESSAGE_RECIPIENTS Table

```sql
CREATE TABLE message_recipients (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    message_id UUID NOT NULL REFERENCES messages(id) ON DELETE CASCADE,
    contact_id UUID NOT NULL REFERENCES contacts(id) ON DELETE CASCADE,
    UNIQUE(message_id, contact_id)
);

CREATE INDEX idx_message_recipients_message_id ON message_recipients(message_id);
CREATE INDEX idx_message_recipients_contact_id ON message_recipients(contact_id);
```

**Purpose:** Maps messages to contacts (many-to-many)

#### 6. DELIVERY_LOG Table

```sql
CREATE TABLE delivery_log (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    message_id UUID NOT NULL REFERENCES messages(id) ON DELETE CASCADE,
    contact_id UUID NOT NULL REFERENCES contacts(id) ON DELETE CASCADE,
    channel VARCHAR(10) NOT NULL DEFAULT 'EMAIL',
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    error_message TEXT,
    retry_count INT NOT NULL DEFAULT 0,
    sent_at TIMESTAMP,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_delivery_log_message_id ON delivery_log(message_id);
CREATE INDEX idx_delivery_log_status ON delivery_log(status);
```

**Fields:**

- `message_id`, `contact_id`: Tracking pair
- `channel`: EMAIL (only in MVP)
- `status`: PENDING | SENT | FAILED | CANCELLED
- `error_message`: Failure reason
- `retry_count`: Number of retry attempts
- `sent_at`: Delivery timestamp

#### 7. ACTIVITY_LOG Table

```sql
CREATE TABLE activity_log (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    action VARCHAR(255) NOT NULL,
    ip_address VARCHAR(45),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_activity_log_user_id ON activity_log(user_id);
```

**Fields:**

- `user_id`: Who performed the action
- `action`: Login | Logout | Message_Create | Message_Delete | Switch_Arm | etc.
- `ip_address`: Source IP
- `created_at`: When it happened

### Indexes & Performance Tuning

**Composite Indexes (To add in future):**

```sql
-- For deadline scanner (most critical)
CREATE INDEX idx_switch_deadline_status ON switch_config(next_deadline, status)
WHERE status IN ('ARMED', 'WARNING_SENT', 'PENDING_TRIGGER');

-- For delivery retries
CREATE INDEX idx_delivery_retry ON delivery_log(status, retry_count)
WHERE status = 'FAILED' AND retry_count < 3;

-- For activity audit queries
CREATE INDEX idx_activity_user_time ON activity_log(user_id, created_at DESC);
```

---

## API Specification

### API Base URL

```
Development:  http://localhost:8080/api/v1
Production:   https://api.deadhandswitch.com/api/v1
```

### Common Response Format

All endpoints return JSON with consistent structure:

#### Success Response (HTTP 2xx)

```json
{
  "status": "success",
  "code": 200,
  "message": "Request processed successfully",
  "data": {
    /* endpoint-specific data */
  },
  "timestamp": "2026-03-01T12:30:45Z"
}
```

#### Error Response (HTTP 4xx, 5xx)

```json
{
  "status": "error",
  "code": 400,
  "message": "Validation failed",
  "errors": [
    {
      "field": "email",
      "message": "Invalid email format"
    }
  ],
  "timestamp": "2026-03-01T12:30:45Z"
}
```

### Authentication

**Header Format:**

```
Authorization: Bearer <jwt_token>
```

**Token Structure:**

```json
{
  "sub": "user-uuid",
  "email": "user@example.com",
  "iat": 1234567890,
  "exp": 1234568790,
  "iss": "dhs-api"
}
```

---

### 1. Authentication Endpoints

#### 1.1 Register User

```http
POST /auth/register
Content-Type: application/json

{
  "email": "user@example.com",
  "password": "SecurePass123!",
  "fullName": "John Doe",
  "phone": "+1-555-0123",
  "country": "US"
}
```

**Response (201):**

```json
{
  "status": "success",
  "code": 201,
  "message": "User registered successfully",
  "data": {
    "userId": "550e8400-e29b-41d4-a716-446655440000",
    "email": "user@example.com",
    "fullName": "John Doe",
    "accessToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "refreshToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "tokenType": "Bearer",
    "expiresIn": 900000
  }
}
```

**Validations:**

- Email: Valid format, unique, lowercase
- Password: Min 8 chars, 1 uppercase, 1 lowercase, 1 digit, 1 special char
- Full Name: 2-100 chars
- Phone: Optional, valid international format
- Country: Valid ISO 3166-1 alpha-2 code (optional)

**Side Effects:**

- Creates user in `users` table
- Auto-creates `switch_config` with defaults
- No confirmation email in MVP

---

#### 1.2 Login User

```http
POST /auth/login
Content-Type: application/json

{
  "email": "user@example.com",
  "password": "SecurePass123!"
}
```

**Response (200):**

```json
{
  "status": "success",
  "code": 200,
  "message": "Login successful",
  "data": {
    "userId": "550e8400-e29b-41d4-a716-446655440000",
    "email": "user@example.com",
    "fullName": "John Doe",
    "accessToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "refreshToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "tokenType": "Bearer",
    "expiresIn": 900000
  }
}
```

**Side Effects:**

- Updates `last_check_in` timestamp
- Triggers `SwitchService.updateNextDeadline()` if necessary
- Logs action in `activity_log`

**Error Cases:**

- 401: Invalid credentials
- 400: User not active

---

#### 1.3 Refresh Access Token

```http
POST /auth/refresh
Content-Type: application/json

{
  "refreshToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
}
```

**Response (200):**

```json
{
  "status": "success",
  "code": 200,
  "message": "Token refreshed",
  "data": {
    "accessToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "refreshToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "tokenType": "Bearer",
    "expiresIn": 900000
  }
}
```

**Validations:**

- Refresh token must be valid and not expired
- Subject (user ID) extracted from token

**Error Cases:**

- 401: Invalid or expired refresh token
- 401: Token cannot be refreshed

---

#### 1.4 Forgot Password

```http
POST /auth/forgot-password
Content-Type: application/json

{
  "email": "user@example.com"
}
```

**Response (200):**

```json
{
  "status": "success",
  "code": 200,
  "message": "Password reset email sent if account exists"
}
```

**Flow:**

1. Find user by email
2. Generate reset token (valid 1 hour)
3. Send reset link via email
4. No user enumeration (always return success)

---

#### 1.5 Reset Password

```http
POST /auth/reset-password
Content-Type: application/json

{
  "token": "reset-token-from-email",
  "newPassword": "NewSecurePass456!"
}
```

**Response (200):**

```json
{
  "status": "success",
  "code": 200,
  "message": "Password reset successfully"
}
```

**Validations:**

- Token must be valid and not expired
- New password follows same rules as registration
- Cannot reset with same password

---

### 2. User Endpoints

#### 2.1 Get User Profile

```http
GET /users/me
Authorization: Bearer <token>
```

**Response (200):**

```json
{
  "status": "success",
  "code": 200,
  "data": {
    "userId": "550e8400-e29b-41d4-a716-446655440000",
    "email": "user@example.com",
    "fullName": "John Doe",
    "phone": "+1-555-0123",
    "dateOfBirth": "1990-05-15",
    "country": "US",
    "lastCheckIn": "2026-03-01T10:30:00Z",
    "isActive": true,
    "createdAt": "2026-01-01T08:00:00Z"
  }
}
```

**Security:** Requires valid JWT token

---

#### 2.2 Update User Profile

```http
PUT /users/me
Authorization: Bearer <token>
Content-Type: application/json

{
  "fullName": "John Michael Doe",
  "phone": "+1-555-9876",
  "dateOfBirth": "1990-05-15",
  "country": "CA"
}
```

**Response (200):**

```json
{
  "status": "success",
  "code": 200,
  "message": "Profile updated successfully",
  "data": {
    "userId": "550e8400-e29b-41d4-a716-446655440000",
    "fullName": "John Michael Doe",
    "phone": "+1-555-9876",
    "dateOfBirth": "1990-05-15",
    "country": "CA",
    "updatedAt": "2026-03-01T12:30:00Z"
  }
}
```

**Allowed Fields:**

- fullName (2-100 chars)
- phone (optional, international format)
- dateOfBirth (optional, YYYY-MM-DD)
- country (optional, ISO 3166-1 alpha-2)

**Non-editable:**

- email, password (separate endpoints)

---

#### 2.3 Manual Check-in

```http
POST /users/me/check-in
Authorization: Bearer <token>
```

**Response (200):**

```json
{
  "status": "success",
  "code": 200,
  "message": "Check-in successful",
  "data": {
    "userId": "550e8400-e29b-41d4-a716-446655440000",
    "lastCheckIn": "2026-03-01T12:35:00Z",
    "switchStatus": "ARMED",
    "nextDeadline": "2026-03-31T12:35:00Z",
    "daysUntilTrigger": 30
  }
}
```

**Side Effects:**

- Updates `last_check_in`
- Recalculates `next_deadline` in switch_config
- Logs action

---

#### 2.4 Delete Account

```http
DELETE /users/me
Authorization: Bearer <token>
Content-Type: application/json

{
  "password": "SecurePass123!",
  "confirmDelete": true
}
```

**Response (204):**

```
No Content
```

**Flow:**

1. Verify password
2. Delete all associated data (cascade):
   - Messages
   - Contacts
   - Delivery logs
   - Activity logs
   - Switch config
3. Mark user as inactive (soft delete)

**Data Retention:**

- Activity logs kept for 90 days (audit trail)
- After 90 days, purged by scheduled job

---

### 3. Contact Endpoints

#### 3.1 List Contacts

```http
GET /contacts?page=0&size=20&sort=name,asc
Authorization: Bearer <token>
```

**Response (200):**

```json
{
  "status": "success",
  "code": 200,
  "data": {
    "content": [
      {
        "contactId": "660e8400-e29b-41d4-a716-446655440001",
        "name": "Jane Smith",
        "email": "jane@example.com",
        "phone": "+1-555-0456",
        "relationship": "spouse",
        "createdAt": "2026-01-15T10:00:00Z"
      }
    ],
    "totalElements": 15,
    "totalPages": 1,
    "currentPage": 0,
    "pageSize": 20
  }
}
```

**Query Params:**

- `page`: 0-indexed (default: 0)
- `size`: Items per page (default: 20, max: 100)
- `sort`: Field and direction (default: name,asc)
- `search`: Filter by name/email (optional)

---

#### 3.2 Create Contact

```http
POST /contacts
Authorization: Bearer <token>
Content-Type: application/json

{
  "name": "Jane Smith",
  "email": "jane@example.com",
  "phone": "+1-555-0456",
  "relationship": "spouse"
}
```

**Response (201):**

```json
{
  "status": "success",
  "code": 201,
  "message": "Contact created",
  "data": {
    "contactId": "660e8400-e29b-41d4-a716-446655440001",
    "name": "Jane Smith",
    "email": "jane@example.com",
    "phone": "+1-555-0456",
    "relationship": "spouse",
    "createdAt": "2026-03-01T12:35:00Z"
  }
}
```

**Validations:**

- Name: 2-100 chars, required
- Email: Valid format, required
- Phone: Optional, international format
- Relationship: Optional, 2-50 chars

**Constraints:**

- Max 50 contacts per user
- Email must be unique per user (no duplicates)

---

#### 3.3 Update Contact

```http
PUT /contacts/{contactId}
Authorization: Bearer <token>
Content-Type: application/json

{
  "name": "Jane Marie Smith",
  "phone": "+1-555-9999",
  "relationship": "spouse"
}
```

**Response (200):**

```json
{
  "status": "success",
  "code": 200,
  "message": "Contact updated",
  "data": {
    "contactId": "660e8400-e29b-41d4-a716-446655440001",
    "name": "Jane Marie Smith",
    "email": "jane@example.com",
    "phone": "+1-555-9999",
    "relationship": "spouse"
  }
}
```

**Error Cases:**

- 404: Contact not found
- 403: Contact belongs to another user

---

#### 3.4 Delete Contact

```http
DELETE /contacts/{contactId}
Authorization: Bearer <token>
```

**Response (204):**

```
No Content
```

**Cascade:**

- Removes from message_recipients
- Message-to-contact mappings are deleted
- Delivery logs remain (audit trail)

---

### 4. Message Endpoints

#### 4.1 List Messages

```http
GET /messages?page=0&size=20&isEnabled=true&type=TEXT
Authorization: Bearer <token>
```

**Response (200):**

```json
{
  "status": "success",
  "code": 200,
  "data": {
    "content": [
      {
        "messageId": "770e8400-e29b-41d4-a716-446655440002",
        "title": "Instructions to my family",
        "messageType": "TEXT",
        "isEnabled": true,
        "recipientCount": 3,
        "createdAt": "2026-02-10T08:00:00Z",
        "updatedAt": "2026-02-15T10:00:00Z"
      }
    ],
    "totalElements": 8,
    "totalPages": 1,
    "currentPage": 0,
    "pageSize": 20
  }
}
```

**Query Params:**

- `page`, `size`, `sort`: Standard pagination
- `isEnabled`: true/false filter
- `type`: TEXT | ATTACHMENT | VIDEO

**Note:** Content is NOT returned in list view (security)

---

#### 4.2 Create Message

```http
POST /messages
Authorization: Bearer <token>
Content-Type: application/json

{
  "title": "Instructions to my family",
  "content": "This is my encrypted message content...",
  "messageType": "TEXT",
  "isEnabled": true,
  "recipients": [
    "660e8400-e29b-41d4-a716-446655440001",
    "660e8400-e29b-41d4-a716-446655440003"
  ]
}
```

**Response (201):**

```json
{
  "status": "success",
  "code": 201,
  "message": "Message created and encrypted",
  "data": {
    "messageId": "770e8400-e29b-41d4-a716-446655440002",
    "title": "Instructions to my family",
    "messageType": "TEXT",
    "isEnabled": true,
    "recipientCount": 2,
    "createdAt": "2026-03-01T12:35:00Z"
  }
}
```

**Processing:**

1. Validate content (max 50,000 chars)
2. Encrypt content with AES-256
3. Store encrypted blob
4. Create message_recipients entries
5. Log action

**Constraints:**

- MVP: TEXT only (other types disabled)
- Max content: 50,000 characters
- Max 500 messages per user
- Requires at least 1 recipient

**Encryption Process:**

```
plaintext → AES-256-CBC (with user's derived key) → ciphertext (stored)
```

---

#### 4.3 Get Message (with Decryption)

```http
GET /messages/{messageId}
Authorization: Bearer <token>
```

**Response (200):**

```json
{
  "status": "success",
  "code": 200,
  "data": {
    "messageId": "770e8400-e29b-41d4-a716-446655440002",
    "title": "Instructions to my family",
    "content": "This is my decrypted message content...",
    "messageType": "TEXT",
    "isEnabled": true,
    "recipients": [
      {
        "contactId": "660e8400-e29b-41d4-a716-446655440001",
        "name": "Jane Smith",
        "email": "jane@example.com"
      }
    ],
    "createdAt": "2026-02-10T08:00:00Z",
    "updatedAt": "2026-02-15T10:00:00Z"
  }
}
```

**Decryption:**

- Only owner can view full decrypted content
- Contacts can view only after switch is triggered (future)

**Error Cases:**

- 404: Message not found
- 403: User not owner

---

#### 4.4 Update Message

```http
PUT /messages/{messageId}
Authorization: Bearer <token>
Content-Type: application/json

{
  "title": "Updated: Instructions to my family",
  "content": "Updated encrypted content...",
  "isEnabled": true,
  "recipients": [
    "660e8400-e29b-41d4-a716-446655440001"
  ]
}
```

**Response (200):**

```json
{
  "status": "success",
  "code": 200,
  "message": "Message updated",
  "data": {
    "messageId": "770e8400-e29b-41d4-a716-446655440002",
    "title": "Updated: Instructions to my family",
    "isEnabled": true,
    "recipientCount": 1,
    "updatedAt": "2026-03-01T12:35:00Z"
  }
}
```

**Constraints:**

- Cannot update if switch is TRIGGERED
- Re-encrypts content
- Updates recipient list

---

#### 4.5 Delete Message

```http
DELETE /messages/{messageId}
Authorization: Bearer <token>
```

**Response (204):**

```
No Content
```

**Cascade:**

- Removes from message_recipients
- Marks delivery_log entries as CANCELLED

---

### 5. Switch Engine Endpoints

#### 5.1 Get Switch Status

```http
GET /switch/status
Authorization: Bearer <token>
```

**Response (200):**

```json
{
  "status": "success",
  "code": 200,
  "data": {
    "switchId": "880e8400-e29b-41d4-a716-446655440003",
    "status": "ARMED",
    "inactivityDays": 30,
    "warningDaysBefore": 5,
    "lastCheckIn": "2026-03-01T12:35:00Z",
    "nextDeadline": "2026-03-31T12:35:00Z",
    "daysUntilTrigger": 30,
    "hoursUntilTrigger": 720,
    "warningEmailSent": false,
    "messageCount": 5,
    "activeContacts": 3,
    "isArmed": true,
    "isPendingTrigger": false,
    "pendingTriggerTime": null
  }
}
```

**Status Mapping:**

- `DISARMED`: Switch is off, no monitoring
- `ARMED`: Active, monitoring inactivity
- `WARNING_SENT`: Warning email sent to user
- `PENDING_TRIGGER`: Manual trigger initiated, 24h delay running
- `TRIGGERED`: Messages have been sent

---

#### 5.2 Update Switch Configuration

```http
PUT /switch/config
Authorization: Bearer <token>
Content-Type: application/json

{
  "inactivityDays": 45,
  "warningDaysBefore": 3
}
```

**Response (200):**

```json
{
  "status": "success",
  "code": 200,
  "message": "Switch configuration updated",
  "data": {
    "switchId": "880e8400-e29b-41d4-a716-446655440003",
    "inactivityDays": 45,
    "warningDaysBefore": 3,
    "nextDeadline": "2026-04-15T12:35:00Z"
  }
}
```

**Validations:**

- inactivityDays: 7-365
- warningDaysBefore: 1-inactivityDays-1

**Side Effects:**

- Recalculates nextDeadline
- Only if switch is ARMED

---

#### 5.3 Arm Switch

```http
POST /switch/arm
Authorization: Bearer <token>
```

**Response (200):**

```json
{
  "status": "success",
  "code": 200,
  "message": "Switch armed successfully",
  "data": {
    "switchId": "880e8400-e29b-41d4-a716-446655440003",
    "status": "ARMED",
    "nextDeadline": "2026-03-31T12:35:00Z",
    "inactivityDays": 30
  }
}
```

**Preconditions:**

- Must have at least 1 message
- Must have at least 1 contact
- Must have lastCheckIn set

---

#### 5.4 Disarm Switch

```http
POST /switch/disarm
Authorization: Bearer <token>
```

**Response (200):**

```json
{
  "status": "success",
  "code": 200,
  "message": "Switch disarmed",
  "data": {
    "switchId": "880e8400-e29b-41d4-a716-446655440003",
    "status": "DISARMED",
    "nextDeadline": null
  }
}
```

**Effect:**

- Stops monitoring
- Can be re-armed anytime
- Does NOT reset check-in timer

---

#### 5.5 Manual Trigger (24-Hour Delay)

```http
POST /switch/trigger
Authorization: Bearer <token>
Content-Type: application/json

{
  "password": "SecurePass123!",
  "reason": "Personal emergency"
}
```

**Response (200):**

```json
{
  "status": "success",
  "code": 200,
  "message": "Trigger initiated. Messages will be sent in 24 hours.",
  "data": {
    "switchId": "880e8400-e29b-41d4-a716-446655440003",
    "status": "PENDING_TRIGGER",
    "triggeredAt": "2026-03-01T12:35:00Z",
    "messageDeliveryAt": "2026-03-02T12:35:00Z",
    "canCancelUntil": "2026-03-02T12:35:00Z",
    "messagesSent": 0
  }
}
```

**Flow:**

1. Verify password
2. Set status = PENDING_TRIGGER
3. Set triggeredAt = now()
4. Quartz job scheduled to check after 24h
5. Send confirmation email to user

**Safety Measures:**

- Password required
- 24-hour delay (cancellable)
- Confirmation email sent to user
- Notification if trigger cancelled

---

#### 5.6 Cancel Trigger

```http
POST /switch/cancel-trigger
Authorization: Bearer <token>
Content-Type: application/json

{
  "password": "SecurePass123!"
}
```

**Response (200):**

```json
{
  "status": "success",
  "code": 200,
  "message": "Trigger cancelled",
  "data": {
    "switchId": "880e8400-e29b-41d4-a716-446655440003",
    "status": "ARMED",
    "nextDeadline": "2026-03-31T12:35:00Z"
  }
}
```

**Precondition:**

- Status must be PENDING_TRIGGER
- Within 24-hour window

**Error Cases:**

- 400: Status not PENDING_TRIGGER
- 400: 24-hour window expired
- 401: Invalid password

---

### 6. File Upload Endpoints (MVP: Disabled)

#### 6.1 Upload File

```http
POST /files/upload
Authorization: Bearer <token>
Content-Type: multipart/form-data

file: <binary data>
```

**Response (201):** (Future - not in MVP)

**Notes:**

- Endpoint exists but is disabled in MVP
- Will integrate with AWS S3 in v2
- Max file size: 100MB per file
- Max 500MB total per user

---

### 7. Activity Log Endpoints (Internal/Admin)

#### 7.1 Get Activity Log

```http
GET /activity-logs?page=0&size=50&userId={userId}
Authorization: Bearer <admin-token>
```

**Response (200):**

```json
{
  "status": "success",
  "code": 200,
  "data": {
    "content": [
      {
        "logId": "990e8400-e29b-41d4-a716-446655440004",
        "userId": "550e8400-e29b-41d4-a716-446655440000",
        "action": "LOGIN",
        "ipAddress": "192.168.1.1",
        "createdAt": "2026-03-01T12:35:00Z"
      }
    ],
    "totalElements": 45
  }
}
```

**Tracked Actions:**

- REGISTER
- LOGIN
- LOGOUT
- CHECK_IN
- PROFILE_UPDATE
- MESSAGE_CREATE
- MESSAGE_DELETE
- CONTACT_ADD
- CONTACT_DELETE
- SWITCH_ARM
- SWITCH_DISARM
- SWITCH_TRIGGER
- SWITCH_CANCEL

---

## Authentication & Security

### JWT Token Implementation

**Token Generation:**

```java
// Pseudo-code
String token = Jwts.builder()
    .subject(userId)
    .claim("email", userEmail)
    .issuedAt(now)
    .expiration(now + 15 minutes)
    .signWith(SignatureAlgorithm.HS256, secretKey)
    .compact();
```

**Token Validation:**

- Signature verification
- Expiration check
- Issuer verification
- Subject (user ID) extraction

**Access Token:**

- **Expiration:** 15 minutes
- **Usage:** API requests
- **Renewal:** Via refresh token

**Refresh Token:**

- **Expiration:** 7 days
- **Usage:** Generate new access token
- **Rotation:** New refresh token issued on refresh

### Password Security

**Hashing Algorithm:** bcrypt

```java
// Pseudo-code
BCryptPasswordEncoder encoder = new BCryptPasswordEncoder(12);
String hash = encoder.encode(password);
```

**Validation Rules:**

- Minimum 8 characters
- At least 1 uppercase letter
- At least 1 lowercase letter
- At least 1 digit
- At least 1 special character (@, #, $, %, !, &)

**Password Reset:**

- Secure token (UUID) valid for 1 hour
- Sent via email
- One-time use only
- Cannot reset to same password

### Message Encryption

**Algorithm:** AES-256-CBC

```
Key: SHA-256(master_password + user_id)
IV: Random per message
Ciphertext: AES-256-CBC(plaintext, key, IV)
Stored: Base64(IV + ciphertext)
```

**Encryption Flow:**

```java
// Pseudo-code
SecretKey key = deriveKey(userPassword, userId);
IvParameterSpec iv = new IvParameterSpec(generateRandomIV());
Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
cipher.init(Cipher.ENCRYPT_MODE, key, iv);
byte[] ciphertext = cipher.doFinal(plaintext);
// Store: Base64(IV + ciphertext)
```

### Spring Security Configuration

```yaml
Spring Security Setup:
├── SecurityFilterChain
│   ├── JWT Authentication Filter
│   │   ├── Intercept requests
│   │   ├── Extract token from header
│   │   ├── Validate token
│   │   └── Set SecurityContext
│   ├── Exception Handler (401/403)
│   └── CORS Config
├── Public Routes
│   ├── /auth/register
│   ├── /auth/login
│   ├── /auth/refresh
│   ├── /auth/forgot-password
│   ├── /auth/reset-password
│   ├── /swagger-ui.html
│   └── /api-docs
└── Protected Routes
    └── Everything else (requires Bearer token)
```

### Security Headers

**CORS Configuration:**

```yaml
allowed-origins: [http://localhost:3000, https://deadhandswitch.com]
allowed-methods: [GET, POST, PUT, DELETE, OPTIONS]
allowed-headers: [Content-Type, Authorization]
expose-headers: [X-Total-Count, X-Page-Count]
allow-credentials: true
max-age: 3600
```

**Response Headers:**

```
X-Content-Type-Options: nosniff
X-Frame-Options: DENY
X-XSS-Protection: 1; mode=block
Strict-Transport-Security: max-age=31536000; includeSubDomains
Content-Security-Policy: default-src 'self'
```

### Data Protection

**At Rest:**

- Database passwords encrypted in env vars
- JWT secrets > 256 bits
- Message content encrypted (AES-256)
- Activity logs for audit trail

**In Transit:**

- HTTPS/TLS 1.3 in production
- No sensitive data in logs
- No password echoing

**Personally Identifiable Information (PII):**

- Email hashed in some logs
- IP addresses masked (optional)
- GDPR compliance: Data deletion on account close

---

## Dead Hand Switch Engine Logic

### State Machine

```
                    ┌─────────────┐
                    │  DISARMED   │◄──────────────────────────┐
                    │  (Default)  │                           │
                    └──────┬──────┘                    [Disarm]
                           │
                      [Arm Switch]
                           │
                    ┌──────▼──────────┐
                    │    ARMED        │
                    │  (Monitoring)   │
                    └──────┬──────────┘
                           │
        ┌──────────────────┼──────────────────┐
        │                  │                  │
   [Manual            [Hourly Check]      [User Disarms]
    Trigger]              │                  │
        │                  │                  │
    ┌───▼──┐           ┌───▼──┐         ┌────▼──┐
    │      │           │      │         │       │
    │ Check│    Yes    │Check │  Yes    │       │
    │Event?├──────────►│Now >=│────────►│ Back  │
    │      │     No    │Dead? │         │ to   │
    └──────┘           │      │  No     │ ARM  │
        │              └───┬──┘         │      │
        │                  │            └──────┘
        │              ┌───▼──────────┐
        │              │ WARNING_SENT │
        │              │  (5 days)    │
        │              └───┬──────────┘
        │                  │
        │              ┌───▼──────────┐
        │              │    ARMED     │
        │              │ (Wait for    │
        │              │  deadline)   │
        │              └───┬──────────┘
        │                  │
        │            [24 hours later]
        │                  │
        └─────────┬────────┘
                  │
           ┌──────▼──────────────┐
           │  PENDING_TRIGGER    │
           │  (24-hour delay)    │
           │  [Can Cancel]       │
           └──────┬──────────────┘
                  │
      ┌───────────┼───────────┐
      │           │           │
 [Cancel]    [24h elapses]  (no action)
      │           │           │
   ┌──▼─┐    ┌────▼────┐   └──►(no change)
   │ARM │    │TRIGGERED│
   └────┘    │(Send    │
             │messages)│
             └─────────┘
```

### Trigger Process Flow

#### Auto-Trigger (Deadline-based)

```
[Quartz Job: Every Hour]
  ↓
Query: SELECT * FROM switch_config
       WHERE status IN ('ARMED', 'WARNING_SENT')
       AND next_deadline IS NOT NULL
  ↓
For each user in result:
  ├─ Calculate days_until_deadline
  ├─ If days_until_deadline == 5:
  │  └─ Send warning email
  │     status = WARNING_SENT
  ├─ If deadline reached (now >= next_deadline):
  │  ├─ status = TRIGGERED
  │  ├─ triggered_at = now
  │  ├─ Load all messages (is_enabled = true)
  │  ├─ Load all contacts
  │  ├─ For each message:
  │  │  └─ For each contact:
  │  │     ├─ Decrypt message content
  │  │     ├─ Create delivery_log entry (PENDING)
  │  │     └─ Queue email task
  │  └─ Send confirmation to user
  └─ Continue to next user
```

#### Manual Trigger (24-Hour Delay)

```
User: POST /switch/trigger (+ password)
  ↓
API: Verify password
  ↓
API: Set status = PENDING_TRIGGER
     Set triggered_at = now()
  ↓
API: Send confirmation email with:
     - "Trigger initiated"
     - "Messages will be sent in 24 hours"
     - "Click here to cancel trigger"
  ↓
[Quartz Job: Every Hour]
  ↓
Query: SELECT * FROM switch_config
       WHERE status = 'PENDING_TRIGGER'
       AND triggered_at + 24 hours <= now()
  ↓
For each user in result:
  ├─ Load all messages (is_enabled = true)
  ├─ Load all contacts
  ├─ For each message:
  │  └─ For each contact:
  │     ├─ Decrypt message content
  │     ├─ Create delivery_log entry (PENDING)
  │     └─ Queue email task
  ├─ Set status = TRIGGERED
  ├─ Send confirmation email
  └─ Continue to next user

Cancel Trigger:
User: POST /switch/cancel-trigger (+ password)
  ↓
API: Verify password
  ↓
API: If status = PENDING_TRIGGER:
       ├─ Set status = ARMED
       ├─ Clear triggered_at
       └─ Send cancellation email
     Else:
       └─ Error: "Trigger cannot be cancelled"
```

### Quartz Job Scheduling

**Job 1: Deadline Scanner (Hourly)**

```yaml
Job: DeadlineCheckJob
Trigger: Cron "0 0 * * * ?" (every hour at :00)
Description: Check for deadlines, send warnings, trigger messages

Process:
1. Lock mechanism (Redis) to prevent duplicate runs
2. Query deadlines within ±1 hour
3. For each expired deadline:
   a. Update status to TRIGGERED
   b. Queue delivery jobs
   c. Update delivery_log
4. Release lock
5. Log metrics
```

**Job 2: Retry Failed Deliveries (Every 15 minutes)**

```yaml
Job: DeliveryRetryJob
Trigger: Cron "0 */15 * * * ?" (every 15 minutes)
Description: Retry failed email deliveries

Process:
1. Query delivery_log where status = 'FAILED' AND retry_count < 3
2. For each failed delivery:
   a. Attempt resend
   b. If success: status = 'SENT'
   c. If fail: increment retry_count
   d. Log error_message
3. After 3 failures: status = 'FAILED' (final)
4. Send admin alert on multiple failures
```

**Job 3: Cleanup Old Data (Daily at 2 AM)**

```yaml
Job: DataCleanupJob
Trigger: Cron "0 0 2 * * ?" (daily at 02:00)
Description: Archive old logs, clean up inactive sessions

Process:
1. Delete activity_logs older than 90 days
2. Delete sessions from Redis older than 30 days
3. Archive delivery_logs (to S3 in future)
4. Vacuum database
5. Log cleanup stats
```

### Configuration Properties

```yaml
# application.yml
app:
  switch:
    default-inactivity-days: 30 # Default: 30 days
    minimum-inactivity-days: 7 # Min: 7 days
    maximum-inactivity-days: 365 # Max: 365 days
    warning-days-before: 5 # Warning at 5 days before
    trigger-delay-hours: 24 # Manual trigger delay

  scheduler:
    deadline-scanner-cron: "0 0 * * * ?" # Every hour
    retry-job-cron: "0 */15 * * * ?" # Every 15 minutes
    cleanup-job-cron: "0 0 2 * * ?" # Daily 2 AM

  encryption:
    algorithm: AES
    mode: CBC
    key-length: 256
    padding: PKCS5
```

---

## Notification System

### Email Templates

#### 1. Welcome Email (on registration)

```
Subject: Welcome to Dead Hand Switch
Body:
  - Thank you for registering
  - Quick setup guide
  - Links to set up messages/contacts
  - Activate now button
```

#### 2. Check-in Reminder (3 days before deadline)

```
Subject: Friendly Reminder: Your Dead Hand Switch is Active
Body:
  - You have 3 days until your messages are triggered
  - Your last check-in: [date]
  - Log in now to extend deadline
  - If this is intentional, no action needed
```

#### 3. Warning Email (5 days before deadline)

```
Subject: URGENT: Your Dead Hand Switch Deadline is Approaching
Body:
  - WARNING: Your messages will be sent in 5 days
  - You have X contacts
  - You have Y messages queued
  - Log in now to check-in and prevent trigger
  - Confirm action needed
```

#### 4. Trigger Confirmation (Manual trigger initiated)

```
Subject: Dead Hand Switch Trigger Initiated
Body:
  - Trigger is scheduled for [time]
  - Your messages will be sent to [contacts]
  - You can cancel this trigger until [time]
  - CANCEL LINK
```

#### 5. Trigger Cancellation (User cancelled)

```
Subject: Trigger Cancelled
Body:
  - Your manual trigger has been cancelled
  - Status: ARMED
  - New deadline: [date]
  - Thank you for using Dead Hand Switch
```

#### 6. Messages Delivered (Trigger executed)

```
Subject: Your Messages Have Been Sent
Body:
  - Your Dead Hand Switch has been triggered
  - Messages sent to [contact count] contacts
  - Delivery status: [summary]
  - Thank you for using Dead Hand Switch
```

#### 7. Password Reset (Forgot password)

```
Subject: Password Reset Request
Body:
  - Click to reset password (valid for 1 hour)
  - RESET LINK
  - If you didn't request this, ignore
```

#### 8. Account Deletion Confirmation

```
Subject: Account Deletion Confirmed
Body:
  - Your account has been deleted
  - All personal data removed
  - Activity logs retained for 90 days (audit)
```

### Email Configuration

```yaml
spring:
  mail:
    host: smtp.sendgrid.net
    port: 587
    username: apikey
    password: ${SENDGRID_API_KEY}
    properties:
      mail:
        smtp:
          auth: true
          starttls:
            enable: true
            required: true

app:
  mail:
    from-email: noreply@deadhandswitch.com
    from-name: Dead Hand Switch
    support-email: support@deadhandswitch.com
    max-retries: 3
    retry-delay-minutes: 15
```

### Delivery Tracking

**Delivery Log Statuses:**

- `PENDING`: Created, awaiting send
- `SENT`: Successfully delivered
- `FAILED`: Could not deliver (after retries)
- `CANCELLED`: User deleted message or account

**Retry Policy:**

```
Attempt 1: Immediate
Attempt 2: After 15 minutes
Attempt 3: After 30 minutes
Final: Mark as FAILED, alert admin
```

---

## Scheduler & Background Jobs

### Quartz Configuration

```yaml
spring:
  quartz:
    job-store-type: jdbc
    properties:
      org:
        quartz:
          scheduler:
            instanceName: DhsScheduler
            instanceId: AUTO
          jobStore:
            class: org.quartz.impl.jdbcjobstore.JobStoreTX
            driverDelegateClass: org.quartz.impl.jdbcjobstore.PostgreSQLDelegate
            dataSource: quartzDataSource
            tablePrefix: QRTZ_
            useProperties: false
          threadPool:
            class: org.quartz.simpl.SimpleThreadPool
            threadCount: 5
            threadPriority: 5
```

### Job Implementation

#### DeadlineCheckJob

```java
@Component
public class DeadlineCheckJob implements Job {

    private static final Logger logger = LoggerFactory.getLogger(DeadlineCheckJob.class);

    @Autowired
    private SwitchConfigRepository switchRepo;

    @Autowired
    private NotificationService notificationService;

    @Override
    @Transactional
    public void execute(JobExecutionContext context) throws JobExecutionException {
        logger.info("Starting deadline check job");

        try {
            // 1. Find all ARMED configs where deadline is within 24h
            List<SwitchConfig> expiring = switchRepo.findExpiringSoon();

            for (SwitchConfig config : expiring) {
                LocalDateTime now = LocalDateTime.now();
                LocalDateTime deadline = config.getNextDeadline();
                long hoursRemaining = ChronoUnit.HOURS.between(now, deadline);

                if (hoursRemaining <= 0) {
                    // Trigger immediately
                    triggerMessages(config);
                } else if (hoursRemaining <= 24) {
                    // Within 24h: check for warning (5 days before)
                    long daysRemaining = ChronoUnit.DAYS.between(now, deadline);
                    if (daysRemaining == 5 && !config.isWarningSent()) {
                        sendWarningEmail(config);
                        config.setWarningSent(true);
                        switchRepo.save(config);
                    }
                }
            }

            logger.info("Deadline check completed");
        } catch (Exception e) {
            logger.error("Error in deadline check job", e);
            throw new JobExecutionException(e);
        }
    }

    private void triggerMessages(SwitchConfig config) {
        // Implementation...
    }

    private void sendWarningEmail(SwitchConfig config) {
        // Implementation...
    }
}
```

#### DeliveryRetryJob

```java
@Component
public class DeliveryRetryJob implements Job {

    @Autowired
    private DeliveryLogRepository deliveryRepo;

    @Autowired
    private EmailService emailService;

    @Override
    @Transactional
    public void execute(JobExecutionContext context) throws JobExecutionException {
        List<DeliveryLog> failedDeliveries = deliveryRepo.findFailedDeliveries();

        for (DeliveryLog log : failedDeliveries) {
            try {
                if (log.getRetryCount() < 3) {
                    emailService.send(log);
                    log.setStatus(DeliveryStatus.SENT);
                    log.setSentAt(LocalDateTime.now());
                } else {
                    log.setStatus(DeliveryStatus.FAILED);
                    alertAdmin(log);
                }
                deliveryRepo.save(log);
            } catch (Exception e) {
                log.incrementRetryCount();
                deliveryRepo.save(log);
            }
        }
    }

    private void alertAdmin(DeliveryLog log) {
        // Implementation...
    }
}
```

---

## File Management & Storage

### File Upload Architecture (MVP: Disabled, v2: AWS S3)

```
User: File Upload Request
  ↓
FileController.upload()
  ├─ Validate file (type, size)
  ├─ Generate storage key
  ├─ Upload to S3
  ├─ Store metadata in DB
  └─ Return file key + URL

Retrieval:
FileController.download(key)
  ├─ Verify ownership
  ├─ Generate pre-signed URL (5 min expiry)
  └─ Redirect to S3
```

### Storage Configuration

```yaml
cloud:
  aws:
    credentials:
      access-key: ${AWS_ACCESS_KEY}
      secret-key: ${AWS_SECRET_KEY}
    region:
      static: us-east-1
    s3:
      bucket: dhs-files-${environment}
      endpoint: https://s3.amazonaws.com

app:
  storage:
    max-file-size: 104857600 # 100 MB
    allowed-types: [pdf, doc, docx, txt, jpg, png]
    max-files-per-user: 50
```

---

## Error Handling & Logging

### Global Exception Handler

```java
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(EntityNotFoundException.class)
    public ResponseEntity<ApiResponse<?>> handleNotFound(EntityNotFoundException e) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
            .body(ApiResponse.error(404, e.getMessage()));
    }

    @ExceptionHandler(ValidationException.class)
    public ResponseEntity<ApiResponse<?>> handleValidation(ValidationException e) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
            .body(ApiResponse.error(400, "Validation failed", e.getErrors()));
    }

    @ExceptionHandler(UnauthorizedException.class)
    public ResponseEntity<ApiResponse<?>> handleUnauthorized(UnauthorizedException e) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
            .body(ApiResponse.error(401, "Unauthorized"));
    }

    @ExceptionHandler(ForbiddenException.class)
    public ResponseEntity<ApiResponse<?>> handleForbidden(ForbiddenException e) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
            .body(ApiResponse.error(403, "Access denied"));
    }
}
```

### Logging Strategy

```yaml
logging:
  level:
    root: INFO
    com.dhs.api: DEBUG
    org.springframework.security: DEBUG
    org.hibernate.SQL: DEBUG
    org.hibernate.type.descriptor.sql.BasicBinder: TRACE
  pattern:
    console: "%d{yyyy-MM-dd HH:mm:ss} - %logger{36} - %msg%n"
    file: "%d{yyyy-MM-dd HH:mm:ss} [%thread] %-5level %logger{36} - %msg%n"
  file:
    name: logs/application.log
  logback:
    rollingpolicy:
      max-file-size: 10MB
      max-history: 30
      total-size-cap: 1GB
```

### Log Events

**Security Events:**

- User registration (email masked: xxx...com)
- Login attempts (with IP)
- Failed auth (attempt count)
- Password reset requests
- Account deletions

**Functional Events:**

- Messages created/deleted
- Switch triggered
- Emails sent/failed
- Quartz job execution
- Database migrations

**Error Events:**

- Exceptions with full stack trace
- Validation failures
- External service timeouts

---

## Configuration & Environment

### Application Configuration Files

#### application.yml (Base)

```yaml
spring:
  application:
    name: dhs-api
  jpa:
    hibernate:
      ddl-auto: validate
  flyway:
    enabled: true
  jackson:
    serialization:
      write-dates-as-timestamps: false

server:
  port: 8080
  servlet:
    context-path: /api/v1

app:
  jwt:
    secret: ${JWT_SECRET}
    access-token-expiration-ms: 900000
    refresh-token-expiration-ms: 604800000
```

#### application-dev.yml

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/deadhandswitch
    username: dhs_user
    password: dhs_password
  redis:
    host: localhost
    port: 6379
  mail:
    host: localhost
    port: 1025

logging:
  level:
    com.dhs.api: DEBUG
```

#### application-prod.yml

```yaml
spring:
  datasource:
    url: jdbc:postgresql://${DB_HOST}:${DB_PORT}/${DB_NAME}
    username: ${DB_USER}
    password: ${DB_PASSWORD}
  redis:
    host: ${REDIS_HOST}
    port: ${REDIS_PORT}
  mail:
    host: ${MAIL_HOST}
    password: ${MAIL_PASSWORD}

server:
  ssl:
    enabled: true
    key-store: ${SSL_KEYSTORE_PATH}
    key-store-password: ${SSL_KEYSTORE_PASSWORD}
```

### Environment Variables

**Required for Production:**

```bash
# Database
DB_HOST=postgres.example.com
DB_PORT=5432
DB_NAME=deadhandswitch
DB_USER=dhs_user
DB_PASSWORD=<secure>

# Redis
REDIS_HOST=redis.example.com
REDIS_PORT=6379

# JWT
JWT_SECRET=<256-bit-base64-key>

# Encryption
ENCRYPTION_SECRET=<256-bit-key>

# Email
SENDGRID_API_KEY=<sendgrid-key>
MAIL_FROM=noreply@deadhandswitch.com

# AWS (v2)
AWS_ACCESS_KEY=<key>
AWS_SECRET_KEY=<secret>
AWS_REGION=us-east-1

# Application
APP_ENV=production
LOG_LEVEL=INFO
CORS_ORIGINS=https://app.deadhandswitch.com
```

---

## Testing Strategy

### Unit Tests (Services Layer)

```java
@SpringBootTest
class UserServiceTest {

    @MockBean
    private UserRepository userRepository;

    @InjectMocks
    private UserService userService;

    @Test
    void testRegisterNewUser() {
        // Arrange
        RegisterRequest request = new RegisterRequest("user@example.com", "Pass123!");

        // Act
        UserResponse response = userService.register(request);

        // Assert
        assertNotNull(response.getUserId());
        assertEquals("user@example.com", response.getEmail());
    }
}
```

### Integration Tests

```java
@SpringBootTest
@Testcontainers
class AuthControllerIntegrationTest {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16");

    @Autowired
    private TestRestTemplate restTemplate;

    @Test
    void testLoginFlow() {
        // Register
        RegisterRequest register = new RegisterRequest(...);
        restTemplate.postForEntity("/auth/register", register, AuthResponse.class);

        // Login
        LoginRequest login = new LoginRequest(...);
        ResponseEntity<AuthResponse> response = restTemplate.postForEntity(
            "/auth/login", login, AuthResponse.class
        );

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody().getAccessToken());
    }
}
```

### Test Coverage Goals

| Module        | Coverage Target |
| ------------- | --------------- |
| Auth Service  | 95%             |
| User Service  | 90%             |
| Switch Engine | 95%             |
| Encryption    | 100%            |
| Controllers   | 80%             |
| **Total**     | **>85%**        |

---

## Deployment & DevOps

### Docker Setup

**Dockerfile:**

```dockerfile
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
COPY target/dhs-api-0.0.1-SNAPSHOT.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
```

**Docker Compose (Development):**

```yaml
version: "3.8"
services:
  postgres:
    image: postgres:16-alpine
    environment:
      POSTGRES_DB: deadhandswitch
      POSTGRES_USER: dhs_user
      POSTGRES_PASSWORD: dhs_password
    ports:
      - "5432:5432"
    volumes:
      - pgdata:/var/lib/postgresql/data

  redis:
    image: redis:7-alpine
    ports:
      - "6379:6379"

  api:
    build: .
    ports:
      - "8080:8080"
    environment:
      SPRING_PROFILES_ACTIVE: dev
      DB_HOST: postgres
      REDIS_HOST: redis
    depends_on:
      - postgres
      - redis

volumes:
  pgdata:
```

### Kubernetes Deployment (Future)

```yaml
apiVersion: apps/v1
kind: Deployment
metadata:
  name: dhs-api
spec:
  replicas: 3
  selector:
    matchLabels:
      app: dhs-api
  template:
    metadata:
      labels:
        app: dhs-api
    spec:
      containers:
        - name: dhs-api
          image: dhs-api:latest
          ports:
            - containerPort: 8080
          env:
            - name: DB_HOST
              valueFrom:
                configMapKeyRef:
                  name: dhs-config
                  key: db-host
          resources:
            requests:
              memory: "512Mi"
              cpu: "250m"
            limits:
              memory: "1Gi"
              cpu: "500m"
          livenessProbe:
            httpGet:
              path: /health
              port: 8080
            initialDelaySeconds: 30
            periodSeconds: 10
          readinessProbe:
            httpGet:
              path: /ready
              port: 8080
            initialDelaySeconds: 5
            periodSeconds: 5
```

### CI/CD Pipeline (GitHub Actions)

```yaml
name: Deploy to Production

on:
  push:
    branches: [main]

jobs:
  build:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v2
      - name: Set up Java
        uses: actions/setup-java@v2
        with:
          java-version: "17"
      - name: Build with Maven
        run: ./mvnw clean package -DskipTests
      - name: Run tests
        run: ./mvnw test
      - name: Build Docker image
        run: docker build -t dhs-api:${{ github.sha }} .
      - name: Push to registry
        run: |
          docker tag dhs-api:${{ github.sha }} registry.example.com/dhs-api:latest
          docker push registry.example.com/dhs-api:latest
      - name: Deploy to K8s
        run: kubectl set image deployment/dhs-api dhs-api=registry.example.com/dhs-api:latest
```

---

## Development Phases

### Phase 1: Foundation & Setup (Weeks 1-2) ✅ COMPLETED

**Deliverables:**

- [x] Spring Boot project scaffolding
- [x] Docker Compose setup (PostgreSQL, Redis, MailHog)
- [x] Flyway migrations (5 tables)
- [x] JPA entities (7 entities, 4 enums)
- [x] Global exception handler
- [x] API response wrapper
- [x] Maven configuration
- [x] README + project documentation

**Acceptance Criteria:**

- Application starts without errors
- Docker containers start and connect
- Migrations run successfully
- Swagger UI accessible at `/swagger-ui.html`

---

### Phase 2: Authentication & User Management (Weeks 3-4)

**Tasks:**

- [ ] JWT token provider (generation + validation)
- [ ] Spring Security configuration
- [ ] Password hashing (bcrypt)
- [ ] Register endpoint with validation
- [ ] Login endpoint with auto check-in
- [ ] Refresh token endpoint
- [ ] Password reset flow (forgot + reset)
- [ ] User profile CRUD (GET, PUT)
- [ ] Manual check-in endpoint
- [ ] Account deletion endpoint

**Deliverables:**

- Authentication service
- JWT filter
- Auth controller
- DTOs (LoginRequest, AuthResponse, etc.)
- Unit tests (Auth service)
- Integration tests (Auth endpoints)

**Acceptance Criteria:**

- Register/login/refresh workflow completes
- JWT tokens validate correctly
- Password meets security requirements
- Password reset email works (MailHog)
- All tests pass (>90% coverage)

---

### Phase 3: Contacts & Messages (Weeks 5-6)

**Tasks:**

- [ ] Contact CRUD operations
- [ ] Contact validation (email, phone)
- [ ] AES-256 encryption service
- [ ] Message CRUD with encryption
- [ ] Message-recipient assignment
- [ ] Pagination & filtering
- [ ] Soft deletion support
- [ ] Unit tests

**Deliverables:**

- ContactService, ContactRepository
- MessageService, MessageRepository
- EncryptionService (AES-256)
- Controllers for contacts & messages
- DTOs for request/response
- Integration tests

**Acceptance Criteria:**

- Messages encrypt/decrypt correctly
- Pagination works
- Owner verification enforced
- Contacts and messages fully CRUD
- 85%+ test coverage

---

### Phase 4: Switch Engine & Scheduler (Weeks 7-9)

**Tasks:**

- [ ] SwitchService with state machine
- [ ] Arm/disarm endpoints
- [ ] Manual trigger with 24h delay
- [ ] Cancel trigger endpoint
- [ ] Quartz scheduler configuration
- [ ] DeadlineCheckJob (hourly)
- [ ] DeliveryRetryJob (every 15 min)
- [ ] DataCleanupJob (daily)
- [ ] Email templates

**Deliverables:**

- SwitchService with business logic
- Switch controller endpoints
- Quartz job implementations
- NotificationService
- Email templates (8 types)
- Integration tests with fake Quartz

**Acceptance Criteria:**

- State transitions work correctly
- Manual trigger delayed 24 hours
- Quartz jobs execute on schedule
- Emails send via MailHog
- Warning sent at right time
- Cancel works within 24h window

---

### Phase 5: Testing & Documentation (Weeks 10-11)

**Tasks:**

- [ ] Unit test suite (>85% coverage)
- [ ] Integration tests (end-to-end flows)
- [ ] Performance tests (load testing)
- [ ] Security tests (SQL injection, XSS)
- [ ] API documentation (Swagger completed)
- [ ] Developer guides
- [ ] Deployment guides
- [ ] Troubleshooting docs

**Deliverables:**

- Complete test suite (JUnit 5)
- Code coverage report (85%+)
- Load test results (< 200ms p99)
- Security audit report
- Full API documentation
- Architecture diagrams

**Acceptance Criteria:**

- 85%+ code coverage
- All tests passing
- Load tests successful
- Zero critical security issues
- All endpoints documented

---

### Phase 6: Polish & Launch (Weeks 12-13)

**Tasks:**

- [ ] Performance optimization
- [ ] Error message refinement
- [ ] Input validation enhancement
- [ ] Rate limiting
- [ ] Monitoring/alerting setup
- [ ] Production deployment
- [ ] User acceptance testing
- [ ] Launch preparation

**Deliverables:**

- Production-ready code
- Monitoring dashboard
- Alerting rules
- Deployment runbook
- Go-live checklist

**Acceptance Criteria:**

- Performance: p99 < 200ms
- Uptime: 99.9%
- Error handling robust
- Monitoring active
- Ready for users

---

## Future Enhancements (v2+)

### v2 Features

#### File Attachments

- AWS S3 integration
- File upload to messages
- File encryption
- Virus scanning (ClamAV)
- CDN delivery (CloudFront)

#### Video Messages

- Video upload support
- Transcoding (FFmpeg)
- Adaptive bitrate streaming
- Thumbnail generation
- Duration limits (10 min max)

#### Per-Message Timers

- Different timer per message
- Message scheduling
- Selective delivery

#### Contact Verification

- Email verification links
- Phone OTP verification
- Contact approval workflow
- Attestation of receipt

#### Advanced Security

- Two-factor authentication (2FA)
- Biometric authentication
- Hardware key support
- End-to-end encryption (E2EE)
- Zero-knowledge encryption

#### Analytics & Reporting

- User dashboard
- Delivery analytics
- System health metrics
- Admin reporting

#### Mobile Apps

- Native iOS app
- Native Android app
- Push notifications
- Biometric unlock

#### Enterprise Features

- Multi-user accounts
- Role-based access control
- Audit logs with retention
- Compliance reporting (GDPR, HIPAA)
- Custom branding

---

## Verification & Checklist

### Pre-Launch Checklist

#### Database

- [ ] All 7 tables created with migrations
- [ ] Indexes present for query optimization
- [ ] Foreign keys with cascade rules
- [ ] Timestamp auditing in place

#### API Endpoints (7 groups, 25+ endpoints)

- [ ] Auth (5 endpoints)
- [ ] User (4 endpoints)
- [ ] Contact (4 endpoints)
- [ ] Message (5 endpoints)
- [ ] Switch (6 endpoints)
- [ ] Files (2 endpoints, disabled)
- [ ] Activity logs (1 endpoint)

#### Security

- [ ] JWT token implementation
- [ ] Password hashing (bcrypt)
- [ ] AES-256 encryption
- [ ] CORS configured
- [ ] Security headers added
- [ ] Input validation complete
- [ ] SQL injection prevention
- [ ] Rate limiting enabled

#### Testing

- [ ] Unit tests (>85% coverage)
- [ ] Integration tests (auth, CRUD flows)
- [ ] End-to-end trigger flow
- [ ] Error handling tests

#### Documentation

- [ ] API documentation (Swagger)
- [ ] Database schema diagram
- [ ] Architecture diagram
- [ ] Deployment guide
- [ ] Developer guide
- [ ] Troubleshooting guide

#### DevOps

- [ ] Docker image builds
- [ ] Docker Compose works
- [ ] Kubernetes manifests ready
- [ ] CI/CD pipeline configured
- [ ] Health checks implemented
- [ ] Logging configured

### Manual Test Scenarios

#### Scenario 1: Complete User Journey

```
1. Register new user
2. Create 2 contacts
3. Create 3 messages (encrypted)
4. Assign contacts to messages
5. Arm the switch
6. Wait 24 hours (or set short timer for testing)
7. Messages delivered to contacts
8. Verify email content
9. Check delivery logs
✓ Success: All messages received correctly
```

#### Scenario 2: Manual Trigger

```
1. User triggers switch manually (+ password)
2. Status = PENDING_TRIGGER
3. Confirmation email sent to user
4. Wait 24 hours
5. Messages sent to contacts
6. Status = TRIGGERED
✓ Success: All messages delivered after 24h
```

#### Scenario 3: Cancel Trigger

```
1. User initiates manual trigger
2. Within 24 hours, user cancels (+ password)
3. Status reverts to ARMED
4. No messages sent
5. Cancellation email sent
✓ Success: Trigger cancelled, no delivery
```

#### Scenario 4: Warning Email

```
1. User arms switch (30-day default)
2. Scheduler runs daily
3. At 5 days before deadline: Warning email sent
4. At 24 hours before deadline: Pre-trigger email sent
5. At deadline: Messages delivered
✓ Success: Emails sent at right times
```

---

## Appendix: Technology Decision Records

### Why PostgreSQL?

- Open source, mature, reliable
- JSONB support for future flexibility
- Excellent full-text search
- Window functions for analytics
- Great with Spring Data JPA/Hibernate

### Why Redis?

- In-memory caching (session data)
- Job queue for Quartz (future)
- Distributed locking (prevent duplicate jobs)
- Sub-second response times

### Why Quartz Scheduler?

- Clustering support (if needed)
- JDBC job store (survives restarts)
- Complex cron expressions
- Well-integrated with Spring Boot

### Why AES-256?

- Industry standard encryption
- Fast (hardware accelerated on modern CPUs)
- 256-bit key = unbreakable (except quantum)
- No additional dependencies needed (Java built-in)

### Why JWT?

- Stateless authentication (no session storage)
- Scales horizontally
- Microservice-friendly
- Standard (RFC 7519)

### Why Spring Security?

- Out-of-the-box CSRF protection
- Servlet filter integration
- Excellent documentation
- Industry standard

---

## Support & Contact

- **Documentation:** See README.md and architecture diagrams
- **Questions:** Refer to developer guide in `/docs`
- **Issues:** Use GitHub Issues with template
- **Security:** Report to security@deadhandswitch.com (responsible disclosure)

---

**Document Version:** 1.0  
**Last Updated:** March 1, 2026  
**Status:** Ready for Implementation  
**Next Review:** After Phase 2 completion
