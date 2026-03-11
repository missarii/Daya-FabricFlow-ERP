package com.dayafabricflow.production.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "production_orders")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ProductionOrder {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "production_order_id")
    private Long id;

    @Column(name = "order_number", nullable = false, unique = true)
    private String orderNumber;

    @Column(name = "style_code", nullable = false)
    private String styleCode;

    @Column(name = "product_name", nullable = false)
    private String productName;

    @Column(name = "customer_name")
    private String customerName;

    @Column(name = "target_qty", nullable = false)
    private int targetQty;

    @Column(name = "priority", nullable = false)
    @Builder.Default
    private String priority = "NORMAL";

    @Column(name = "start_date", nullable = false)
    @Builder.Default
    private LocalDate startDate = LocalDate.now();

    @Column(name = "due_date", nullable = false)
    private LocalDate dueDate;

    @Column(name = "status", nullable = false)
    @Builder.Default
    private String status = "PLANNED";

    @Column(name = "created_by", nullable = false)
    private Long createdBy;

    @Column(name = "created_at", nullable = false)
    @Builder.Default
    private Instant createdAt = Instant.now();

    @OneToMany(mappedBy = "productionOrder", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @Builder.Default
    private List<MaterialRequirement> requirements = new ArrayList<>();
}
