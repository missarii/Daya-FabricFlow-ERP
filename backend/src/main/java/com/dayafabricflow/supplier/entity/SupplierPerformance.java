package com.dayafabricflow.supplier.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "supplier_performance")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class SupplierPerformance {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "performance_id")
    private Long id;

    @Column(name = "supplier_id", nullable = false, unique = true)
    private Long supplierId;

    @Column(name = "total_orders", nullable = false)
    @Builder.Default
    private int totalOrders = 0;

    @Column(name = "on_time_deliveries", nullable = false)
    @Builder.Default
    private int onTimeDeliveries = 0;

    @Column(name = "on_time_delivery_pct", nullable = false)
    @Builder.Default
    private BigDecimal onTimeDeliveryPct = new BigDecimal("100.00");

    @Column(name = "avg_delivery_delay", nullable = false)
    @Builder.Default
    private BigDecimal avgDeliveryDelay = BigDecimal.ZERO;

    @Column(name = "total_received_qty", nullable = false)
    @Builder.Default
    private BigDecimal totalReceivedQty = BigDecimal.ZERO;

    @Column(name = "defective_qty", nullable = false)
    @Builder.Default
    private BigDecimal defectiveQty = BigDecimal.ZERO;

    @Column(name = "defect_pct", nullable = false)
    @Builder.Default
    private BigDecimal defectPct = BigDecimal.ZERO;

    @Column(name = "rejection_rate", nullable = false)
    @Builder.Default
    private BigDecimal rejectionRate = BigDecimal.ZERO;

    @Column(name = "total_purchase_volume", nullable = false)
    @Builder.Default
    private BigDecimal totalPurchaseVolume = BigDecimal.ZERO;

    @Column(name = "avg_purchase_price", nullable = false)
    @Builder.Default
    private BigDecimal avgPurchasePrice = BigDecimal.ZERO;

    @Column(name = "last_evaluated_at", nullable = false)
    @Builder.Default
    private Instant lastEvaluatedAt = Instant.now();
}
