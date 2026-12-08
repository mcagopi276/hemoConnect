# HemoConnect – Smart Blood Donation Network

A full-stack, role-based blood donation coordination and emergency response platform built with **Java 25 LTS, Spring Boot 3, Spring Security (JWT + BCrypt), MySQL 8, WebSocket/STOMP, React, Vite, Tailwind CSS, Leaflet, Recharts, and Grounded AI**.

> **Medical & Safety Disclaimer:** HemoConnect is a blood donation coordination and blood-bank management software prototype. It **does not** diagnose medical conditions or certify final donor eligibility. The 90-day donation gap is a configurable initial scheduling filter only. Component-specific blood compatibility rules (`PRBC`, `WHOLE_BLOOD`, `PLASMA`, `PLATELETS`, `CRYOPRECIPITATE`) must be reviewed and validated by qualified blood-bank medical personnel before clinical use. All demo data is synthetic.

---

## Key Capabilities

- **3 Role-Based Portals (`DONOR`, `HOSPITAL`, `ADMIN`)** with JWT + BCrypt authentication, Bucket4j rate limiting, account lockout, and suspicious login detection.
- **Component-Specific Compatibility & Explainable Donor Matching:** Separate clinically structured compatibility rules per component combined with deterministic eligibility gates, Haversine distance (`5/10/25/50` km), weighted explainable match scores, and automatic escalation.
- **Donor Privacy & QR Digital Identity:** Public/map endpoints return only coarse `approxLatitude`/`approxLongitude` (~1.1 km grid); donor phone/name are disclosed to a hospital only after the donor accepts a match.
- **Quarantine-Safe Blood Inventory:** Batch/bag tracking with `QUARANTINE` → `AVAILABLE` → `RESERVED` → `ISSUED` / `EXPIRED` / `DISCARDED` lifecycle, automated expiry sweeps, low-stock alerts, and an immutable `stock_movements` ledger.
- **Real-Time Alerts & Email:** STOMP over SockJS (`/ws`) live notifications + asynchronous Spring Boot Mail alerts.
- **Appointments & Campaigns:** Duplicate-booking prevention enforced at both service and MySQL 8 generated-key level, plus campaign registration and check-in tracking.
- **Certificates & Rewards:** SHA-256 QR-verifiable donation certificates (`/verify-certificate`), points, tiers, and badges.
- **Multilingual UI & Grounded AI:** English, Hindi, and Marathi UI + verified FAQ knowledge-base chatbot + baseline demand forecasting with confidence intervals and limitations.

---

## One-Click Startup (Windows)

For local development, double-click `start-all.bat` in the project root. It checks the required tools and MySQL database connection, starts the backend and frontend in separate console windows when they are not already running, and opens `http://localhost:5173`.

Double-click `stop-all.bat` to stop only backend/frontend console processes started by `start-all.bat`. It leaves MySQL and services started independently untouched.

The launcher uses the installed Java, Maven, Node.js, npm, and MySQL `MySQL80` service. **The current backend `pom.xml` targets Java 25**, so Java 25 or newer is required despite older Java 17 setup notes. Existing `DB_URL`, `DB_USERNAME`, and `DB_PASSWORD` environment overrides are honored; otherwise the backend's existing `application.yml` defaults are used. If a port is occupied by a service that does not respond as HemoConnect, startup stops safely without terminating that process.

## Quick Start (Local Development)

### 1. MySQL 8 Setup
```powershell
mysql -u root -p < database/schema.sql
mysql -u root -p hemoconnect < database/migrations/V2__seed_validated_blood_compatibility.sql
mysql -u root -p hemoconnect < database/sample-data.sql
```

### 2. Run Spring Boot Backend
```powershell
cd backend
$env:DB_PASSWORD="admin"
mvn spring-boot:run
```
Backend runs at `http://localhost:8080`. Demo password in `dev` profile is `HemoDemo@2026`.

### 3. Run Backend Tests (JUnit 5 + Mockito + MockMvc on H2)
```powershell
cd backend
mvn test
```

### 4. Run React Frontend
```powershell
cd frontend
npm install
npm run dev
```
Frontend runs at `http://localhost:5173`.

---

## Documentation Index

- [Architecture & Database Design (22 Tables + Mermaid ER)](docs/ARCHITECTURE_AND_DATABASE.md)
- [REST & WebSocket API Documentation](docs/API_DOCUMENTATION.md)
- [Deployment Guide (Local, Render/Railway, Vercel, MySQL)](docs/DEPLOYMENT_GUIDE.md)
- [Test Plan & Test Cases](docs/TEST_PLAN_AND_CASES.md)
- [MCA Final-Year Project Report Outline & Viva Q&A](docs/MCA_PROJECT_REPORT_AND_VIVA.md)
- [Postman Collection](docs/HemoConnect.postman_collection.json)
