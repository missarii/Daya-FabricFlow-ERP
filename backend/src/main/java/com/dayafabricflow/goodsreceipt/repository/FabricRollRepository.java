package com.dayafabricflow.goodsreceipt.repository;

import com.dayafabricflow.goodsreceipt.entity.FabricRoll;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface FabricRollRepository extends JpaRepository<FabricRoll, Long> {
    Optional<FabricRoll> findByBarcodeValueIgnoreCase(String barcodeValue);
    Optional<FabricRoll> findByRollCodeIgnoreCase(String rollCode);
    List<FabricRoll> findByMaterialIdAndWarehouseId(Long materialId, Long warehouseId);
    List<FabricRoll> findByGrnLineId(Long grnLineId);

    @Query("SELECT r FROM FabricRoll r WHERE r.materialId = :matId AND r.warehouseId = :whId " +
           "AND r.qualityStatus IN ('ACCEPTED','CONDITIONAL_ACCEPTANCE') " +
           "AND r.stockStatus IN ('AVAILABLE','PARTIALLY_RESERVED') " +
           "AND (r.currentLength - r.reservedLength) > 0 ORDER BY r.createdAt ASC")
    List<FabricRoll> findAllocatableRolls(@Param("matId") Long materialId, @Param("whId") Long warehouseId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT r FROM FabricRoll r WHERE r.materialId = :matId AND r.warehouseId = :whId " +
           "AND r.qualityStatus IN ('ACCEPTED','CONDITIONAL_ACCEPTANCE') " +
           "AND r.stockStatus IN ('AVAILABLE','PARTIALLY_RESERVED') " +
           "AND (r.currentLength - r.reservedLength) > 0 ORDER BY r.createdAt ASC")
    List<FabricRoll> findAllocatableRollsForUpdate(@Param("matId") Long materialId, @Param("whId") Long warehouseId);
}
