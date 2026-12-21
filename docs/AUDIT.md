# Repository Audit

- **Audit date**: 2026-12-21
- **Repository path**: `/home/antigravity/hari0723-hs/Repo`
- **Git branch**: `main` (empty repository, 0 prior commits)
- **Existing code/migrations/routes/UI**: None. Fresh scaffold required.
- **Original product brand**: **WorkPulse** (fully configurable per tenant via Agency Profile; zero legacy product names).

## Environment Toolchain Verified
| Tool | Version | Status |
|---|---|---|
| OpenJDK | `21.0.13.0.3` | Available |
| Apache Maven | `3.9.15` | Available |
| Node.js | `v22.23.5` | Available |
| npm / pnpm | `12.2.2` / `12.21.0` | Available |
| Docker | `29.10.0` | Running (`DOCKER_OK`) |
| Docker Compose | `v5.8.0` | Available |
| Python | `python3` | Available |
| Memory / Disk | 15 GiB RAM / 85 GiB free | Healthy |

## Architecture Decision
- **Backend**: Java 21, Spring Boot 3.4.x modular monolith, Maven, Spring Security + JWT/OIDC-ready, JPA/Hibernate, Bean Validation, PostgreSQL `NUMERIC(19,4)`, Flyway migrations, Redis (optional graceful fallback), OpenAPI (springdoc), Apache POI (streaming SXSSF), PDFBox, ZIP packaging.
- **Test DB strategy**: H2 in PostgreSQL compatibility mode for fast self-contained JUnit/Spring Boot tests (plus Flyway PostgreSQL-compatible SQL and Docker Compose Postgres 16 for full integration/RLS validation).
- **Frontend**: Next.js App Router, strict TypeScript, React, Tailwind CSS, Lucide icons, TanStack Query, TanStack Table, React Hook Form + Zod, ECharts, i18n (English / Hindi / Marathi), Light/Dark mode, compact/comfortable density.
- **Mobile**: React Native TypeScript scaffold (`mobile/`) wired to the same `/api/v1` contract.
- **Infra**: `infra/docker-compose.yml` (Postgres 16, Redis 7, MinIO, Backend, Frontend, Nginx TLS, Prometheus, Grafana), `scripts/` (Linux shell + Windows PowerShell).

## Safety & Compliance Posture
- No shared default passwords; seed/demo users are created only when explicitly enabled via `workpulse.seed.demo=true` using configurable or generated random passwords (never in production profile).
- All statutory rule tables include `verified`, `source_url`, `notification_number`, `effective_from`, `effective_to`, and `reviewed_by` columns. Unverified rules are explicitly flagged and cannot silently masquerade as production-verified statutory outputs.
- All monetary calculations use `BigDecimal` (scale 4 internally, scale 2/configured rounding for display) and decimal strings at API boundaries where appropriate.
- Sensitive identifiers (Aadhaar, PAN, Bank Account, Secrets) are masked in audit logs, UI listings, and API responses.
