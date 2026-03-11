package com.dayafabricflow.production.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;

@Entity
@Table(name = "material_requirements")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class MaterialRequirement {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "requirement_id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "production_order_id", nullable = false)
    @JsonIgnore
    private ProductionOrder productionOrder;

    @Column(name = "material_id", nullable = false)
    private Long materialId;

    @Column(name = "required_qty", nullable = false)
    private BigDecimal requiredQty;

    @Column(name = "reserved_qty", nullable = false)
    @Builder.Default
    private BigDecimal reservedQty = BigDecimal.ZERO;

    @Column(name = "issued_qty", nullable = false)
    @Builder.Default
    private BigDecimal issuedQty = BigDecimal.ZERO;

    @Column(name = "consumed_qty", nullable = false)
    @Builder.Default
    private BigDecimal consumedQty = BigDecimal.ZERO;

    @Column(name = "returned_qty", nullable = false)
    @Builder.Default
    private BigDecimal returnedQty = BigDecimal.ZERO;

    @Column(name = "wastage_qty", nullable = false)
    @Builder.Default
    private BigDecimal wastageQty = BigDecimal.ZERO;

    @Column(name = "preferred_shade")
    private String preferredShade;

    @Column(name = "uom", nullable = false)
    private String uom;
}
