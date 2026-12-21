# Security & Tenant Isolation Posture

- **Authentication**: Stateless JWT signed with HS512/HS256 via configurable `JWT_SECRET`; BCrypt (cost 12) password hashing. No shared default passwords in any environment.
- **Tenant Isolation**:
  - `TenantContext` derived exclusively from verified JWT claims — never from arbitrary client query/body `tenantId` parameters.
  - Every JPA repository query scopes by `tenant_id` and returns `404 Not Found` for cross-tenant identifiers (verified by `WorkPulseIntegrationTest`).
  - PostgreSQL Row-Level Security policies included in `backend/src/main/resources/db/migration/V2__rls_policies.sql`.
- **PII Masking**: PAN (`XXXXX234F`), Aadhaar (`XXXX-XXXX-9012`), and Bank Accounts (`XXXXXXXX5566`) are masked at write/display boundaries via `MaskingUtils`.
- **Tamper-Evident Audit**: `AuditService` maintains a per-tenant SHA-256 hash chain (`prev_hash` -> `entry_hash`) recording actor, role, request ID, module, action, target, reason, and masked changes.
- **Safe Formula Evaluation**: `SafeExpressionEvaluator` is a pure Java recursive-descent parser supporting arithmetic, comparisons, `IF`, `MIN`, `MAX`, `ROUND`, `CEILING`, `FLOOR` with zero `eval`, zero scripting engine, and zero SQL execution.
- **Compliance Safety Gate**: Unverified statutory rules block production filing package generation (`productionFiling=true`).
