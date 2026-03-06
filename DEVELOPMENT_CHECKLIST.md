# DHS API — Development Checklist & Progress Tracker

**Project:** Dead Hand Switch (DHS) Backend API  
**Date Created:** March 1, 2026  
**Status:** MVP Planning Phase → Ready for Phase 2

---

## 📋 Master Checklist

This document is your development roadmap. Check items off as they're completed.

---

## Phase 1: Foundation (COMPLETED ✅)

### Project Setup

- [x] Spring Boot 3.3.6 project created
- [x] Maven POM.xml configured with all dependencies
- [x] Java 17 compatibility verified
- [x] Docker Compose setup (PostgreSQL, Redis, MailHog)
- [x] `.gitignore` configured

### Database Setup

- [x] PostgreSQL 16 Docker image
- [x] Flyway migrations created (V1-V5)
  - [x] V1: Users table
  - [x] V2: Contacts table
  - [x] V3: Messages table
  - [x] V4: Switch_config table
  - [x] V5: Delivery_log & Activity_log tables
- [x] Indexes created for performance
- [x] Foreign keys with cascades

### JPA Entities

- [x] User entity (with auditing)
- [x] Contact entity
- [x] Message entity
- [x] SwitchConfig entity
- [x] DeliveryLog entity
- [x] ActivityLog entity
- [x] MessageRecipient entity
- [x] Enums: MessageType, DeliveryStatus, SwitchStatus, ActivityAction

### Core Infrastructure

- [x] Global exception handler
- [x] ApiResponse wrapper
- [x] API base path (/api/v1)
- [x] Swagger/OpenAPI configuration
- [x] CORS configuration (basic)
- [x] Logging setup

### Documentation

- [x] README.md
- [x] Project structure documentation
- [x] Implementation plan

### Verification

- [x] Application starts without errors
- [x] Docker Compose works
- [x] Migrations run successfully
- [x] Swagger UI accessible
- [x] Database connects properly

---

## Phase 2: Authentication & Users (WEEKS 3-4)

### Authentication Module

- [ ] JwtTokenProvider class
  - [ ] generateAccessToken() method
  - [ ] generateRefreshToken() method
  - [ ] validateToken() method
  - [ ] getUserIdFromToken() method
  - [ ] Test token generation & validation
- [ ] JwtAuthenticationFilter
  - [ ] Extract token from request header
  - [ ] Validate token
  - [ ] Set SecurityContext
  - [ ] Handle expired tokens
- [ ] AuthController
  - [ ] POST /auth/register endpoint
  - [ ] POST /auth/login endpoint
  - [ ] POST /auth/refresh endpoint
  - [ ] POST /auth/forgot-password endpoint
  - [ ] POST /auth/reset-password endpoint
- [ ] AuthService
  - [ ] register() with validation
  - [ ] login() with check-in update
  - [ ] refreshToken() with rotation
  - [ ] forgotPassword() with email
  - [ ] resetPassword() with token verification
- [ ] Password reset token mechanism
  - [ ] Generate reset token
  - [ ] Store token temporarily
  - [ ] Verify token on reset
  - [ ] 1-hour expiration

### Security Configuration

- [ ] SecurityConfig class
  - [ ] StatelessJWT configuration
  - [ ] Public endpoint whitelist (auth, swagger)
  - [ ] Protected endpoint setup
  - [ ] Password encoder (bcrypt)
- [ ] CORS full configuration
  - [ ] Allowed origins
  - [ ] Allowed methods
  - [ ] Allowed headers
- [ ] Security headers
  - [ ] X-Content-Type-Options
  - [ ] X-Frame-Options
  - [ ] Strict-Transport-Security
  - [ ] X-XSS-Protection

### User Management

- [ ] UserController
  - [ ] GET /users/me
  - [ ] PUT /users/me
  - [ ] POST /users/me/check-in
  - [ ] DELETE /users/me
- [ ] UserService
  - [ ] getProfile()
  - [ ] updateProfile()
  - [ ] manualCheckIn()
  - [ ] deleteAccount()
- [ ] Input validation
  - [ ] Email format
  - [ ] Password strength (8+, mixed case, digit, special)
  - [ ] Phone format (international)
  - [ ] Name length

### DTOs & Responses

- [ ] LoginRequest / LoginResponse
- [ ] RegisterRequest / AuthResponse
- [ ] RefreshTokenRequest / RefreshTokenResponse
- [ ] UserResponse (profile)
- [ ] UpdateUserRequest
- [ ] CheckInResponse

### Testing

- [ ] AuthService unit tests
  - [ ] Register validation tests
  - [ ] Login success/failure tests
  - [ ] Password verification tests
- [ ] JwtTokenProvider unit tests
  - [ ] Token generation tests
  - [ ] Token validation tests
  - [ ] Expiration tests
- [ ] AuthController integration tests
  - [ ] Register flow
  - [ ] Login flow
  - [ ] Token refresh flow
  - [ ] Password reset flow
- [ ] UserService unit tests
  - [ ] Profile CRUD tests
  - [ ] Check-in tests
- [ ] Test coverage > 90%

### Documentation

- [ ] Auth endpoints documented in Swagger
- [ ] Password requirements documented
- [ ] JWT token flow documented
- [ ] Error responses documented

### Verification

- [ ] `POST /auth/register` works end-to-end
- [ ] `POST /auth/login` returns valid JWT
- [ ] JWT can be used to access protected endpoints
- [ ] Expired token returns 401
- [ ] Password reset email works (MailHog)
- [ ] All tests pass
- [ ] Swagger shows all endpoints

---

## Phase 3: Contacts & Messages (WEEKS 5-6)

### Contacts Module

- [ ] ContactController
  - [ ] GET /contacts (list with pagination)
  - [ ] POST /contacts (create)
  - [ ] PUT /contacts/{id} (update)
  - [ ] DELETE /contacts/{id} (delete)
- [ ] ContactService
  - [ ] listContacts() with pagination
  - [ ] createContact()
  - [ ] updateContact()
  - [ ] deleteContact()
  - [ ] Duplicate prevention
- [ ] ContactRepository
  - [ ] Custom query for duplicates
  - [ ] Query by user
  - [ ] Pagination support
- [ ] Validation
  - [ ] Email format
  - [ ] Phone format
  - [ ] Relationship type
  - [ ] Max 50 contacts per user

### Encryption Service

- [ ] EncryptionService
  - [ ] encrypt() with AES-256-CBC
  - [ ] decrypt() with AES-256-CBC
  - [ ] Key derivation (SHA256)
  - [ ] Random IV generation
  - [ ] Base64 encoding/decoding
- [ ] Test encryption/decryption
  - [ ] Verify ciphertext changes with different IVs
  - [ ] Verify decryption returns original text
  - [ ] Test with special characters

### Messages Module

- [ ] MessageController
  - [ ] GET /messages (list with pagination)
  - [ ] POST /messages (create)
  - [ ] GET /messages/{id} (get detail with decryption)
  - [ ] PUT /messages/{id} (update)
  - [ ] DELETE /messages/{id} (delete)
  - [ ] POST /messages/{id}/recipients (assign contacts)
- [ ] MessageService
  - [ ] createMessage() with encryption
  - [ ] getMessage() with decryption
  - [ ] updateMessage() with re-encryption
  - [ ] deleteMessage()
  - [ ] assignRecipients()
  - [ ] listMessages() with pagination
- [ ] MessageRepository
  - [ ] Query by user
  - [ ] Query by is_enabled flag
  - [ ] Pagination support
- [ ] Validation
  - [ ] Max 50,000 chars per message
  - [ ] Max 500 messages per user
  - [ ] Title required (1-255 chars)
  - [ ] At least 1 recipient required

### Message Recipients

- [ ] MessageRecipientRepository
  - [ ] Query by message_id
  - [ ] Query by contact_id
  - [ ] Uniqueness constraint
- [ ] Bulk assignment support

### DTOs

- [ ] CreateMessageRequest
- [ ] MessageResponse (list view, no content)
- [ ] MessageDetailResponse (with decrypted content)
- [ ] UpdateMessageRequest
- [ ] AssignRecipientsRequest
- [ ] ContactResponse / CreateContactRequest / UpdateContactRequest

### Testing

- [ ] EncryptionService tests
  - [ ] Encryption/decryption
  - [ ] Different IVs produce different ciphertext
  - [ ] Invalid ciphertext fails gracefully
- [ ] MessageService tests
  - [ ] Create with encryption
  - [ ] Decrypt only for owner
  - [ ] Update with re-encryption
  - [ ] Delete with cascade
- [ ] ContactService tests
  - [ ] CRUD operations
  - [ ] Duplicate prevention
  - [ ] Ownership verification
- [ ] Integration tests
  - [ ] Create contact + message + assign recipient flow
- [ ] Test coverage > 85%

### Documentation

- [ ] Encryption algorithm documented
- [ ] Message API documented in Swagger
- [ ] Contact API documented in Swagger
- [ ] Ownership verification explained

### Verification

- [ ] Create contact works
- [ ] Create message with encryption works
- [ ] Decrypt message (verify original text)
- [ ] Assign contacts to message
- [ ] List messages (no content shown)
- [ ] Get message detail (content decrypted)
- [ ] Pagination works
- [ ] Ownership verification works
- [ ] All tests pass

---

## Phase 4: Switch Engine & Scheduler (WEEKS 7-9)

### Switch Engine Service

- [ ] SwitchService class
  - [ ] armSwitch() - enable monitoring
  - [ ] disarmSwitch() - disable monitoring
  - [ ] manualTrigger() with password verification
  - [ ] cancelTrigger() within 24h window
  - [ ] updateNextDeadline() on check-in
  - [ ] State machine logic
- [ ] SwitchConfigRepository
  - [ ] Query for deadline checking
  - [ ] Query for pending triggers
  - [ ] Custom queries for scheduler

### Switch Controller

- [ ] GET /switch/status
- [ ] PUT /switch/config (update inactivity days)
- [ ] POST /switch/arm
- [ ] POST /switch/disarm
- [ ] POST /switch/trigger (manual, with password)
- [ ] POST /switch/cancel-trigger (with password)

### State Machine

- [ ] DISARMED state
- [ ] ARMED state
- [ ] WARNING_SENT state
- [ ] PENDING_TRIGGER state
- [ ] TRIGGERED state
- [ ] Validate all transitions
- [ ] Prevent invalid transitions

### Quartz Scheduler Setup

- [ ] QuartzConfig class
  - [ ] Job detail beans
  - [ ] Trigger definitions
  - [ ] Cron expressions
- [ ] Distributed lock (prevent duplicate runs)
- [ ] Error handling in jobs

### DeadlineCheckJob

- [ ] Runs hourly: "0 0 \* \* \* ?"
- [ ] Find ARMED configs with upcoming deadlines
- [ ] At 5 days before: Send warning email
  - [ ] Update warningSentAt
  - [ ] Change status to WARNING_SENT
  - [ ] Send email to user
- [ ] At deadline: Trigger messages
  - [ ] Load all enabled messages
  - [ ] Load all contacts
  - [ ] For each message/contact combo:
    - [ ] Create delivery_log entry
    - [ ] Queue email delivery
  - [ ] Set status = TRIGGERED
  - [ ] Set triggeredAt timestamp
- [ ] Find PENDING_TRIGGER configs > 24h old
  - [ ] Trigger messages (same as above)
- [ ] Handle exceptions gracefully
- [ ] Log metrics

### DeliveryRetryJob

- [ ] Runs every 15 min: "0 _/15 _ \* \* ?"
- [ ] Find failed deliveries (status=FAILED, retry_count<3)
- [ ] Attempt resend for each
  - [ ] Increment retry_count
  - [ ] If success: status = SENT, sentAt = now
  - [ ] If fail: log error_message
- [ ] After 3 failures: alert admin
- [ ] Log metrics

### DataCleanupJob

- [ ] Runs daily at 2 AM: "0 0 2 \* \* ?"
- [ ] Delete activity_logs older than 90 days
- [ ] Clear Redis sessions
- [ ] Database vacuum
- [ ] Log cleanup stats

### Notification Service

- [ ] NotificationService class
  - [ ] sendWarningEmail()
  - [ ] sendTriggerInitiatedEmail()
  - [ ] sendTriggerCancelledEmail()
  - [ ] sendDeliveryEmails()
  - [ ] sendPasswordResetEmail()
- [ ] Email templates (8 types)
  - [ ] Welcome email
  - [ ] Check-in reminder
  - [ ] Warning email (5 days before)
  - [ ] Trigger initiated (24h notice)
  - [ ] Trigger cancelled
  - [ ] Messages delivered
  - [ ] Password reset
  - [ ] Account deleted
- [ ] Email sending
  - [ ] SendGrid integration
  - [ ] MailHog for dev/testing
  - [ ] Error handling
  - [ ] Logging

### Activity Logging

- [ ] ActivityLogService
  - [ ] log() method
  - [ ] Automatic IP capture
  - [ ] User lookup verification
  - [ ] Action types (LOGIN, MESSAGE_CREATE, SWITCH_TRIGGER, etc.)

### DTOs

- [ ] SwitchStatusResponse
- [ ] SwitchConfigRequest
- [ ] TriggerRequest / TriggerResponse
- [ ] CancelTriggerRequest

### Testing

- [ ] SwitchService tests
  - [ ] Arm/disarm functionality
  - [ ] Manual trigger with 24h delay
  - [ ] Cancel trigger within window
  - [ ] Cancel trigger after window (fails)
  - [ ] State transitions
- [ ] DeadlineCheckJob tests
  - [ ] Finds expired deadlines
  - [ ] Sends warnings at right time
  - [ ] Triggers messages at deadline
  - [ ] Handles PENDING_TRIGGER correctly
- [ ] DeliveryRetryJob tests
  - [ ] Finds failed deliveries
  - [ ] Retries up to 3 times
  - [ ] Marks as final failed
- [ ] Scheduler integration tests
  - [ ] Jobs run on schedule (mock time)
  - [ ] Email delivery logged
- [ ] Test coverage > 95% (critical logic)

### Documentation

- [ ] Switch state machine diagram
- [ ] Trigger flow diagram
- [ ] Job execution flow documented
- [ ] Email templates documented
- [ ] All endpoints documented in Swagger
- [ ] Business rules documented

### Verification

- [ ] Arm switch works (with valid config)
- [ ] Disarm switch works
- [ ] Manual trigger sets PENDING_TRIGGER status
- [ ] Trigger initiated email sent
- [ ] Within 24h, trigger can be cancelled
- [ ] After 24h, trigger cannot be cancelled
- [ ] Quartz job runs (verify in logs)
- [ ] Warning email sent 5 days before deadline
- [ ] Messages sent at deadline
- [ ] All emails visible in MailHog
- [ ] Delivery_log entries created & updated
- [ ] Activity_log entries created
- [ ] All tests pass

---

## Phase 5: Testing & Documentation (WEEKS 10-11)

### Unit Tests

- [ ] Auth tests (>95%)
- [ ] User tests (>90%)
- [ ] Contact tests (>90%)
- [ ] Message tests (>90%)
- [ ] Encryption tests (100%)
- [ ] Switch tests (>95%)
- [ ] All services (>85%)

### Integration Tests

- [ ] Full registration + login flow
- [ ] Create contact + message + assign flow
- [ ] Switch arm/trigger/cancel flow
- [ ] Quartz job execution (mocked time)

### Load Tests

- [ ] Response time < 200ms (p99)
- [ ] Can handle 100 concurrent users
- [ ] Database connection pooling working

### Security Tests

- [ ] SQL injection attempts fail
- [ ] XSS attempts fail
- [ ] CSRF protection (if stateful)
- [ ] Invalid JWT rejected
- [ ] Expired JWT rejected
- [ ] Password reset token single-use
- [ ] Ownership verification works

### API Documentation

- [ ] All endpoints in Swagger
- [ ] Example requests/responses
- [ ] Error responses documented
- [ ] Authentication header requirement
- [ ] Rate limits documented (if implemented)

### Code Quality

- [ ] Code coverage > 85%
- [ ] No critical SonarQube issues
- [ ] No TODOs in main code
- [ ] Consistent code style

### Documentation Completion

- [ ] Swagger/OpenAPI complete
- [ ] Architecture diagrams updated
- [ ] Database schema documented
- [ ] API user guide
- [ ] Developer guide
- [ ] Troubleshooting guide
- [ ] Deployment guide

### Verification

- [ ] All unit tests pass
- [ ] All integration tests pass
- [ ] Code coverage > 85%
- [ ] No critical issues
- [ ] Swagger fully populated
- [ ] All documentation complete

---

## Phase 6: Polish & Launch (WEEKS 12-13)

### Performance Optimization

- [ ] Profile application (CPU, memory)
- [ ] Optimize slow queries
- [ ] Add missing indexes
- [ ] Implement caching where beneficial
- [ ] Connection pool tuning

### Error Message Refinement

- [ ] Review all error messages
- [ ] Ensure user-friendly
- [ ] Ensure secure (no stack traces)
- [ ] Consistent format

### Input Validation Enhancement

- [ ] Review all inputs
- [ ] Add size limits
- [ ] Add type validation
- [ ] Test edge cases

### Rate Limiting (Optional MVP)

- [ ] Rate limit config
- [ ] Implement rate limiting
- [ ] Return 429 on limit exceeded

### Monitoring & Alerting Setup

- [ ] Logging configuration review
- [ ] Metrics collection setup
- [ ] Health check endpoint
- [ ] Readiness probe
- [ ] Alert rules defined

### Production Deployment

- [ ] Secrets management (env vars)
- [ ] Database initialization
- [ ] Redis initialization
- [ ] TLS/HTTPS configuration
- [ ] Load balancer setup
- [ ] Health checks enabled

### User Acceptance Testing

- [ ] Create test user accounts
- [ ] Manual full flow testing
- [ ] Email delivery verification
- [ ] Trigger flow verification
- [ ] Error handling verification

### Go-Live Checklist

- [ ] Backup strategy in place
- [ ] Disaster recovery plan
- [ ] Monitoring alerts active
- [ ] Support plan in place
- [ ] Documentation complete
- [ ] Team trained

### Verification

- [ ] Performance targets met
- [ ] Error messages reviewed
- [ ] Input validation comprehensive
- [ ] Rate limiting working
- [ ] Monitoring active
- [ ] Production ready

---

## Development Guidelines

### Code Standards

- [ ] Follow Spring Boot best practices
- [ ] Use Spring Security properly
- [ ] Validate all inputs
- [ ] Use transactions correctly
- [ ] Handle exceptions properly
- [ ] Log appropriately

### Git Workflow

- [ ] Use feature branches
- [ ] Write descriptive commit messages
- [ ] One feature per PR
- [ ] Request code reviews
- [ ] Update documentation

### Testing Requirements

- [ ] Write tests before/with code
- [ ] Aim for high coverage (>85%)
- [ ] Test happy path + error cases
- [ ] Use meaningful test names
- [ ] Mock external dependencies

### Documentation Requirements

- [ ] Update README.md
- [ ] Add JavaDoc comments
- [ ] Document APIs in Swagger
- [ ] Update architecture diagrams
- [ ] Keep this checklist current

---

## Known Risks & Mitigations

| Risk                          | Impact                       | Mitigation                                  |
| ----------------------------- | ---------------------------- | ------------------------------------------- |
| Quartz job failure            | Messages not sent            | Good error handling, monitoring, retries    |
| Email delivery failure        | Users don't receive messages | Retry mechanism, delivery_log tracking      |
| Encryption key loss           | Cannot decrypt messages      | Key management, backups, testing            |
| Database migration failure    | Cannot start application     | Test migrations on dev first                |
| Password reset token exposure | Account takeover             | Single-use token, 1-hour expiry, HTTPS only |

---

## Success Criteria

✅ **Phase 1:** Complete (boilerplate ready)
✅ **Phase 2:** All auth tests pass, JWT working, user profile CRUD working
✅ **Phase 3:** Messages encrypted/decrypted correctly, contacts managed, all tests >85%
✅ **Phase 4:** Switch state machine correct, jobs run on schedule, emails delivered
✅ **Phase 5:** Code coverage >85%, all tests pass, documentation complete
✅ **Phase 6:** Performance targets met, production ready, monitoring active

---

## Progress Tracking

### Current Status

- **Phase:** 1 (Foundation)
- **Status:** ✅ COMPLETE
- **Next Phase:** 2 (Authentication & Users)
- **Timeline:** Weeks 3-4

### Estimated Timeline

- Phase 1: Weeks 1-2 ✅ DONE
- Phase 2: Weeks 3-4 → START NEXT
- Phase 3: Weeks 5-6
- Phase 4: Weeks 7-9
- Phase 5: Weeks 10-11
- Phase 6: Weeks 12-13

---

## Resources

- **Documentation:** See DOCUMENTATION_INDEX.md
- **Specifications:** See MVP_SPECIFICATION.md
- **Architecture:** See TECHNICAL_ARCHITECTURE.md
- **Quick Start:** See QUICK_START.md

---

## Team Members

| Role          | Name | Contact |
| ------------- | ---- | ------- |
| Product Owner | TBD  |         |
| Tech Lead     | TBD  |         |
| Backend Lead  | TBD  |         |
| DevOps Lead   | TBD  |         |

---

**Last Updated:** March 1, 2026  
**Next Review:** After Phase 2 completion  
**Created For:** DHS API Development Team
