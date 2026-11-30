# Golden Life Backend — Local Setup Guide

## Prerequisites
- Java 26 (`26.0.2.1`)
- MySQL 8.0.40 with `golden_life_db` / `golden_life_dev_db`
- Maven Wrapper (`./mvnw.cmd`)

## Steps
1. Copy `.env.example` and populate `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `JWT_SECRET`, `GOOGLE_CLIENT_ID`, `RAZORPAY_KEY_ID`, `RAZORPAY_KEY_SECRET`, `RAZORPAY_WEBHOOK_SECRET`, `SUPER_ADMIN_EMAIL`, `SUPER_ADMIN_INITIAL_PASSWORD`.
2. Compile & run tests:
   ```powershell
   .\mvnw.cmd clean compile
   .\mvnw.cmd test
   ```
3. Start the application:
   ```powershell
   .\mvnw.cmd spring-boot:run
   ```
4. Verify health: `GET http://localhost:8080/actuator/health`
