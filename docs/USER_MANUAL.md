# User Manual — Daya FabricFlow ERP

## 1. Signing In
Open `http://localhost:5173`. Use the quick-fill role buttons or enter any seeded account (default demo password: `Daya@2026!`):
- `admin` (System Administrator)
- `erp.manager` (ERP Manager)
- `proc.manager` / `proc.officer` (Procurement)
- `wh.manager` / `wh.officer` (Warehouse)
- `qa.inspector` (Quality Assurance)
- `prod.manager` (Production Planning)
- `finance` (Finance & Costing)
- `auditor` (Internal Audit)

## 2. Step-by-Step Operational Guide
1. **Suppliers & Materials:** Onboard vendors under *Master Data → Suppliers* and approve them. Define fabrics (GSM, width, composition, reorder level) under *Materials*.
2. **Procurement:** Create a Requisition under *Procurement → Requisitions*, submit and approve it, then convert it into a Purchase Order under *Purchase Orders* and approve + confirm it.
3. **Receiving & Barcoding:** Go to *Receiving & Quality → Goods Receipts (GRN)*, select the confirmed PO, specify roll count/lengths & dye shade, and click **Confirm & Generate Rolls**. Download the printable **Barcode PDF**.
4. **Quality Inspection & NCR:** Open *Quality Inspections* to inspect each roll. Accepted rolls move to `AVAILABLE` stock; rejected rolls automatically quarantine and open an *NCR* for corrective action.
5. **Warehouse Put-Away & Scanning:** Assign accepted rolls to 7-level warehouse bins under *Warehouses & Bins*. Scan any barcode in the top search bar or *Barcode Scanner* page to view full supplier-to-production traceability.
6. **Reservations & Production Issuing:** Under *Inventory → Reservations*, run the **Shade-Aware Roll Recommendation** engine, reserve rolls for `PROD-2026-0001`, issue them under *Production → Material Issues*, and reconcile consumption/returns/wastage under *Returns & Wastage*.
7. **Reports & Exports:** View live KPIs on *Dashboard* or export `.xlsx` and `.pdf` reports under *Reports → Analytics & Exports*.
