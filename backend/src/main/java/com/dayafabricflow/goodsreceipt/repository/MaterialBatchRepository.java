package com.dayafabricflow.goodsreceipt.repository;

import com.dayafabricflow.goodsreceipt.entity.MaterialBatch;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface MaterialBatchRepository extends JpaRepository<MaterialBatch, Long> {
    Optional<MaterialBatch> findByBatchNumber(String batchNumber);
}
