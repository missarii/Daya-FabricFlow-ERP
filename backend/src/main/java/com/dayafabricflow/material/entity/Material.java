package com.dayafabricflow.material.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "materials")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Material {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "material_id")
    private Long id;

    @Column(name = "material_code", nullable = false, unique = true)
    private String materialCode;

    @Column(name = "material_name", nullable = false)
    private String materialName;

    @Column(name = "category_id", nullable = false)
    private Long categoryId;

    @Column(name = "description")
    private String description;

    @Column(name = "composition")
    private String composition;

    @Column(name = "construction")
    private String construction;

    @Column(name = "gsm")
    private BigDecimal gsm;

    @Column(name = "fabric_width")
    private BigDecimal fabricWidth;

    @Column(name = "width_unit")
    @Builder.Default
    private String widthUnit = "INCHES";

    @Column(name = "color")
    private String color;

    @Column(name = "pattern")
    private String pattern;

    @Column(name = "unit_of_measure", nullable = false)
    private String unitOfMeasure;

    @Column(name = "standard_price", nullable = false)
    @Builder.Default
    private BigDecimal standardPrice = BigDecimal.ZERO;

    @Column(name = "currency", nullable = false)
    @Builder.Default
    private String currency = "USD";

    @Column(name = "min_stock_qty", nullable = false)
    @Builder.Default
    private BigDecimal minStockQty = BigDecimal.ZERO;

    @Column(name = "reorder_level", nullable = false)
    @Builder.Default
    private BigDecimal reorderLevel = BigDecimal.ZERO;

    @Column(name = "safety_stock", nullable = false)
    @Builder.Default
    private BigDecimal safetyStock = BigDecimal.ZERO;

    @Column(name = "avg_daily_usage", nullable = false)
    @Builder.Default
    private BigDecimal avgDailyUsage = BigDecimal.ZERO;

    @Column(name = "roll_tracked", nullable = false)
    @Builder.Default
    private boolean rollTracked = true;

    @Column(name = "status", nullable = false)
    @Builder.Default
    private String status = "ACTIVE";

    @Column(name = "created_at", nullable = false)
    @Builder.Default
    private Instant createdAt = Instant.now();

    @Column(name = "updated_at", nullable = false)
    @Builder.Default
    private Instant updatedAt = Instant.now();
}
