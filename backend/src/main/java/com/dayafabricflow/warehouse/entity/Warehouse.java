package com.dayafabricflow.warehouse.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "warehouses")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Warehouse {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "warehouse_id")
    private Long id;

    @Column(name = "warehouse_code", nullable = false, unique = true)
    private String warehouseCode;

    @Column(name = "warehouse_name", nullable = false)
    private String warehouseName;

    @Column(name = "company_name", nullable = false)
    @Builder.Default
    private String companyName = "Daya Apparel Export (Pvt) Ltd";

    @Column(name = "address")
    private String address;

    @Column(name = "city")
    private String city;

    @Column(name = "manager_user_id")
    private Long managerUserId;

    @Column(name = "total_capacity", nullable = false)
    @Builder.Default
    private BigDecimal totalCapacity = new BigDecimal("100000");

    @Column(name = "capacity_uom", nullable = false)
    @Builder.Default
    private String capacityUom = "M";

    @Column(name = "status", nullable = false)
    @Builder.Default
    private String status = "ACTIVE";

    @Column(name = "created_at", nullable = false)
    @Builder.Default
    private Instant createdAt = Instant.now();
}
