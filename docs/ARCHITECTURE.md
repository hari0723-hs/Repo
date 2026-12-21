# WorkPulse Architecture & ERD Summary

## Modular Monolith Structure
```
WorkPulse
├── backend/   (Java 21, Spring Boot 3.4.3, Maven, JPA, Flyway, PostgreSQL NUMERIC(19,4), PDFBox, Apache POI SXSSF)
├── frontend/  (Next.js 15 App Router, React 19, strict TypeScript, Tailwind CSS v4, Lucide Icons)
├── mobile/    (React Native TypeScript scaffold for Employee & Supervisor self-service)
├── infra/     (Docker Compose: PostgreSQL 16, Redis 7, MinIO, Prometheus, Grafana)
├── scripts/   (Linux bash & Windows PowerShell setup scripts)
└── docs/      (Master requirements, Audit, Traceability CSV, Status, Architecture, Security, Compliance)
```

## Core Relationship Chains
- `tenants > companies > branches`
- `organizations > clients > client_contracts > contract_resources > contract_revisions`
- `employees > employee_contracts / employee_transactions / employee_exits`
- `attendance_records > payroll_runs > paysheets > payment_batches / payment_allocations`
- `invoices > invoice_lines > customer_receipts / receipt_allocations`
- `ledger_accounts > journal_entries > journal_lines`
- `compliance_rules > compliance_challans > compliance_form_templates`
- `vendors > purchase_orders | inventory_items > inventory_movements`
- `audit_logs` (tamper-evident SHA-256 hash chain)

## Key Engineering Invariants
1. **Strict Multi-Tenancy**: `TenantContext` derived strictly from signed JWT claims; every query scoped by `tenant_id`; PostgreSQL Row-Level Security (`V2__rls_policies.sql`) provides defense-in-depth.
2. **Exact Monetary Arithmetic**: `NUMERIC(19,4)` in PostgreSQL and `BigDecimal` in Java (never `float`/`double`).
3. **Immutable Locked Runs**: Once a payroll run is locked, later contract or employee revisions never mutate historical paysheet snapshots.
4. **Payment Separation**: Generating a bank payment batch file creates a `GENERATED` batch and leaves the payroll run `UNPAID` until bank-confirmed reconciliation with a UTR.
5. **Independent Client Billing**: Employee payroll and client billing rates are calculated independently and reconciled via direct margin (`billing - CTC`). Internal-only employees operate cleanly without a client contract.
6. **Compliance Safety Gate**: Statutory rules carry `verified`, `notification_number`, `source_url`, and `reviewed_by`. Production statutory filing packages are blocked until rules are reviewed and verified.
