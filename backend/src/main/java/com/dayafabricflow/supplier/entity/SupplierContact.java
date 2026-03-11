package com.dayafabricflow.supplier.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "supplier_contacts")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class SupplierContact {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "contact_id")
    private Long id;

    @Column(name = "supplier_id", nullable = false)
    private Long supplierId;

    @Column(name = "contact_name", nullable = false)
    private String contactName;

    @Column(name = "designation")
    private String designation;

    @Column(name = "email")
    private String email;

    @Column(name = "phone")
    private String phone;

    @Column(name = "is_primary", nullable = false)
    @Builder.Default
    private boolean primary = false;
}
