-- ============================================================================
-- PKG_GOODS_RECEIPT: Goods Receiving & Fabric Roll Creation Package
-- ============================================================================
CREATE OR REPLACE PACKAGE PKG_GOODS_RECEIPT AS
    PROCEDURE CONFIRM_GRN(
        P_GRN_ID  IN NUMBER,
        P_USER_ID IN NUMBER
    );
END PKG_GOODS_RECEIPT;
/

CREATE OR REPLACE PACKAGE BODY PKG_GOODS_RECEIPT AS
    PROCEDURE CONFIRM_GRN(
        P_GRN_ID  IN NUMBER,
        P_USER_ID IN NUMBER
    ) AS
        V_PO_ID      NUMBER;
        V_WH_ID      NUMBER;
        V_GRN_NO     VARCHAR2(50);
        V_PO_STATUS  VARCHAR2(30);
        V_TOLERANCE  NUMBER(5,2);
    BEGIN
        SELECT gr.PO_ID, gr.WAREHOUSE_ID, gr.GRN_NUMBER, po.STATUS, po.OVER_DELIVERY_TOLERANCE_PCT
        INTO V_PO_ID, V_WH_ID, V_GRN_NO, V_PO_STATUS, V_TOLERANCE
        FROM GOODS_RECEIPTS gr
        JOIN PURCHASE_ORDERS po ON po.PO_ID = gr.PO_ID
        WHERE gr.GRN_ID = P_GRN_ID
        FOR UPDATE;

        IF V_PO_STATUS = 'CANCELLED' THEN
            RAISE_APPLICATION_ERROR(-20401, 'Cannot receive goods against a CANCELLED Purchase Order.');
        END IF;

        FOR rec IN (SELECT grl.*, pol.ORDERED_QTY, pol.RECEIVED_QTY AS PO_RECV_QTY, pol.UNIT_PRICE
                    FROM GOODS_RECEIPT_LINES grl
                    JOIN PURCHASE_ORDER_LINES pol ON pol.PO_LINE_ID = grl.PO_LINE_ID
                    WHERE grl.GRN_ID = P_GRN_ID) LOOP
            IF (rec.PO_RECV_QTY + rec.RECEIVED_QTY) > rec.ORDERED_QTY * (1 + V_TOLERANCE / 100) THEN
                RAISE_APPLICATION_ERROR(-20402, 'Over-delivery exceeds configured PO tolerance.');
            END IF;

            UPDATE PURCHASE_ORDER_LINES
            SET RECEIVED_QTY = RECEIVED_QTY + rec.RECEIVED_QTY,
                STATUS = CASE WHEN RECEIVED_QTY + rec.RECEIVED_QTY >= ORDERED_QTY THEN 'CLOSED' ELSE 'PARTIAL' END
            WHERE PO_LINE_ID = rec.PO_LINE_ID;

            -- Receive into quarantined/pending-inspection bucket until QA approves
            PKG_INVENTORY.RECEIVE_STOCK(
                rec.MATERIAL_ID, V_WH_ID, rec.RECEIVED_QTY, rec.UNIT_PRICE,
                'TX-GRN-' || V_GRN_NO || '-L' || rec.GRN_LINE_ID,
                V_GRN_NO, P_USER_ID, 1
            );
        END LOOP;

        UPDATE GOODS_RECEIPTS
        SET STATUS = 'PENDING_INSPECTION',
            CONFIRMED_BY = P_USER_ID,
            CONFIRMED_AT = CURRENT_TIMESTAMP
        WHERE GRN_ID = P_GRN_ID;

        PKG_AUDIT.LOG_EVENT(P_USER_ID, NULL, 'GRN_CONFIRMED', 'GOODS_RECEIPT', TO_CHAR(P_GRN_ID), 'DRAFT', 'PENDING_INSPECTION');
    END CONFIRM_GRN;
END PKG_GOODS_RECEIPT;
/
