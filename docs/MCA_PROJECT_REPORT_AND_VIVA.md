# MCA Final-Year Project Report Outline & Viva Q&A

## Part A: Project Report Chapter Outline

1. **Chapter 1: Introduction** — Problem statement (fragmented donor discovery, lack of component-level matching, blood wastage/expiry), objectives, scope, and medical safety boundaries.
2. **Chapter 2: Literature Survey & Existing Systems** — Limitations of traditional blood-bank directories and single-table ABO matchers vs. HemoConnect's component-specific, real-time, privacy-preserving design.
3. **Chapter 3: System Requirements & Feasibility Study** — Functional/non-functional requirements, Java 25 LTS/Spring Boot 3/React/MySQL 8 stack justification, hardware/software specs.
4. **Chapter 4: System Design & Architecture** — Layered architecture (`Controller → Service → Repository → MySQL`), Mermaid Architecture Diagram, 22-table Normalized ER Diagram, and security design (JWT + BCrypt + Rate Limiting).
5. **Chapter 5: Implementation Details** — Explainable donor matching algorithm, Haversine distance & geo-masking, WebSocket/STOMP real-time alerts, quarantine & FEFO inventory ledger, duplicate-booking DB constraint, multilingual KB chatbot, and baseline demand forecasting.
6. **Chapter 6: Testing & Validation** — JUnit 5 unit tests, Mockito service tests, Spring MockMvc security & integration tests, and Postman verification matrix.
7. **Chapter 7: Deployment & Screenshots** — Render/Railway, Vercel, managed MySQL 8, and role-based UI walkthrough.
8. **Chapter 8: Conclusion & Future Enhancements** — Limitations (prototype 90-day filter, baseline moving-average forecast) and future scope (ARIMA/Prophet ML service, ABDM/e-RaktKosh integration).

---

## Part B: 15 Important Viva Questions & Answers

1. **Q: Why did you separate blood compatibility by component (`PRBC`, `PLASMA`, `PLATELETS`, `WHOLE_BLOOD`) instead of using one table?**
   **A:** Because RBCs carry surface antigens (making `O-` universal RBC donor), whereas Plasma carries antibodies (making `AB` universal plasma donor). Using a single table is clinically unsafe for plasma and whole blood.
2. **Q: How does HemoConnect protect donor privacy on maps?**
   **A:** Exact coordinates are stored privately on the server for accurate Haversine distance filtering, while APIs return only 2-decimal rounded `approxLatitude`/`approxLongitude` (~1.1 km grid). Phone and name are gated behind `contactDisclosed = true`, set only when a donor accepts a match.
3. **Q: Does your AI certify whether a donor is medically eligible?**
   **A:** No. The system uses deterministic prototype pre-screening filters (like the configurable 90-day gap). Final medical eligibility and crossmatching must always be decided by qualified blood-bank medical personnel.
4. **Q: How is duplicate appointment booking prevented even under concurrent requests?**
   **A:** Both at the service layer (`existsByDonorIdAndStatusIn`) and at the MySQL 8 level via a stored generated column `active_booking_key` with a `UNIQUE` constraint for `SCHEDULED`/`CONFIRMED` statuses.
5. **Q: Why use `REQUIRES_NEW` transaction propagation in `AuditLogService` and `LoginHistoryService`?**
   **A:** So failed login attempts and security alerts still commit to MySQL even when the outer login transaction throws an exception and rolls back.
6. **Q: How does your donor matching ranking work?**
   **A:** Hard eligibility gates run first (active, available, not deferred, gap satisfied, validated component compatibility, within radius). Passing candidates are ranked using transparent weights: 40% compatibility, 30% Haversine proximity, 20% readiness, and 10% donation reliability, stored in `explanation_json`.
7. **Q: How does blood inventory prevent issuing untested blood?**
   **A:** Every newly collected batch enters `QUARANTINE` (`testingStatus = PENDING`). `InventoryService.issueStock` rejects issuing from any non-`AVAILABLE` or expired batch until a medical officer marks serology `PASSED`.
8. **Q: What is the difference between WebSocket and HTTP REST in HemoConnect?**
   **A:** REST handles CRUD/auth requests, while STOMP over SockJS (`/ws`) pushes instant emergency alerts and match acceptance notifications to connected browsers without polling.
9. **Q: How did you secure STOMP WebSocket connections?**
   **A:** `StompAuthChannelInterceptor` inspects the `CONNECT` frame's `Authorization: Bearer <JWT>` header and binds the authenticated principal to the WebSocket session.
10. **Q: How does the AI chatbot avoid hallucinating medical advice?**
    **A:** It queries `VerifiedKnowledgeBaseService` (multilingual JSON KB) first, falls back to a safe non-diagnostic disclaimer if no match or LLM is configured, and always attaches a medical disclaimer.
11. **Q: What forecasting model does stock prediction use and what are its limitations?**
    **A:** It uses a baseline 30-day moving average (`moving-avg-seasonal-v1.0`) over `ISSUE_OUT` stock movements with confidence intervals. Limitations are explicitly returned: it cannot predict sudden mass-casualty spikes or external hospital diversions.
12. **Q: How are digital donation certificates verified?**
    **A:** Each cleared donation generates a unique certificate number and SHA-256 `verification_hash` embedded in a ZXing QR code, publicly verifiable via `/api/certificates/verify/{hash}`.
13. **Q: How do you prevent brute-force login attacks?**
    **A:** Three layers: Bucket4j IP rate limiting (`15 req/min` on `/api/auth/**`), 15-minute account lockout after 5 failed attempts, and `LoginHistory` suspicious-activity flagging.
14. **Q: Why use Flyway in addition to `schema.sql`?**
    **A:** `schema.sql` provides a clean standalone reference DDL, while Flyway (`V1`, `V2`) tracks applied migrations in `flyway_schema_history` for reliable automated production deployments.
15. **Q: Why disable `open-in-view` in Spring Boot (`spring.jpa.open-in-view=false`)?**
    **A:** To avoid holding database connections open during view/JSON serialization and to catch accidental lazy-loading bugs cleanly inside `@Transactional` service methods.
