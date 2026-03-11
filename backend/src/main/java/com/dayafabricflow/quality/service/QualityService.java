package com.dayafabricflow.quality.service;

import com.dayafabricflow.audit.service.AuditService;
import com.dayafabricflow.auth.security.SecurityUtils;
import com.dayafabricflow.common.exception.BusinessException;
import com.dayafabricflow.common.exception.ResourceNotFoundException;
import com.dayafabricflow.goodsreceipt.entity.FabricRoll;
import com.dayafabricflow.goodsreceipt.entity.GoodsReceipt;
import com.dayafabricflow.goodsreceipt.repository.FabricRollRepository;
import com.dayafabricflow.goodsreceipt.repository.GoodsReceiptRepository;
import com.dayafabricflow.inventory.service.InventoryService;
import com.dayafabricflow.notification.service.NotificationService;
import com.dayafabricflow.quality.entity.*;
import com.dayafabricflow.quality.repository.NonConformanceReportRepository;
import com.dayafabricflow.quality.repository.QualityInspectionRepository;
import com.dayafabricflow.supplier.entity.SupplierPerformance;
import com.dayafabricflow.supplier.repository.SupplierPerformanceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class QualityService {

    private final QualityInspectionRepository inspectionRepository;
    private final NonConformanceReportRepository ncrRepository;
    private final FabricRollRepository rollRepository;
    private final GoodsReceiptRepository grnRepository;
    private final SupplierPerformanceRepository supplierPerformanceRepository;
    private final InventoryService inventoryService;
    private final NotificationService notificationService;
    private final AuditService auditService;

    public List<QualityInspection> listInspections() {
        return inspectionRepository.findAllByOrderByCreatedAtDesc();
    }

    public List<NonConformanceReport> listNcrs() {
        return ncrRepository.findAllByOrderByCreatedAtDesc();
    }

    @Transactional
    public QualityInspection createInspection(QualityInspection qi) {
        if (qi.getInspectionNumber() == null || qi.getInspectionNumber().isBlank()) {
            qi.setInspectionNumber("INSP-" + System.currentTimeMillis() % 1000000);
        }
        return inspectionRepository.save(qi);
    }

    @Transactional
    public QualityInspection completeInspection(Long inspectionId, String result, BigDecimal measuredWidth,
                                                  BigDecimal measuredGsm, BigDecimal measuredLength,
                                                  String shadeConsistency, int holesCount, int stainsCount,
                                                  int weavingDefects, String remarks, List<Map<String, Object>> defects) {
        QualityInspection qi = inspectionRepository.findById(inspectionId)
                .orElseThrow(() -> new ResourceNotFoundException("QualityInspection", inspectionId));
        if ("COMPLETED".equals(qi.getStatus()) && !"PENDING_REINSPECTION".equals(qi.getResult())) {
            throw new BusinessException("Inspection is already completed");
        }

        String normResult = result.toUpperCase();
        qi.setResult(normResult);
        qi.setStatus("PENDING_REINSPECTION".equals(normResult) ? "OPEN" : "COMPLETED");
        qi.setInspectorId(SecurityUtils.currentUserId());
        if (measuredWidth != null) qi.setMeasuredWidth(measuredWidth);
        if (measuredGsm != null) qi.setMeasuredGsm(measuredGsm);
        if (measuredLength != null) qi.setMeasuredLength(measuredLength);
        if (shadeConsistency != null) qi.setShadeConsistency(shadeConsistency);
        qi.setHolesCount(holesCount);
        qi.setStainsCount(stainsCount);
        qi.setWeavingDefects(weavingDefects);
        qi.setTotalDefectPts(holesCount * 4 + stainsCount * 2 + weavingDefects * 3);
        qi.setRemarks(remarks);
        qi.setCompletedAt(Instant.now());

        if (defects != null) {
            for (Map<String, Object> d : defects) {
                qi.getDefects().add(QualityDefect.builder()
                        .inspection(qi)
                        .defectType(d.getOrDefault("defectType", "WEAVING").toString())
                        .severity(d.getOrDefault("severity", "MAJOR").toString())
                        .locationM(d.get("locationM") != null ? new BigDecimal(d.get("locationM").toString()) : null)
                        .defectCount(d.get("defectCount") != null ? Integer.parseInt(d.get("defectCount").toString()) : 1)
                        .notes(d.get("notes") != null ? d.get("notes").toString() : null)
                        .build());
            }
        }

        GoodsReceipt grn = grnRepository.findById(qi.getGrnId()).orElse(null);

        if (qi.getRollId() != null) {
            FabricRoll roll = rollRepository.findById(qi.getRollId())
                    .orElseThrow(() -> new ResourceNotFoundException("FabricRoll", qi.getRollId()));
            roll.setQualityStatus(normResult);
            if ("ACCEPTED".equals(normResult) || "CONDITIONAL_ACCEPTANCE".equals(normResult)) {
                roll.setStockStatus("AVAILABLE");
                inventoryService.releaseFromQuarantine(
                        roll.getMaterialId(), roll.getWarehouseId(), roll.getId(), roll.getCurrentLength(),
                        "TX-QA-REL-" + qi.getInspectionNumber() + "-" + System.currentTimeMillis() % 10000,
                        qi.getInspectionNumber()
                );
            } else if ("REJECTED".equals(normResult)) {
                roll.setStockStatus("QUARANTINED");
                // Automatically create NCR on rejection
                if (grn != null) {
                    createNcrInternal(qi.getId(), grn.getSupplierId(), roll.getMaterialId(), roll.getId(),
                            "Roll " + roll.getRollCode() + " rejected during QA: " + (remarks != null ? remarks : "Defect threshold exceeded"),
                            roll.getCurrentLength(), "CRITICAL", "QUARANTINE");
                }
                notificationService.notifyRole("PROCUREMENT_MANAGER", "QUALITY_REJECTION", "CRITICAL",
                        "Quality Rejection: " + roll.getRollCode(),
                        "Fabric roll " + roll.getRollCode() + " rejected and placed in quarantine.",
                        "QUALITY_INSPECTION", qi.getId());
            }
            roll.setUpdatedAt(Instant.now());
            rollRepository.save(roll);
        }

        if (grn != null) {
            updateGrnQaStatus(grn);
            updateSupplierQualityScore(grn.getSupplierId(), normResult, qi.getMeasuredLength() != null ? qi.getMeasuredLength() : BigDecimal.ZERO);
        }

        QualityInspection saved = inspectionRepository.save(qi);
        auditService.log(SecurityUtils.currentUserId(), SecurityUtils.currentUsername(),
                "INSPECTION_" + normResult, "QUALITY_INSPECTION", String.valueOf(saved.getId()), "PENDING", normResult);
        return saved;
    }

    @Transactional
    public NonConformanceReport createNcr(Long inspectionId, Long supplierId, Long materialId, Long rollId,
                                          String defectSummary, BigDecimal rejectedQty, String severity, String disposition) {
        return createNcrInternal(inspectionId, supplierId, materialId, rollId, defectSummary, rejectedQty, severity, disposition);
    }

    private NonConformanceReport createNcrInternal(Long inspectionId, Long supplierId, Long materialId, Long rollId,
                                                   String defectSummary, BigDecimal rejectedQty, String severity, String disposition) {
        NonConformanceReport ncr = ncrRepository.save(NonConformanceReport.builder()
                .ncrNumber("NCR-2026-" + String.format("%05d", (System.currentTimeMillis() % 90000) + 10000))
                .inspectionId(inspectionId)
                .supplierId(supplierId)
                .materialId(materialId)
                .rollId(rollId)
                .defectSummary(defectSummary)
                .rejectedQty(rejectedQty != null ? rejectedQty : BigDecimal.ZERO)
                .severity(severity != null ? severity : "MAJOR")
                .disposition(disposition != null ? disposition : "QUARANTINE")
                .reportedBy(SecurityUtils.currentUserId())
                .build());
        auditService.log(SecurityUtils.currentUserId(), SecurityUtils.currentUsername(),
                "NCR_CREATED", "NCR", String.valueOf(ncr.getId()), null, ncr.getNcrNumber());
        return ncr;
    }

    @Transactional
    public NonConformanceReport addCorrectiveAction(Long ncrId, String description, String assignedTo, LocalDate dueDate) {
        NonConformanceReport ncr = ncrRepository.findById(ncrId).orElseThrow(() -> new ResourceNotFoundException("NCR", ncrId));
        ncr.getCorrectiveActions().add(CorrectiveAction.builder()
                .ncr(ncr)
                .actionDescription(description)
                .assignedTo(assignedTo)
                .dueDate(dueDate)
                .build());
        ncr.setStatus("ACTION_ASSIGNED");
        return ncrRepository.save(ncr);
    }

    @Transactional
    public NonConformanceReport closeNcr(Long ncrId, String rootCause) {
        NonConformanceReport ncr = ncrRepository.findById(ncrId).orElseThrow(() -> new ResourceNotFoundException("NCR", ncrId));
        ncr.setRootCause(rootCause);
        ncr.setStatus("CLOSED");
        ncr.setClosedBy(SecurityUtils.currentUserId());
        ncr.setClosedAt(Instant.now());
        ncr.getCorrectiveActions().forEach(ca -> {
            ca.setStatus("COMPLETED");
            ca.setCompletedAt(Instant.now());
        });
        auditService.log(SecurityUtils.currentUserId(), SecurityUtils.currentUsername(),
                "NCR_CLOSED", "NCR", String.valueOf(ncrId), "OPEN", "CLOSED");
        return ncrRepository.save(ncr);
    }

    private void updateGrnQaStatus(GoodsReceipt grn) {
        List<QualityInspection> insps = inspectionRepository.findAll().stream()
                .filter(i -> i.getGrnId().equals(grn.getId())).toList();
        if (insps.isEmpty()) return;
        boolean anyOpen = insps.stream().anyMatch(i -> "PENDING".equals(i.getResult()));
        if (anyOpen) return;
        long accepted = insps.stream().filter(i -> "ACCEPTED".equals(i.getResult()) || "CONDITIONAL_ACCEPTANCE".equals(i.getResult())).count();
        long rejected = insps.stream().filter(i -> "REJECTED".equals(i.getResult())).count();
        if (accepted == insps.size()) grn.setStatus("ACCEPTED");
        else if (rejected == insps.size()) grn.setStatus("REJECTED");
        else grn.setStatus("PARTIALLY_ACCEPTED");
        grnRepository.save(grn);
    }

    private void updateSupplierQualityScore(Long supplierId, String result, BigDecimal qty) {
        SupplierPerformance sp = supplierPerformanceRepository.findBySupplierId(supplierId)
                .orElse(SupplierPerformance.builder().supplierId(supplierId).build());
        sp.setTotalReceivedQty(sp.getTotalReceivedQty().add(qty));
        if ("REJECTED".equals(result)) {
            sp.setDefectiveQty(sp.getDefectiveQty().add(qty));
        }
        if (sp.getTotalReceivedQty().compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal rate = sp.getDefectiveQty().multiply(new BigDecimal("100"))
                    .divide(sp.getTotalReceivedQty(), 2, RoundingMode.HALF_UP);
            sp.setDefectPct(rate);
            sp.setRejectionRate(rate);
        }
        sp.setLastEvaluatedAt(Instant.now());
        supplierPerformanceRepository.save(sp);
    }
}
