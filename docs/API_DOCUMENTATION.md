# HemoConnect REST & WebSocket API Documentation

Base URL (Local): `http://localhost:8080/api`
Authentication Header: `Authorization: Bearer <JWT_TOKEN>`
Standard Error Format (`400`, `401`, `403`, `404`, `409`, `429`, `500`):
```json
{
  "timestamp": "2026-12-03T16:00:00Z",
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed for request payload",
  "path": "/api/requests",
  "fieldErrors": { "unitsRequired": "At least 1 unit is required" }
}
```

---

## 1. Authentication & User Preferences (`/api/auth`, `/api/users`)

| Method | Endpoint | Role | Description |
| :--- | :--- | :--- | :--- |
| `POST` | `/api/auth/register/donor` | Public (Rate-limited) | Register donor account & masked geo profile |
| `POST` | `/api/auth/register/hospital` | Public (Rate-limited) | Register hospital (`PENDING` until Admin verifies) |
| `POST` | `/api/auth/login` | Public (Rate-limited) | Authenticate with BCrypt & receive JWT |
| `GET` | `/api/auth/me` | Authenticated | Current user profile & linked IDs |
| `PATCH` | `/api/users/me/language` | Authenticated | Update language (`en`, `hi`, `mr`) |

**Login Request / Response:**
```json
// POST /api/auth/login
{ "email": "aarav.donor@hemoconnect.demo", "password": "HemoDemo@2026" }

// 200 OK
{
  "accessToken": "eyJhbGciOi...",
  "tokenType": "Bearer",
  "expiresInMs": 86400000,
  "userId": 5,
  "email": "aarav.donor@hemoconnect.demo",
  "fullName": "Aarav Sharma",
  "role": "DONOR",
  "preferredLanguage": "hi",
  "accountStatus": "ACTIVE",
  "donorProfileId": 1
}
```
- **Errors:** `401 Unauthorized` (bad password / locked), `429 Too Many Requests` (>15 req/min).

---

## 2. Donors & Privacy-Safe Map (`/api/donors`)

| Method | Endpoint | Role | Description |
| :--- | :--- | :--- | :--- |
| `GET` | `/api/donors/me` | `DONOR` | View private donor profile & gap status |
| `PUT` | `/api/donors/me` | `DONOR` | Update profile (re-masks `approxLatitude`/`approxLongitude`) |
| `PATCH` | `/api/donors/me/availability` | `DONOR` | Toggle `available` and `emergencyOptIn` |
| `GET` | `/api/donors/me/qr` | `DONOR` | Generate QR Donor ID (`data:image/png;base64,...`) |
| `GET` | `/api/donors/search` | Verified `HOSPITAL`, `ADMIN` | Component-compatible paginated donor search |
| `GET` | `/api/donors/map` | Authenticated (Rate-limited) | Privacy-masked donor pins (`5/10/25/50` km) |

**Sample Search Response (`GET /api/donors/search?bloodGroup=A_POS&componentType=PRBC&lat=18.5167&lng=73.8415&radiusKm=10`):**
```json
{
  "content": [
    {
      "donorId": 2,
      "donorCode": "HC-DNR-2026-0002",
      "bloodGroup": "O_NEG",
      "city": "Pune",
      "state": "Maharashtra",
      "approxLatitude": 18.5100,
      "approxLongitude": 73.8100,
      "available": true,
      "emergencyOptIn": true,
      "screeningStatus": "PROTOTYPE_ELIGIBLE",
      "totalDonations": 3,
      "approxDistanceKm": 3.72
    }
  ],
  "page": 0, "size": 20, "totalElements": 1, "totalPages": 1, "last": true
}
```
- **Errors:** `403 Forbidden` if hospital is `PENDING` verification or caller is `DONOR`.

---

## 3. Hospitals & Admin Governance (`/api/hospitals`, `/api/admin`)

| Method | Endpoint | Role | Description |
| :--- | :--- | :--- | :--- |
| `GET` | `/api/hospitals/me` | `HOSPITAL` | Own hospital profile |
| `PUT` | `/api/hospitals/me` | `HOSPITAL` | Update facility contact/coordinates/threshold |
| `GET` | `/api/hospitals/verified` | Authenticated | List verified hospitals for appointment booking |
| `GET` | `/api/admin/hospitals` | `ADMIN` | List hospitals (filter by `status=PENDING`) |
| `PATCH` | `/api/admin/hospitals/{id}/verify` | `ADMIN` | Approve (`VERIFIED`), `REJECTED`, or `SUSPENDED` |
| `GET` | `/api/admin/users` | `ADMIN` | Paginated user management |
| `PATCH` | `/api/admin/users/{id}/status` | `ADMIN` | Activate or suspend user |
| `GET` | `/api/admin/audit-logs` | `ADMIN` | Security & operational audit log |
| `GET` | `/api/admin/login-history` | `ADMIN` | Login attempts & `suspiciousOnly=true` filter |

---

## 4. Compatibility, Blood Requests & Matching (`/api/compatibility`, `/api/requests`, `/api/matches`)

| Method | Endpoint | Role | Description |
| :--- | :--- | :--- | :--- |
| `GET` | `/api/compatibility?componentType=PRBC` | Authenticated | Component-specific validated rules |
| `PATCH` | `/api/admin/compatibility/{ruleId}/validate` | `ADMIN` | Clinical sign-off on compatibility rule |
| `POST` | `/api/requests` | Verified `HOSPITAL` | Raise blood request & auto-match eligible donors |
| `GET` | `/api/requests` | Authenticated | List role-scoped requests |
| `GET` | `/api/requests/{id}/matches` | `HOSPITAL`, `ADMIN` | Ranked matches with `explanationJson` |
| `POST` | `/api/requests/{id}/escalate` | `HOSPITAL`, `ADMIN` | Expand search radius (`5→10→25→50→100` km) |
| `PATCH` | `/api/requests/{id}/status` | `HOSPITAL`, `ADMIN` | Update fulfillment/status |
| `GET` | `/api/matches/me` | `DONOR` | View matched emergency alerts |
| `POST` | `/api/matches/{matchId}/respond` | `DONOR` | Accept (`contactDisclosed=true`) or decline |

**Create Request JSON (`POST /api/requests`):**
```json
{
  "bloodGroup": "O_NEG",
  "componentType": "PRBC",
  "unitsRequired": 2,
  "urgencyLevel": "CRITICAL",
  "searchRadiusKm": 10,
  "patientReferenceCode": "SYN-CASE-9001",
  "clinicalIndication": "Acute post-op anemia",
  "requiredBy": "2026-12-10T18:00:00"
}
```

---

## 5. Inventory, Donations, Appointments & Campaigns

- **Inventory (`/api/inventory`)**:
  - `POST /api/inventory` (`HOSPITAL`): Add batch (starts `QUARANTINE` unless `PASSED` + `releasedBy`).
  - `GET /api/inventory`, `GET /api/inventory/expiring-soon?days=3`, `GET /api/inventory/movements`.
  - `PATCH /api/inventory/{id}/quarantine` (`HOSPITAL`): Set `PASSED` (`AVAILABLE`) or `REACTIVE_HOLD` (`DISCARDED`).
  - `POST /api/inventory/{id}/issue` (`HOSPITAL`): Issue units (`400` if `QUARANTINE` or `EXPIRED`); triggers `LOW_STOCK` notification if below threshold.
- **Donations (`/api/donations`)**:
  - `POST /api/donations` (`HOSPITAL`), `PATCH /api/donations/{id}/clear` (`HOSPITAL`), `GET /api/donations/me` (`DONOR`), `GET /api/donations/hospital` (`HOSPITAL`).
- **Appointments (`/api/appointments`)**:
  - `POST /api/appointments` (`DONOR` — returns `409 Conflict` on duplicate active booking), `GET /api/appointments/me`, `GET /api/appointments/hospital`, `PATCH /api/appointments/{id}/status`.
- **Campaigns (`/api/campaigns`)**:
  - `GET /api/campaigns` (Public), `POST /api/campaigns` (`HOSPITAL`/`ADMIN`), `POST /api/campaigns/{id}/register` (`DONOR`), `PATCH /api/campaigns/{id}/registrations/{regId}/status`.

---

## 6. Rewards, Certificates, Notifications, AI & Analytics + WebSocket

- **Rewards & Certificates**: `GET /api/rewards/me` (`DONOR`), `GET /api/certificates/me` (`DONOR`), `GET /api/certificates/verify/{verificationHash}` (Public).
- **Notifications**: `GET /api/notifications`, `GET /api/notifications/unread-count`, `PATCH /api/notifications/{id}/read`, `PATCH /api/notifications/read-all`.
- **AI & Analytics**:
  - `POST /api/ai/chatbot/message`, `GET /api/ai/chatbot/conversations/{uuid}/messages`.
  - `POST /api/ai/predictions/forecast` (`HOSPITAL`/`ADMIN`), `GET /api/ai/predictions`.
  - `GET /api/analytics/overview` (`HOSPITAL`/`ADMIN`).
- **WebSocket / STOMP**: Connect via SockJS to `/ws` with STOMP header `Authorization: Bearer <JWT>`; subscribe to `/user/queue/notifications` and `/topic/emergencies`.
