package com.dayafabricflow.inventory.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "inventory_balances")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class InventoryBalance {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "balance_id")
    private Long id;

    @Column(name = "material_id", nullable = false)
    private Long materialId;

    @Column(name = "warehouse_id", nullable = false)
    private Long warehouseId;

    @Column(name = "physical_qty", nullable = false)
    @Builder.Default
    private BigDecimal physicalQty = BigDecimal.ZERO;

    @Column(name = "available_qty", nullable = false)
    @Builder.Default
    private BigDecimal availableQty = BigDecimal.ZERO;

    @Column(name = "reserved_qty", nullable = false)
    @Builder.Default
    private BigDecimal reservedQty = BigDecimal.ZERO;

    @Column(name = "quarantined_qty", nullable = false)
    @Builder.Default
    private BigDecimal quarantinedQty = BigDecimal.ZERO;

    @Column(name = "damaged_qty", nullable = false)
    @Builder.Default
    private BigDecimal damagedQty = BigDecimal.ZERO;

    @Column(name = "issued_qty", nullable = false)
    @Builder.Default
    private BigDecimal issuedQty = BigDecimal.ZERO;

    @Column(name = "in_transit_qty", nullable = false)
    @Builder.Default
    private BigDecimal inTransitQty = BigDecimal.ZERO;

    @Column(name = "avg_unit_cost", nullable = false)
    @Builder.Default
    private BigDecimal avgUnitCost = BigDecimal.ZERO;

    @Column(name = "last_movement_at")
    private Instant lastMovementAt;

    @Column(name = "updated_at", nullable = false)
    @Builder.Default
    private Instant updatedAt = Instant.now();

    public void recomputeAvailable() {
        this.availableQty = this.physicalQty
                .subtract(this.reservedQty)
                .subtract(this.quarantinedQty)
                .subtract(this.damagedQty);
    }
}
