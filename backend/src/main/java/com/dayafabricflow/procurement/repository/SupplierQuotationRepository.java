package com.dayafabricflow.procurement.repository;

import com.dayafabricflow.procurement.entity.SupplierQuotation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SupplierQuotationRepository extends JpaRepository<SupplierQuotation, Long> {
    List<SupplierQuotation> findAllByOrderByCreatedAtDesc();
}
