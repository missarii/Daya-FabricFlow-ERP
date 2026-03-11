package com.dayafabricflow.inventory.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;

@Entity
@Table(name = "stock_transfer_lines")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class StockTransferLine {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "transfer_line_id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "transfer_id", nullable = false)
    @JsonIgnore
    private StockTransfer transfer;

    @Column(name = "material_id", nullable = false)
    private Long materialId;

    @Column(name = "roll_id")
    private Long rollId;

    @Column(name = "requested_qty", nullable = false)
    private BigDecimal requestedQty;

    @Column(name = "dispatched_qty", nullable = false)
    @Builder.Default
    private BigDecimal dispatchedQty = BigDecimal.ZERO;

    @Column(name = "received_qty", nullable = false)
    @Builder.Default
    private BigDecimal receivedQty = BigDecimal.ZERO;

    @Column(name = "discrepancy_qty", nullable = false)
    @Builder.Default
    private BigDecimal discrepancyQty = BigDecimal.ZERO;

    @Column(name = "uom", nullable = false)
    private String uom;
}
