# Business Workflows — Daya FabricFlow ERP

## 1. End-to-End Procure-to-Consume Lifecycle

```mermaid
flowchart LR
    A[Supplier Approved] --> B[Purchase Requisition]
    B --> C[Purchase Order Approved & Confirmed]
    C --> D[Goods Receipt GRN]
    D --> E[Auto-Generated Barcoded Rolls & QA Tasks]
    E --> F{Quality Inspection}
    F -->|ACCEPTED / CONDITIONAL| G[Available Stock + Bin Put-Away]
    F -->|REJECTED| H[Quarantine + Auto NCR + Corrective Action]
    G --> I[Shade-Aware Reservation]
    I --> J[Material Issue to Production]
    J --> K[Returns & Wastage Reconciliation]
```

## 2. Inventory Ledger Mechanics
Every state transition records an immutable `INVENTORY_TRANSACTIONS` entry:
- `PURCHASE_RECEIPT` (GRN confirmation — placed in `quarantined_qty` until QA passes)
- `QUALITY_RELEASE` (Inspection accepted — moves `quarantined_qty` → `available_qty`)
- `TRANSFER_OUT` / `TRANSFER_IN` (Warehouse A → `in_transit_qty` → Warehouse B)
- `PRODUCTION_ISSUE` (Deducts `physical_qty` and releases `reserved_qty`, increments `issued_qty`)
- `PRODUCTION_RETURN` (Returns unused fabric back to `physical_qty` / `available_qty`)
- `STOCK_ADJUSTMENT` (Approved variance gain or loss)

## 3. Inter-Warehouse Stock Transfer Lifecycle
1. **REQUESTED**: Transfer request created with source & destination warehouses.
2. **APPROVED**: Authorized manager approves transfer.
3. **IN_TRANSIT**: Source warehouse dispatches goods (`physical_qty` decreases, `in_transit_qty` increases).
4. **RECEIVED**: Destination warehouse confirms receipt (`in_transit_qty` clears, destination `physical_qty` increases).
