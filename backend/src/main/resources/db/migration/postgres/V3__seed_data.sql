-- ============================================================================
-- DAYA FABRICFLOW ERP - Master Reference Seed Data
-- ============================================================================

INSERT INTO roles (role_code, role_name, description) VALUES
('SYSTEM_ADMIN', 'System Administrator', 'Full system administration'),
('ERP_MANAGER', 'ERP Manager', 'Overall ERP operations'),
('PROCUREMENT_MANAGER', 'Procurement Manager', 'Purchasing and supplier operations'),
('PROCUREMENT_OFFICER', 'Procurement Officer', 'Requisitions and purchase orders'),
('WAREHOUSE_MANAGER', 'Warehouse Manager', 'Warehouse and stock management'),
('WAREHOUSE_OFFICER', 'Warehouse Officer', 'Receiving, transfers and issuing'),
('QUALITY_INSPECTOR', 'Quality Inspector', 'Quality inspection and NCR'),
('PRODUCTION_MANAGER', 'Production Manager', 'Material requirements and reservations'),
('FINANCE_OFFICER', 'Finance Officer', 'Purchasing and inventory valuation reports'),
('AUDITOR', 'Auditor', 'Read-only access and audit records');

INSERT INTO permissions (permission_code, module_name, description) VALUES
('ADMIN_MANAGE', 'ADMIN', 'Manage users, roles, settings'),
('SUPPLIER_READ', 'SUPPLIER', 'View suppliers'),
('SUPPLIER_WRITE', 'SUPPLIER', 'Create and update suppliers'),
('SUPPLIER_APPROVE', 'SUPPLIER', 'Approve or suspend suppliers'),
('MATERIAL_READ', 'MATERIAL', 'View materials catalogue'),
('MATERIAL_WRITE', 'MATERIAL', 'Create and edit materials'),
('PR_CREATE', 'PROCUREMENT', 'Create purchase requisitions'),
('PR_APPROVE', 'PROCUREMENT', 'Approve or reject purchase requisitions'),
('PO_CREATE', 'PROCUREMENT', 'Create purchase orders'),
('PO_APPROVE', 'PROCUREMENT', 'Approve or cancel purchase orders'),
('GRN_RECEIVE', 'RECEIVING', 'Record and confirm goods receipts'),
('QUALITY_INSPECT', 'QUALITY', 'Perform inspections and manage NCRs'),
('WAREHOUSE_MANAGE', 'WAREHOUSE', 'Manage warehouses, locations and put-away'),
('INVENTORY_READ', 'INVENTORY', 'View stock balances and movements'),
('INVENTORY_ADJUST', 'INVENTORY', 'Request or approve stock adjustments'),
('INVENTORY_TRANSFER', 'INVENTORY', 'Manage inter-warehouse stock transfers'),
('PRODUCTION_RESERVE', 'PRODUCTION', 'Reserve materials for production'),
('PRODUCTION_ISSUE', 'PRODUCTION', 'Issue materials and record consumption'),
('REPORT_VIEW', 'REPORTING', 'View and export analytical reports'),
('AUDIT_VIEW', 'AUDIT', 'View immutable audit logs');

-- Assign permissions to SYSTEM_ADMIN and ERP_MANAGER (all)
INSERT INTO role_permissions (role_id, permission_id)
SELECT r.role_id, p.permission_id FROM roles r CROSS JOIN permissions p
WHERE r.role_code IN ('SYSTEM_ADMIN', 'ERP_MANAGER');

-- PROCUREMENT_MANAGER
INSERT INTO role_permissions (role_id, permission_id)
SELECT r.role_id, p.permission_id FROM roles r JOIN permissions p ON p.permission_code IN (
    'SUPPLIER_READ','SUPPLIER_WRITE','SUPPLIER_APPROVE','MATERIAL_READ','MATERIAL_WRITE',
    'PR_CREATE','PR_APPROVE','PO_CREATE','PO_APPROVE','INVENTORY_READ','REPORT_VIEW'
) WHERE r.role_code = 'PROCUREMENT_MANAGER';

-- PROCUREMENT_OFFICER
INSERT INTO role_permissions (role_id, permission_id)
SELECT r.role_id, p.permission_id FROM roles r JOIN permissions p ON p.permission_code IN (
    'SUPPLIER_READ','SUPPLIER_WRITE','MATERIAL_READ','PR_CREATE','PO_CREATE','INVENTORY_READ','REPORT_VIEW'
) WHERE r.role_code = 'PROCUREMENT_OFFICER';

-- WAREHOUSE_MANAGER
INSERT INTO role_permissions (role_id, permission_id)
SELECT r.role_id, p.permission_id FROM roles r JOIN permissions p ON p.permission_code IN (
    'MATERIAL_READ','GRN_RECEIVE','WAREHOUSE_MANAGE','INVENTORY_READ','INVENTORY_ADJUST',
    'INVENTORY_TRANSFER','PRODUCTION_ISSUE','REPORT_VIEW'
) WHERE r.role_code = 'WAREHOUSE_MANAGER';

-- WAREHOUSE_OFFICER
INSERT INTO role_permissions (role_id, permission_id)
SELECT r.role_id, p.permission_id FROM roles r JOIN permissions p ON p.permission_code IN (
    'MATERIAL_READ','GRN_RECEIVE','WAREHOUSE_MANAGE','INVENTORY_READ','INVENTORY_TRANSFER','PRODUCTION_ISSUE'
) WHERE r.role_code = 'WAREHOUSE_OFFICER';

-- QUALITY_INSPECTOR
INSERT INTO role_permissions (role_id, permission_id)
SELECT r.role_id, p.permission_id FROM roles r JOIN permissions p ON p.permission_code IN (
    'MATERIAL_READ','QUALITY_INSPECT','INVENTORY_READ','REPORT_VIEW'
) WHERE r.role_code = 'QUALITY_INSPECTOR';

-- PRODUCTION_MANAGER
INSERT INTO role_permissions (role_id, permission_id)
SELECT r.role_id, p.permission_id FROM roles r JOIN permissions p ON p.permission_code IN (
    'MATERIAL_READ','PR_CREATE','INVENTORY_READ','PRODUCTION_RESERVE','PRODUCTION_ISSUE','REPORT_VIEW'
) WHERE r.role_code = 'PRODUCTION_MANAGER';

-- FINANCE_OFFICER
INSERT INTO role_permissions (role_id, permission_id)
SELECT r.role_id, p.permission_id FROM roles r JOIN permissions p ON p.permission_code IN (
    'SUPPLIER_READ','MATERIAL_READ','INVENTORY_READ','REPORT_VIEW','AUDIT_VIEW'
) WHERE r.role_code = 'FINANCE_OFFICER';

-- AUDITOR
INSERT INTO role_permissions (role_id, permission_id)
SELECT r.role_id, p.permission_id FROM roles r JOIN permissions p ON p.permission_code IN (
    'SUPPLIER_READ','MATERIAL_READ','INVENTORY_READ','REPORT_VIEW','AUDIT_VIEW'
) WHERE r.role_code = 'AUDITOR';

-- 12 Material Categories
INSERT INTO material_categories (category_code, category_name, is_fabric, description) VALUES
('COTTON', 'Cotton Fabric', TRUE, '100% Cotton and cotton-blend woven fabrics'),
('POLYESTER', 'Polyester Fabric', TRUE, 'Polyester woven and micro-poly fabrics'),
('DENIM', 'Denim Fabric', TRUE, 'Indigo and stretch denim twill fabrics'),
('KNITTED', 'Knitted Fabric', TRUE, 'Single jersey, pique, fleece and interlock'),
('WOVEN', 'Woven Fabric', TRUE, 'Poplin, twill, oxford and canvas'),
('LINING', 'Lining Fabric', TRUE, 'Taffeta, pocket lining and fusible interlining'),
('BUTTONS', 'Buttons', FALSE, 'Horn, resin, metal and snap buttons'),
('ZIPPERS', 'Zippers', FALSE, 'Nylon coil, metal and invisible zippers'),
('THREADS', 'Sewing Threads', FALSE, 'Spun polyester and core-spun threads'),
('LABELS', 'Labels', FALSE, 'Woven main labels, care labels and hangtags'),
('PACKAGING', 'Packaging Materials', FALSE, 'Poly bags, cartons and silica gel'),
('ACCESSORIES', 'Other Accessories', FALSE, 'Elastic tapes, drawcords and rivets');

INSERT INTO units_of_measure (uom_code, uom_name, uom_type) VALUES
('M', 'Metres', 'LENGTH'),
('YD', 'Yards', 'LENGTH'),
('KG', 'Kilograms', 'WEIGHT'),
('PCS', 'Pieces', 'COUNT'),
('CONES', 'Cones', 'COUNT'),
('ROLLS', 'Rolls', 'COUNT');

INSERT INTO unit_conversions (from_uom, to_uom, factor) VALUES
('M', 'YD', 1.093613),
('YD', 'M', 0.914400),
('KG', 'G', 1000.000000),
('G', 'KG', 0.001000);

INSERT INTO system_settings (setting_key, setting_value, setting_group, description) VALUES
('OVER_DELIVERY_TOLERANCE_PCT', '5.0', 'PROCUREMENT', 'Maximum allowed over-delivery percentage on Purchase Orders'),
('DEFAULT_CURRENCY', 'USD', 'FINANCE', 'Base reporting currency for inventory valuation'),
('MAX_FAILED_LOGINS', '5', 'SECURITY', 'Maximum failed login attempts before temporary lockout'),
('LOCKOUT_MINUTES', '15', 'SECURITY', 'Account lockout duration in minutes'),
('LOW_STOCK_ALERT_ENABLED', 'true', 'INVENTORY', 'Enable automated low-stock alerts when available <= reorder level'),
('REQUIRE_QA_BEFORE_ISSUE', 'true', 'QUALITY', 'Enforce quality inspection acceptance before reserving or issuing stock');
