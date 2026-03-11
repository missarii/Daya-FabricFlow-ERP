package com.dayafabricflow.production.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "material_consumption")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class MaterialConsumption {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "consumption_id")
    private Long id;

    @Column(name = "production_order_id", nullable = false)
    private Long productionOrderId;

    @Column(name = "material_id", nullable = false)
    private Long materialId;

    @Column(name = "roll_id")
    private Long rollId;

    @Column(name = "issued_qty", nullable = false)
    private BigDecimal issuedQty;

    @Column(name = "actual_consumed_qty", nullable = false)
    private BigDecimal actualConsumedQty;

    @Column(name = "returned_qty", nullable = false)
    @Builder.Default
    private BigDecimal returnedQty = BigDecimal.ZERO;

    @Column(name = "wastage_qty", nullable = false)
    @Builder.Default
    private BigDecimal wastageQty = BigDecimal.ZERO;

    @Column(name = "wastage_reason")
    private String wastageReason;

    @Column(name = "recorded_by", nullable = false)
    private Long recordedBy;

    @Column(name = "recorded_at", nullable = false)
    @Builder.Default
    private Instant recordedAt = Instant.now();
}
