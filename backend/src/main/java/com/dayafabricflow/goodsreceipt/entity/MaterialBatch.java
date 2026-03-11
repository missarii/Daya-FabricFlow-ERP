package com.dayafabricflow.goodsreceipt.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;

@Entity
@Table(name = "material_batches")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class MaterialBatch {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "batch_id")
    private Long id;

    @Column(name = "batch_number", nullable = false, unique = true)
    private String batchNumber;

    @Column(name = "material_id", nullable = false)
    private Long materialId;

    @Column(name = "supplier_id", nullable = false)
    private Long supplierId;

    @Column(name = "supplier_lot_no")
    private String supplierLotNo;

    @Column(name = "shade_code")
    private String shadeCode;

    @Column(name = "manufacture_date")
    private LocalDate manufactureDate;

    @Column(name = "received_date", nullable = false)
    @Builder.Default
    private LocalDate receivedDate = LocalDate.now();

    @Column(name = "status", nullable = false)
    @Builder.Default
    private String status = "ACTIVE";
}
