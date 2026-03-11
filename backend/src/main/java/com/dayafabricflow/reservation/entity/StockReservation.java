package com.dayafabricflow.reservation.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "stock_reservations")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class StockReservation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "reservation_id")
    private Long id;

    @Column(name = "reservation_no", nullable = false, unique = true)
    private String reservationNo;

    @Column(name = "production_order_id", nullable = false)
    private Long productionOrderId;

    @Column(name = "material_id", nullable = false)
    private Long materialId;

    @Column(name = "warehouse_id", nullable = false)
    private Long warehouseId;

    @Column(name = "roll_id")
    private Long rollId;

    @Column(name = "shade_code")
    private String shadeCode;

    @Column(name = "reserved_qty", nullable = false)
    private BigDecimal reservedQty;

    @Column(name = "issued_qty", nullable = false)
    @Builder.Default
    private BigDecimal issuedQty = BigDecimal.ZERO;

    @Column(name = "priority", nullable = false)
    @Builder.Default
    private String priority = "NORMAL";

    @Column(name = "status", nullable = false)
    @Builder.Default
    private String status = "ACTIVE";

    @Column(name = "reserved_by", nullable = false)
    private Long reservedBy;

    @Column(name = "reserved_at", nullable = false)
    @Builder.Default
    private Instant reservedAt = Instant.now();

    @Column(name = "released_at")
    private Instant releasedAt;
}
