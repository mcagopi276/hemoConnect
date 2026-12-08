# HemoConnect Deployment & Setup Guide

## 1. Local Setup (Windows / macOS / Linux)

### Prerequisites
- Java 25 LTS (JDK 25+)
- Maven 3.9+
- Node.js 18+ and npm
- MySQL 8.0+

### Step 1: Database Setup
```powershell
mysql -u root -p < database/schema.sql
mysql -u root -p hemoconnect < database/migrations/V2__seed_validated_blood_compatibility.sql
mysql -u root -p hemoconnect < database/sample-data.sql
```

### Step 2: Backend Startup
```powershell
cd backend
$env:SPRING_PROFILES_ACTIVE="dev"
$env:DB_URL="jdbc:mysql://localhost:3306/hemoconnect?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC"
$env:DB_USERNAME="root"
$env:DB_PASSWORD="your_mysql_password"
mvn spring-boot:run
```

### Step 3: Frontend Startup
```powershell
cd frontend
npm install
npm run dev
```

---

## 2. Production Free-Tier Cloud Deployment (TiDB Cloud Starter + Render Free + Cloudflare Pages)

### A. MySQL-Compatible Cloud Database (TiDB Cloud Starter — Free, No Credit Card)
1. Provision a **TiDB Cloud Starter** cluster (`$0/forever`, TLS enabled) and create database `hemoconnect`.
2. **Pre-Deployment Flyway Verification (Required before backend boot):**
   - Test `backend/src/main/resources/db/migration/V1__initial_hemoconnect_schema.sql` and `V2__seed_validated_blood_compatibility.sql` against the TiDB Cloud Starter database first.
   - Specifically verify TiDB compatibility with `ENUM`, `CHECK` constraints (`tidb_enable_check_constraint`), `JSON`, `VIRTUAL` generated column unique index (`active_booking_key`), and the `DESC` index clauses in `V1` (as well as Flyway TiDB dialect support).
   - **Never modify existing local MySQL data or alter `V1`/`V2` checksums on an already-migrated DB.**
3. Note the JDBC TLS connection string:
   `jdbc:mysql://<TIDB_HOST>:4000/hemoconnect?useSSL=true&requireSSL=true&serverTimezone=UTC`
4. Do **not** run `database/sample-data.sql` in production.

### B. Backend Deployment on Render (Free Tier via Docker)
1. Connect your Git repository in Render (or import `render.yaml` from the repo root).
2. Service settings:
   - **Runtime:** `Docker`
   - **Root Directory:** `backend`
   - **Dockerfile Path:** `./Dockerfile` (multi-stage Eclipse Temurin 25 build with `-XX:MaxRAMPercentage=65.0` for Render's 512 MB RAM ceiling)
   - **Health Check Path:** `/actuator/health`
   - **Instance Type:** `Free`
3. Set Production Environment Variables in the Render Dashboard (never commit real values):
   - `SPRING_PROFILES_ACTIVE=prod`
   - `DB_URL=jdbc:mysql://<TIDB_HOST>:4000/hemoconnect?useSSL=true&requireSSL=true&serverTimezone=UTC`
   - `DB_USERNAME=<TIDB_USER>`
   - `DB_PASSWORD=<TIDB_PASSWORD>`
   - `JWT_SECRET=<NEW_STRONG_BASE64_256BIT_SECRET>`
   - `JWT_EXPIRATION_MS=86400000`
   - `APP_CORS_ALLOWED_ORIGINS=https://hemoconnect.pages.dev` *(must match your exact Cloudflare Pages URL with no trailing slash)*
   - `APP_SEED_DEMO_DATA=false`
   - `APP_MAIL_ENABLED=false` *(or `true` with `MAIL_HOST`, `MAIL_PORT`, `MAIL_USERNAME`, `MAIL_PASSWORD`, `APP_MAIL_FROM`)*
   - `APP_LLM_ENABLED=false`
   - **Initial Admin Bootstrap (first boot only):**
     - `APP_BOOTSTRAP_ADMIN_ENABLED=true`
     - `APP_BOOTSTRAP_ADMIN_EMAIL=<YOUR_ADMIN_EMAIL>`
     - `APP_BOOTSTRAP_ADMIN_PASSWORD=<STRONG_12+_CHAR_PASSWORD>`
     - `APP_BOOTSTRAP_ADMIN_PHONE=<YOUR_ADMIN_PHONE>`
     - `APP_BOOTSTRAP_ADMIN_NAME=HemoConnect System Admin`
     *(After verifying the first login, set `APP_BOOTSTRAP_ADMIN_ENABLED=false` and remove `APP_BOOTSTRAP_ADMIN_PASSWORD`.)*
4. Verify health endpoint: `https://<your-backend>.onrender.com/actuator/health` → `{"status":"UP"}`.

### C. Frontend Deployment on Cloudflare Pages (Free Tier)
1. Connect your GitHub repository in **Cloudflare Workers & Pages → Create → Pages → Connect to Git**.
2. Build settings:
   - **Project Name:** `hemoconnect` *(yields `hemoconnect.pages.dev` if unclaimed; otherwise choose an available `*.pages.dev` name and update `APP_CORS_ALLOWED_ORIGINS`, `VITE_SITE_URL`, `sitemap.xml`, and `robots.txt`)*
   - **Root Directory:** `frontend`
   - **Build Command:** `npm run build`
   - **Build Output Directory:** `dist`
3. Set Environment Variables in Cloudflare Pages (Production & Preview):
   - `VITE_API_BASE_URL=https://<your-backend>.onrender.com/api`
   - `VITE_WS_URL=https://<your-backend>.onrender.com/ws` *(use `https://`, not `wss://`, because SockJS performs an HTTPS `/ws/info` handshake first)*
   - `VITE_SITE_URL=https://hemoconnect.pages.dev`
   - `VITE_ENABLE_DEMO_LOGIN=false`
4. **SPA Routing & Headers:** Cloudflare Pages automatically routes unknown paths to `/index.html` when no `404.html` exists. `frontend/public/_headers` sets security headers and `X-Robots-Tag: noindex, nofollow, noarchive` on `/donor/*`, `/hospital/*`, `/admin/*`, and `/chatbot`.

### D. Google Search Console Verification
1. Open [Google Search Console](https://search.google.com/search-console) and add a **URL prefix** property for `https://hemoconnect.pages.dev/`.
2. Choose **HTML tag** verification, place the provided `<meta name="google-site-verification" content="..." />` tag inside `frontend/index.html`, deploy, and click **Verify**.
3. Submit `https://hemoconnect.pages.dev/sitemap.xml` under **Sitemaps** and verify `robots.txt` blocks `/donor/`, `/hospital/`, `/admin/`, and `/chatbot`.

---

## 3. Post-Deployment Verification Checklist

After deploying the database, Spring Boot backend, and React frontend:

1. **Health & Flyway Migration Check**:
   - Visit `https://<BACKEND_URL>/actuator/health` → confirm HTTP `200` and `"status": "UP"`.
   - Confirm `flyway_schema_history` shows `V1__initial_hemoconnect_schema.sql` and `V2__seed_validated_blood_compatibility.sql` applied.
2. **CORS & HTTPS Check**:
   - Open `https://<FRONTEND_URL>` → open DevTools Network tab → verify API calls succeed with zero CORS errors.
3. **Authentication & RBAC Check**:
   - Register a test donor & verify JWT login works.
   - Confirm `/api/admin/users` returns `403` for Donor/Hospital and `200` for Admin.
   - Confirm demo quick-fill buttons do **not** appear on `/login`.
4. **WebSocket/STOMP Check**:
   - Confirm topbar status indicator turns green (`Live Alerts Connected`) over `wss://.../ws`.
5. **Security & SEO Sanity Check**:
   - Confirm `APP_SEED_DEMO_DATA=false` in production, `JWT_SECRET` is a strong Base64 256-bit+ key, no `.env` files are committed, and `/robots.txt` + `/sitemap.xml` return HTTP `200`.

---

## 4. Troubleshooting
- **CORS blocked in browser:** Verify `APP_CORS_ALLOWED_ORIGINS` matches your exact Cloudflare Pages URL (`https://...`, no trailing slash).
- **Render Free cold start delay:** Free web services spin down after 15 minutes of inactivity (~30–60s wake-up). `axiosClient.js` uses a `60000` ms timeout to accommodate wake-up.
- **Flyway checksum mismatch:** Do not edit `V1`/`V2` after applying; create `V3__...sql` for new changes.
- **WebSocket connection fails on Vite:** Ensure `define: { global: 'window' }` is present in `frontend/vite.config.js` (already configured) and `VITE_WS_URL` uses `https://`.
- **Email fails with Gmail:** Enable 2FA on Google Account and generate a 16-character App Password for `MAIL_PASSWORD`.
