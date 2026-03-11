-- ============================================================================
-- DAYA FABRICFLOW ERP - Standalone Oracle Procedures
-- ============================================================================

CREATE OR REPLACE PROCEDURE SP_REFRESH_INVENTORY_MVIEW AS
BEGIN
    DBMS_MVIEW.REFRESH('MV_INVENTORY_VALUATION', 'C');
END SP_REFRESH_INVENTORY_MVIEW;
/

CREATE OR REPLACE PROCEDURE SP_EVALUATE_LOW_STOCK_ALERTS AS
BEGIN
    INSERT INTO NOTIFICATIONS (ROLE_CODE, CATEGORY, SEVERITY, TITLE, MESSAGE, ENTITY_TYPE, ENTITY_ID)
    SELECT
        'PROCUREMENT_MANAGER',
        'LOW_STOCK',
        CASE WHEN ib.AVAILABLE_QTY <= m.SAFETY_STOCK THEN 'CRITICAL' ELSE 'WARNING' END,
        'Low Stock Alert: ' || m.MATERIAL_CODE,
        m.MATERIAL_NAME || ' available stock (' || ib.AVAILABLE_QTY || ' ' || m.UNIT_OF_MEASURE ||
        ') is below reorder point (' || m.REORDER_LEVEL || ').',
        'MATERIAL',
        m.MATERIAL_ID
    FROM INVENTORY_BALANCES ib
    JOIN MATERIALS m ON m.MATERIAL_ID = ib.MATERIAL_ID
    WHERE ib.AVAILABLE_QTY <= m.REORDER_LEVEL
      AND m.STATUS = 'ACTIVE'
      AND NOT EXISTS (
          SELECT 1 FROM NOTIFICATIONS n
          WHERE n.ENTITY_TYPE = 'MATERIAL'
            AND n.ENTITY_ID = m.MATERIAL_ID
            AND n.CATEGORY = 'LOW_STOCK'
            AND n.IS_READ = 0
      );
END SP_EVALUATE_LOW_STOCK_ALERTS;
/
