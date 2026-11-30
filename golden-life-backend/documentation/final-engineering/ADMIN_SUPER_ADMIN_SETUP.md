# Admin & Super Admin Setup Guide

## Controlled Super Admin Bootstrap (`SuperAdminBootstrapRunner`)

No public registration endpoint can create `ADMIN` or `SUPER_ADMIN` accounts.
To bootstrap the initial `SUPER_ADMIN` in any environment (including `prod`), configure:

```env
SUPER_ADMIN_EMAIL=superadmin@goldenlife.in
SUPER_ADMIN_INITIAL_PASSWORD=<strong-initial-password>
```

On startup, `SuperAdminBootstrapRunner`:
1. Ensures the `SUPER_ADMIN` role exists in `roles`.
2. Checks `userRoleRepository.countActiveUsersWithRole("SUPER_ADMIN")`. If `> 0`, exits idempotently without modifying existing admins.
3. Otherwise, creates the `ACTIVE` user with `PasswordEncoder.encode(SUPER_ADMIN_INITIAL_PASSWORD)`, assigns `SUPER_ADMIN`, and records `SUPER_ADMIN_BOOTSTRAPPED` in `user_activity_logs`.

## Admin Management Endpoints (`AdminUserController`)

- `POST /api/v1/admin/users/admins` (`@PreAuthorize("hasRole('SUPER_ADMIN')")`) — Creates an operational admin with specified roles (explicitly blocks assigning `SUPER_ADMIN`).
- `POST /api/v1/admin/users/{userId}/password-reset` (`@PreAuthorize("hasRole('SUPER_ADMIN')")`) — Resets a user/admin password and logs an audit event.
- `PATCH /api/v1/admin/users/{userId}/status` — Protects the last active `SUPER_ADMIN` from deactivation or blocking.
