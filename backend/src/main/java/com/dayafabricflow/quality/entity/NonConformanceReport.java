package com.dayafabricflow.quality.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "non_conformance_reports")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class NonConformanceReport {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ncr_id")
    private Long id;

    @Column(name = "ncr_number", nullable = false, unique = true)
    private String ncrNumber;

    @Column(name = "inspection_id", nullable = false)
    private Long inspectionId;

    @Column(name = "supplier_id", nullable = false)
    private Long supplierId;

    @Column(name = "material_id", nullable = false)
    private Long materialId;

    @Column(name = "roll_id")
    private Long rollId;

    @Column(name = "defect_summary", nullable = false)
    private String defectSummary;

    @Column(name = "rejected_qty", nullable = false)
    private BigDecimal rejectedQty;

    @Column(name = "severity", nullable = false)
    @Builder.Default
    private String severity = "MAJOR";

    @Column(name = "disposition", nullable = false)
    @Builder.Default
    private String disposition = "QUARANTINE";

    @Column(name = "root_cause")
    private String rootCause;

    @Column(name = "status", nullable = false)
    @Builder.Default
    private String status = "OPEN";

    @Column(name = "reported_by", nullable = false)
    private Long reportedBy;

    @Column(name = "investigated_by")
    private Long investigatedBy;

    @Column(name = "closed_by")
    private Long closedBy;

    @Column(name = "closed_at")
    private Instant closedAt;

    @Column(name = "created_at", nullable = false)
    @Builder.Default
    private Instant createdAt = Instant.now();

    @OneToMany(mappedBy = "ncr", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @Builder.Default
    private List<CorrectiveAction> correctiveActions = new ArrayList<>();
}
