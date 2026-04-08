# Patient Appointment Booking System (Practo Clone)

## Architecture Overview

```
Clients (Web/Mobile)
        │
    API Gateway / Nginx (Rate Limiting + SSL)
        │
  ┌─────┼──────────────────────┐
  │     │                      │
Auth  Core API            Notification
Service Service              Service
  │     │                      │
  │  ┌──┼────┐                 │
  │  │  │    │                 │
MySQL Redis Kafka        Email/SMS
  │         │
  │    Elasticsearch
  │    (Doctor Search)
  │
Read Replicas (scale reads)
```

## Tech Stack
| Component       | Technology            |
|-----------------|-----------------------|
| Backend         | Java 17 + Spring Boot 3.2 |
| Database        | MySQL 8.0             |
| Cache           | Redis 7               |
| Message Queue   | Apache Kafka          |
| Search Engine   | Elasticsearch 8       |
| Auth            | JWT (jjwt 0.12)       |
| API Docs        | Springdoc OpenAPI 3   |
| Containerization| Docker + Docker Compose |

## Prerequisites

| Tool            | Version | Download |
|-----------------|---------|----------|
| **Java JDK**    | 17+     | [Eclipse Temurin](https://adoptium.net/temurin/releases/) |
| **Maven**       | 3.8+    | [Apache Maven](https://maven.apache.org/download.cgi) or `winget install Apache.Maven` |
| **Docker Desktop** | Latest | [Docker Desktop](https://www.docker.com/products/docker-desktop/) |
| **Git**         | Latest  | [Git](https://git-scm.com/downloads) |

## Quick Start

### 1. Clone the repository
```bash
git clone https://github.com/YOUR_USERNAME/practo-clone.git
cd practo-clone
```

### 2. Start infrastructure (MySQL, Redis, Kafka, Elasticsearch)
```bash
docker compose up -d
```
Wait ~30-60 seconds for all services to become healthy. Verify with:
```bash
docker compose ps
```
All 4 services should show `running` / `healthy`.

### 3. Build the project
```bash
mvn clean install -DskipTests
```

### 4. Run the application
```bash
mvn spring-boot:run
```

### 5. Verify it's running
- **Swagger UI**: http://localhost:8080/swagger-ui/index.html
- **Health Check**: http://localhost:8080/actuator/health

### 6. Test with a sample API call

**Register a patient:**
```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"fullName":"John Doe","email":"john@mail.com","password":"pass1234","phone":"9876543210","role":"PATIENT"}'
```

**Login:**
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"john@mail.com","password":"pass1234"}'
```
Use the returned `accessToken` as `Authorization: Bearer <token>` for all protected endpoints.

## Stopping & Cleanup

```bash
# Stop the Spring Boot app: Ctrl+C

# Stop infrastructure (keeps data)
docker compose down

# Stop infrastructure and DELETE all data
docker compose down -v
```

## Project Structure
```
src/main/java/com/practo/appointmentsystem/
├── AppointmentSystemApplication.java    # Entry point
├── config/
│   ├── SecurityConfig.java              # Spring Security + JWT config
│   ├── RedisConfig.java                 # Cache manager with per-cache TTLs
│   └── KafkaConfig.java                 # Topic definitions
├── controller/
│   ├── AuthController.java              # POST /api/auth/register, /login, /refresh
│   ├── DoctorController.java            # GET  /api/doctors/search, /{id}, /{id}/slots
│   ├── DoctorManagementController.java  # POST /api/doctor/profile, /slots/bulk
│   ├── AppointmentController.java       # POST /api/appointments (book/cancel/reschedule)
│   └── AdminController.java             # GET  /api/admin/dashboard, /users
├── dto/
│   ├── ApiResponse.java                 # Standard response wrapper
│   ├── AuthDto.java                     # Register/Login/Token DTOs
│   ├── DoctorDto.java                   # Doctor profile + search DTOs
│   ├── AppointmentDto.java              # Booking/Cancel/Reschedule DTOs
│   ├── SlotDto.java                     # Availability slot DTOs
│   ├── ReviewDto.java                   # Rating & Review DTOs
│   ├── PaymentDto.java                  # Razorpay payment DTOs
│   └── AdminDto.java                    # Dashboard analytics DTOs
├── entity/
│   ├── BaseEntity.java                  # ID + timestamps
│   ├── User.java                        # Patient/Doctor/Admin (roles)
│   ├── DoctorProfile.java              # Specialization, fees, location
│   ├── AvailabilitySlot.java           # Slots with @Version (optimistic lock)
│   ├── Appointment.java                # Bookings with status machine
│   ├── Review.java                     # Verified reviews
│   ├── Payment.java                    # Razorpay integration
│   └── Role.java                       # PATIENT, DOCTOR, ADMIN enum
├── repository/                          # Spring Data JPA repositories
├── service/
│   ├── AuthService.java                 # Registration + JWT tokens
│   ├── DoctorService.java              # Profile CRUD + search
│   ├── SlotService.java                # Bulk slot creation
│   ├── AppointmentService.java         # Booking with concurrency control
│   ├── ReviewService.java              # Ratings with auto-aggregate
│   ├── PaymentService.java             # Razorpay order + verify
│   ├── NotificationService.java        # Email notifications
│   └── AdminService.java              # Dashboard analytics
├── security/
│   ├── JwtTokenProvider.java            # JWT generation + validation
│   ├── JwtAuthenticationFilter.java     # OncePerRequestFilter
│   └── CustomUserDetailsService.java    # Load user from DB
├── event/
│   ├── AppointmentEvent.java            # Event payload
│   ├── EventPublisher.java              # Kafka producer
│   └── AppointmentEventConsumer.java    # Kafka consumer → notifications
├── search/
│   ├── DoctorSearchDocument.java        # Elasticsearch document
│   ├── DoctorSearchRepository.java      # ES repository
│   └── DoctorSearchSyncService.java     # MySQL → ES sync
└── exception/
    ├── GlobalExceptionHandler.java      # Centralized error handling
    ├── ResourceNotFoundException.java
    ├── SlotAlreadyBookedException.java
    └── BadRequestException.java
```

## API Reference

### Authentication
| Method | Endpoint              | Access  | Description          |
|--------|-----------------------|---------|----------------------|
| POST   | /api/auth/register    | Public  | Register new user    |
| POST   | /api/auth/login       | Public  | Login, get JWT       |
| POST   | /api/auth/refresh     | Public  | Refresh access token |

### Doctor (Public)
| Method | Endpoint                    | Access  | Description              |
|--------|-----------------------------|---------|--------------------------|
| GET    | /api/doctors/search         | Public  | Search by specialization/city |
| GET    | /api/doctors/{id}           | Public  | Doctor profile           |
| GET    | /api/doctors/{id}/slots     | Public  | Available slots by date  |
| GET    | /api/doctors/{id}/reviews   | Public  | Doctor reviews           |

### Doctor Management (DOCTOR role)
| Method | Endpoint                    | Access  | Description              |
|--------|-----------------------------|---------|--------------------------|
| POST   | /api/doctor/profile         | Doctor  | Create profile           |
| PUT    | /api/doctor/profile/{id}    | Doctor  | Update profile           |
| POST   | /api/doctor/slots/bulk      | Doctor  | Create slots in bulk     |
| GET    | /api/doctor/slots           | Doctor  | View own slots           |
| PUT    | /api/doctor/slots/{id}/block| Doctor  | Block a slot             |
| GET    | /api/doctor/appointments    | Doctor  | View appointments        |

### Appointments (PATIENT role)
| Method | Endpoint                          | Access   | Description          |
|--------|-----------------------------------|----------|----------------------|
| POST   | /api/appointments                 | Patient  | Book appointment     |
| GET    | /api/appointments                 | Patient  | My appointments      |
| GET    | /api/appointments/{id}            | Auth'd   | Single appointment   |
| PUT    | /api/appointments/{id}/cancel     | Auth'd   | Cancel appointment   |
| PUT    | /api/appointments/{id}/reschedule | Patient  | Reschedule           |
| POST   | /api/appointments/pay             | Patient  | Create payment order |
| POST   | /api/appointments/pay/verify      | Patient  | Verify payment       |
| POST   | /api/appointments/reviews         | Patient  | Submit review        |

### Admin (ADMIN role)
| Method | Endpoint                          | Access | Description          |
|--------|-----------------------------------|--------|----------------------|
| GET    | /api/admin/dashboard              | Admin  | Analytics stats      |
| GET    | /api/admin/users                  | Admin  | List/filter users    |
| PUT    | /api/admin/users/{id}/toggle      | Admin  | Enable/disable user  |
| PUT    | /api/admin/doctors/{id}/verify    | Admin  | Verify doctor        |

## Concurrency Control Strategy

The appointment booking uses **two layers of protection**:

1. **Pessimistic Locking** (`SELECT ... FOR UPDATE`):
   - When a patient tries to book, the slot row is locked at the DB level
   - Other transactions trying to book the same slot must wait
   - Prevents double-booking at the database level

2. **Optimistic Locking** (`@Version`):
   - Each slot has a version counter
   - If two transactions read the same slot and both try to update,
     the second one gets `ObjectOptimisticLockingFailureException`
   - Returns HTTP 409 to the user with a friendly message

## Caching Strategy (Redis)

| Cache Key       | TTL       | Purpose                        | Invalidation              |
|-----------------|-----------|--------------------------------|---------------------------|
| doctorProfile   | 1 hour    | Doctor profile data            | On profile update         |
| doctorSlots     | 2 minutes | Available slots per doctor/date| On booking/cancel/block   |
| doctorSearch    | 5 minutes | Search results                 | Time-based expiry         |

## Event-Driven Architecture (Kafka)

```
Booking Service → [appointment.booked]     → Notification Consumer → Email/SMS
                → [appointment.cancelled]   → Notification Consumer → Email/SMS
                → [appointment.rescheduled] → Notification Consumer → Email/SMS
```

Each topic has 3 partitions for parallel processing. The appointment ID is used as the message key for ordering guarantees per appointment.

## Database ER Diagram

```
┌──────────┐       ┌──────────────┐       ┌──────────────────┐
│  users   │1────1│doctor_profiles│1────*│ availability_slots│
│──────────│      │──────────────│      │──────────────────│
│ id       │      │ id           │      │ id               │
│ full_name│      │ user_id (FK) │      │ doctor_id (FK)   │
│ email    │      │ specialization│     │ slot_date        │
│ password │      │ city         │      │ start_time       │
│ phone    │      │ consultation_│      │ end_time         │
│ role     │      │   fee        │      │ status           │
│ enabled  │      │ average_     │      │ version (lock)   │
└──────────┘      │   rating     │      └────────┬─────────┘
     │            └──────────────┘               │
     │                   │                       │
     │1                  │1                      │1
     │                   │                       │
     *                   *                       │
┌──────────────┐  ┌──────────┐            ┌──────▼──────┐
│   reviews    │  │appointments│───────────│ payments    │
│──────────────│  │──────────│            │─────────────│
│ id           │  │ id       │            │ id          │
│ doctor_id(FK)│  │patient_id│            │appointment_ │
│ patient_id   │  │doctor_id │            │  id (FK)    │
│ appointment_ │  │ slot_id  │            │ razorpay_   │
│   id (FK)    │  │ status   │            │  order_id   │
│ rating       │  │ symptoms │            │ amount      │
│ comment      │  │amount_paid│           │ status      │
└──────────────┘  └──────────┘            └─────────────┘
```

## Production Readiness Checklist

- [x] JWT auth with refresh tokens
- [x] Input validation on all endpoints
- [x] Centralized exception handling
- [x] Pessimistic + Optimistic locking for bookings
- [x] Redis caching with appropriate TTLs
- [x] Event-driven notifications via Kafka
- [x] Elasticsearch for doctor search
- [x] Razorpay payment with HMAC signature verification
- [x] Docker + Docker Compose for all services
- [x] Health checks for all containers
- [x] Non-root Docker user
- [x] Externalized secrets via environment variables
- [x] Swagger UI for API documentation
- [ ] Rate limiting (add via API gateway or Spring filter)
- [ ] Request logging / tracing (add Spring Cloud Sleuth)
- [ ] Database migrations (add Flyway)
- [ ] CI/CD pipeline
- [ ] Monitoring (Prometheus + Grafana via actuator)
