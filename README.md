# WorkPulse — HRMS • Payroll • Manpower • Compliance • Billing

Original, configurable multi-tenant enterprise platform supporting both ordinary employers (no mandatory client contracts) and staffing, security, construction, housekeeping, hospital, factory, and contractor agencies.

## Quick Start

### 1. Run Backend Tests (Zero external DB required; uses H2 PostgreSQL mode)
```bash
cd backend
mvn test
```

### 2. Run Backend Locally (Dev Profile)
```bash
cd backend
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```
API docs (Swagger UI): `http://localhost:8080/swagger-ui.html`
Health check: `http://localhost:8080/api/v1/health`

*(In `dev` profile only, `DevSeedRunner` creates a synthetic demo account — never active in production:)*
- **Company Code**: `DEMO`
- **Email / Username**: `admin@workpulse.local`
- **Password**: `Demo@WorkPulse2026!` *(override via `WORKPULSE_DEMO_ADMIN_PASSWORD`)*

### 3. Run Frontend Locally
```bash
cd frontend
npm install
npm run dev
```
Open `http://localhost:3000`. Use **New Tenant** to register a workspace with your own credentials, or sign in with the generated dev login.

### 4. Full Docker Compose Stack (PostgreSQL 16, Redis 7, MinIO, Prometheus, Grafana)
```bash
cp .env.example .env
# Populate DATABASE_PASSWORD, S3_SECRET_KEY, and JWT_SECRET (min 32 chars) in .env
docker compose -f infra/docker-compose.yml up -d --build
```

### 5. Scripts
- Linux: `./scripts/setup-linux.sh`
- Windows PowerShell: `.\scripts\setup-windows.ps1`

## Verified Capabilities
- **Multi-Tenant Auth & Security**: Tenant registration, JWT login, BCrypt-12 password hashing, cross-tenant denial, PostgreSQL RLS migration (`V2__rls_policies.sql`), PII masking (PAN/Aadhaar/Bank), tamper-evident SHA-256 hash-chained audit logs.
- **Exact Payroll Engine**: `BigDecimal` calculations, safe AST formula evaluator (`IF`, `MIN`, `MAX`, `ROUND`, `CEILING`, `FLOOR`, zero-divisor & cycle guards), 64-column `paysheets` table, separate lifecycle flags (`state`, `approvalStatus`, `publicationStatus`, `paymentStatus`), locked snapshot immutability, payment batch separation invariant.
- **Independent Billing & Profitability**: Invoice preview/generation with CGST/SGST/IGST split, receipts & partial settlement tracking, balanced double-entry journals, direct margin reconciliation.
- **Compliance & Documents**: Effective-dated rule registry blocking unverified production filings, PDF letter generation with unresolved variable rejection, PDF splitter with duplicate-name collision & page-count validation, streaming Excel export (Apache POI SXSSF).
- **UI**: Navy/neutral/blue compact enterprise layout, synchronized scope bar, EN/HI/MR localization, light/dark mode, compact/comfortable density, formula sandbox, read-only AI assistant, 18-entry Payroll Report catalog, offline-safe Integrations status.

## Important Disclaimers
- External provider integrations (SMTP, SMS, WhatsApp, Firebase, GST/IRN, KYC, Banking, Gemini/OpenAI) are intentionally unconfigured in `.env.example` and accurately report `UNAVAILABLE`.
- Statutory compliance rules and state form templates are marked `NEEDS_COMPLIANCE_REVIEW` until signed off by an authorized compliance reviewer with official notification references.
