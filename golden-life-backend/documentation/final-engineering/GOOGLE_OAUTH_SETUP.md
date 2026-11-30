# Google OAuth Setup Guide

## Environment Variable

Set the Google OAuth 2.0 Client ID in the backend environment:

```env
GOOGLE_CLIENT_ID=<your-google-client-id>.apps.googleusercontent.com
```

(Mapped in `application.yml` as `goldenlife.auth.google.client-id`.)

## Backend Flow (`POST /api/v1/auth/google`)

1. Frontend obtains a Google ID token (`credential`) via Google Sign-In and sends `{ "idToken": "<jwt>" }` to `POST /api/v1/auth/google`.
2. `GoogleJwksIdTokenVerifier` fetches Google's JWKS (`https://www.googleapis.com/oauth2/v3/certs`), verifies the `RS256` signature, and validates:
   - `iss` is `accounts.google.com` or `https://accounts.google.com`
   - `aud` matches `GOOGLE_CLIENT_ID`
   - `exp` is in the future
   - `email_verified` is `true`
3. `UserAuthIntegrationServiceImpl.findOrCreateGoogleUser(...)`:
   - If a verified account exists for that email, returns it (blocks `BLOCKED`/`INACTIVE` accounts, and rejects auto-linking to unverified local password accounts).
   - If no account exists, creates an `ACTIVE` `CUSTOMER` account (`emailVerified=true`, `passwordHash=null`).
4. `AuthServiceImpl.loginWithGoogle(...)` records the login in `user_login_history` (`AuthenticationMethod.GOOGLE`) and issues Golden Life JWT access + refresh tokens.
