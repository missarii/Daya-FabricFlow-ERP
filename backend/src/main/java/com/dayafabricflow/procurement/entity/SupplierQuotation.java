package com.dayafabricflow.procurement.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

@Entity
@Table(name = "supplier_quotations")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class SupplierQuotation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "quotation_id")
    private Long id;

    @Column(name = "quotation_no", nullable = false, unique = true)
    private String quotationNo;

    @Column(name = "supplier_id", nullable = false)
    private Long supplierId;

    @Column(name = "material_id", nullable = false)
    private Long materialId;

    @Column(name = "quoted_price", nullable = false)
    private BigDecimal quotedPrice;

    @Column(name = "currency", nullable = false)
    @Builder.Default
    private String currency = "USD";

    @Column(name = "lead_time_days", nullable = false)
    private int leadTimeDays;

    @Column(name = "valid_until", nullable = false)
    private LocalDate validUntil;

    @Column(name = "status", nullable = false)
    @Builder.Default
    private String status = "ACTIVE";

    @Column(name = "created_at", nullable = false)
    @Builder.Default
    private Instant createdAt = Instant.now();
}
