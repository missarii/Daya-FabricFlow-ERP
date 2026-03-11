# Security Architecture & Controls — Daya FabricFlow ERP

## 1. Authentication
- **JWT Bearer Tokens** signed via `jjwt` (`JWT_SECRET` environment variable).
- **Refresh Token Rotation** backed by `REFRESH_TOKENS` table (`/api/v1/auth/refresh`, `/api/v1/auth/logout`).
- **Password Hashing:** BCrypt (`BCryptPasswordEncoder`).
- **Account Lockout & Login History:** Failed login attempts and IP/user-agent events logged in `LOGIN_HISTORY`.
- **Optional MFA PIN:** Configurable per user via `/api/v1/auth/mfa/toggle`.

## 2. Authorization (10 RBAC Roles)
All state-changing endpoints are protected via `@PreAuthorize("hasAuthority(...)")`:
- `SYSTEM_ADMIN`
- `ERP_MANAGER`
- `PROCUREMENT_MANAGER`
- `PROCUREMENT_OFFICER`
- `WAREHOUSE_MANAGER`
- `WAREHOUSE_OFFICER`
- `QUALITY_INSPECTOR`
- `PRODUCTION_MANAGER`
- `FINANCE_OFFICER`
- `AUDITOR`

## 3. Data Integrity & Auditability
- **SQL Injection Protection:** Parameterized JPA / Spring Data queries and explicit input validation.
- **Audit Logs:** `AuditService` persists `user_id`, `username`, `action`, `entity_type`, `entity_id`, `old_value`, `new_value`, and `created_at` to `AUDIT_LOGS`.
- **Immutable Ledger:** Historical `INVENTORY_TRANSACTIONS` entries have no update/delete endpoints and are guarded in Oracle via `TRG_TX_IMMUTABLE`.
- **Correlation IDs:** `CorrelationIdFilter` tags requests for structured log tracing.
