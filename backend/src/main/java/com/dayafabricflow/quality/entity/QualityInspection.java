package com.dayafabricflow.quality.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "quality_inspections")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class QualityInspection {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "inspection_id")
    private Long id;

    @Column(name = "inspection_number", nullable = false, unique = true)
    private String inspectionNumber;

    @Column(name = "grn_id", nullable = false)
    private Long grnId;

    @Column(name = "grn_line_id")
    private Long grnLineId;

    @Column(name = "roll_id")
    private Long rollId;

    @Column(name = "material_id", nullable = false)
    private Long materialId;

    @Column(name = "inspector_id")
    private Long inspectorId;

    @Column(name = "inspection_date")
    @Builder.Default
    private Instant inspectionDate = Instant.now();

    @Column(name = "measured_width")
    private BigDecimal measuredWidth;

    @Column(name = "measured_gsm")
    private BigDecimal measuredGsm;

    @Column(name = "measured_length")
    private BigDecimal measuredLength;

    @Column(name = "shade_consistency")
    @Builder.Default
    private String shadeConsistency = "PASS";

    @Column(name = "holes_count", nullable = false)
    @Builder.Default
    private int holesCount = 0;

    @Column(name = "stains_count", nullable = false)
    @Builder.Default
    private int stainsCount = 0;

    @Column(name = "weaving_defects", nullable = false)
    @Builder.Default
    private int weavingDefects = 0;

    @Column(name = "total_defect_pts", nullable = false)
    @Builder.Default
    private int totalDefectPts = 0;

    @Column(name = "result", nullable = false)
    @Builder.Default
    private String result = "PENDING";

    @Column(name = "status", nullable = false)
    @Builder.Default
    private String status = "OPEN";

    @Column(name = "remarks")
    private String remarks;

    @Column(name = "image_path")
    private String imagePath;

    @Column(name = "completed_at")
    private Instant completedAt;

    @Column(name = "created_at", nullable = false)
    @Builder.Default
    private Instant createdAt = Instant.now();

    @OneToMany(mappedBy = "inspection", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @Builder.Default
    private List<QualityDefect> defects = new ArrayList<>();
}
