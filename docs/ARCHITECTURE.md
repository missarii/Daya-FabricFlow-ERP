# System Architecture — Daya FabricFlow ERP

## 1. Architectural Style
Daya FabricFlow ERP is implemented as a **Modular Monolith** with strict domain module boundaries (`auth`, `supplier`, `material`, `procurement`, `goodsreceipt`, `quality`, `warehouse`, `inventory`, `reservation`, `production`, `reporting`, `notification`, `audit`, `admin`, `common`).

```mermaid
flowchart TB
    User["ERP Users (10 RBAC Roles)"] --> Nginx["Nginx Reverse Proxy (:80)"]
    Nginx --> Frontend["React 18 + TypeScript + Tailwind + MUI + Recharts"]
    Nginx --> Backend["Spring Boot 3.4.3 REST API (:8080)"]
    Backend --> Security["Spring Security + JWT + RBAC"]
    Backend --> Modules["15 Domain Modules & Services"]
    Modules --> Oracle["Oracle 23ai (PL/SQL Packages, Views, Triggers)"]
    Modules --> Postgres["PostgreSQL 16 (Local Flyway Profile)"]
    Backend --> Actuator["Prometheus /actuator/prometheus + Grafana"]
    Backend --> Exports["ZXing Barcodes | Apache POI Excel | OpenPDF"]
```

---

## 2. Backend Module Boundaries (`com.dayafabricflow`)
| Package | Responsibility |
|---|---|
| `auth` | JWT token provider, refresh token rotation, BCrypt, login history, RBAC security filter |
| `admin` | User administration, roles, permissions, audit log viewer, system settings |
| `supplier` | Supplier master data, approval status, delivery & quality KPIs |
| `material` | Material catalogue, 12 categories, UOMs, conversions, ROP calculation |
| `procurement` | Purchase Requisitions, Supplier Quotations, Purchase Orders, PO PDF generation |
| `goodsreceipt` | GRN creation/confirmation, batch & roll creation, Code-128 & QR label PDF sheets |
| `quality` | Roll quality inspections, defects, automatic NCR creation, corrective actions |
| `warehouse` | Warehouses, 7-level location codes, put-away & capacity updates |
| `inventory` | Transactional ledger, locked balances, adjustments, transfers, cycle counts |
| `reservation` | Shade-aware roll recommendation engine, atomic stock reservation & release |
| `production` | Production orders, material requirements, issues, issue PDFs, returns, consumption/wastage |
| `reporting` | Dashboard KPIs, valuation/purchasing/quality/supplier/wastage reports, Excel/PDF export |
| `notification` | Role-targeted operational alerts and read tracking |
| `audit` | Transactional audit trail service |
| `common` | Standard `ApiResponse`, `GlobalExceptionHandler`, `BarcodeService`, `ExcelExportService`, `PdfExportService`, `DataSeeder` |

---

## 3. Dual-Database Architecture
- **Oracle Enterprise Profile (`--spring.profiles.active=oracle`)**: Targets Oracle Database 23ai (`DAYA_FABRICFLOW` schema) with 52 tables, composite indexes, materialized views, triggers, standalone functions/procedures, and 10 PL/SQL packages (`database/`).
- **Local Development Profile (`--spring.profiles.active=local`)**: Uses PostgreSQL 16 with Flyway migrations (`backend/src/main/resources/db/migration/postgres/`) for rapid containerized and localhost execution.
