package com.dayafabricflow.production.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;

@Entity
@Table(name = "material_issue_lines")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class MaterialIssueLine {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "issue_line_id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "issue_id", nullable = false)
    @JsonIgnore
    private MaterialIssue materialIssue;

    @Column(name = "reservation_id")
    private Long reservationId;

    @Column(name = "material_id", nullable = false)
    private Long materialId;

    @Column(name = "roll_id")
    private Long rollId;

    @Column(name = "issued_qty", nullable = false)
    private BigDecimal issuedQty;

    @Column(name = "uom", nullable = false)
    private String uom;
}
