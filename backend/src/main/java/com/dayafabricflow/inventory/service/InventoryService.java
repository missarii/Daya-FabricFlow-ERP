package com.dayafabricflow.inventory.service;

import com.dayafabricflow.audit.service.AuditService;
import com.dayafabricflow.auth.security.SecurityUtils;
import com.dayafabricflow.common.exception.BusinessException;
import com.dayafabricflow.common.exception.ResourceNotFoundException;
import com.dayafabricflow.inventory.entity.*;
import com.dayafabricflow.inventory.repository.*;
import com.dayafabricflow.material.entity.Material;
import com.dayafabricflow.material.repository.MaterialRepository;
import com.dayafabricflow.notification.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class InventoryService {

    private final InventoryBalanceRepository balanceRepository;
    private final InventoryTransactionRepository transactionRepository;
    private final StockAdjustmentRepository adjustmentRepository;
    private final StockTransferRepository transferRepository;
    private final StockCountRepository countRepository;
    private final MaterialRepository materialRepository;
    private final NotificationService notificationService;
    private final AuditService auditService;

    @Transactional
    public InventoryBalance getOrCreateLockedBalance(Long materialId, Long warehouseId) {
        return balanceRepository.findForUpdate(materialId, warehouseId)
                .orElseGet(() -> {
                    InventoryBalance b = InventoryBalance.builder()
                            .materialId(materialId)
                            .warehouseId(warehouseId)
                            .build();
                    balanceRepository.saveAndFlush(b);
                    return balanceRepository.findForUpdate(materialId, warehouseId).orElse(b);
                });
    }

    @Transactional
    public InventoryTransaction postReceipt(Long materialId, Long warehouseId, Long rollId, Long batchId,
                                            BigDecimal qty, BigDecimal unitCost, String refNo,
                                            String sourceDocType, Long sourceDocId, String sourceDocNo,
                                            boolean quarantined, String remarks) {
        if (qty.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException("Receipt quantity must be positive");
        }
        guardUniqueRef(refNo);

        InventoryBalance bal = getOrCreateLockedBalance(materialId, warehouseId);
        BigDecimal oldPhys = bal.getPhysicalQty();
        BigDecimal newPhys = oldPhys.add(qty);

        BigDecimal effectiveCost = unitCost != null && unitCost.compareTo(BigDecimal.ZERO) > 0
                ? unitCost : bal.getAvgUnitCost();
        if (newPhys.compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal totalVal = oldPhys.multiply(bal.getAvgUnitCost()).add(qty.multiply(effectiveCost));
            bal.setAvgUnitCost(totalVal.divide(newPhys, 4, RoundingMode.HALF_UP));
        }

        bal.setPhysicalQty(newPhys);
        if (quarantined) {
            bal.setQuarantinedQty(bal.getQuarantinedQty().add(qty));
        }
        bal.recomputeAvailable();
        bal.setLastMovementAt(Instant.now());
        balanceRepository.save(bal);

        return recordTx(refNo, "PURCHASE_RECEIPT", materialId, warehouseId, null, rollId, batchId,
                qty, effectiveCost, newPhys, sourceDocType, sourceDocId, sourceDocNo, remarks);
    }

    @Transactional
    public void releaseFromQuarantine(Long materialId, Long warehouseId, Long rollId, BigDecimal qty,
                                      String refNo, String sourceDocNo) {
        guardUniqueRef(refNo);
        InventoryBalance bal = getOrCreateLockedBalance(materialId, warehouseId);
        if (bal.getQuarantinedQty().compareTo(qty) < 0) {
            throw new BusinessException("Insufficient quarantined stock to release");
        }
        bal.setQuarantinedQty(bal.getQuarantinedQty().subtract(qty));
        bal.recomputeAvailable();
        bal.setLastMovementAt(Instant.now());
        balanceRepository.save(bal);

        recordTx(refNo, "QUALITY_RELEASE", materialId, warehouseId, null, rollId, null,
                qty, bal.getAvgUnitCost(), bal.getPhysicalQty(), "QUALITY_INSPECTION", null, sourceDocNo, "Released from QA");
    }

    @Transactional
    public void reserveStock(Long materialId, Long warehouseId, BigDecimal qty) {
        InventoryBalance bal = getOrCreateLockedBalance(materialId, warehouseId);
        if (bal.getAvailableQty().compareTo(qty) < 0) {
            throw new BusinessException("Insufficient available stock. Available: " + bal.getAvailableQty() + ", requested: " + qty);
        }
        bal.setReservedQty(bal.getReservedQty().add(qty));
        bal.recomputeAvailable();
        balanceRepository.save(bal);
    }

    @Transactional
    public void unreserveStock(Long materialId, Long warehouseId, BigDecimal qty) {
        InventoryBalance bal = getOrCreateLockedBalance(materialId, warehouseId);
        bal.setReservedQty(bal.getReservedQty().subtract(qty).max(BigDecimal.ZERO));
        bal.recomputeAvailable();
        balanceRepository.save(bal);
    }

    @Transactional
    public InventoryTransaction issueStock(Long materialId, Long warehouseId, Long rollId, BigDecimal qty,
                                           boolean fromReserved, String refNo, String sourceDocNo) {
        if (qty.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException("Issue quantity must be positive");
        }
        guardUniqueRef(refNo);
        InventoryBalance bal = getOrCreateLockedBalance(materialId, warehouseId);

        if (fromReserved) {
            if (bal.getReservedQty().compareTo(qty) < 0) {
                throw new BusinessException("Insufficient reserved stock to issue");
            }
            bal.setReservedQty(bal.getReservedQty().subtract(qty));
        } else if (bal.getAvailableQty().compareTo(qty) < 0) {
            throw new BusinessException("Insufficient available stock to issue");
        }

        if (bal.getPhysicalQty().compareTo(qty) < 0) {
            throw new BusinessException("Physical stock cannot become negative");
        }

        bal.setPhysicalQty(bal.getPhysicalQty().subtract(qty));
        bal.setIssuedQty(bal.getIssuedQty().add(qty));
        bal.recomputeAvailable();
        bal.setLastMovementAt(Instant.now());
        balanceRepository.save(bal);

        checkLowStockAlert(materialId, bal);

        return recordTx(refNo, "PRODUCTION_ISSUE", materialId, warehouseId, null, rollId, null,
                qty.negate(), bal.getAvgUnitCost(), bal.getPhysicalQty(), "MATERIAL_ISSUE", null, sourceDocNo, "Issued to production");
    }

    @Transactional
    public InventoryTransaction returnFromProduction(Long materialId, Long warehouseId, Long rollId, BigDecimal qty,
                                                     String refNo, String sourceDocNo) {
        guardUniqueRef(refNo);
        InventoryBalance bal = getOrCreateLockedBalance(materialId, warehouseId);
        bal.setPhysicalQty(bal.getPhysicalQty().add(qty));
        bal.setIssuedQty(bal.getIssuedQty().subtract(qty).max(BigDecimal.ZERO));
        bal.recomputeAvailable();
        bal.setLastMovementAt(Instant.now());
        balanceRepository.save(bal);

        return recordTx(refNo, "PRODUCTION_RETURN", materialId, warehouseId, null, rollId, null,
                qty, bal.getAvgUnitCost(), bal.getPhysicalQty(), "MATERIAL_RETURN", null, sourceDocNo, "Returned unused fabric");
    }

    @Transactional
    public StockAdjustment requestAdjustment(Long warehouseId, Long materialId, Long rollId,
                                             String type, BigDecimal delta, String reason) {
        String num = "ADJ-" + System.currentTimeMillis() % 1000000;
        StockAdjustment adj = adjustmentRepository.save(StockAdjustment.builder()
                .adjustmentNumber(num)
                .warehouseId(warehouseId)
                .materialId(materialId)
                .rollId(rollId)
                .adjustmentType(type.toUpperCase())
                .quantityDelta(delta)
                .reason(reason)
                .requestedBy(SecurityUtils.currentUserId())
                .build());
        auditService.log(SecurityUtils.currentUserId(), SecurityUtils.currentUsername(),
                "ADJUSTMENT_REQUESTED", "STOCK_ADJUSTMENT", String.valueOf(adj.getId()), null, num + " delta=" + delta);
        return adj;
    }

    @Transactional
    public StockAdjustment approveAdjustment(Long adjustmentId) {
        StockAdjustment adj = adjustmentRepository.findById(adjustmentId)
                .orElseThrow(() -> new ResourceNotFoundException("StockAdjustment", adjustmentId));
        if (!"PENDING_APPROVAL".equals(adj.getStatus())) {
            throw new BusinessException("Adjustment already processed");
        }
        InventoryBalance bal = getOrCreateLockedBalance(adj.getMaterialId(), adj.getWarehouseId());
        if ("DAMAGE".equalsIgnoreCase(adj.getAdjustmentType())) {
            BigDecimal dmg = adj.getQuantityDelta().abs();
            if (bal.getAvailableQty().compareTo(dmg) < 0) {
                throw new BusinessException("Insufficient available stock to mark damaged");
            }
            bal.setDamagedQty(bal.getDamagedQty().add(dmg));
        } else {
            BigDecimal newPhys = bal.getPhysicalQty().add(adj.getQuantityDelta());
            if (newPhys.compareTo(BigDecimal.ZERO) < 0) {
                throw new BusinessException("Adjustment would result in negative physical stock");
            }
            bal.setPhysicalQty(newPhys);
        }
        bal.recomputeAvailable();
        if (bal.getAvailableQty().compareTo(BigDecimal.ZERO) < 0) {
            throw new BusinessException("Adjustment would result in negative available stock");
        }
        bal.setLastMovementAt(Instant.now());
        balanceRepository.save(bal);

        recordTx("TX-" + adj.getAdjustmentNumber(), "STOCK_ADJUSTMENT", adj.getMaterialId(), adj.getWarehouseId(),
                null, adj.getRollId(), null, adj.getQuantityDelta(), bal.getAvgUnitCost(), bal.getPhysicalQty(),
                "STOCK_ADJUSTMENT", adj.getId(), adj.getAdjustmentNumber(), adj.getReason());

        adj.setStatus("APPROVED");
        adj.setApprovedBy(SecurityUtils.currentUserId());
        adj.setApprovedAt(Instant.now());
        return adjustmentRepository.save(adj);
    }

    @Transactional
    public StockTransfer createTransfer(Long fromWh, Long toWh, String notes, List<Map<String, Object>> lines) {
        if (fromWh.equals(toWh)) {
            throw new BusinessException("Source and destination warehouses must be different");
        }
        StockTransfer tr = StockTransfer.builder()
                .transferNumber("TR-" + System.currentTimeMillis() % 1000000)
                .fromWarehouseId(fromWh)
                .toWarehouseId(toWh)
                .requestedBy(SecurityUtils.currentUserId())
                .notes(notes)
                .build();
        for (Map<String, Object> l : lines) {
            tr.getLines().add(StockTransferLine.builder()
                    .transfer(tr)
                    .materialId(Long.valueOf(l.get("materialId").toString()))
                    .rollId(l.get("rollId") != null ? Long.valueOf(l.get("rollId").toString()) : null)
                    .requestedQty(new BigDecimal(l.get("requestedQty").toString()))
                    .uom(l.getOrDefault("uom", "M").toString())
                    .build());
        }
        return transferRepository.save(tr);
    }

    @Transactional
    public StockTransfer approveTransfer(Long id) {
        StockTransfer tr = transferRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("StockTransfer", id));
        tr.setStatus("APPROVED");
        tr.setApprovedBy(SecurityUtils.currentUserId());
        tr.setApprovedAt(Instant.now());
        return transferRepository.save(tr);
    }

    @Transactional
    public StockTransfer dispatchTransfer(Long id) {
        StockTransfer tr = transferRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("StockTransfer", id));
        if (!"APPROVED".equals(tr.getStatus()) && !"REQUESTED".equals(tr.getStatus())) {
            throw new BusinessException("Transfer cannot be dispatched from status: " + tr.getStatus());
        }
        for (StockTransferLine line : tr.getLines()) {
            InventoryBalance bal = getOrCreateLockedBalance(line.getMaterialId(), tr.getFromWarehouseId());
            if (bal.getAvailableQty().compareTo(line.getRequestedQty()) < 0) {
                throw new BusinessException("Insufficient available stock in source warehouse for material " + line.getMaterialId());
            }
            bal.setPhysicalQty(bal.getPhysicalQty().subtract(line.getRequestedQty()));
            bal.setInTransitQty(bal.getInTransitQty().add(line.getRequestedQty()));
            bal.recomputeAvailable();
            bal.setLastMovementAt(Instant.now());
            balanceRepository.save(bal);

            line.setDispatchedQty(line.getRequestedQty());
            recordTx("TX-TR-OUT-" + tr.getTransferNumber() + "-L" + line.getId(), "TRANSFER_OUT",
                    line.getMaterialId(), tr.getFromWarehouseId(), null, line.getRollId(), null,
                    line.getRequestedQty().negate(), bal.getAvgUnitCost(), bal.getPhysicalQty(),
                    "STOCK_TRANSFER", tr.getId(), tr.getTransferNumber(), "Dispatched to warehouse " + tr.getToWarehouseId());
        }
        tr.setStatus("IN_TRANSIT");
        tr.setDispatchedBy(SecurityUtils.currentUserId());
        tr.setDispatchedAt(Instant.now());
        return transferRepository.save(tr);
    }

    @Transactional
    public StockTransfer receiveTransfer(Long id) {
        StockTransfer tr = transferRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("StockTransfer", id));
        if (!"IN_TRANSIT".equals(tr.getStatus())) {
            throw new BusinessException("Transfer must be IN_TRANSIT to receive");
        }
        for (StockTransferLine line : tr.getLines()) {
            InventoryBalance fromBal = getOrCreateLockedBalance(line.getMaterialId(), tr.getFromWarehouseId());
            fromBal.setInTransitQty(fromBal.getInTransitQty().subtract(line.getDispatchedQty()).max(BigDecimal.ZERO));
            balanceRepository.save(fromBal);

            InventoryBalance toBal = getOrCreateLockedBalance(line.getMaterialId(), tr.getToWarehouseId());
            toBal.setPhysicalQty(toBal.getPhysicalQty().add(line.getDispatchedQty()));
            if (toBal.getAvgUnitCost().compareTo(BigDecimal.ZERO) == 0) {
                toBal.setAvgUnitCost(fromBal.getAvgUnitCost());
            }
            toBal.recomputeAvailable();
            toBal.setLastMovementAt(Instant.now());
            balanceRepository.save(toBal);

            line.setReceivedQty(line.getDispatchedQty());
            recordTx("TX-TR-IN-" + tr.getTransferNumber() + "-L" + line.getId(), "TRANSFER_IN",
                    line.getMaterialId(), tr.getToWarehouseId(), null, line.getRollId(), null,
                    line.getDispatchedQty(), toBal.getAvgUnitCost(), toBal.getPhysicalQty(),
                    "STOCK_TRANSFER", tr.getId(), tr.getTransferNumber(), "Received from warehouse " + tr.getFromWarehouseId());
        }
        tr.setStatus("RECEIVED");
        tr.setReceivedBy(SecurityUtils.currentUserId());
        tr.setReceivedAt(Instant.now());
        return transferRepository.save(tr);
    }

    @Transactional
    public StockCount recordCycleCount(Long warehouseId, String notes, List<Map<String, Object>> lines) {
        StockCount sc = StockCount.builder()
                .countNumber("CNT-" + System.currentTimeMillis() % 1000000)
                .warehouseId(warehouseId)
                .conductedBy(SecurityUtils.currentUserId())
                .notes(notes)
                .status("COMPLETED")
                .build();
        for (Map<String, Object> l : lines) {
            Long matId = Long.valueOf(l.get("materialId").toString());
            BigDecimal counted = new BigDecimal(l.get("countedQty").toString());
            BigDecimal sysQty = balanceRepository.findByMaterialIdAndWarehouseId(matId, warehouseId)
                    .map(InventoryBalance::getPhysicalQty).orElse(BigDecimal.ZERO);
            sc.getLines().add(StockCountLine.builder()
                    .stockCount(sc)
                    .materialId(matId)
                    .systemQty(sysQty)
                    .countedQty(counted)
                    .varianceQty(counted.subtract(sysQty))
                    .build());
        }
        return countRepository.save(sc);
    }

    public List<InventoryBalance> getAllBalances() {
        return balanceRepository.findAll();
    }

    public List<InventoryTransaction> getRecentTransactions() {
        return transactionRepository.findTop200ByOrderByCreatedAtDesc();
    }

    public List<StockAdjustment> getAdjustments() {
        return adjustmentRepository.findAllByOrderByCreatedAtDesc();
    }

    public List<StockTransfer> getTransfers() {
        return transferRepository.findAllByOrderByRequestedAtDesc();
    }

    public List<StockCount> getCycleCounts() {
        return countRepository.findAllByOrderByCreatedAtDesc();
    }

    private void checkLowStockAlert(Long materialId, InventoryBalance bal) {
        materialRepository.findById(materialId).ifPresent(m -> {
            if (bal.getAvailableQty().compareTo(m.getReorderLevel()) <= 0) {
                String sev = bal.getAvailableQty().compareTo(m.getSafetyStock()) <= 0 ? "CRITICAL" : "WARNING";
                notificationService.notifyRole("PROCUREMENT_MANAGER", "LOW_STOCK", sev,
                        "Low Stock: " + m.getMaterialCode(),
                        m.getMaterialName() + " available stock (" + bal.getAvailableQty() + " " + m.getUnitOfMeasure() +
                                ") is at/below reorder point (" + m.getReorderLevel() + ")",
                        "MATERIAL", m.getId());
            }
        });
    }

    private void guardUniqueRef(String refNo) {
        if (transactionRepository.existsByReferenceNo(refNo)) {
            throw new BusinessException("Duplicate inventory transaction reference prevented: " + refNo);
        }
    }

    private InventoryTransaction recordTx(String refNo, String type, Long matId, Long whId, Long locId,
                                          Long rollId, Long batchId, BigDecimal qty, BigDecimal unitCost,
                                          BigDecimal balanceAfter, String docType, Long docId, String docNo, String remarks) {
        return transactionRepository.save(InventoryTransaction.builder()
                .referenceNo(refNo)
                .transactionType(type)
                .materialId(matId)
                .warehouseId(whId)
                .locationId(locId)
                .rollId(rollId)
                .batchId(batchId)
                .quantity(qty)
                .unitCost(unitCost != null ? unitCost : BigDecimal.ZERO)
                .balanceAfter(balanceAfter)
                .sourceDocType(docType)
                .sourceDocId(docId)
                .sourceDocNo(docNo)
                .remarks(remarks)
                .createdBy(SecurityUtils.currentUserId())
                .build());
    }
}
