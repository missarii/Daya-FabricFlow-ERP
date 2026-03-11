package com.dayafabricflow.inventory.repository;

import com.dayafabricflow.inventory.entity.InventoryTransaction;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface InventoryTransactionRepository extends JpaRepository<InventoryTransaction, Long> {
    boolean existsByReferenceNo(String referenceNo);
    List<InventoryTransaction> findTop200ByOrderByCreatedAtDesc();
    List<InventoryTransaction> findByRollIdOrderByCreatedAtDesc(Long rollId);
    List<InventoryTransaction> findByMaterialIdOrderByCreatedAtDesc(Long materialId);
}
