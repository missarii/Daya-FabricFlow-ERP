package com.dayafabricflow.production.repository;

import com.dayafabricflow.production.entity.ProductionOrder;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProductionOrderRepository extends JpaRepository<ProductionOrder, Long> {
    List<ProductionOrder> findAllByOrderByCreatedAtDesc();
}
