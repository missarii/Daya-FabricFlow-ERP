package com.dayafabricflow.material.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;

@Entity
@Table(name = "unit_conversions")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class UnitConversion {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "conversion_id")
    private Long id;

    @Column(name = "from_uom", nullable = false)
    private String fromUom;

    @Column(name = "to_uom", nullable = false)
    private String toUom;

    @Column(name = "factor", nullable = false)
    private BigDecimal factor;
}
