package com.dayafabricflow.goodsreceipt.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;

@Entity
@Table(name = "goods_receipt_lines")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class GoodsReceiptLine {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "grn_line_id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "grn_id", nullable = false)
    @JsonIgnore
    private GoodsReceipt goodsReceipt;

    @Column(name = "po_line_id", nullable = false)
    private Long poLineId;

    @Column(name = "material_id", nullable = false)
    private Long materialId;

    @Column(name = "batch_id")
    private Long batchId;

    @Column(name = "received_qty", nullable = false)
    private BigDecimal receivedQty;

    @Column(name = "accepted_qty", nullable = false)
    @Builder.Default
    private BigDecimal acceptedQty = BigDecimal.ZERO;

    @Column(name = "rejected_qty", nullable = false)
    @Builder.Default
    private BigDecimal rejectedQty = BigDecimal.ZERO;

    @Column(name = "damaged_qty", nullable = false)
    @Builder.Default
    private BigDecimal damagedQty = BigDecimal.ZERO;

    @Column(name = "uom", nullable = false)
    private String uom;

    @Column(name = "shade_code")
    private String shadeCode;

    @Column(name = "roll_count", nullable = false)
    @Builder.Default
    private int rollCount = 0;
}
