package com.dayafabricflow.production.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "material_returns")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class MaterialReturn {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "return_id")
    private Long id;

    @Column(name = "return_number", nullable = false, unique = true)
    private String returnNumber;

    @Column(name = "issue_id", nullable = false)
    private Long issueId;

    @Column(name = "production_order_id", nullable = false)
    private Long productionOrderId;

    @Column(name = "material_id", nullable = false)
    private Long materialId;

    @Column(name = "roll_id")
    private Long rollId;

    @Column(name = "warehouse_id", nullable = false)
    private Long warehouseId;

    @Column(name = "returned_qty", nullable = false)
    private BigDecimal returnedQty;

    @Column(name = "return_reason")
    private String returnReason;

    @Column(name = "returned_by", nullable = false)
    private Long returnedBy;

    @Column(name = "return_date", nullable = false)
    @Builder.Default
    private Instant returnDate = Instant.now();
}
