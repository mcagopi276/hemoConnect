# HemoConnect Test Plan & Test Cases

## 1. Automated Test Suite (`backend/src/test/java/com/hemoconnect/`)

Run all automated JUnit 5, Mockito, and MockMvc tests:
```powershell
cd backend
mvn test
```

| Test Class | Scope | Key Assertions |
| :--- | :--- | :--- |
| `GeoMaskingUtilTest` | Unit | Coordinate coarsening (`18.530820 → 18.5300`) and Haversine distance (`~3.7 km` between Pune points) |
| `ComponentCompatibilityServiceTest` | Unit (Mockito) | Verifies `PLASMA` inverse ABO rules separately from `PRBC`, throws `BusinessRuleException` when unvalidated |
| `DonorMatchingServiceTest` | Unit (Mockito) | Excludes donors inside 90-day gap or outside radius, retains `contactDisclosed=false`, emits `explanationJson` with disclaimer |
| `StockPredictionServiceTest` | Unit (Mockito) | Verifies `moving-avg-seasonal-v1.0` output bounds (`lower <= predicted <= upper`) and explicit limitations note |
| `AuthAndSecurityIntegrationTest` | Integration (`MockMvc` + H2) | Donor registration, BCrypt login, JWT auth (`401`/`403` RBAC), Hospital `PENDING → VERIFIED` gate |
| `InventoryAndAppointmentIntegrationTest` | Integration (`MockMvc` + H2) | Duplicate active appointment `409 Conflict`, quarantine hold blocking issue (`400`), release (`PASSED`) & issue deduction |
| `EndToEndWorkflowIntegrationTest` | Integration (`MockMvc` + H2) | Brute-force 5-attempt account lockout, emergency matching + `contactDisclosed` privacy gate, donation clearing -> SHA-256 certificate + rewards, multilingual AI KB & fallback, stock prediction & analytics |
| `AppAndComponents.test.jsx` | Frontend Component (Vitest) | Blood group formatting, `KpiCard`/`StatusBadge`/`EmptyState` rendering, countdown helper |

---

## 2. Manual / Postman End-to-End Test Cases

| TC-ID | Module | Test Data | Expected Result |
| :--- | :--- | :--- | :--- |
| **TC-01** | Auth & Lockout | `admin@hemoconnect.demo` with wrong password 5 times | First 4 return `401`; 5th locks account 15 mins; `login_history.suspicious_flag=true` |
| **TC-02** | Privacy Geo | `GET /api/donors/map?radiusKm=10` | Returns only `approxLatitude`/`approxLongitude`; `email`, `phone`, `addressLine` absent |
| **TC-03** | Component Compatibility | Raise `PLASMA` request for `O_POS` vs `PRBC` for `O_NEG` | `PLASMA` matches `AB/A/B/O` donors; `PRBC O-` matches strictly `O_NEG` donors |
| **TC-04** | Match Privacy Gate | Donor accepts match via `POST /api/matches/{id}/respond` | Before accept: `disclosedDonorPhone=null`; after accept: `contactDisclosed=true` & phone visible to hospital |
| **TC-05** | Escalation | `POST /api/requests/{id}/escalate` | `searchRadiusKm` expands (`10→25`), `escalationLevel` increments, new `EmergencyAlert` created |
| **TC-06** | Quarantine Safety | Issue from `QUARANTINE` batch | Rejected with `400 Bad Request`; allowed only after `testingStatus=PASSED` |
| **TC-07** | Low Stock Alert | Issue units until remaining `< lowStockThresholdUnits` | `LOW_STOCK` notification created & pushed over WebSocket |
| **TC-08** | Duplicate Booking | Book two appointments for same donor | 2nd returns `409 Conflict` |
| **TC-09** | Certificate QR | Clear donation -> `GET /api/certificates/verify/{hash}` | Returns valid certificate details with `revoked=false` |
| **TC-10** | Multilingual AI | `POST /api/ai/chatbot/message` with `language: "mr"` | Returns Marathi `VERIFIED_KB` reply + medical disclaimer |
