package com.dayafabricflow.quality.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;

@Entity
@Table(name = "quality_defects")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class QualityDefect {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "defect_id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "inspection_id", nullable = false)
    @JsonIgnore
    private QualityInspection inspection;

    @Column(name = "defect_type", nullable = false)
    private String defectType;

    @Column(name = "location_m")
    private BigDecimal locationM;

    @Column(name = "severity", nullable = false)
    private String severity;

    @Column(name = "defect_count", nullable = false)
    @Builder.Default
    private int defectCount = 1;

    @Column(name = "notes")
    private String notes;
}
