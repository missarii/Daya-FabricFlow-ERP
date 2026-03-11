# Database Design & ER Diagram — Daya FabricFlow ERP

## 1. Entity Relationship Diagram

```mermaid
erDiagram
    USERS ||--o{ USER_ROLES : assigned
    ROLES ||--o{ USER_ROLES : includes
    ROLES ||--o{ ROLE_PERMISSIONS : grants
    PERMISSIONS ||--o{ ROLE_PERMISSIONS : mapped

    SUPPLIERS ||--o{ SUPPLIER_CONTACTS : has
    SUPPLIERS ||--|| SUPPLIER_PERFORMANCE : scores
    SUPPLIERS ||--o{ PURCHASE_ORDERS : fulfills

    MATERIAL_CATEGORIES ||--o{ MATERIALS : classifies
    MATERIALS ||--o{ INVENTORY_BALANCES : stocked_as
    MATERIALS ||--o{ INVENTORY_TRANSACTIONS : ledger_for
    MATERIALS ||--o{ FABRIC_ROLLS : tracked_as

    WAREHOUSES ||--o{ WAREHOUSE_LOCATIONS : contains
    WAREHOUSES ||--o{ INVENTORY_BALANCES : holds
    WAREHOUSE_LOCATIONS ||--o{ FABRIC_ROLLS : stores

    PURCHASE_REQUISITIONS ||--o{ PURCHASE_REQUISITION_LINES : contains
    PURCHASE_REQUISITIONS ||--o{ PURCHASE_ORDERS : converts_to
    PURCHASE_ORDERS ||--o{ PURCHASE_ORDER_LINES : contains
    PURCHASE_ORDERS ||--o{ GOODS_RECEIPTS : receives

    GOODS_RECEIPTS ||--o{ GOODS_RECEIPT_LINES : contains
    GOODS_RECEIPT_LINES ||--o{ FABRIC_ROLLS : generates
    MATERIAL_BATCHES ||--o{ FABRIC_ROLLS : groups
    FABRIC_ROLLS ||--o{ QUALITY_INSPECTIONS : inspected_by
    QUALITY_INSPECTIONS ||--o{ QUALITY_DEFECTS : logs
    QUALITY_INSPECTIONS ||--o{ NON_CONFORMANCE_REPORTS : raises
    NON_CONFORMANCE_REPORTS ||--o{ CORRECTIVE_ACTIONS : tracks

    PRODUCTION_ORDERS ||--o{ MATERIAL_REQUIREMENTS : needs
    PRODUCTION_ORDERS ||--o{ STOCK_RESERVATIONS : reserves
    PRODUCTION_ORDERS ||--o{ MATERIAL_ISSUES : receives
    MATERIAL_ISSUES ||--o{ MATERIAL_ISSUE_LINES : details
    PRODUCTION_ORDERS ||--o{ MATERIAL_RETURNS : returns
    PRODUCTION_ORDERS ||--o{ MATERIAL_CONSUMPTION : reconciles

    STOCK_TRANSFERS ||--o{ STOCK_TRANSFER_LINES : moves
    STOCK_COUNTS ||--o{ STOCK_COUNT_LINES : verifies
```

---

## 2. Oracle Database Artifacts (`database/`)
| Folder | Artifact | Description |
|---|---|---|
| `migrations/V1__create_schema.sql` | 52 Normalized Tables | Identity PKs, FK constraints, check constraints, unique business keys |
| `indexes/V2__create_indexes.sql` | Composite & Lookup Indexes | Optimized queries on roll barcodes, ledger timestamps, stock balances |
| `views/V3__create_views_and_mviews.sql` | Analytical Views & MVs | `V_STOCK_SUMMARY`, `V_ROLL_TRACEABILITY`, `V_LOW_STOCK_ALERTS`, `MV_DAILY_INVENTORY_VALUATION` |
| `triggers/V4__create_triggers.sql` | Integrity & Audit Triggers | Ledger immutability enforcement and balance guards |
| `functions/V5__standalone_functions.sql` | SQL Functions | Available stock, ROP, UOM conversion helpers |
| `procedures/V6__standalone_procedures.sql` | Standalone Procedures | Batch reconciliation and alert sweep procedures |
| `packages/PKG_*.sql` | 10 PL/SQL Packages | `PKG_SUPPLIER`, `PKG_PURCHASE`, `PKG_GOODS_RECEIPT`, `PKG_QUALITY`, `PKG_INVENTORY`, `PKG_WAREHOUSE`, `PKG_RESERVATION`, `PKG_PRODUCTION`, `PKG_REPORTING`, `PKG_AUDIT` |
| `seed-data/seed_oracle.sql` | Oracle Seed Dataset | Roles, permissions, warehouses, suppliers, materials, sample PO & production order |
