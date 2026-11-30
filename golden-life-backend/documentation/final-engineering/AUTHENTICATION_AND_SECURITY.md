# Golden Life Backend — Authentication & Security

- **Password Hashing:** `BCryptPasswordEncoder` (`SecurityConfig`). Plaintext passwords are never stored or logged.
- **JWT Access Tokens:** HS256 signed via `JwtTokenService` using `JWT_SECRET` environment variable. Validated by `JwtAuthenticationFilter` along with active `user_sessions` check when `sessionId` is present.
- **Refresh Token Rotation & Reuse Detection:** `SessionServiceImpl` rotates refresh tokens on `/api/v1/auth/refresh` and revokes sessions on reuse detection.
- **OTP & Verification:** `POST /api/v1/auth/otp/send`, `/otp/verify`, `/verify-mobile`, `/verify-email` (all permitted in `SecurityConfig`).
- **Google OAuth:** `POST /api/v1/auth/google` verifies RS256 Google ID tokens via `GoogleJwksIdTokenVerifier` against `GOOGLE_CLIENT_ID`.
- **Method-Level Authorization:** `@EnableMethodSecurity` with `GoldenLifePermissionEvaluator` across all privileged endpoints.
- **CORS & Correlation ID:** `CorsConfig` (`CORS_ALLOWED_ORIGIN` / `CORS_ALLOWED_ORIGINS`) and `CorrelationIdFilter` (`X-Correlation-Id`).
