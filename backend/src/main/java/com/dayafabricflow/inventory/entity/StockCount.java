package com.dayafabricflow.inventory.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "stock_counts")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class StockCount {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "count_id")
    private Long id;

    @Column(name = "count_number", nullable = false, unique = true)
    private String countNumber;

    @Column(name = "warehouse_id", nullable = false)
    private Long warehouseId;

    @Column(name = "count_date", nullable = false)
    @Builder.Default
    private LocalDate countDate = LocalDate.now();

    @Column(name = "status", nullable = false)
    @Builder.Default
    private String status = "IN_PROGRESS";

    @Column(name = "conducted_by", nullable = false)
    private Long conductedBy;

    @Column(name = "approved_by")
    private Long approvedBy;

    @Column(name = "notes")
    private String notes;

    @Column(name = "created_at", nullable = false)
    @Builder.Default
    private Instant createdAt = Instant.now();

    @OneToMany(mappedBy = "stockCount", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @Builder.Default
    private List<StockCountLine> lines = new ArrayList<>();
}
