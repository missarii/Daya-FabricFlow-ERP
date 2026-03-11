# User Acceptance Test (UAT) Plan — Daya FabricFlow ERP

| Test ID | Department | Scenario | Expected Result | Status |
|---|---|---|---|---|
| UAT-01 | Administration | Login across all 10 RBAC roles & refresh JWT | Access & refresh tokens issued; permissions enforced | Verified |
| UAT-02 | Procurement | Register supplier, approve, create & approve PR | PR transitions `DRAFT → SUBMITTED → APPROVED` | Verified |
| UAT-03 | Procurement | Create PO, approve, confirm, export PDF | Unique PO number, PDF generated, supplier confirmed | Verified |
| UAT-04 | Warehouse | Receive GRN against PO with individual rolls | Rolls created (`PENDING_INSPECTION`), stock quarantined | Verified |
| UAT-05 | Warehouse | Download GRN barcode sheet PDF & scan roll PNG/QR | Valid Code-128 & QR PNGs, full traceability returned | Verified |
| UAT-06 | Quality | Accept roll 1, reject roll 2 | Roll 1 becomes `AVAILABLE`; Roll 2 triggers NCR & quarantine | Verified |
| UAT-07 | Quality | Assign corrective action & close NCR | NCR status moves `OPEN → ACTION_ASSIGNED → CLOSED` | Verified |
| UAT-08 | Warehouse | Put-away accepted roll into 7-level bin | Bin `occupied_qty` updates; roll location recorded | Verified |
| UAT-09 | Production | Shade-aware recommendation & reservation | Only matching shade rolls reserved; shade mixing blocked | Verified |
| UAT-10 | Production | Issue fabric, return unused, reconcile wastage | `Issued = Consumed + Returned + Wastage` validated | Verified |
| UAT-11 | Inventory | Inter-warehouse transfer `WH-001 → WH-002` | Tracks `REQUESTED → APPROVED → IN_TRANSIT → RECEIVED` | Verified |
| UAT-12 | Reporting | Export Excel `.xlsx` & PDF valuation reports | Valid Excel workbook & PDF downloaded | Verified |
