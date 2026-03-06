# AI Contract Obligation Monitoring System (ACOMS)

> **Enterprise LegalTech** — AI-powered extraction, monitoring, and forensic audit trail for contract obligations.

---

## Overview

ACOMS extracts contract obligations from legal documents using NLP/AI, stores them in a structured database, and provides a **Gold Standard, append-only audit trail** for every change — satisfying GDPR (Article 30), SOC 2, and general enterprise compliance requirements.

---

## Architecture

```
┌─────────────────────┐        ┌─────────────────────────┐
│   React Frontend    │◄──────►│   Spring Boot Backend   │
│   Vite + React 18   │  REST  │   JPA + PostgreSQL      │
│   Port: 5173        │        │   Port: 8080            │
└─────────────────────┘        └──────────┬──────────────┘
                                          │
                               ┌──────────▼──────────────┐
                               │   PostgreSQL Database    │
                               │  obligations             │
                               │  obligation_audit (JSONB)│
                               └─────────────────────────┘
```

---

## Project Structure

```
AI Contract Oblication/
├── backend/                        # Spring Boot 3.2
│   ├── pom.xml
│   └── src/
│       ├── main/
│       │   ├── java/com/acoms/
│       │   │   ├── AcomsApplication.java
│       │   │   ├── audit/           # ChangeContext (ThreadLocal)
│       │   │   ├── domain/          # Entities, Repositories, AuditListener
│       │   │   ├── service/         # ObligationService
│       │   │   ├── api/             # REST Controllers, DTOs, Exception Handler
│       │   │   └── config/          # SecurityConfig
│       │   └── resources/
│       │       ├── application.yml
│       │       └── db/migration/    # Flyway V1, V2
│       └── test/                    # ObligationAuditIntegrationTest
│
└── frontend/                        # Vite + React 18
    ├── package.json
    ├── vite.config.js               # Proxies /api → :8080
    └── src/
        ├── index.css                # LegalTech design system
        ├── App.jsx                  # Shell + routing
        ├── api/client.js            # Axios API client
        ├── pages/                   # Dashboard, AuditLog, ObligationDetail
        └── components/              # AuditEntry, ReasonModal
```

---

## Quick Start

### Prerequisites
- Java 21+
- Maven 3.9+
- Node.js 20+
- PostgreSQL 15+

### 1. Database Setup
```sql
CREATE DATABASE acoms_db;
CREATE USER acoms_user WITH PASSWORD 'acoms_password';
GRANT ALL PRIVILEGES ON DATABASE acoms_db TO acoms_user;
```

### 2. Backend
```bash
cd backend
mvn spring-boot:run
# API available at http://localhost:8080/api/v1
```

### 3. Frontend
```bash
cd frontend
npm install
npm run dev
# UI available at http://localhost:5173
```

---

## Audit Trail Design

Every write to the `obligations` table automatically creates an immutable row in `obligation_audit`:

| Field | Description |
|---|---|
| `obligation_id` | FK to the changed obligation |
| `user_id` | NULL for AI, UUID for human overrides |
| `change_timestamp` | UTC DB server time |
| `previous_value` | Full JSONB snapshot before change |
| `new_value` | Full JSONB snapshot after change |
| `change_reason` | **Mandatory** justification text |
| `action_type` | INSERT / UPDATE / DELETE / ARCHIVE |
| `is_ai_generated` | TRUE = AI extraction, FALSE = human |

The audit log is **append-only** — no application code can UPDATE or DELETE audit rows.

---

## API Endpoints

| Method | Path | Description |
|---|---|---|
| `GET` | `/api/v1/obligations` | List with pagination |
| `GET` | `/api/v1/obligations/{id}` | Get by ID |
| `PATCH` | `/api/v1/obligations/{id}` | Update (requires `change_reason`) |
| `DELETE` | `/api/v1/obligations/{id}` | Soft-archive |
| `GET` | `/api/v1/obligations/{id}/audit` | Per-obligation audit history |
| `GET` | `/api/v1/obligations/audit/recent` | Global audit stream |

---

## Documentation

| Document | Description |
|---|---|
| [`prd.md`](./prd.md.resolved) | Product Requirements & HITL Strategy |
| [`database_schema.md`](./database_schema.md.resolved) | SQL Schema + ER Diagram |
| [`api_specification.md`](./api_specification.md.resolved) | Full API Reference |
| [`security_policy.md`](./security_policy.md.resolved) | Audit Integrity & Compliance Policy |
| [`ui_devguide.md`](./ui_devguide.md.resolved) | LegalTech Design System |

---

## Compliance

- ✅ **GDPR Article 30** — Full records of processing activities
- ✅ **SOC 2** — Security, Availability, and Integrity controls
- ✅ **7-Year Retention** — Data persistence policy enforced
- ✅ **Role-Based Access** — COMPLIANCE_OFFICER role for audit endpoints
- ✅ **Immutability** — Append-only audit table, no soft deletes on logs
