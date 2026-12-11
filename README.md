# AeroMaintain (AEROMAINT) — Enterprise Aviation Maintenance Management System

Production-oriented **Aviation Maintenance Management System (AMMS)** built with **Java 17+ / Spring Boot 3.4**, **Spring Security + JWT**, **MySQL 8 / H2**, and **React.js / Vite / Recharts**.

> **Regulatory & Safety Boundary:** AeroMaintain is strictly an **administrative and operational maintenance management platform**. It does **not** generate aircraft repair procedures, maintenance execution instructions, flight-release clearances, or automated airworthiness determinations. All certification, inspection acceptance, and return-to-service decisions remain strictly with appropriately authorized aviation professionals using approved technical documentation and governing regulations.

## Ports & Services
- **Frontend UI (`5187`):** `http://localhost:5187`
- **Backend REST API (`8099`):** `http://localhost:8099/api/v1`
- **Swagger / OpenAPI:** `http://localhost:8099/swagger-ui.html`
- **Database:** Embedded MySQL-compatible H2 in default `dev` profile; MySQL `8.0` via `--spring.profiles.active=mysql` or `docker-compose.yml` (port `3309`).

## 9 Role-Based Accounts (Demo Password: `Aero@1234`)
| Role | Email | Organization Scope |
| :--- | :--- | :--- |
| `SUPER_ADMIN` | `superadmin@aeromaintain.demo` | Multi-organization administration |
| `MAINTENANCE_MANAGER` | `manager@aeromaintain.demo` | SkyLine Regional Operations (Org #1) |
| `AIRCRAFT_ENGINEER` | `engineer@aeromaintain.demo` | SkyLine Regional Operations (Org #1) |
| `QUALITY_MANAGER` | `quality@aeromaintain.demo` | SkyLine Regional Operations (Org #1) |
| `INVENTORY_MANAGER` | `inventory@aeromaintain.demo` | SkyLine Regional Operations (Org #1) |
| `PROCUREMENT_MANAGER` | `procurement@aeromaintain.demo` | SkyLine Regional Operations (Org #1) |
| `TECHNICIAN` | `technician@aeromaintain.demo` | SkyLine Regional Operations (Org #1) |
| `FINANCE_MANAGER` | `finance@aeromaintain.demo` | SkyLine Regional Operations (Org #1) |
| `AUDITOR` | `auditor@aeromaintain.demo` | Read-only compliance & audit trails |

## Local Quick Start
```bash
# Backend
cd backend && mvn test && mvn spring-boot:run

# Frontend
cd frontend && npm install && npm test && npm run dev
```

## Docker Deployment
```bash
docker compose up --build
```
