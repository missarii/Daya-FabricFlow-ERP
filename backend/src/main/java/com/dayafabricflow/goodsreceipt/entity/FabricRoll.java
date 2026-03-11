package com.dayafabricflow.goodsreceipt.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "fabric_rolls")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class FabricRoll {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "roll_id")
    private Long id;

    @Column(name = "roll_code", nullable = false, unique = true)
    private String rollCode;

    @Column(name = "barcode_value", nullable = false, unique = true)
    private String barcodeValue;

    @Column(name = "material_id", nullable = false)
    private Long materialId;

    @Column(name = "batch_id")
    private Long batchId;

    @Column(name = "grn_line_id")
    private Long grnLineId;

    @Column(name = "supplier_id")
    private Long supplierId;

    @Column(name = "warehouse_id", nullable = false)
    private Long warehouseId;

    @Column(name = "warehouse_location_id")
    private Long warehouseLocationId;

    @Column(name = "shade_code")
    private String shadeCode;

    @Column(name = "dye_lot")
    private String dyeLot;

    @Column(name = "original_length", nullable = false)
    private BigDecimal originalLength;

    @Column(name = "current_length", nullable = false)
    private BigDecimal currentLength;

    @Column(name = "reserved_length", nullable = false)
    @Builder.Default
    private BigDecimal reservedLength = BigDecimal.ZERO;

    @Column(name = "width_inches")
    private BigDecimal widthInches;

    @Column(name = "weight_kg")
    private BigDecimal weightKg;

    @Column(name = "gsm_measured")
    private BigDecimal gsmMeasured;

    @Column(name = "uom", nullable = false)
    private String uom;

    @Column(name = "unit_cost", nullable = false)
    @Builder.Default
    private BigDecimal unitCost = BigDecimal.ZERO;

    @Column(name = "quality_status", nullable = false)
    @Builder.Default
    private String qualityStatus = "PENDING_INSPECTION";

    @Column(name = "stock_status", nullable = false)
    @Builder.Default
    private String stockStatus = "PENDING_INSPECTION";

    @Column(name = "created_at", nullable = false)
    @Builder.Default
    private Instant createdAt = Instant.now();

    @Column(name = "updated_at", nullable = false)
    @Builder.Default
    private Instant updatedAt = Instant.now();

    public BigDecimal getFreeLength() {
        return currentLength.subtract(reservedLength);
    }
}
