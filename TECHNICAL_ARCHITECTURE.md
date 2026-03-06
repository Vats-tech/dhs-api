# DHS API — Technical Architecture & Implementation Guide

**Audience:** Backend developers implementing features  
**Purpose:** Deep technical reference for building DHS  
**Updated:** March 1, 2026

---

## Table of Contents

1. [Architecture Overview](#architecture-overview)
2. [Core Modules](#core-modules)
3. [Data Flow Diagrams](#data-flow-diagrams)
4. [Implementation Patterns](#implementation-patterns)
5. [Database Query Optimization](#database-query-optimization)
6. [Error Handling Strategy](#error-handling-strategy)
7. [Performance Considerations](#performance-considerations)
8. [Security Implementation](#security-implementation)
9. [Testing Approach](#testing-approach)
10. [Deployment Architecture](#deployment-architecture)

---

## Architecture Overview

### Layered Architecture

```
┌─────────────────────────────────────────────────────┐
│                  REST Controllers                   │
│  @RestController → HTTP request handling            │
│  → Input validation → Response formatting           │
└────────────────────┬────────────────────────────────┘
                     │
┌────────────────────▼────────────────────────────────┐
│              Business Logic (Services)               │
│  @Service → Core domain logic                       │
│  → Transactions → Business rules enforcement        │
│  → Notification coordination                        │
└────────────────────┬────────────────────────────────┘
                     │
┌────────────────────▼────────────────────────────────┐
│         Data Access (Repositories)                  │
│  @Repository → Spring Data JPA                      │
│  → Custom queries → Database abstraction            │
└────────────────────┬────────────────────────────────┘
                     │
┌────────────────────▼────────────────────────────────┐
│    Persistence Layer (PostgreSQL + Cache)           │
│  → ACID transactions → Indexes → Caching (Redis)   │
└─────────────────────────────────────────────────────┘
```

### Component Interaction Model

```
Request Flow:
HTTP Request
    ↓
JWT Authentication Filter
    ↓
Request Validation
    ↓
Controller (extract parameters)
    ↓
Service (business logic)
    ↓
Repository (query/command)
    ↓
Database (execute)
    ↓
Response Serialization
    ↓
HTTP Response
```

---

## Core Modules

### 1. Authentication Module (`auth/`)

**Responsibilities:**

- User registration
- Login/logout
- JWT token generation & validation
- Password reset flow
- Token refresh

**Key Classes:**

```java
// JWT Provider
@Component
public class JwtTokenProvider {
    public String generateAccessToken(User user) {
        // Create JWT with 15-min expiry
        return Jwts.builder()
            .subject(user.getId().toString())
            .claim("email", user.getEmail())
            .issuedAt(new Date())
            .expiration(new Date(System.currentTimeMillis() + 900000))
            .signWith(getSigningKey(), SignatureAlgorithm.HS256)
            .compact();
    }

    public String generateRefreshToken(User user) {
        // Create JWT with 7-day expiry
        return Jwts.builder()
            .subject(user.getId().toString())
            .issuedAt(new Date())
            .expiration(new Date(System.currentTimeMillis() + 604800000))
            .signWith(getSigningKey(), SignatureAlgorithm.HS256)
            .compact();
    }

    public UUID getUserIdFromToken(String token) {
        // Extract and validate subject
        String userId = Jwts.parserBuilder()
            .setSigningKey(getSigningKey())
            .build()
            .parseClaimsJws(token)
            .getBody()
            .getSubject();
        return UUID.fromString(userId);
    }
}

// Authentication Filter
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                   HttpServletResponse response,
                                   FilterChain filterChain)
            throws ServletException, IOException {

        String token = extractTokenFromRequest(request);

        if (token != null && jwtTokenProvider.validateToken(token)) {
            UUID userId = jwtTokenProvider.getUserIdFromToken(token);
            User user = userService.findById(userId);

            // Set authentication context
            UsernamePasswordAuthenticationToken auth =
                new UsernamePasswordAuthenticationToken(
                    user, null, user.getAuthorities());
            SecurityContextHolder.getContext().setAuthentication(auth);
        }

        filterChain.doFilter(request, response);
    }
}

// Authentication Service
@Service
public class AuthService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtTokenProvider jwtTokenProvider;

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        // Validate email uniqueness
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new ValidationException("Email already registered");
        }

        // Create user
        User user = new User();
        user.setEmail(request.getEmail());
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        user.setFullName(request.getFullName());
        user.setLastCheckIn(LocalDateTime.now());
        user.setIsActive(true);
        user = userRepository.save(user);

        // Create default switch config
        SwitchConfig config = new SwitchConfig();
        config.setUserId(user.getId());
        config.setInactivityDays(30);
        config.setWarningDaysBefore(5);
        config.setStatus(SwitchStatus.DISARMED);
        switchConfigRepository.save(config);

        // Generate tokens
        String accessToken = jwtTokenProvider.generateAccessToken(user);
        String refreshToken = jwtTokenProvider.generateRefreshToken(user);

        // Log action
        activityLogService.log(user.getId(), "REGISTER", getClientIp());

        return new AuthResponse(user, accessToken, refreshToken);
    }

    @Transactional
    public AuthResponse login(LoginRequest request) {
        // Find user
        User user = userRepository.findByEmail(request.getEmail())
            .orElseThrow(() -> new UnauthorizedException("Invalid credentials"));

        // Verify password
        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new UnauthorizedException("Invalid credentials");
        }

        // Update check-in
        user.setLastCheckIn(LocalDateTime.now());
        userRepository.save(user);

        // Recalculate deadline
        switchService.updateNextDeadline(user.getId());

        // Log action
        activityLogService.log(user.getId(), "LOGIN", getClientIp());

        // Generate tokens
        String accessToken = jwtTokenProvider.generateAccessToken(user);
        String refreshToken = jwtTokenProvider.generateRefreshToken(user);

        return new AuthResponse(user, accessToken, refreshToken);
    }
}
```

---

### 2. User Module (`user/`)

**Responsibilities:**

- User profile management
- Check-in tracking
- Account deletion
- Password updates

**Key Classes:**

```java
// User Entity
@Entity
@Table(name = "users", indexes = {
    @Index(name = "idx_users_email", columnList = "email"),
    @Index(name = "idx_users_last_check_in", columnList = "last_check_in")
})
@Data
public class User {
    @Id
    @GeneratedValue
    private UUID id;

    @Column(unique = true, nullable = false)
    private String email;

    @Column(nullable = false)
    private String passwordHash;

    @Column(nullable = false)
    private String fullName;

    private String phone;
    private LocalDate dateOfBirth;
    private String country;

    @Column(name = "last_check_in")
    private LocalDateTime lastCheckIn;

    @Column(nullable = false)
    private Boolean isActive = true;

    @CreationTimestamp
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

    // Relationships
    @OneToOne(mappedBy = "user", cascade = CascadeType.ALL)
    private SwitchConfig switchConfig;

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL)
    private List<Contact> contacts;

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL)
    private List<Message> messages;
}

// User Service
@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private EncryptionService encryptionService;

    @Autowired
    private SwitchService switchService;

    @Transactional(readOnly = true)
    public UserResponse getProfile(UUID userId) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new EntityNotFoundException("User not found"));
        return UserResponse.from(user);
    }

    @Transactional
    public UserResponse updateProfile(UUID userId, UpdateUserRequest request) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new EntityNotFoundException("User not found"));

        // Update allowed fields
        if (request.getFullName() != null) {
            user.setFullName(request.getFullName());
        }
        if (request.getPhone() != null) {
            user.setPhone(request.getPhone());
        }
        if (request.getDateOfBirth() != null) {
            user.setDateOfBirth(request.getDateOfBirth());
        }
        if (request.getCountry() != null) {
            user.setCountry(request.getCountry());
        }

        user = userRepository.save(user);
        return UserResponse.from(user);
    }

    @Transactional
    public CheckInResponse manualCheckIn(UUID userId) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new EntityNotFoundException("User not found"));

        user.setLastCheckIn(LocalDateTime.now());
        user = userRepository.save(user);

        // Update deadline
        switchService.updateNextDeadline(userId);

        // Get updated switch status
        SwitchConfig config = user.getSwitchConfig();

        return CheckInResponse.builder()
            .userId(userId)
            .lastCheckIn(user.getLastCheckIn())
            .switchStatus(config.getStatus())
            .nextDeadline(config.getNextDeadline())
            .daysUntilTrigger(calculateDaysUntil(config.getNextDeadline()))
            .build();
    }

    @Transactional
    public void deleteAccount(UUID userId, String password) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new EntityNotFoundException("User not found"));

        // Verify password
        if (!passwordEncoder.matches(password, user.getPasswordHash())) {
            throw new UnauthorizedException("Invalid password");
        }

        // Soft delete
        user.setIsActive(false);
        userRepository.save(user);

        // Schedule hard delete (GDPR compliance)
        // Implementation: Create background job to delete after 90 days
    }
}
```

---

### 3. Message & Encryption Module (`message/`, `encryption/`)

**Responsibilities:**

- Message CRUD with encryption
- AES-256 encryption/decryption
- Message-recipient mapping
- Recipient assignment

**Key Classes:**

```java
// Encryption Service
@Service
public class EncryptionService {

    private static final String ALGORITHM = "AES";
    private static final String TRANSFORMATION = "AES/CBC/PKCS5Padding";
    private static final int KEY_SIZE = 256;

    @Autowired
    private UserRepository userRepository;

    public String encrypt(String plaintext, UUID userId) throws Exception {
        // Derive key from user password (stored in session, not DB)
        SecretKey key = deriveKey(userId);

        // Generate random IV
        byte[] iv = new byte[16];
        SecureRandom random = new SecureRandom();
        random.nextBytes(iv);
        IvParameterSpec ivSpec = new IvParameterSpec(iv);

        // Encrypt
        Cipher cipher = Cipher.getInstance(TRANSFORMATION);
        cipher.init(Cipher.ENCRYPT_MODE, key, ivSpec);
        byte[] ciphertext = cipher.doFinal(plaintext.getBytes(StandardCharsets.UTF_8));

        // Return Base64(IV + ciphertext)
        byte[] combined = new byte[iv.length + ciphertext.length];
        System.arraycopy(iv, 0, combined, 0, iv.length);
        System.arraycopy(ciphertext, 0, combined, iv.length, ciphertext.length);

        return Base64.getEncoder().encodeToString(combined);
    }

    public String decrypt(String encrypted, UUID userId) throws Exception {
        // Derive key
        SecretKey key = deriveKey(userId);

        // Decode Base64
        byte[] combined = Base64.getDecoder().decode(encrypted);

        // Extract IV and ciphertext
        byte[] iv = new byte[16];
        byte[] ciphertext = new byte[combined.length - 16];
        System.arraycopy(combined, 0, iv, 0, 16);
        System.arraycopy(combined, 16, ciphertext, 0, ciphertext.length);

        IvParameterSpec ivSpec = new IvParameterSpec(iv);

        // Decrypt
        Cipher cipher = Cipher.getInstance(TRANSFORMATION);
        cipher.init(Cipher.DECRYPT_MODE, key, ivSpec);
        byte[] plaintext = cipher.doFinal(ciphertext);

        return new String(plaintext, StandardCharsets.UTF_8);
    }

    private SecretKey deriveKey(UUID userId) throws Exception {
        // Key derivation: SHA256(encryptionSecret + userId)
        String derivedKeyStr = userId.toString() +
            environment.getProperty("app.encryption.secret");

        MessageDigest md = MessageDigest.getInstance("SHA-256");
        byte[] keyBytes = md.digest(derivedKeyStr.getBytes(StandardCharsets.UTF_8));

        return new SecretKeySpec(keyBytes, 0, KEY_SIZE / 8, ALGORITHM);
    }
}

// Message Service
@Service
public class MessageService {

    @Autowired
    private MessageRepository messageRepository;

    @Autowired
    private MessageRecipientRepository recipientRepository;

    @Autowired
    private EncryptionService encryptionService;

    @Transactional
    public MessageResponse createMessage(UUID userId, CreateMessageRequest request)
            throws Exception {

        // Validate
        if (request.getContent().length() > 50000) {
            throw new ValidationException("Message too long (max 50000 chars)");
        }

        // Encrypt content
        String encryptedContent = encryptionService.encrypt(
            request.getContent(), userId);

        // Create message
        Message message = new Message();
        message.setUserId(userId);
        message.setTitle(request.getTitle());
        message.setEncryptedContent(encryptedContent);
        message.setMessageType(MessageType.TEXT);
        message.setIsEnabled(true);
        message = messageRepository.save(message);

        // Assign recipients
        for (UUID contactId : request.getRecipients()) {
            MessageRecipient recipient = new MessageRecipient();
            recipient.setMessageId(message.getId());
            recipient.setContactId(contactId);
            recipientRepository.save(recipient);
        }

        return MessageResponse.from(message, null); // No decrypted content in response
    }

    @Transactional(readOnly = true)
    public MessageDetailResponse getMessage(UUID userId, UUID messageId)
            throws Exception {

        Message message = messageRepository.findById(messageId)
            .orElseThrow(() -> new EntityNotFoundException("Message not found"));

        // Verify ownership
        if (!message.getUserId().equals(userId)) {
            throw new ForbiddenException("Not message owner");
        }

        // Decrypt content
        String decryptedContent = encryptionService.decrypt(
            message.getEncryptedContent(), userId);

        // Load recipients
        List<MessageRecipient> recipients = recipientRepository
            .findByMessageId(messageId);

        return MessageDetailResponse.from(message, decryptedContent, recipients);
    }

    @Transactional
    public void updateMessage(UUID userId, UUID messageId, UpdateMessageRequest request)
            throws Exception {

        Message message = messageRepository.findById(messageId)
            .orElseThrow(() -> new EntityNotFoundException("Message not found"));

        if (!message.getUserId().equals(userId)) {
            throw new ForbiddenException("Not message owner");
        }

        // Cannot update if triggered
        SwitchConfig config = switchConfigRepository.findByUserId(userId);
        if (config.getStatus() == SwitchStatus.TRIGGERED) {
            throw new ValidationException("Cannot modify after trigger");
        }

        // Update and re-encrypt
        if (request.getContent() != null) {
            String encryptedContent = encryptionService.encrypt(
                request.getContent(), userId);
            message.setEncryptedContent(encryptedContent);
        }

        message.setTitle(request.getTitle());
        message = messageRepository.save(message);
    }
}

// Message Entity
@Entity
@Table(name = "messages", indexes = {
    @Index(name = "idx_messages_user_id", columnList = "user_id")
})
@Data
public class Message {
    @Id
    @GeneratedValue
    private UUID id;

    @Column(nullable = false)
    private UUID userId;

    @Column(nullable = false, length = 255)
    private String title;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String encryptedContent;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private MessageType messageType;

    @Column(nullable = false)
    private Boolean isEnabled = true;

    private String attachmentUrl;

    @CreationTimestamp
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;
}
```

---

### 4. Switch Engine Module (`switchengine/`)

**Responsibilities:**

- State machine for switch
- Deadline calculation
- Trigger logic (manual + auto)
- Configuration management

**Key Classes:**

```java
// Switch Status Enum
public enum SwitchStatus {
    DISARMED,           // No monitoring
    ARMED,              // Actively monitoring
    WARNING_SENT,       // Warning email sent
    PENDING_TRIGGER,    // Manual trigger, 24h delay
    TRIGGERED           // Messages sent
}

// Switch Config Entity
@Entity
@Table(name = "switch_config", indexes = {
    @Index(name = "idx_switch_config_user_id", columnList = "user_id"),
    @Index(name = "idx_switch_config_status", columnList = "status"),
    @Index(name = "idx_switch_config_next_deadline", columnList = "next_deadline")
})
@Data
public class SwitchConfig {
    @Id
    @GeneratedValue
    private UUID id;

    @Column(nullable = false, unique = true)
    private UUID userId;

    @Column(nullable = false)
    private Integer inactivityDays = 30; // min: 7, max: 365

    @Column(nullable = false)
    private Integer warningDaysBefore = 5;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SwitchStatus status = SwitchStatus.DISARMED;

    private LocalDateTime nextDeadline;
    private LocalDateTime warningSentAt;
    private LocalDateTime triggeredAt;
}

// Switch Service
@Service
public class SwitchService {

    @Autowired
    private SwitchConfigRepository switchConfigRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private MessageRepository messageRepository;

    @Autowired
    private NotificationService notificationService;

    @Transactional
    public void armSwitch(UUID userId) {
        SwitchConfig config = switchConfigRepository.findByUserId(userId);
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new EntityNotFoundException("User not found"));

        // Preconditions
        if (messageRepository.countByUserId(userId) == 0) {
            throw new ValidationException("Must have at least 1 message");
        }
        if (user.getLastCheckIn() == null) {
            throw new ValidationException("Must check-in first");
        }

        // Arm and calculate deadline
        config.setStatus(SwitchStatus.ARMED);
        config.setNextDeadline(
            user.getLastCheckIn()
                .plusDays(config.getInactivityDays())
        );
        config.setWarningSentAt(null);
        switchConfigRepository.save(config);

        // Log action
        activityLogService.log(userId, "SWITCH_ARM", getClientIp());
    }

    @Transactional
    public void disarmSwitch(UUID userId) {
        SwitchConfig config = switchConfigRepository.findByUserId(userId);

        config.setStatus(SwitchStatus.DISARMED);
        config.setNextDeadline(null);
        switchConfigRepository.save(config);

        activityLogService.log(userId, "SWITCH_DISARM", getClientIp());
    }

    @Transactional
    public void manualTrigger(UUID userId, String password) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new EntityNotFoundException("User not found"));

        // Verify password
        if (!passwordEncoder.matches(password, user.getPasswordHash())) {
            throw new UnauthorizedException("Invalid password");
        }

        SwitchConfig config = switchConfigRepository.findByUserId(userId);

        // Preconditions
        if (config.getStatus() == SwitchStatus.TRIGGERED) {
            throw new ValidationException("Already triggered");
        }
        if (config.getStatus() == SwitchStatus.PENDING_TRIGGER) {
            throw new ValidationException("Trigger already pending");
        }

        // Set pending
        config.setStatus(SwitchStatus.PENDING_TRIGGER);
        config.setTriggeredAt(LocalDateTime.now());
        switchConfigRepository.save(config);

        // Send confirmation email
        notificationService.sendTriggerInitiatedEmail(user);

        activityLogService.log(userId, "SWITCH_TRIGGER", getClientIp());
    }

    @Transactional
    public void cancelTrigger(UUID userId, String password) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new EntityNotFoundException("User not found"));

        // Verify password
        if (!passwordEncoder.matches(password, user.getPasswordHash())) {
            throw new UnauthorizedException("Invalid password");
        }

        SwitchConfig config = switchConfigRepository.findByUserId(userId);

        // Must be PENDING_TRIGGER
        if (config.getStatus() != SwitchStatus.PENDING_TRIGGER) {
            throw new ValidationException("No pending trigger to cancel");
        }

        // Must be within 24 hours
        LocalDateTime triggeredAt = config.getTriggeredAt();
        if (LocalDateTime.now().isAfter(triggeredAt.plusHours(24))) {
            throw new ValidationException("24-hour window expired, cannot cancel");
        }

        // Revert to ARMED
        config.setStatus(SwitchStatus.ARMED);
        config.setTriggeredAt(null);
        switchConfigRepository.save(config);

        // Send cancellation email
        notificationService.sendTriggerCancelledEmail(user);

        activityLogService.log(userId, "SWITCH_CANCEL", getClientIp());
    }

    @Transactional
    public void updateNextDeadline(UUID userId) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new EntityNotFoundException("User not found"));

        SwitchConfig config = switchConfigRepository.findByUserId(userId);

        if (config.getStatus() == SwitchStatus.ARMED) {
            config.setNextDeadline(
                user.getLastCheckIn()
                    .plusDays(config.getInactivityDays())
            );
            switchConfigRepository.save(config);
        }
    }
}
```

---

### 5. Scheduler Jobs (`config/jobs/`)

**Responsibilities:**

- Deadline checking (hourly)
- Email retries (every 15 minutes)
- Data cleanup (daily)

**Implementation:**

```java
// Quartz Configuration
@Configuration
public class QuartzConfig {

    @Bean
    public JobDetail deadlineCheckJobDetail() {
        return JobBuilder.newJob(DeadlineCheckJob.class)
            .withIdentity("deadlineCheckJob")
            .storeDurably()
            .build();
    }

    @Bean
    public Trigger deadlineCheckTrigger(JobDetail deadlineCheckJobDetail) {
        return TriggerBuilder.newTrigger()
            .forJob(deadlineCheckJobDetail)
            .withIdentity("deadlineCheckTrigger")
            .withSchedule(CronScheduleBuilder.cronSchedule("0 0 * * * ?"))
            .build();
    }

    // Similar for other jobs...
}

// Deadline Check Job
@Component
public class DeadlineCheckJob implements Job {

    @Autowired
    private SwitchConfigRepository switchConfigRepository;

    @Autowired
    private MessageRepository messageRepository;

    @Autowired
    private NotificationService notificationService;

    @Autowired
    private DeliveryLogRepository deliveryLogRepository;

    private static final Logger logger =
        LoggerFactory.getLogger(DeadlineCheckJob.class);

    @Override
    @Transactional
    public void execute(JobExecutionContext context) throws JobExecutionException {
        logger.info("Starting deadline check job");
        long startTime = System.currentTimeMillis();

        try {
            LocalDateTime now = LocalDateTime.now();

            // Find all ARMED and WARNING_SENT configs with upcoming deadlines
            List<SwitchConfig> configs = switchConfigRepository
                .findDeadlineAlert(now);

            for (SwitchConfig config : configs) {
                processConfig(config, now);
            }

            // Find PENDING_TRIGGER configs that have exceeded 24h
            List<SwitchConfig> pendingTriggers = switchConfigRepository
                .findPendingTriggers(now.minusHours(24));

            for (SwitchConfig config : pendingTriggers) {
                triggerMessages(config);
            }

            long duration = System.currentTimeMillis() - startTime;
            logger.info("Deadline check completed in {} ms", duration);

        } catch (Exception e) {
            logger.error("Error in deadline check job", e);
            throw new JobExecutionException(e);
        }
    }

    private void processConfig(SwitchConfig config, LocalDateTime now) {
        LocalDateTime deadline = config.getNextDeadline();
        long daysRemaining = ChronoUnit.DAYS.between(now, deadline);

        if (daysRemaining == config.getWarningDaysBefore()
            && config.getWarningSentAt() == null) {

            // Send warning
            User user = userRepository.findById(config.getUserId()).orElse(null);
            if (user != null) {
                notificationService.sendWarningEmail(user, config);
                config.setWarningSentAt(now);
                config.setStatus(SwitchStatus.WARNING_SENT);
                switchConfigRepository.save(config);
                logger.debug("Warning sent to user: {}", user.getEmail());
            }
        }
    }

    private void triggerMessages(SwitchConfig config) {
        logger.info("Triggering messages for user: {}", config.getUserId());

        // Load messages
        List<Message> messages = messageRepository.findByUserIdAndIsEnabledTrue(
            config.getUserId());

        // Load contacts and recipients
        // Create delivery jobs
        // Send emails
        // Update status

        config.setStatus(SwitchStatus.TRIGGERED);
        config.setTriggeredAt(LocalDateTime.now());
        switchConfigRepository.save(config);
    }
}
```

---

## Data Flow Diagrams

### Registration & Login Flow

```
┌─────────┐
│  User   │
└────┬────┘
     │ POST /auth/register
     ├──────────────────────────────┐
     │                              │
┌────▼──────────────────────────────▼────────────┐
│ 1. Validate input (email, password strength)   │
│ 2. Hash password (bcrypt)                      │
│ 3. Insert user (PostgreSQL)                    │
│ 4. Create switch_config (defaults)             │
│ 5. Generate JWT tokens                         │
│ 6. Return tokens + user info                   │
└────┬──────────────────────────────────────────┘
     │
     └─── Response: {accessToken, refreshToken}

     ↓ (User now logs in)

     POST /auth/login
     ├───────────────────────────────┐
     │                               │
┌────▼─────────────────────────────▼────────────┐
│ 1. Find user by email                        │
│ 2. Verify password (bcrypt check)            │
│ 3. Update last_check_in timestamp            │
│ 4. Recalculate deadline                      │
│ 5. Log activity                              │
│ 6. Generate new tokens                       │
└────┬─────────────────────────────┬──────────┘
     │                             │
     │                    ┌────────▼──────────┐
     │                    │ Quartz Job:       │
     │                    │ Update deadline   │
     │                    │ in switch_config  │
     │                    └───────────────────┘
     │
     └─── Response: {accessToken, refreshToken, user}
```

### Message Creation & Encryption Flow

```
┌─────────┐
│  User   │ (authenticated with JWT)
└────┬────┘
     │ POST /messages
     │ {title: "...", content: "...", recipients: [...]}
     │
┌────▼─────────────────────────────────┐
│ 1. Validate request                  │
│    - Title (1-255 chars)             │
│    - Content (max 50000 chars)       │
│    - Recipients exist                │
│ 2. Encrypt content                   │
│    - Key: SHA256(secret + userId)    │
│    - Algorithm: AES-256-CBC          │
│    - IV: Random per message          │
│    - Ciphertext: Base64 encoded      │
│ 3. Insert message (encrypted)        │
│ 4. Create message_recipients entries │
│ 5. Log action                        │
└────┬──────────────────────────────────┘
     │
     └─── Response: {messageId, title, recipientCount}
          (Note: Content NOT returned, encrypted in DB)

     ↓ (Later, user retrieves)

     GET /messages/{messageId}
     │
┌────▼──────────────────────────────────┐
│ 1. Verify ownership                  │
│ 2. Decrypt content                   │
│    - Extract IV from stored data     │
│    - Decrypt with AES-256-CBC        │
│    - Return plaintext                │
│ 3. Load recipients                   │
│ 4. Format response                   │
└────┬───────────────────────────────────┘
     │
     └─── Response: {messageId, title, content (plaintext), recipients}
```

### Switch Trigger Flow (Auto & Manual)

```
┌──────────────────────────────────┐
│ ARMED Switch                     │
│ (monitoring inactivity)          │
└────────┬─────────────────────────┘
         │
         │ [Quartz Job: Every Hour]
         │
    ┌────▼──────────────────┐
    │ Check: now >= deadline?│
    └────┬──────────┬────────┘
         │          │
    Yes  │          │  No
    ┌────▼──┐   ┌───▼───────────┐
    │At Day 5│   │ Continue      │
    │before? │   │ monitoring    │
    └────┬──┘   └───────────────┘
    Yes │
    ┌───▼──────────────────────────┐
    │ Send warning email           │
    │ Set status = WARNING_SENT    │
    │ Record warning_sent_at       │
    └───────────┬──────────────────┘
                │
        [Continue monitoring]
                │
        [Next day at deadline]
                │
    ┌───────────▼──────────────────┐
    │ Set status = TRIGGERED       │
    │ Load all enabled messages    │
    │ Load all contacts            │
    │ For each message:            │
    │  ├─ Decrypt content          │
    │  ├─ For each contact:        │
    │  │  ├─ Create delivery_log   │
    │  │  └─ Queue email task      │
    │ Send confirmation to user    │
    │ Log action                   │
    └───────────┬──────────────────┘
                │
    ┌───────────▼──────────────────┐
    │ [Quartz Job: Email Sender]   │
    │ Send emails to all contacts  │
    │ Update delivery_log status   │
    │ Track failures + retries     │
    └──────────────────────────────┘

Manual Trigger:
┌──────────────────────┐
│ User initiates       │
│ POST /switch/trigger │
└────┬─────────────────┘
     │
┌────▼────────────────────────────┐
│ 1. Verify password              │
│ 2. Set status = PENDING_TRIGGER │
│ 3. Set triggered_at = now       │
│ 4. Send confirmation email      │
│ 5. Response with 24h deadline   │
└────┬───────────────────────────┬┘
     │                           │
     │ [Quartz Job runs after 24h]
     │                           │
     │                    ┌──────▼────────────┐
     │                    │ Check if still    │
     │                    │ PENDING_TRIGGER   │
     │                    └──────┬────────────┘
     │                    Yes    │
     │                    ┌──────▼────────────┐
     │                    │ Trigger messages  │
     │                    │ (same as auto)    │
     │                    └───────────────────┘
     │
     │ [User can cancel within 24h]
     │
     └──── POST /switch/cancel-trigger
          │
    ┌─────▼──────────────────┐
    │ 1. Verify password     │
    │ 2. Check within 24h    │
    │ 3. Revert to ARMED     │
    │ 4. Send cancellation   │
    │ 5. Messages NOT sent   │
    └────────────────────────┘
```

---

## Implementation Patterns

### Transaction Management

```java
// Service methods should be @Transactional
@Service
public class MessageService {

    @Transactional  // All-or-nothing
    public void createAndAssignMessage(CreateRequest request, UUID userId) {
        // 1. Create message
        Message message = messageRepository.save(new Message(...));

        // 2. Assign recipients
        for (UUID contactId : request.getRecipients()) {
            MessageRecipient recipient = new MessageRecipient(...);
            recipientRepository.save(recipient);
        }

        // 3. Log action
        activityLogService.log(...);

        // All 3 succeed or all 3 rollback
        // If any exception: entire transaction rolled back
    }

    @Transactional(readOnly = true)  // Optimized for reads
    public MessageDetailResponse getMessage(UUID messageId) {
        // Database not modified, allows optimizations
        return messageRepository.findById(messageId)
            .map(this::mapToDetailResponse)
            .orElseThrow();
    }
}
```

### Error Handling Pattern

```java
// Define custom exceptions
public class EntityNotFoundException extends RuntimeException {
    public EntityNotFoundException(String message) {
        super(message);
    }
}

public class ValidationException extends RuntimeException {
    private List<FieldError> errors;

    public ValidationException(String message, List<FieldError> errors) {
        super(message);
        this.errors = errors;
    }
}

// Global exception handler catches them
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(EntityNotFoundException.class)
    public ResponseEntity<ApiResponse<?>> handleNotFound(EntityNotFoundException e) {
        return ResponseEntity
            .status(HttpStatus.NOT_FOUND)
            .body(ApiResponse.error(404, e.getMessage()));
    }

    @ExceptionHandler(ValidationException.class)
    public ResponseEntity<ApiResponse<?>> handleValidation(ValidationException e) {
        return ResponseEntity
            .status(HttpStatus.BAD_REQUEST)
            .body(ApiResponse.error(400, e.getMessage(), e.getErrors()));
    }
}

// Usage in service
public void deleteMessage(UUID messageId, UUID userId) {
    Message message = messageRepository.findById(messageId)
        .orElseThrow(() -> new EntityNotFoundException("Message not found"));

    if (!message.getUserId().equals(userId)) {
        throw new ForbiddenException("Not message owner");
    }

    messageRepository.delete(message);
}
```

---

## Database Query Optimization

### Index Strategy

```sql
-- Must-have indexes
CREATE INDEX idx_users_email ON users(email);  -- Login
CREATE INDEX idx_users_last_check_in ON users(last_check_in);  -- Dashboard

-- Switch queries
CREATE INDEX idx_switch_config_user_id ON switch_config(user_id);  -- Lookup
CREATE INDEX idx_switch_config_status ON switch_config(status);  -- Filtering
CREATE INDEX idx_switch_config_next_deadline ON switch_config(next_deadline);  -- Scheduler

-- Message queries
CREATE INDEX idx_messages_user_id ON messages(user_id);  -- List by user
CREATE INDEX idx_message_recipients_message_id ON message_recipients(message_id);  -- Recipients
CREATE INDEX idx_message_recipients_contact_id ON message_recipients(contact_id);  -- Reverse

-- Delivery logging
CREATE INDEX idx_delivery_log_status ON delivery_log(status);  -- Retry scanning
CREATE INDEX idx_delivery_log_message_id ON delivery_log(message_id);  -- Audit

-- Activity logging
CREATE INDEX idx_activity_log_user_id ON activity_log(user_id);  -- User history
```

### Query Optimization

```java
// ❌ BAD: N+1 query problem
List<Message> messages = messageRepository.findAll();
for (Message msg : messages) {
    System.out.println(msg.getUser().getEmail());  // Extra query per message!
}

// ✅ GOOD: Eager load with join
@Query("SELECT m FROM Message m " +
       "LEFT JOIN FETCH m.user u " +
       "WHERE m.userId = :userId")
List<Message> findByUserWithUser(@Param("userId") UUID userId);

List<Message> messages = messageRepository.findByUserWithUser(userId);
for (Message msg : messages) {
    System.out.println(msg.getUser().getEmail());  // No extra query
}

// ✅ Use pagination for large result sets
@Transactional(readOnly = true)
public Page<MessageResponse> listMessages(UUID userId, Pageable pageable) {
    return messageRepository.findByUserId(userId, pageable)
        .map(MessageResponse::from);
}

// ✅ Use projections for partial data
@Query("SELECT new com.dhs.api.message.dto.MessageSummaryDTO(" +
       "m.id, m.title, m.messageType, SIZE(m.recipients)) " +
       "FROM Message m WHERE m.userId = :userId")
List<MessageSummaryDTO> findMessageSummaries(@Param("userId") UUID userId);
```

---

## Error Handling Strategy

### Exception Hierarchy

```
RuntimeException (unchecked)
├── DhsException (custom base)
│   ├── EntityNotFoundException
│   ├── ValidationException
│   ├── UnauthorizedException
│   ├── ForbiddenException
│   ├── ConflictException
│   └── ServerException
```

### Standard Error Response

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
  "timestamp": "2026-03-01T12:30:45Z",
  "traceId": "abc123def456" // For debugging
}
```

---

## Performance Considerations

### Caching Strategy

```yaml
# Redis caching
cache:
  user-profile:
    ttl: 5 minutes
    key: "user:{userId}:profile"
  switch-status:
    ttl: 1 minute
    key: "user:{userId}:switch"
  contacts-list:
    ttl: 2 minutes
    key: "user:{userId}:contacts"
```

### Connection Pooling

```yaml
spring:
  datasource:
    hikari:
      maximum-pool-size: 20
      minimum-idle: 5
      max-lifetime: 1800000 # 30 min
      idle-timeout: 600000 # 10 min
```

### Response Time Targets

| Endpoint                    | Target P99 |
| --------------------------- | ---------- |
| Auth (register/login)       | 150ms      |
| User CRUD                   | 80ms       |
| Message CRUD                | 100ms      |
| Switch operations           | 50ms       |
| List operations (paginated) | 150ms      |

---

## Security Implementation

### CORS & Security Headers

```java
@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))
            .csrf(csrf -> csrf.disable())  // Stateless, use CORS + HTTPS instead
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/api/v1/auth/**").permitAll()
                .requestMatchers("/api/v1/swagger-ui.html").permitAll()
                .anyRequest().authenticated()
            )
            .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(Arrays.asList("http://localhost:3000", "https://app.example.com"));
        config.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(Arrays.asList("*"));
        config.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }
}
```

---

## Testing Approach

### Unit Test Template

```java
@SpringBootTest
class UserServiceTest {

    @MockBean
    private UserRepository userRepository;

    @InjectMocks
    private UserService userService;

    @Test
    @DisplayName("should update profile successfully")
    void testUpdateProfile() {
        // Arrange
        UUID userId = UUID.randomUUID();
        User user = new User();
        user.setId(userId);
        user.setEmail("test@example.com");

        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(userRepository.save(any(User.class))).thenReturn(user);

        UpdateUserRequest request = new UpdateUserRequest();
        request.setFullName("New Name");

        // Act
        UserResponse response = userService.updateProfile(userId, request);

        // Assert
        assertEquals("New Name", response.getFullName());
        verify(userRepository).save(any(User.class));
    }
}
```

### Integration Test Template

```java
@SpringBootTest
@Transactional
class AuthControllerIntegrationTest {

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private UserRepository userRepository;

    @Test
    void testLoginFlow() {
        // Register
        RegisterRequest register = new RegisterRequest();
        register.setEmail("test@example.com");
        register.setPassword("SecurePass123!");
        register.setFullName("Test User");

        ResponseEntity<AuthResponse> registerResponse = restTemplate.postForEntity(
            "/api/v1/auth/register",
            register,
            AuthResponse.class
        );

        assertEquals(HttpStatus.CREATED, registerResponse.getStatusCode());
        assertNotNull(registerResponse.getBody().getAccessToken());

        // Login
        LoginRequest login = new LoginRequest();
        login.setEmail("test@example.com");
        login.setPassword("SecurePass123!");

        ResponseEntity<AuthResponse> loginResponse = restTemplate.postForEntity(
            "/api/v1/auth/login",
            login,
            AuthResponse.class
        );

        assertEquals(HttpStatus.OK, loginResponse.getStatusCode());
        assertNotNull(loginResponse.getBody().getAccessToken());
    }
}
```

---

## Deployment Architecture

### Production Deployment Stack

```
┌──────────────────────────────────┐
│    CloudFlare / AWS Route 53     │
│    (DNS + DDoS protection)       │
└──────────────────┬───────────────┘
                   │
┌──────────────────▼───────────────┐
│     AWS ALB / NLB               │
│    (Load balancing + SSL)       │
└──────────────────┬───────────────┘
                   │
    ┌──────────────┼──────────────┐
    │              │              │
┌───▼────┐  ┌──────▼──┐  ┌───────▼───┐
│  Pods  │  │  Pods   │  │   Pods    │
│(dhs-api│  │(dhs-api)│  │ (dhs-api) │
│in EKS) │  │ in EKS  │  │  in EKS   │
└───┬────┘  └────┬────┘  └────┬──────┘
    │           │            │
    └───────────┼────────────┘
                │
    ┌───────────▼────────────┐
    │   AWS RDS PostgreSQL   │
    │  (Multi-AZ, encrypted) │
    └───────────┬────────────┘
                │
    ┌───────────▼────────────┐
    │   AWS ElastiCache      │
    │    (Redis cluster)     │
    └────────────────────────┘
```

---

**End of Technical Architecture Guide**

This document should guide developers through implementation of each module. Reference the MVP_SPECIFICATION.md for more details on specific endpoints and requirements.
