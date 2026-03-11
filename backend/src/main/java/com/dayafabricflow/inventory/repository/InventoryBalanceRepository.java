package com.dayafabricflow.inventory.repository;

import com.dayafabricflow.inventory.entity.InventoryBalance;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface InventoryBalanceRepository extends JpaRepository<InventoryBalance, Long> {
    Optional<InventoryBalance> findByMaterialIdAndWarehouseId(Long materialId, Long warehouseId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT b FROM InventoryBalance b WHERE b.materialId = :matId AND b.warehouseId = :whId")
    Optional<InventoryBalance> findForUpdate(@Param("matId") Long materialId, @Param("whId") Long warehouseId);

    List<InventoryBalance> findByMaterialId(Long materialId);
    List<InventoryBalance> findByWarehouseId(Long warehouseId);
}
