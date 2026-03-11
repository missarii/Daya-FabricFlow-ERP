package com.dayafabricflow.supplier.repository;

import com.dayafabricflow.supplier.entity.SupplierPerformance;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface SupplierPerformanceRepository extends JpaRepository<SupplierPerformance, Long> {
    Optional<SupplierPerformance> findBySupplierId(Long supplierId);
}
