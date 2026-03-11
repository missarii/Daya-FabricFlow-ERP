package com.dayafabricflow.inventory.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;

@Entity
@Table(name = "stock_count_lines")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class StockCountLine {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "count_line_id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "count_id", nullable = false)
    @JsonIgnore
    private StockCount stockCount;

    @Column(name = "material_id", nullable = false)
    private Long materialId;

    @Column(name = "roll_id")
    private Long rollId;

    @Column(name = "system_qty", nullable = false)
    private BigDecimal systemQty;

    @Column(name = "counted_qty", nullable = false)
    private BigDecimal countedQty;

    @Column(name = "variance_qty", nullable = false)
    private BigDecimal varianceQty;
}
