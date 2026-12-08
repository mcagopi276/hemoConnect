# HemoConnect – Smart Blood Donation Network
## Architecture, Project Structure, Dependencies & Database Design

> **Medical & Safety Notice:** HemoConnect is a blood donation coordination and inventory management platform. It **does not** provide automated medical diagnosis or certify final donor eligibility. The 90-day donation gap is an initial configurable prototype filter; final donor clearance and blood component compatibility must always be decided and validated by qualified blood-bank medical personnel. All sample records use synthetic demonstration data.

---

## 1. System Architecture

HemoConnect follows a **Layered Monolithic Modular Architecture** on the backend (`Controller → Service → Repository → MySQL 8`) paired with a **Component-Driven SPA Frontend** (`React + Vite + Tailwind CSS`) and real-time bidirectional messaging over **WebSocket / STOMP**.

```mermaid
flowchart TB
    subgraph ClientLayer["Frontend Layer (React + Vite + Tailwind CSS)"]
        UI["20 Role-Based Pages<br/>(Donor / Hospital / Admin)"]
        Map["Leaflet + OpenStreetMap<br/>(5 / 10 / 25 / 50 km Masked Geo)"]
        Charts["Recharts Analytics & Forecast"]
        I18n["i18n (English / Hindi / Marathi)"]
        WSClient["STOMP over SockJS Client"]
    end

    subgraph SecurityLayer["API Gateway & Security (Spring Security 6)"]
        CORS["CORS & Rate Limiter Filter"]
        JWT["JWT Auth Filter + BCrypt"]
        RBAC["Role-Based Access Control<br/>(DONOR / HOSPITAL / ADMIN)"]
    end

    subgraph BackendLayer["Spring Boot 3 Layered Backend (Java 25 LTS)"]
        Ctrl["REST Controllers & Validation<br/>(@Valid DTOs + GlobalExceptionHandler)"]
        Svc["Domain Services<br/>(Auth, Donor, Hospital, Request, Appointment,<br/>Campaign, Inventory, Reward, Certificate)"]
        Match["Explainable Donor Matching Engine<br/>(Component Compatibility + Haversine + Score)"]
        AI["AI Services<br/>(Grounded KB/LLM Chatbot +<br/>Demand Forecasting Baseline)"]
        Realtime["WebSocket/STOMP Broker +<br/>Spring Mail Notification Service"]
        Repo["Spring Data JPA Repositories"]
    end

    subgraph DataLayer["Persistence & External Services"]
        MySQL[("MySQL 8.0<br/>(22 Normalized Tables)")]
        SMTP["SMTP Server<br/>(Email Alerts)"]
        LLM["Optional External LLM API<br/>(Grounded Mode Only)"]
    end

    UI --> CORS
    Map --> CORS
    Charts --> CORS
    WSClient <-->|"STOMP /ws"| Realtime

    CORS --> JWT --> RBAC --> Ctrl
    Ctrl --> Svc
    Ctrl --> Match
    Ctrl --> AI
    Svc --> Realtime
    Match --> Realtime
    Svc --> Repo
    Match --> Repo
    AI --> Repo
    Realtime --> Repo
    Repo --> MySQL
    Realtime --> SMTP
    AI -.->|"Optional"| LLM
```

---

## 2. Complete Project Folder Structure

```text
hemoconnect/
├── README.md
├── database/
│   ├── schema.sql                                  # Complete standalone MySQL 8 schema (22 tables)
│   ├── sample-data.sql                             # Synthetic realistic demo dataset
│   └── migrations/
│       ├── V1__initial_hemoconnect_schema.sql      # Flyway V1 DDL migration
│       └── V2__seed_validated_blood_compatibility.sql  # Component-specific compatibility rules
├── docs/
│   ├── ARCHITECTURE_AND_DATABASE.md                # Architecture, dependencies, ER & relationships
│   ├── API_DOCUMENTATION.md                        # Complete REST & WebSocket API specification
│   ├── DEPLOYMENT_GUIDE.md                         # Local, Render/Railway, Vercel, MySQL setup
│   ├── TEST_PLAN_AND_CASES.md                      # Test strategy, JUnit/MockMvc & Postman cases
│   └── MCA_PROJECT_REPORT_AND_VIVA.md              # Project report outline & viva Q&A
├── backend/
│   ├── pom.xml                                     # Maven build & Spring Boot 3 dependencies
│   ├── .env.example                                # Required environment variables template
│   └── src/
│       ├── main/
│       │   ├── resources/
│       │   │   ├── application.yml                 # Base Spring config (env-driven)
│       │   │   ├── application-dev.yml             # Local MySQL dev profile
│       │   │   ├── application-prod.yml            # Production Render/Railway profile
│       │   │   └── kb/
│       │   │       └── blood_donation_faq_kb.json  # Verified multi-lingual FAQ knowledge base
│       │   └── java/com/hemoconnect/
│       │       ├── HemoConnectApplication.java
│       │       ├── config/                         # AppConfig, CorsConfig, OpenApiConfig, AsyncConfig
│       │       ├── security/                       # JwtTokenProvider, JwtAuthFilter, SecurityConfig, RateLimitFilter
│       │       ├── controller/                     # AuthController, UserController, DonorController, HospitalController, BloodRequestController
│       │       ├── service/                        # Core User, Donor, Hospital, Auth, Audit, LoginHistory services
│       │       ├── repository/                     # Spring Data JPA repositories for all 22 entities
│       │       ├── entity/                         # JPA entities & enums mapped 1:1 to 22 MySQL tables
│       │       ├── dto/                            # Request & Response DTOs with Bean Validation
│       │       ├── mapper/                         # DTO <-> Entity mappers
│       │       ├── exception/                      # GlobalExceptionHandler & domain exceptions
│       │       ├── matching/                       # ComponentCompatibilityService, HaversineCalculator, DonorMatchingService
│       │       ├── notification/                   # NotificationService & EmailNotificationService
│       │       ├── websocket/                      # WebSocketConfig & StompAlertPublisher
│       │       ├── appointment/                    # AppointmentController, Service, duplicate-booking guard
│       │       ├── campaign/                       # CampaignController, Service, Registration logic
│       │       ├── inventory/                      # InventoryController, Batch/Quarantine/Expiry & StockMovementService
│       │       ├── analytics/                      # Admin & Hospital KPI analytics controller/service
│       │       ├── ai/                             # GroundedChatbotService, StockPredictionService (moving avg + CI)
│       │       ├── certificate/                    # CertificateController, Service, QR/SHA-256 verification
│       │       ├── reward/                         # RewardController, Points/Tiers/Badges service
│       │       └── util/                           # GeoMaskingUtil, CodeGeneratorUtil, DateUtil
│       └── test/
│           ├── resources/
│           │   └── application-test.yml            # Test profile
│           └── java/com/hemoconnect/               # Unit, Repository, Security, Matching & MockMvc tests
└── frontend/
    ├── package.json
    ├── vite.config.js
    ├── tailwind.config.js
    ├── index.html
    ├── .env.example
    └── src/
        ├── main.jsx
        ├── App.jsx
        ├── api/                                    # Axios instance (JWT interceptors) & endpoint modules
        ├── context/                                # AuthContext, LanguageContext (en/hi/mr), WebSocketContext
        ├── i18n/                                   # en.json, hi.json, mr.json translations
        ├── components/
        │   ├── layout/                             # Sidebar, Topbar, ProtectedRoute, DashboardShell
        │   ├── common/                             # KpiCard, StatusBadge, EmptyState, LoadingSpinner, Modal
        │   ├── maps/                               # DonorLeafletMap (5/10/25/50 km radius + masked pins)
        │   ├── charts/                             # InventoryChart, DemandForecastChart, DonationTrendChart
        │   └── qr/                                 # DonorQrCard & CertificateQrViewer
        └── pages/
            ├── public/                             # LandingPage, LoginPage, DonorRegisterPage, HospitalRegisterPage
            ├── donor/                              # DonorDashboard, DonorProfilePage, AppointmentsPage, DonationHistoryPage, RewardsCertificatesPage
            ├── hospital/                           # HospitalDashboard, DonorSearchPage, DonorMapPage, EmergencyRequestPage, RequestTrackingPage, BloodInventoryPage
            ├── shared/                             # CampaignManagementPage, AiChatbotPage
            └── admin/                              # AdminDashboard, AnalyticsPredictionPage, UserHospitalManagementPage
```

---

## 3. Technology Dependencies

### Backend (`backend/pom.xml` – Java 25 LTS, Spring Boot 3.5.x)
| Dependency | Group / Artifact | Purpose |
| :--- | :--- | :--- |
| Spring Web | `spring-boot-starter-web` | REST APIs, Jackson JSON, Tomcat |
| Spring Security | `spring-boot-starter-security` | RBAC, filter chain, BCryptPasswordEncoder |
| Spring Data JPA | `spring-boot-starter-data-jpa` | Hibernate ORM, repositories, pagination/sorting |
| Bean Validation | `spring-boot-starter-validation` | `@Valid`, `@NotBlank`, `@Email`, `@Min`, `@Max` |
| WebSocket / STOMP | `spring-boot-starter-websocket` | Real-time emergency & match alerts |
| Spring Mail | `spring-boot-starter-mail` | SMTP email alerts for emergencies & low stock |
| MySQL Driver | `com.mysql:mysql-connector-j` | MySQL 8 JDBC driver |
| Flyway | `org.flywaydb:flyway-core` + `flyway-mysql` | Versioned database migrations |
| JJWT | `io.jsonwebtoken:jjwt-api`, `jjwt-impl`, `jjwt-jackson` (0.12.x) | HS256/HS512 JWT generation & verification |
| ZXing QR | `com.google.zxing:core` + `javase` | QR code generation for donor IDs & certificates |
| Bucket4j | `com.bucket4j:bucket4j-core` | In-memory rate limiting on auth & search APIs |
| Testing | `spring-boot-starter-test`, `spring-security-test`, `com.h2database:h2` | JUnit 5, Mockito, MockMvc, repository tests |

### Frontend (`frontend/package.json` – React 18, Vite 5)
| Package | Purpose |
| :--- | :--- |
| `react`, `react-dom`, `react-router-dom` | SPA UI & role-protected routing |
| `axios` | HTTP client with JWT request/response interceptors |
| `tailwindcss`, `postcss`, `autoprefixer` | Healthcare SaaS UI styling |
| `lucide-react` | Crisp medical & dashboard icons |
| `leaflet`, `react-leaflet` | Interactive donor map with 5/10/25/50 km circles |
| `recharts` | Admin & hospital analytics and demand prediction charts |
| `@stomp/stompjs`, `sockjs-client` | Real-time WebSocket/STOMP client |
| `qrcode.react` | Client-side QR rendering for Donor ID & Certificate cards |
| `react-hot-toast` | Toast notifications for real-time alerts |

---

## 4. Database Design & Entity-Relationship Diagram (22 Tables)

### Mermaid ER Diagram

```mermaid
erDiagram
    users ||--o| donor_profiles : "has donor profile"
    users ||--o| hospital_profiles : "has hospital profile"
    users ||--o{ hospital_profiles : "verifies (admin)"
    users ||--o{ blood_requests : "creates"
    users ||--o{ notifications : "receives"
    users ||--o{ audit_logs : "performs"
    users ||--o{ login_history : "attempts login"
    users ||--o{ chatbot_conversations : "starts"
    users ||--o{ campaigns : "creates"
    users ||--o{ stock_movements : "performs"

    donor_profiles ||--o{ donor_matches : "matched to"
    donor_profiles ||--o{ donor_appointments : "books"
    donor_profiles ||--o{ donations : "donates"
    donor_profiles ||--o{ campaign_registrations : "registers"
    donor_profiles ||--|| donor_rewards : "earns rewards"
    donor_profiles ||--o{ certificates : "receives"

    hospital_profiles ||--o{ blood_requests : "requests blood"
    hospital_profiles ||--o{ donor_appointments : "hosts"
    hospital_profiles ||--o{ donations : "collects"
    hospital_profiles ||--o{ blood_inventory : "stores batches"
    hospital_profiles ||--o{ stock_movements : "tracks ledger"
    hospital_profiles ||--o{ campaigns : "organizes"
    hospital_profiles ||--o{ certificates : "issues"
    hospital_profiles ||--o{ stock_predictions : "forecasted for"

    blood_requests ||--o{ donor_matches : "generates"
    blood_requests ||--o{ emergency_alerts : "escalates"
    blood_requests ||--o{ donor_appointments : "fulfills via"
    blood_requests ||--o{ donations : "receives"
    blood_requests ||--o{ stock_movements : "issues to"

    blood_compatibility ||--o{ donor_matches : "justifies"

    campaigns ||--o{ campaign_registrations : "has"
    campaigns ||--o{ donor_appointments : "schedules"
    campaigns ||--o{ donations : "collects"
    campaigns ||--o{ reward_transactions : "awards"

    donor_appointments ||--o| donations : "results in"

    donations ||--o| blood_inventory : "produces batch"
    donations ||--o| certificates : "generates"
    donations ||--o{ reward_transactions : "awards"

    blood_inventory ||--o{ stock_movements : "logs"

    donor_rewards ||--o{ reward_transactions : "records"

    chatbot_conversations ||--o{ chatbot_messages : "contains"
```

---

## 5. Explanation of All 22 Tables & Relationships

| # | Table | Primary Key | Key Foreign Keys & Constraints | Purpose |
| :- | :--- | :--- | :--- | :--- |
| 1 | `users` | `id` | Unique `email`, `phone` | Stores login credentials (BCrypt), role (`DONOR`/`HOSPITAL`/`ADMIN`), language (`en`/`hi`/`mr`), lockout & status. |
| 2 | `donor_profiles` | `id` | `user_id` → `users.id` (1:1), Unique `donor_code`, `qr_token` | Stores blood group, weight, private `latitude`/`longitude`, masked `approx_latitude`/`approx_longitude`, availability, configurable `configured_gap_days` (default 90), and clinical screening status. |
| 3 | `hospital_profiles` | `id` | `user_id` → `users.id` (1:1), `verified_by_admin_id` → `users.id`, Unique `registration_number` | Stores hospital/blood-bank license details, coordinates, admin verification workflow (`PENDING`/`VERIFIED`/`REJECTED`), and low-stock threshold. |
| 4 | `blood_compatibility` | `id` | Unique `(component_type, donor_blood_group, recipient_blood_group)` | Component-specific compatibility rules (`PRBC`, `WHOLE_BLOOD`, `PLASMA`, `PLATELETS`, `CRYOPRECIPITATE`) with `priority_rank` and clinical validation audit fields. |
| 5 | `blood_requests` | `id` | `hospital_id` → `hospital_profiles.id`, `requested_by_user_id` → `users.id` | Emergency or routine blood component requests with urgency, configurable search radius (`5/10/25/50` km), escalation level, and response deadline timer. |
| 6 | `donor_matches` | `id` | `request_id` → `blood_requests.id`, `donor_id` → `donor_profiles.id`, `compatibility_rule_id` → `blood_compatibility.id` | Explainable AI/deterministic donor recommendations storing distance, sub-scores, `explanation_json`, acceptance state, and `contact_disclosed` privacy gate. |
| 7 | `campaigns` | `id` | `organizer_hospital_id` → `hospital_profiles.id`, `created_by_user_id` → `users.id` | Blood donation drives with venue, geo-location, target units, and registration/collection counters. |
| 8 | `campaign_registrations` | `id` | `campaign_id` → `campaigns.id`, `donor_id` → `donor_profiles.id`, Unique `(campaign_id, donor_id)` | Tracks donor sign-up, check-in, and completion status for campaigns. |
| 9 | `donor_appointments` | `id` | `donor_id`, `hospital_id`, `request_id`, `campaign_id`; Unique generated `active_booking_key` | Schedules donor visits and enforces **database-level duplicate active-booking prevention** per donor per date. |
| 10 | `donations` | `id` | `donor_id`, `hospital_id`, `request_id`, `appointment_id`, `campaign_id` | Records completed donations, hemoglobin, medical officer clearance (`screening_cleared_by`), and testing quarantine state. |
| 11 | `blood_inventory` | `id` | `hospital_id`, `source_donation_id`; Unique `bag_code`, `(hospital_id, batch_number, component_type)` | Tracks component-specific blood bags/batches, storage temperature, expiry date, infectious testing status, and quarantine/available/reserved/issued lifecycle. |
| 12 | `stock_movements` | `id` | `inventory_id`, `hospital_id`, `request_id`, `performed_by_user_id` | Immutable audit ledger of every inventory movement (`STOCK_IN`, `QUARANTINE_RELEASE`, `RESERVE`, `ISSUE_OUT`, `EXPIRED_WRITE_OFF`, `DISCARD`) used by analytics & forecasting. |
| 13 | `notifications` | `id` | `user_id` → `users.id` | Stores multi-channel notifications (`IN_APP`, `WEBSOCKET`, `EMAIL`) with read receipts and email dispatch timestamps. |
| 14 | `emergency_alerts` | `id` | `request_id` → `blood_requests.id` | Logs radius escalation tiers (e.g., 10 km → 25 km → 50 km), targeted donor counts, and resolution timers. |
| 15 | `donor_rewards` | `id` | `donor_id` → `donor_profiles.id` (1:1) | Holds donor points, tier (`BRONZE` to `LIFESAVER_ELITE`), streak count, and earned badge metadata (`badges_json`). |
| 16 | `reward_transactions` | `id` | `donor_reward_id`, `donation_id`, `campaign_id` | Ledger of every point award or redemption. |
| 17 | `certificates` | `id` | `donation_id` (1:1), `donor_id`, `hospital_id`; Unique `certificate_number`, `verification_hash` | Digital donation certificates verifiable via QR code and SHA-256 hash. |
| 18 | `chatbot_conversations` | `id` | `user_id` → `users.id`, Unique `conversation_uuid` | Tracks multi-turn chatbot sessions and active language (`en`/`hi`/`mr`). |
| 19 | `chatbot_messages` | `id` | `conversation_id` → `chatbot_conversations.id` | Stores user prompts and grounded bot responses (`VERIFIED_KB`, `LLM_GROUNDED`, `FALLBACK_SAFE`) with `kb_article_code` & disclaimer flag. |
| 20 | `stock_predictions` | `id` | `hospital_id` → `hospital_profiles.id` (nullable for network-wide) | Stores component-level demand forecasts with horizon, lower/upper confidence bounds, `confidence_score`, `model_version`, and explicit methodology/limitations notes. |
| 21 | `audit_logs` | `id` | `actor_user_id` → `users.id` | Compliance and security audit trail for admin actions, hospital verification, inventory release, and overrides. |
| 22 | `login_history` | `id` | `user_id` → `users.id` | Tracks successful/failed logins, IP/User-Agent, and suspicious brute-force flags. |
