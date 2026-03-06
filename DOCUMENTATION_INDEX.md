# DHS API — Documentation Index & Navigation Guide

**Welcome to the Dead Hand Switch (DHS) API Documentation Hub**

This is your central navigation point for all project documentation. Choose your starting point based on your role.

---

## 🚀 Quick Navigation

### For New Developers (START HERE)

1. **Read First:** `QUICK_START.md` (15 min read)
   - What is DHS?
   - Technology stack overview
   - Quick development setup
   - Common scenarios

2. **Then Read:** `README.md` (10 min read)
   - Project overview
   - How to run locally
   - API endpoints summary

3. **Deep Dive:** `MVP_SPECIFICATION.md` (60 min read)
   - Complete specification
   - All requirements
   - Database schema
   - Full API documentation

### For Architects & Tech Leads

1. `MVP_SPECIFICATION.md` - Complete system design
2. `TECHNICAL_ARCHITECTURE.md` - Implementation details
3. Database schema diagrams (in specification)
4. API architecture overview (in specification)

### For QA & Testers

1. `QUICK_START.md` - Setup & basic flow
2. `MVP_SPECIFICATION.md` - API endpoints (Section 6)
3. Testing strategy (Section 14 of spec)
4. Manual test scenarios (in spec)

### For DevOps & Deployment

1. `README.md` - Docker setup
2. `MVP_SPECIFICATION.md` - Section 15 (Deployment & DevOps)
3. `TECHNICAL_ARCHITECTURE.md` - Section 10 (Deployment Architecture)
4. `docker-compose.yml` - Local development setup

### For Product & Management

1. `MVP_SPECIFICATION.md` - Executive Summary & Vision
2. Development phases (Section 16 of spec)
3. Feature list & constraints

---

## 📚 Documentation Files

### 1. **README.md**

- **Length:** 10-15 minutes
- **Content:**
  - Project overview
  - Tech stack summary
  - Quick start instructions
  - API endpoints table
  - How to run locally
- **Use Case:** First impression, project setup
- **Audience:** Everyone

---

### 2. **QUICK_START.md** ⭐ START HERE

- **Length:** 15 minutes
- **Content:**
  - What is DHS? (simple explanation)
  - Key concepts
  - Technology stack
  - Core API endpoints (reference)
  - Development workflow
  - Common scenarios & solutions
  - Environment variables
  - Troubleshooting
- **Use Case:** Onboarding new developers
- **Audience:** Developers, interns

---

### 3. **MVP_SPECIFICATION.md** 📖 MAIN REFERENCE

- **Length:** 2-3 hours (comprehensive)
- **Content:**
  - Executive summary
  - Project vision & business rules
  - Technology stack (detailed)
  - System architecture diagrams
  - Complete database schema with ERD
  - Full API specification (all 25+ endpoints)
  - Authentication & security details
  - Dead hand switch engine logic
  - Notification system
  - Scheduler & background jobs
  - File management (MVP: disabled)
  - Error handling & logging
  - Configuration & environment
  - Testing strategy
  - Deployment & DevOps
  - Development phases (with timelines)
  - Future enhancements (v2)
  - Verification checklist
  - Technology decision records
- **Use Case:** Comprehensive reference, implementation guide
- **Audience:** Developers, architects, anyone needing details

---

### 4. **TECHNICAL_ARCHITECTURE.md** 🏗️ DEEP DIVE

- **Length:** 1-2 hours (technical deep dive)
- **Content:**
  - Layered architecture explanation
  - Component interaction model
  - Core modules breakdown:
    - Authentication module
    - User management module
    - Message & encryption module
    - Switch engine module
    - Scheduler jobs module
  - Data flow diagrams
  - Implementation patterns
  - Database query optimization
  - Error handling strategy
  - Performance considerations
  - Security implementation details
  - Testing approach (with code examples)
  - Deployment architecture
- **Use Case:** Implementation details, code patterns
- **Audience:** Backend developers, architects

---

### 5. **This File (Documentation Index)**

- **Length:** 10 minutes
- **Content:**
  - Navigation guide
  - What each document contains
  - Which document to read based on role
  - Important concepts index
  - Useful queries & links
- **Use Case:** Finding what you need
- **Audience:** Everyone

---

## 🎯 Key Concepts Index

Need to understand something specific? Find it here:

### Authentication & Security

- JWT tokens: `QUICK_START.md` → "Security Essentials"
- Password hashing: `MVP_SPECIFICATION.md` → Section 7
- Message encryption: `MVP_SPECIFICATION.md` → Section 7
- CORS configuration: `TECHNICAL_ARCHITECTURE.md` → Section 9

### Database

- Schema design: `MVP_SPECIFICATION.md` → Section 5
- Migrations: `README.md` → "Project Structure"
- Query optimization: `TECHNICAL_ARCHITECTURE.md` → Section 5
- Entity relationships: `MVP_SPECIFICATION.md` → Section 5

### API Endpoints

- Complete list: `MVP_SPECIFICATION.md` → Section 6
- Quick reference: `QUICK_START.md` → "Core API Endpoints"
- Error responses: `MVP_SPECIFICATION.md` → Section 6 (Common Response Format)

### Dead Hand Switch Logic

- Overview: `QUICK_START.md` → "Key Concepts"
- State machine: `MVP_SPECIFICATION.md` → Section 8
- Trigger flow: `MVP_SPECIFICATION.md` → Section 8
- Data flow diagrams: `TECHNICAL_ARCHITECTURE.md` → Section 3

### Scheduling & Jobs

- Quartz jobs: `MVP_SPECIFICATION.md` → Section 10
- Implementation: `TECHNICAL_ARCHITECTURE.md` → Section 4.5

### Notifications & Emails

- Email templates: `MVP_SPECIFICATION.md` → Section 9
- Delivery tracking: `MVP_SPECIFICATION.md` → Section 9
- Service implementation: `TECHNICAL_ARCHITECTURE.md` → Section 2.2

### Testing

- Strategy: `MVP_SPECIFICATION.md` → Section 14
- Test patterns: `TECHNICAL_ARCHITECTURE.md` → Section 9

### Deployment

- Docker setup: `README.md` → "Quick Start"
- Production setup: `MVP_SPECIFICATION.md` → Section 15
- Architecture: `TECHNICAL_ARCHITECTURE.md` → Section 10

---

## 💡 Common Questions

### Q: I just started. What should I read first?

**A:** `QUICK_START.md` (15 min), then `README.md` (10 min)

### Q: I need to implement user registration. Where do I start?

**A:**

1. `MVP_SPECIFICATION.md` → Section 6.1 (Register endpoint spec)
2. `TECHNICAL_ARCHITECTURE.md` → Section 2.1 (AuthService implementation)
3. Code examples in TECHNICAL_ARCHITECTURE.md

### Q: How does the switch trigger work?

**A:** `MVP_SPECIFICATION.md` → Section 8 (Dead Hand Switch Engine Logic)

- See "Trigger Process Flow" diagram
- State machine explanation
- Code examples in TECHNICAL_ARCHITECTURE.md

### Q: What's the database schema?

**A:** `MVP_SPECIFICATION.md` → Section 5 (Database Design)

- ERD diagram
- Complete table definitions
- Indexes & performance tuning

### Q: How do I set up development environment?

**A:**

1. `README.md` → "Quick Start"
2. `QUICK_START.md` → "Development Workflow"

### Q: What are the API endpoints?

**A:**

1. Quick reference: `QUICK_START.md` → "Core API Endpoints"
2. Complete spec: `MVP_SPECIFICATION.md` → Section 6 (API Specification)

### Q: How is security implemented?

**A:** `MVP_SPECIFICATION.md` → Section 7 (Authentication & Security)

- Also: `TECHNICAL_ARCHITECTURE.md` → Section 9

### Q: What testing should I do?

**A:** `MVP_SPECIFICATION.md` → Section 14 (Testing Strategy)

- Also: `TECHNICAL_ARCHITECTURE.md` → Section 9

### Q: How do we deploy?

**A:** `MVP_SPECIFICATION.md` → Section 15 (Deployment & DevOps)

- Also: `TECHNICAL_ARCHITECTURE.md` → Section 10

### Q: When do we release v2?

**A:** `MVP_SPECIFICATION.md` → Section 17 (Future Enhancements)

---

## 📋 Development Phases Checklist

### Phase 1: Foundation ✅ COMPLETED

- [x] Spring Boot scaffolding
- [x] Docker Compose setup
- [x] Database migrations
- [x] JPA entities
- [x] Exception handling
- [x] API response wrapper

**Status:** Ready for Phase 2

### Phase 2: Authentication & Users (NEXT)

- [ ] JWT implementation
- [ ] Spring Security config
- [ ] Register/login/refresh
- [ ] Password reset flow
- [ ] User profile CRUD
- [ ] Check-in endpoint

**Timeline:** Weeks 3-4

### Phase 3: Contacts & Messages

- [ ] Contacts CRUD
- [ ] AES-256 encryption
- [ ] Messages CRUD
- [ ] Message-recipient mapping

**Timeline:** Weeks 5-6

### Phase 4: Switch Engine & Scheduler

- [ ] Switch state machine
- [ ] Arm/disarm/trigger endpoints
- [ ] 24-hour delay logic
- [ ] Quartz jobs
- [ ] Email templates

**Timeline:** Weeks 7-9

### Phase 5: Testing & Documentation

- [ ] Unit tests (85%+ coverage)
- [ ] Integration tests
- [ ] Load tests
- [ ] Security audit
- [ ] API documentation

**Timeline:** Weeks 10-11

### Phase 6: Polish & Launch

- [ ] Performance optimization
- [ ] Production deployment
- [ ] User acceptance testing
- [ ] Go-live checklist

**Timeline:** Weeks 12-13

---

## 🔍 Important Files to Know

### Configuration Files

- `pom.xml` - Maven dependencies (check for versions)
- `application.yml` - Base configuration (ports, JPA, Flyway)
- `application-dev.yml` - Development config (local DB)
- `application-prod.yml` - Production config (env vars)
- `docker-compose.yml` - Local infrastructure

### Source Code Entry Points

- `src/main/java/com/dhs/api/DhsApplication.java` - Entry point
- `src/main/java/com/dhs/api/config/SecurityConfig.java` - Auth config
- `src/main/java/com/dhs/api/auth/` - Authentication module
- `src/main/java/com/dhs/api/user/` - User management
- `src/main/java/com/dhs/api/message/` - Message handling
- `src/main/java/com/dhs/api/switchengine/` - Switch logic

### Database Migrations

- `src/main/resources/db/migration/V1__create_users_table.sql`
- `src/main/resources/db/migration/V2__create_contacts_table.sql`
- `src/main/resources/db/migration/V3__create_messages_table.sql`
- `src/main/resources/db/migration/V4__create_switch_config_table.sql`
- `src/main/resources/db/migration/V5__create_delivery_and_activity_log.sql`

---

## 🌐 External Resources

### Spring Boot & Spring Security

- [Spring Boot Docs](https://spring.io/projects/spring-boot)
- [Spring Security Docs](https://spring.io/projects/spring-security)
- [JWT with Spring](https://jwt.io/)

### PostgreSQL

- [PostgreSQL Docs](https://www.postgresql.org/docs/)
- [PostgreSQL Best Practices](https://wiki.postgresql.org/wiki/Performance_Optimization)

### Redis

- [Redis Docs](https://redis.io/documentation)
- [Quartz Scheduler](https://www.quartz-scheduler.org/)

### Security

- [OWASP Top 10](https://owasp.org/www-project-top-ten/)
- [bcrypt](https://en.wikipedia.org/wiki/Bcrypt)
- [AES Encryption](https://en.wikipedia.org/wiki/Advanced_Encryption_Standard)

---

## 🚨 Important Constraints to Remember

### User Limits

- Max 50 contacts per user
- Max 500 messages per user
- Max 100MB per file (v2)
- Max 500MB total per user (v2)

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

### API Rate Limits (Future)

- 100 requests/minute per user
- 1000 requests/minute per IP
- Burst capacity: 150/minute

---

## 📞 Support & Questions

**How to find answers:**

1. Check "Common Questions" section above
2. Search in `MVP_SPECIFICATION.md`
3. Search in `TECHNICAL_ARCHITECTURE.md`
4. Ask team members

**Reporting Issues:**

- Use GitHub Issues with proper template
- Tag with component: `auth`, `switch`, `notification`, etc.
- Include error message and steps to reproduce

**Security Issues:**

- Report to security@deadhandswitch.com (responsible disclosure)
- Do NOT create public issues

---

## 📖 Document Maintenance

**Last Updated:** March 1, 2026  
**Next Review:** After Phase 2 completion  
**Maintainer:** Development Team

**To Update Docs:**

1. Make changes in corresponding `.md` file
2. Update "Last Updated" date
3. Commit with message: `docs: update [section name]`
4. Review with team

---

## 🎓 Learning Path

**For Complete Beginners:**

1. `QUICK_START.md` (15 min) - Get oriented
2. `README.md` (10 min) - Project basics
3. Set up local dev environment (30 min)
4. Run API and test endpoints in Swagger UI (20 min)
5. Read relevant sections of `MVP_SPECIFICATION.md` as needed

**For Experienced Developers:**

1. `MVP_SPECIFICATION.md` - Sections 1-8 (60 min)
2. `TECHNICAL_ARCHITECTURE.md` - Your relevant module (30-60 min)
3. Check `docker-compose.yml` and start coding

**For Architects:**

1. `MVP_SPECIFICATION.md` - All sections (2-3 hours)
2. `TECHNICAL_ARCHITECTURE.md` - Full deep dive (1-2 hours)
3. Review database schema & API design

---

## ✅ Pre-Reading Checklist

Before starting work, ensure you've:

- [ ] Read `QUICK_START.md`
- [ ] Read `README.md`
- [ ] Set up local development environment
- [ ] Can access: http://localhost:8080/api/v1/swagger-ui.html
- [ ] Understand the DHS concept
- [ ] Know the tech stack
- [ ] Understand JWT authentication
- [ ] Understand AES-256 encryption

---

**Happy coding! 🚀**

For questions or clarifications, refer to the appropriate documentation section or ask your team lead.
