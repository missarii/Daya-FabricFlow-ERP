package com.dayafabricflow.warehouse.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;

@Entity
@Table(name = "warehouse_locations")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class WarehouseLocation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "location_id")
    private Long id;

    @Column(name = "warehouse_id", nullable = false)
    private Long warehouseId;

    @Column(name = "location_code", nullable = false, unique = true)
    private String locationCode;

    @Column(name = "zone_code", nullable = false)
    private String zoneCode;

    @Column(name = "aisle_code", nullable = false)
    private String aisleCode;

    @Column(name = "rack_code", nullable = false)
    private String rackCode;

    @Column(name = "shelf_code", nullable = false)
    private String shelfCode;

    @Column(name = "bin_code", nullable = false)
    private String binCode;

    @Column(name = "max_capacity", nullable = false)
    @Builder.Default
    private BigDecimal maxCapacity = new BigDecimal("5000");

    @Column(name = "occupied_qty", nullable = false)
    @Builder.Default
    private BigDecimal occupiedQty = BigDecimal.ZERO;

    @Column(name = "location_type", nullable = false)
    @Builder.Default
    private String locationType = "STANDARD";

    @Column(name = "status", nullable = false)
    @Builder.Default
    private String status = "ACTIVE";
}
