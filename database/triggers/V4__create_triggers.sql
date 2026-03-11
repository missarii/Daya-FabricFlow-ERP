-- ============================================================================
-- DAYA FABRICFLOW ERP - Database Triggers (Immutability & Integrity)
-- ============================================================================

-- 1. Prevent modification or deletion of historical inventory ledger entries
CREATE OR REPLACE TRIGGER TRG_INV_TX_IMMUTABLE
BEFORE UPDATE OR DELETE ON INVENTORY_TRANSACTIONS
FOR EACH ROW
BEGIN
    RAISE_APPLICATION_ERROR(-20001, 'INVENTORY_TRANSACTIONS ledger is immutable. Post an adjustment transaction instead.');
END;
/

-- 2. Prevent modification or deletion of audit logs
CREATE OR REPLACE TRIGGER TRG_AUDIT_IMMUTABLE
BEFORE UPDATE OR DELETE ON AUDIT_LOGS
FOR EACH ROW
BEGIN
    RAISE_APPLICATION_ERROR(-20002, 'AUDIT_LOGS records cannot be modified or deleted.');
END;
/

-- 3. Enforce core inventory equation invariant before balance update
CREATE OR REPLACE TRIGGER TRG_INV_BAL_INVARIANT
BEFORE INSERT OR UPDATE ON INVENTORY_BALANCES
FOR EACH ROW
BEGIN
    IF :NEW.PHYSICAL_QTY < 0 OR :NEW.AVAILABLE_QTY < 0 OR :NEW.RESERVED_QTY < 0 THEN
        RAISE_APPLICATION_ERROR(-20003, 'Negative inventory balances are prohibited.');
    END IF;
    :NEW.AVAILABLE_QTY := :NEW.PHYSICAL_QTY - :NEW.RESERVED_QTY - :NEW.QUARANTINED_QTY - :NEW.DAMAGED_QTY;
    IF :NEW.AVAILABLE_QTY < 0 THEN
        RAISE_APPLICATION_ERROR(-20004, 'Available stock cannot become negative.');
    END IF;
    :NEW.UPDATED_AT := CURRENT_TIMESTAMP;
END;
/
