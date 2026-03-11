package com.dayafabricflow.production.service;

import com.dayafabricflow.audit.service.AuditService;
import com.dayafabricflow.auth.security.SecurityUtils;
import com.dayafabricflow.common.exception.BusinessException;
import com.dayafabricflow.common.exception.ResourceNotFoundException;
import com.dayafabricflow.common.util.PdfExportService;
import com.dayafabricflow.goodsreceipt.entity.FabricRoll;
import com.dayafabricflow.goodsreceipt.repository.FabricRollRepository;
import com.dayafabricflow.inventory.service.InventoryService;
import com.dayafabricflow.material.entity.Material;
import com.dayafabricflow.material.repository.MaterialRepository;
import com.dayafabricflow.production.entity.*;
import com.dayafabricflow.production.repository.*;
import com.dayafabricflow.reservation.entity.StockReservation;
import com.dayafabricflow.reservation.repository.StockReservationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class ProductionService {

    private final ProductionOrderRepository productionOrderRepository;
    private final MaterialIssueRepository issueRepository;
    private final MaterialReturnRepository returnRepository;
    private final MaterialConsumptionRepository consumptionRepository;
    private final StockReservationRepository reservationRepository;
    private final FabricRollRepository rollRepository;
    private final MaterialRepository materialRepository;
    private final InventoryService inventoryService;
    private final AuditService auditService;
    private final PdfExportService pdfExportService;

    public List<ProductionOrder> listOrders() {
        return productionOrderRepository.findAllByOrderByCreatedAtDesc();
    }

    public ProductionOrder getOrder(Long id) {
        return productionOrderRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("ProductionOrder", id));
    }

    @Transactional
    public ProductionOrder createOrder(String styleCode, String productName, String customerName,
                                       int targetQty, String priority, LocalDate dueDate,
                                       List<Map<String, Object>> reqs) {
        ProductionOrder po = ProductionOrder.builder()
                .orderNumber("PROD-2026-" + String.format("%04d", (System.currentTimeMillis() % 9000) + 1000))
                .styleCode(styleCode)
                .productName(productName)
                .customerName(customerName)
                .targetQty(targetQty)
                .priority(priority != null ? priority : "NORMAL")
                .dueDate(dueDate != null ? dueDate : LocalDate.now().plusDays(21))
                .createdBy(SecurityUtils.currentUserId())
                .build();

        for (Map<String, Object> r : reqs) {
            Long matId = Long.valueOf(r.get("materialId").toString());
            Material m = materialRepository.findById(matId).orElseThrow(() -> new ResourceNotFoundException("Material", matId));
            po.getRequirements().add(MaterialRequirement.builder()
                    .productionOrder(po)
                    .materialId(matId)
                    .requiredQty(new BigDecimal(r.get("requiredQty").toString()))
                    .preferredShade(r.get("preferredShade") != null ? r.get("preferredShade").toString() : null)
                    .uom(r.getOrDefault("uom", m.getUnitOfMeasure()).toString())
                    .build());
        }
        return productionOrderRepository.save(po);
    }

    @Transactional
    public MaterialIssue issueMaterials(Long productionOrderId, Long warehouseId, String receivedByProd,
                                        String notes, List<Map<String, Object>> lines) {
        ProductionOrder po = getOrder(productionOrderId);
        String issueNum = "ISS-2026-" + String.format("%05d", (System.currentTimeMillis() % 90000) + 10000);
        MaterialIssue issue = MaterialIssue.builder()
                .issueNumber(issueNum)
                .productionOrderId(productionOrderId)
                .warehouseId(warehouseId)
                .issuedBy(SecurityUtils.currentUserId())
                .receivedByProd(receivedByProd)
                .notes(notes)
                .build();

        int idx = 0;
        for (Map<String, Object> l : lines) {
            idx++;
            Long matId = Long.valueOf(l.get("materialId").toString());
            Long rollId = l.get("rollId") != null ? Long.valueOf(l.get("rollId").toString()) : null;
            Long resId = l.get("reservationId") != null ? Long.valueOf(l.get("reservationId").toString()) : null;
            BigDecimal qty = new BigDecimal(l.get("issuedQty").toString());
            boolean fromReserved = resId != null || Boolean.TRUE.equals(l.get("fromReserved"));
            Material mat = materialRepository.findById(matId).orElseThrow();

            if (rollId != null) {
                FabricRoll roll = rollRepository.findById(rollId).orElseThrow(() -> new ResourceNotFoundException("FabricRoll", rollId));
                if (!"ACCEPTED".equals(roll.getQualityStatus()) && !"CONDITIONAL_ACCEPTANCE".equals(roll.getQualityStatus())) {
                    throw new BusinessException("Cannot issue uninspected or rejected roll: " + roll.getRollCode());
                }
                if (roll.getCurrentLength().compareTo(qty) < 0) {
                    throw new BusinessException("Issued quantity exceeds roll remaining length for " + roll.getRollCode());
                }
                roll.setCurrentLength(roll.getCurrentLength().subtract(qty));
                roll.setReservedLength(roll.getReservedLength().subtract(qty).max(BigDecimal.ZERO));
                roll.setStockStatus(roll.getCurrentLength().compareTo(BigDecimal.ZERO) == 0 ? "CONSUMED" : "AVAILABLE");
                roll.setUpdatedAt(Instant.now());
                rollRepository.save(roll);
            }

            if (resId != null) {
                StockReservation res = reservationRepository.findById(resId).orElse(null);
                if (res != null) {
                    res.setIssuedQty(res.getIssuedQty().add(qty));
                    res.setStatus(res.getIssuedQty().compareTo(res.getReservedQty()) >= 0 ? "ISSUED" : "PARTIALLY_ISSUED");
                    reservationRepository.save(res);
                }
            }

            inventoryService.issueStock(matId, warehouseId, rollId, qty, fromReserved,
                    "TX-" + issueNum + "-L" + idx, issueNum);

            po.getRequirements().stream()
                    .filter(req -> req.getMaterialId().equals(matId))
                    .findFirst()
                    .ifPresent(req -> req.setIssuedQty(req.getIssuedQty().add(qty)));

            issue.getLines().add(MaterialIssueLine.builder()
                    .materialIssue(issue)
                    .reservationId(resId)
                    .materialId(matId)
                    .rollId(rollId)
                    .issuedQty(qty)
                    .uom(mat.getUnitOfMeasure())
                    .build());
        }

        po.setStatus("IN_PROGRESS");
        productionOrderRepository.save(po);
        MaterialIssue saved = issueRepository.save(issue);
        auditService.log(SecurityUtils.currentUserId(), SecurityUtils.currentUsername(),
                "MATERIAL_ISSUED", "MATERIAL_ISSUE", String.valueOf(saved.getId()), null, issueNum);
        return saved;
    }

    @Transactional
    public MaterialReturn returnMaterial(Long issueId, Long productionOrderId, Long materialId, Long rollId,
                                         Long warehouseId, BigDecimal returnedQty, String reason) {
        if (returnedQty.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException("Return quantity must be positive");
        }
        String retNum = "RET-2026-" + String.format("%05d", (System.currentTimeMillis() % 90000) + 10000);
        if (rollId != null) {
            rollRepository.findById(rollId).ifPresent(roll -> {
                roll.setCurrentLength(roll.getCurrentLength().add(returnedQty));
                roll.setStockStatus("AVAILABLE");
                rollRepository.save(roll);
            });
        }
        inventoryService.returnFromProduction(materialId, warehouseId, rollId, returnedQty, "TX-" + retNum, retNum);

        productionOrderRepository.findById(productionOrderId).ifPresent(po -> {
            po.getRequirements().stream().filter(r -> r.getMaterialId().equals(materialId))
                    .findFirst().ifPresent(r -> r.setReturnedQty(r.getReturnedQty().add(returnedQty)));
            productionOrderRepository.save(po);
        });

        return returnRepository.save(MaterialReturn.builder()
                .returnNumber(retNum)
                .issueId(issueId)
                .productionOrderId(productionOrderId)
                .materialId(materialId)
                .rollId(rollId)
                .warehouseId(warehouseId)
                .returnedQty(returnedQty)
                .returnReason(reason)
                .returnedBy(SecurityUtils.currentUserId())
                .build());
    }

    @Transactional
    public MaterialConsumption recordConsumption(Long productionOrderId, Long materialId, Long rollId,
                                                 BigDecimal issuedQty, BigDecimal actualConsumedQty,
                                                 BigDecimal returnedQty, BigDecimal wastageQty, String wastageReason) {
        BigDecimal sum = actualConsumedQty.add(returnedQty).add(wastageQty);
        if (sum.subtract(issuedQty).abs().compareTo(new BigDecimal("0.01")) > 0) {
            throw new BusinessException("Reconciliation error: Consumed (" + actualConsumedQty + ") + Returned (" +
                    returnedQty + ") + Wastage (" + wastageQty + ") must equal Issued (" + issuedQty + ")");
        }
        MaterialConsumption mc = consumptionRepository.save(MaterialConsumption.builder()
                .productionOrderId(productionOrderId)
                .materialId(materialId)
                .rollId(rollId)
                .issuedQty(issuedQty)
                .actualConsumedQty(actualConsumedQty)
                .returnedQty(returnedQty)
                .wastageQty(wastageQty)
                .wastageReason(wastageReason)
                .recordedBy(SecurityUtils.currentUserId())
                .build());

        productionOrderRepository.findById(productionOrderId).ifPresent(po -> {
            po.getRequirements().stream().filter(r -> r.getMaterialId().equals(materialId)).findFirst().ifPresent(r -> {
                r.setConsumedQty(r.getConsumedQty().add(actualConsumedQty));
                r.setWastageQty(r.getWastageQty().add(wastageQty));
            });
            productionOrderRepository.save(po);
        });
        return mc;
    }

    public List<MaterialIssue> listIssues() {
        return issueRepository.findAllByOrderByIssueDateDesc();
    }

    public List<MaterialReturn> listReturns() {
        return returnRepository.findAllByOrderByReturnDateDesc();
    }

    public List<MaterialConsumption> listConsumptions() {
        return consumptionRepository.findAllByOrderByRecordedAtDesc();
    }

    public byte[] exportIssueNotePdf(Long issueId) {
        MaterialIssue issue = issueRepository.findById(issueId).orElseThrow(() -> new ResourceNotFoundException("MaterialIssue", issueId));
        ProductionOrder po = getOrder(issue.getProductionOrderId());
        List<List<String>> rows = new ArrayList<>();
        for (MaterialIssueLine l : issue.getLines()) {
            Material m = materialRepository.findById(l.getMaterialId()).orElse(null);
            String rollCode = l.getRollId() != null ? rollRepository.findById(l.getRollId()).map(FabricRoll::getRollCode).orElse("-") : "-";
            rows.add(List.of(
                    m != null ? m.getMaterialCode() : String.valueOf(l.getMaterialId()),
                    m != null ? m.getMaterialName() : "",
                    rollCode,
                    l.getIssuedQty() + " " + l.getUom()
            ));
        }
        return pdfExportService.generateTableReportPdf(
                "PRODUCTION MATERIAL ISSUE NOTE: " + issue.getIssueNumber(),
                "Production Order: " + po.getOrderNumber() + " (" + po.getProductName() + ") | Received by: " + issue.getReceivedByProd(),
                List.of("Material Code", "Material Name", "Roll Code", "Issued Qty"),
                rows
        );
    }
}
