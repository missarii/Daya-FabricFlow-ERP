-- ============================================================================
-- DAYA FABRICFLOW ERP - Views, Materialized Views, Functions & Triggers
-- ============================================================================

CREATE OR REPLACE VIEW v_current_stock AS
SELECT
    ib.balance_id,
    m.material_id,
    m.material_code,
    m.material_name,
    mc.category_name,
    m.color,
    m.unit_of_measure,
    w.warehouse_id,
    w.warehouse_code,
    w.warehouse_name,
    ib.physical_qty,
    (ib.physical_qty - ib.reserved_qty - ib.quarantined_qty - ib.damaged_qty) AS computed_available_qty,
    ib.available_qty,
    ib.reserved_qty,
    ib.quarantined_qty,
    ib.damaged_qty,
    ib.issued_qty,
    ib.in_transit_qty,
    ib.avg_unit_cost,
    ROUND(ib.physical_qty * ib.avg_unit_cost, 2) AS inventory_value,
    m.reorder_level,
    m.safety_stock,
    CASE
        WHEN ib.available_qty <= m.safety_stock THEN 'CRITICAL'
        WHEN ib.available_qty <= m.reorder_level THEN 'LOW_STOCK'
        ELSE 'HEALTHY'
    END AS stock_health,
    ib.last_movement_at
FROM inventory_balances ib
JOIN materials m ON m.material_id = ib.material_id
JOIN material_categories mc ON mc.category_id = m.category_id
JOIN warehouses w ON w.warehouse_id = ib.warehouse_id;

CREATE OR REPLACE VIEW v_roll_traceability AS
SELECT
    fr.roll_id,
    fr.roll_code,
    fr.barcode_value,
    m.material_code,
    m.material_name,
    m.composition,
    m.gsm,
    fr.shade_code,
    fr.dye_lot,
    fr.original_length,
    fr.current_length,
    fr.reserved_length,
    fr.uom,
    fr.quality_status,
    fr.stock_status,
    s.supplier_code,
    s.company_name AS supplier_name,
    po.po_number,
    gr.grn_number,
    gr.received_date,
    mb.batch_number,
    w.warehouse_code,
    wl.location_code,
    qi.inspection_number,
    qi.result AS inspection_result,
    qi.total_defect_pts
FROM fabric_rolls fr
JOIN materials m ON m.material_id = fr.material_id
LEFT JOIN suppliers s ON s.supplier_id = fr.supplier_id
LEFT JOIN material_batches mb ON mb.batch_id = fr.batch_id
LEFT JOIN goods_receipt_lines grl ON grl.grn_line_id = fr.grn_line_id
LEFT JOIN goods_receipts gr ON gr.grn_id = grl.grn_id
LEFT JOIN purchase_orders po ON po.po_id = gr.po_id
LEFT JOIN warehouses w ON w.warehouse_id = fr.warehouse_id
LEFT JOIN warehouse_locations wl ON wl.location_id = fr.warehouse_location_id
LEFT JOIN quality_inspections qi ON qi.roll_id = fr.roll_id;

CREATE OR REPLACE VIEW v_supplier_performance AS
WITH po_stats AS (
    SELECT po.supplier_id, COUNT(*) AS total_po_count, SUM(po.total_amount) AS total_spend
    FROM purchase_orders po WHERE po.status <> 'CANCELLED' GROUP BY po.supplier_id
),
ncr_stats AS (
    SELECT ncr.supplier_id, COUNT(*) AS total_ncrs, SUM(ncr.rejected_qty) AS total_rejected_qty
    FROM non_conformance_reports ncr GROUP BY ncr.supplier_id
)
SELECT
    s.supplier_id,
    s.supplier_code,
    s.company_name,
    s.country,
    s.supplier_category,
    COALESCE(ps.total_po_count, 0) AS total_orders,
    COALESCE(ps.total_spend, 0) AS total_purchase_volume,
    COALESCE(sp.on_time_delivery_pct, 100.00) AS on_time_delivery_pct,
    COALESCE(sp.avg_delivery_delay, 0.00) AS avg_delivery_delay,
    COALESCE(sp.defect_pct, 0.00) AS defect_pct,
    COALESCE(sp.rejection_rate, 0.00) AS rejection_rate,
    COALESCE(ns.total_ncrs, 0) AS ncr_count,
    COALESCE(ns.total_rejected_qty, 0) AS rejected_qty,
    RANK() OVER (ORDER BY COALESCE(sp.on_time_delivery_pct, 100) DESC, COALESCE(sp.defect_pct, 0) ASC) AS performance_rank
FROM suppliers s
LEFT JOIN supplier_performance sp ON sp.supplier_id = s.supplier_id
LEFT JOIN po_stats ps ON ps.supplier_id = s.supplier_id
LEFT JOIN ncr_stats ns ON ns.supplier_id = s.supplier_id;

CREATE MATERIALIZED VIEW mv_inventory_valuation AS
SELECT
    w.warehouse_code,
    w.warehouse_name,
    mc.category_name,
    COUNT(DISTINCT ib.material_id) AS sku_count,
    SUM(ib.physical_qty) AS total_physical_qty,
    SUM(ib.available_qty) AS total_available_qty,
    SUM(ib.reserved_qty) AS total_reserved_qty,
    SUM(ib.quarantined_qty) AS total_quarantined_qty,
    ROUND(SUM(ib.physical_qty * ib.avg_unit_cost), 2) AS total_valuation
FROM inventory_balances ib
JOIN materials m ON m.material_id = ib.material_id
JOIN material_categories mc ON mc.category_id = m.category_id
JOIN warehouses w ON w.warehouse_id = ib.warehouse_id
GROUP BY w.warehouse_code, w.warehouse_name, mc.category_name;

-- Functions
CREATE OR REPLACE FUNCTION fn_calc_reorder_point(
    p_avg_daily NUMERIC,
    p_lead_time INTEGER,
    p_safety NUMERIC
) RETURNS NUMERIC AS $$
BEGIN
    RETURN COALESCE(p_avg_daily, 0) * COALESCE(p_lead_time, 0) + COALESCE(p_safety, 0);
END;
$$ LANGUAGE plpgsql IMMUTABLE;

CREATE OR REPLACE FUNCTION fn_convert_uom(
    p_qty NUMERIC,
    p_from_uom VARCHAR,
    p_to_uom VARCHAR
) RETURNS NUMERIC AS $$
DECLARE
    v_factor NUMERIC;
BEGIN
    IF UPPER(p_from_uom) = UPPER(p_to_uom) THEN
        RETURN p_qty;
    END IF;
    SELECT factor INTO v_factor FROM unit_conversions
    WHERE UPPER(from_uom) = UPPER(p_from_uom) AND UPPER(to_uom) = UPPER(p_to_uom);
    IF NOT FOUND THEN
        RAISE EXCEPTION 'No conversion from % to %', p_from_uom, p_to_uom;
    END IF;
    RETURN ROUND(p_qty * v_factor, 4);
END;
$$ LANGUAGE plpgsql STABLE;

-- Immutability triggers
CREATE OR REPLACE FUNCTION fn_prevent_mutation() RETURNS TRIGGER AS $$
BEGIN
    RAISE EXCEPTION 'Immutable audit/ledger table cannot be updated or deleted.';
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trg_inv_tx_immutable
BEFORE UPDATE OR DELETE ON inventory_transactions
FOR EACH ROW EXECUTE FUNCTION fn_prevent_mutation();

CREATE TRIGGER trg_audit_immutable
BEFORE UPDATE OR DELETE ON audit_logs
FOR EACH ROW EXECUTE FUNCTION fn_prevent_mutation();

-- Inventory balance invariant trigger
CREATE OR REPLACE FUNCTION fn_inv_balance_invariant() RETURNS TRIGGER AS $$
BEGIN
    NEW.available_qty := NEW.physical_qty - NEW.reserved_qty - NEW.quarantined_qty - NEW.damaged_qty;
    IF NEW.physical_qty < 0 OR NEW.available_qty < 0 OR NEW.reserved_qty < 0 THEN
        RAISE EXCEPTION 'Negative stock or available balance is prohibited (phys=%, avail=%).', NEW.physical_qty, NEW.available_qty;
    END IF;
    NEW.updated_at := CURRENT_TIMESTAMP;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trg_inv_bal_invariant
BEFORE INSERT OR UPDATE ON inventory_balances
FOR EACH ROW EXECUTE FUNCTION fn_inv_balance_invariant();
