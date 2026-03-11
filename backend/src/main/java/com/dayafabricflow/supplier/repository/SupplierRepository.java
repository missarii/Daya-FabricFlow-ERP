package com.dayafabricflow.supplier.repository;

import com.dayafabricflow.supplier.entity.Supplier;
import com.dayafabricflow.supplier.entity.SupplierContact;
import com.dayafabricflow.supplier.entity.SupplierPerformance;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SupplierRepository extends JpaRepository<Supplier, Long> {
    Optional<Supplier> findBySupplierCode(String supplierCode);
    List<Supplier> findByCompanyNameContainingIgnoreCaseOrSupplierCodeContainingIgnoreCase(String name, String code);
}
