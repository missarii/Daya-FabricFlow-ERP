package com.dayafabricflow.inventory.repository;

import com.dayafabricflow.inventory.entity.StockAdjustment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface StockAdjustmentRepository extends JpaRepository<StockAdjustment, Long> {
    List<StockAdjustment> findAllByOrderByCreatedAtDesc();
}
