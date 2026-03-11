package com.dayafabricflow.material.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "units_of_measure")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class UnitOfMeasure {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "uom_id")
    private Long id;

    @Column(name = "uom_code", nullable = false, unique = true)
    private String code;

    @Column(name = "uom_name", nullable = false)
    private String name;

    @Column(name = "uom_type", nullable = false)
    private String type;

    @Column(name = "status", nullable = false)
    @Builder.Default
    private String status = "ACTIVE";
}
