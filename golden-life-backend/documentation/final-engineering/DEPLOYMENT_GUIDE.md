# Golden Life Backend — Deployment Guide

1. **Build Artifact:**
   ```powershell
   .\mvnw.cmd clean package -DskipTests
   ```
2. **Required `prod` Environment Variables:**
   - `SPRING_PROFILES_ACTIVE=prod`
   - `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`
   - `JWT_SECRET` (minimum 256-bit random secret)
   - `GOOGLE_CLIENT_ID`
   - `RAZORPAY_KEY_ID`, `RAZORPAY_KEY_SECRET`, `RAZORPAY_WEBHOOK_SECRET`
   - `CORS_ALLOWED_ORIGINS` (exact HTTPS frontend origin(s))
   - `SUPER_ADMIN_EMAIL`, `SUPER_ADMIN_INITIAL_PASSWORD` (for initial controlled bootstrap; rotate/remove after first login)
3. **Database Backup & Migrations:**
   - Back up `golden_life_db` before deployment (`mysqldump --single-transaction golden_life_db > backup.sql`).
   - Flyway runs with `baseline-on-migrate=false` and `ddl-auto=validate`.
4. **TLS & Reverse Proxy:**
   - Terminate HTTPS at the load balancer / reverse proxy and forward `X-Forwarded-For` and `X-Forwarded-Proto`.
