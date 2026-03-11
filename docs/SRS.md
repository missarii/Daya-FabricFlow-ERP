# Software Requirements Specification (SRS) — Daya FabricFlow ERP

**Version:** 1.0  
**Project:** Smart Fabric & Inventory Management System  
**Reference Organization:** Daya Apparel Export (Pvt) Ltd *(Independent ERP Implementation)*  
**Stack:** Java 21 + Spring Boot 3.4.3 | React 18 + TypeScript | Oracle Database 23ai + PL/SQL & PostgreSQL 16  

---

## 1. Purpose & Scope
Daya FabricFlow ERP digitizes and automates the complete lifecycle of fabric and garment raw-material inventory across an apparel manufacturing & exporting enterprise:
- Supplier onboarding, approval, and delivery/defect KPI scoring
- Material & fabric catalogue (GSM, width, composition, construction, shade, UOM conversions)
- Purchase Requisitions (PR), Supplier Quotations, and Purchase Orders (PO) with tolerance & approval controls
- Goods Receiving (GRN) with automated individual `FABRIC_ROLLS` creation and ZXing Code-128 / QR barcoding
- Quality Inspection & Non-Conformance Report (NCR) quarantine gating with corrective actions
- 7-level Warehouse Management (`Company → Warehouse → Zone → Aisle → Rack → Shelf → Bin`)
- Immutable Inventory Ledger (`INVENTORY_TRANSACTIONS`) & real-time bucketed balances (`Physical`, `Available`, `Reserved`, `Quarantined`, `Damaged`, `Issued`, `In-Transit`)
- Shade-aware Stock Reservation & Allocation engine (prevents dye-shade mixing)
- Production Material Issuing, Unused Returns, and Consumption/Wastage Reconciliation
- Inter-Warehouse Stock Transfers (`REQUESTED → APPROVED → IN_TRANSIT → RECEIVED`), Cycle Counts & Adjustments
- Management Reporting & Exports (Excel `.xlsx` via Apache POI, PDF via OpenPDF, Prometheus metrics)
- RBAC Security (10 roles, 23 granular permissions, JWT + Refresh Token rotation, MFA toggle, Audit Logs)

---

## 2. Core Functional Modules
| Module | Name | Key Capabilities |
|---|---|---|
| M01 | Authentication & User Management | JWT access/refresh tokens, BCrypt, MFA PIN, account lockout, login history, 10 RBAC roles |
| M02 | Supplier Management | Supplier registry, contacts, approval workflow, delivery & defect KPI scoring |
| M03 | Fabric & Raw Material Catalogue | 12 apparel categories, GSM/width/composition, roll tracking flag, UOM conversion matrix, ROP formula |
| M04 | Purchase Requisition Management | Multi-line PRs, submit/approve/reject workflow, PR-to-PO conversion |
| M05 | Purchase Order Management | Tax/discount/freight calculation, approval gating, supplier confirmation, PDF PO export |
| M06 | Goods Receiving & GRN | Partial deliveries, tolerance enforcement, auto-generation of barcoded rolls & QA tasks |
| M07 | Quality Inspection & NCR | Width/GSM/length/shade/defect checks, auto-NCR & quarantine on rejection, corrective actions |
| M08 | Warehouse Management (WMS) | Multiple warehouses, 7-level bin hierarchy, put-away capacity tracking, barcode/QR scanner |
| M09 | Inventory Management | Atomic ledger posting, `Available = Physical - Reserved - Quarantined - Damaged`, negative stock block |
| M10 | Stock Reservation & Allocation | Shade-compatible roll recommendation, pessimistic locking, reservation release |
| M11 | Production Material Issuing | Production orders, BOM requirements, material issues, issue PDF, returns & wastage reconciliation |
| M12 | Stock Transfer & Reconciliation | 4-stage inter-warehouse transfers, cycle counts, variance adjustments with approval |
| M13 | Inventory Alerts & Reorder | `ROP = Avg Daily Usage × Lead Time + Safety Stock`, low-stock notifications |
| M14 | Reporting & Analytics | Executive dashboard, valuation, purchasing, quality, wastage, supplier KPIs, Excel/PDF exports |
| M15 | Audit, Notifications & Admin | Immutable `AUDIT_LOGS`, role-targeted notifications, system settings, Swagger/OpenAPI |

---

## 3. Critical Business Rules
1. **Available Stock Equation:** `Available = Physical - Reserved - Quarantined - Damaged`.
2. **Quality Gate:** Uninspected or rejected goods stay in `quarantined_qty` / `QUARANTINED` and cannot be reserved or issued to production.
3. **Zero Shade-Mix Rule:** Production reservations reject attempts to combine rolls with incompatible `shade_code` values in a single allocation.
4. **Consumption Reconciliation:** `Actual Consumed + Returned + Wastage` must reconcile exactly with `Issued Qty`.
5. **Concurrency Safety:** Pessimistic row-level locking (`SELECT ... FOR UPDATE`) and unique transaction `reference_no` prevent double-posting and race conditions.
6. **Immutability:** Posted `INVENTORY_TRANSACTIONS` and `AUDIT_LOGS` rows cannot be altered or deleted by operational users.
