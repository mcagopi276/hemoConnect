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

## 2. Production Deployment

### A. Managed MySQL 8 Database (Railway / Aiven / PlanetScale / RDS)
1. Provision a MySQL 8.0 database named `hemoconnect` with TLS enabled.
2. Note `HOST`, `PORT`, `DB_NAME`, `USERNAME`, and `PASSWORD`.
3. Flyway (`spring.flyway.enabled=true`) will automatically run `V1__initial_hemoconnect_schema.sql` and `V2__seed_validated_blood_compatibility.sql` on first backend boot.

### B. Backend Deployment on Render or Railway
1. Connect your Git repository and set Root Directory to `backend`.
2. Build Command: `mvn -DskipTests clean package`
3. Start Command: `java -jar target/hemoconnect-backend-1.0.0.jar`
4. Set Production Environment Variables:
   - `SPRING_PROFILES_ACTIVE=prod`
   - `PORT=8080`
   - `DB_URL=jdbc:mysql://<HOST>:<PORT>/hemoconnect?useSSL=true&requireSSL=true&serverTimezone=UTC`
   - `DB_USERNAME=<USER>`
   - `DB_PASSWORD=<PASSWORD>`
   - `JWT_SECRET=<BASE64_256BIT_SECRET>`
   - `APP_CORS_ALLOWED_ORIGINS=https://your-app.vercel.app`
   - `APP_MAIL_ENABLED=true`
   - `MAIL_HOST=smtp.gmail.com`
   - `MAIL_PORT=587`
   - `MAIL_USERNAME=<SMTP_USER>`
   - `MAIL_PASSWORD=<SMTP_APP_PASSWORD>`
   - `APP_SEED_DEMO_DATA=false`
5. Verify health endpoint: `https://your-backend.onrender.com/actuator/health` → `{"status":"UP"}`.

### C. Frontend Deployment on Vercel
1. Import repository in Vercel with Root Directory `frontend` (Framework: **Vite**).
2. Build Command: `npm run build` | Output Directory: `dist`.
3. Set Environment Variables in Vercel:
   - `VITE_API_BASE_URL=https://your-backend.onrender.com/api`
   - `VITE_WS_URL=https://your-backend.onrender.com/ws`
4. Add `vercel.json` rewrite if needed for React Router SPA refresh:
   ```json
   { "rewrites": [{ "source": "/(.*)", "destination": "/index.html" }] }
   ```

---

## 3. Post-Deployment Verification Checklist

After deploying MySQL 8, Spring Boot backend, and React frontend:

1. **Health & Flyway Migration Check**:
   - Visit `https://<BACKEND_URL>/actuator/health` → confirm HTTP `200` and `"status": "UP"`.
   - Confirm `flyway_schema_history` shows `V1__initial_hemoconnect_schema.sql` and `V2__seed_validated_blood_compatibility.sql` applied.
2. **CORS & HTTPS Check**:
   - Open `https://<VERCEL_URL>` → open DevTools Network tab → verify API calls succeed with zero CORS errors.
3. **Authentication & RBAC Check**:
   - Register a test donor & verify JWT login works.
   - Confirm `/api/admin/users` returns `403` for Donor/Hospital and `200` for Admin.
4. **WebSocket/STOMP Check**:
   - Confirm topbar status indicator turns green (`Live Alerts Connected`) over `wss://.../ws`.
5. **Security Sanity Check**:
   - Confirm `APP_SEED_DEMO_DATA=false` in production, `JWT_SECRET` is a strong Base64 256-bit+ key, and no `.env` files are committed.

---

## 4. Troubleshooting
- **CORS blocked in browser:** Verify `APP_CORS_ALLOWED_ORIGINS` matches your exact Vercel URL (`https://...`, no trailing slash).
- **Flyway checksum mismatch:** Do not edit `V1`/`V2` after applying; create `V3__...sql` for new changes.
- **WebSocket connection fails on Vite:** Ensure `define: { global: 'window' }` is present in `frontend/vite.config.js` (already configured).
- **Email fails with Gmail:** Enable 2FA on Google Account and generate a 16-character App Password for `MAIL_PASSWORD`.
