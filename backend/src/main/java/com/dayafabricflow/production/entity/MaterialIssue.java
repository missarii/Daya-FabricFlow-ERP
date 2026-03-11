package com.dayafabricflow.production.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "material_issues")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class MaterialIssue {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "issue_id")
    private Long id;

    @Column(name = "issue_number", nullable = false, unique = true)
    private String issueNumber;

    @Column(name = "production_order_id", nullable = false)
    private Long productionOrderId;

    @Column(name = "warehouse_id", nullable = false)
    private Long warehouseId;

    @Column(name = "issued_by", nullable = false)
    private Long issuedBy;

    @Column(name = "received_by_prod")
    private String receivedByProd;

    @Column(name = "issue_date", nullable = false)
    @Builder.Default
    private Instant issueDate = Instant.now();

    @Column(name = "status", nullable = false)
    @Builder.Default
    private String status = "ISSUED";

    @Column(name = "notes")
    private String notes;

    @OneToMany(mappedBy = "materialIssue", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @Builder.Default
    private List<MaterialIssueLine> lines = new ArrayList<>();
}
