package com.dayafabricflow.material.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "material_categories")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class MaterialCategory {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "category_id")
    private Long id;

    @Column(name = "category_code", nullable = false, unique = true)
    private String code;

    @Column(name = "category_name", nullable = false)
    private String name;

    @Column(name = "is_fabric", nullable = false)
    private boolean fabric;

    @Column(name = "description")
    private String description;

    @Column(name = "status", nullable = false)
    @Builder.Default
    private String status = "ACTIVE";
}
