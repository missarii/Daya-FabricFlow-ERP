package com.dayafabricflow.goodsreceipt.service;

import com.dayafabricflow.audit.service.AuditService;
import com.dayafabricflow.auth.security.SecurityUtils;
import com.dayafabricflow.common.exception.BusinessException;
import com.dayafabricflow.common.exception.ResourceNotFoundException;
import com.dayafabricflow.common.util.PdfExportService;
import com.dayafabricflow.goodsreceipt.entity.*;
import com.dayafabricflow.goodsreceipt.repository.*;
import com.dayafabricflow.inventory.service.InventoryService;
import com.dayafabricflow.material.entity.Material;
import com.dayafabricflow.material.repository.MaterialRepository;
import com.dayafabricflow.notification.service.NotificationService;
import com.dayafabricflow.procurement.entity.PurchaseOrder;
import com.dayafabricflow.procurement.entity.PurchaseOrderLine;
import com.dayafabricflow.procurement.repository.PurchaseOrderRepository;
import com.dayafabricflow.quality.entity.QualityInspection;
import com.dayafabricflow.quality.repository.QualityInspectionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.*;

@Service
@RequiredArgsConstructor
public class GoodsReceiptService {

    private final GoodsReceiptRepository grnRepository;
    private final PurchaseOrderRepository poRepository;
    private final MaterialRepository materialRepository;
    private final MaterialBatchRepository batchRepository;
    private final FabricRollRepository rollRepository;
    private final QualityInspectionRepository inspectionRepository;
    private final InventoryService inventoryService;
    private final NotificationService notificationService;
    private final AuditService auditService;
    private final PdfExportService pdfExportService;

    public List<GoodsReceipt> list() {
        return grnRepository.findAllByOrderByCreatedAtDesc();
    }

    public GoodsReceipt get(Long id) {
        return grnRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("GoodsReceipt", id));
    }

    @Transactional
    public GoodsReceipt createAndOptionalConfirm(Long poId, Long warehouseId, String deliveryNoteNo, String invoiceNo,
                                                 String vehicleNo, String remarks, List<Map<String, Object>> lineInputs,
                                                 boolean autoConfirm) {
        PurchaseOrder po = poRepository.findById(poId).orElseThrow(() -> new ResourceNotFoundException("PurchaseOrder", poId));
        if (List.of("DRAFT", "PENDING_APPROVAL", "CANCELLED", "CLOSED").contains(po.getStatus())) {
            throw new BusinessException("Cannot create GRN for PO in status: " + po.getStatus());
        }

        String grnNum = "GRN-2026-" + String.format("%05d", (System.currentTimeMillis() % 90000) + 10000);
        GoodsReceipt grn = GoodsReceipt.builder()
                .grnNumber(grnNum)
                .poId(po.getId())
                .supplierId(po.getSupplierId())
                .warehouseId(warehouseId != null ? warehouseId : po.getDeliveryWarehouseId())
                .deliveryNoteNo(deliveryNoteNo)
                .invoiceNo(invoiceNo)
                .vehicleNo(vehicleNo)
                .remarks(remarks)
                .receivedBy(SecurityUtils.currentUserId())
                .build();

        Map<Long, List<BigDecimal>> rollLengthsPerLineIdx = new HashMap<>();
        Map<Long, String> shadePerLineIdx = new HashMap<>();
        Map<Long, String> lotPerLineIdx = new HashMap<>();

        for (int idx = 0; idx < lineInputs.size(); idx++) {
            Map<String, Object> li = lineInputs.get(idx);
            Long poLineId = Long.valueOf(li.get("poLineId").toString());
            PurchaseOrderLine poLine = po.getLines().stream()
                    .filter(pl -> pl.getId().equals(poLineId))
                    .findFirst()
                    .orElseThrow(() -> new BusinessException("PO line not found: " + poLineId));

            BigDecimal recvQty = new BigDecimal(li.get("receivedQty").toString());
            BigDecimal dmgQty = li.get("damagedQty") != null ? new BigDecimal(li.get("damagedQty").toString()) : BigDecimal.ZERO;
            String shade = li.getOrDefault("shadeCode", "SH-STD-01").toString();
            String lot = li.getOrDefault("supplierLotNo", "LOT-" + System.currentTimeMillis() % 10000).toString();
            int rollCount = li.get("rollCount") != null ? Integer.parseInt(li.get("rollCount").toString()) : 1;

            MaterialBatch batch = batchRepository.save(MaterialBatch.builder()
                    .batchNumber("BAT-" + grnNum + "-" + (idx + 1))
                    .materialId(poLine.getMaterialId())
                    .supplierId(po.getSupplierId())
                    .supplierLotNo(lot)
                    .shadeCode(shade)
                    .build());

            List<BigDecimal> rollLengths = new ArrayList<>();
            if (li.get("rollLengths") instanceof List<?> rawList && !rawList.isEmpty()) {
                for (Object o : rawList) rollLengths.add(new BigDecimal(o.toString()));
                rollCount = rollLengths.size();
            } else {
                BigDecimal perRoll = recvQty.divide(BigDecimal.valueOf(Math.max(1, rollCount)), 3, RoundingMode.HALF_UP);
                BigDecimal rem = recvQty;
                for (int r = 0; r < Math.max(1, rollCount); r++) {
                    BigDecimal len = (r == rollCount - 1) ? rem : perRoll;
                    rollLengths.add(len);
                    rem = rem.subtract(len);
                }
            }

            GoodsReceiptLine line = GoodsReceiptLine.builder()
                    .goodsReceipt(grn)
                    .poLineId(poLine.getId())
                    .materialId(poLine.getMaterialId())
                    .batchId(batch.getId())
                    .receivedQty(recvQty)
                    .damagedQty(dmgQty)
                    .uom(poLine.getUom())
                    .shadeCode(shade)
                    .rollCount(rollCount)
                    .build();
            grn.getLines().add(line);
            rollLengthsPerLineIdx.put((long) idx, rollLengths);
            shadePerLineIdx.put((long) idx, shade);
            lotPerLineIdx.put((long) idx, lot);
        }

        GoodsReceipt saved = grnRepository.save(grn);
        if (autoConfirm) {
            return confirmGrnInternal(saved, po, rollLengthsPerLineIdx, shadePerLineIdx, lotPerLineIdx);
        }
        return saved;
    }

    @Transactional
    public GoodsReceipt confirmGrn(Long grnId) {
        GoodsReceipt grn = get(grnId);
        if (!"DRAFT".equals(grn.getStatus())) {
            throw new BusinessException("GRN already confirmed with status: " + grn.getStatus());
        }
        PurchaseOrder po = poRepository.findById(grn.getPoId()).orElseThrow(() -> new ResourceNotFoundException("PurchaseOrder", grn.getPoId()));
        Map<Long, List<BigDecimal>> rollLengthsMap = new HashMap<>();
        Map<Long, String> shadeMap = new HashMap<>();
        Map<Long, String> lotMap = new HashMap<>();

        for (int i = 0; i < grn.getLines().size(); i++) {
            GoodsReceiptLine line = grn.getLines().get(i);
            int cnt = Math.max(1, line.getRollCount());
            List<BigDecimal> lens = new ArrayList<>();
            BigDecimal per = line.getReceivedQty().divide(BigDecimal.valueOf(cnt), 3, RoundingMode.HALF_UP);
            BigDecimal rem = line.getReceivedQty();
            for (int r = 0; r < cnt; r++) {
                BigDecimal len = (r == cnt - 1) ? rem : per;
                lens.add(len);
                rem = rem.subtract(len);
            }
            rollLengthsMap.put((long) i, lens);
            shadeMap.put((long) i, line.getShadeCode() != null ? line.getShadeCode() : "SH-STD-01");
            lotMap.put((long) i, "LOT-" + grn.getId());
        }
        return confirmGrnInternal(grn, po, rollLengthsMap, shadeMap, lotMap);
    }

    private GoodsReceipt confirmGrnInternal(GoodsReceipt grn, PurchaseOrder po,
                                              Map<Long, List<BigDecimal>> rollLengthsMap,
                                              Map<Long, String> shadeMap, Map<Long, String> lotMap) {
        if ("CANCELLED".equals(po.getStatus())) {
            throw new BusinessException("Cannot receive goods against a CANCELLED Purchase Order");
        }

        BigDecimal tolMultiplier = BigDecimal.ONE.add(po.getOverDeliveryTolerancePct().divide(new BigDecimal("100"), 4, RoundingMode.HALF_UP));

        for (int i = 0; i < grn.getLines().size(); i++) {
            GoodsReceiptLine line = grn.getLines().get(i);
            PurchaseOrderLine poLine = po.getLines().stream()
                    .filter(pl -> pl.getId().equals(line.getPoLineId())).findFirst()
                    .orElseThrow(() -> new BusinessException("PO line missing"));

            BigDecimal newRecv = poLine.getReceivedQty().add(line.getReceivedQty());
            BigDecimal maxAllowed = poLine.getOrderedQty().multiply(tolMultiplier);
            if (newRecv.compareTo(maxAllowed) > 0) {
                throw new BusinessException("Over-delivery exceeds configured PO tolerance (" + po.getOverDeliveryTolerancePct() + "%)");
            }
            poLine.setReceivedQty(newRecv);
            poLine.setStatus(newRecv.compareTo(poLine.getOrderedQty()) >= 0 ? "CLOSED" : "PARTIAL");

            Material mat = materialRepository.findById(line.getMaterialId()).orElseThrow();
            List<BigDecimal> lens = rollLengthsMap.getOrDefault((long) i, List.of(line.getReceivedQty()));
            String shade = shadeMap.getOrDefault((long) i, "SH-STD-01");
            String lot = lotMap.getOrDefault((long) i, "LOT-" + grn.getId());

            // Post inventory receipt into quarantined/pending-inspection bucket (never immediately available!)
            inventoryService.postReceipt(
                    line.getMaterialId(), grn.getWarehouseId(), null, line.getBatchId(),
                    line.getReceivedQty(), poLine.getUnitPrice(),
                    "TX-GRN-" + grn.getGrnNumber() + "-L" + line.getId(),
                    "GOODS_RECEIPT", grn.getId(), grn.getGrnNumber(), true,
                    "Received pending QA inspection"
            );

            // Create individual fabric rolls + QA inspection tasks
            for (int r = 0; r < lens.size(); r++) {
                String suffix = String.format("%04d-%02d", grn.getId(), (i * 100) + r + 1);
                String rollCode = "ROLL-" + suffix;
                String barcode = "DFF-" + mat.getMaterialCode() + "-" + suffix;

                FabricRoll roll = rollRepository.save(FabricRoll.builder()
                        .rollCode(rollCode)
                        .barcodeValue(barcode)
                        .materialId(line.getMaterialId())
                        .batchId(line.getBatchId())
                        .grnLineId(line.getId())
                        .supplierId(grn.getSupplierId())
                        .warehouseId(grn.getWarehouseId())
                        .shadeCode(shade)
                        .dyeLot(lot)
                        .originalLength(lens.get(r))
                        .currentLength(lens.get(r))
                        .widthInches(mat.getFabricWidth())
                        .gsmMeasured(mat.getGsm())
                        .uom(line.getUom())
                        .unitCost(poLine.getUnitPrice())
                        .qualityStatus("PENDING_INSPECTION")
                        .stockStatus("PENDING_INSPECTION")
                        .build());

                inspectionRepository.save(QualityInspection.builder()
                        .inspectionNumber("INSP-" + grn.getId() + "-" + roll.getId())
                        .grnId(grn.getId())
                        .grnLineId(line.getId())
                        .rollId(roll.getId())
                        .materialId(line.getMaterialId())
                        .measuredWidth(mat.getFabricWidth())
                        .measuredGsm(mat.getGsm())
                        .measuredLength(roll.getOriginalLength())
                        .result("PENDING")
                        .status("OPEN")
                        .build());
            }
        }

        boolean allClosed = po.getLines().stream().allMatch(l -> l.getReceivedQty().compareTo(l.getOrderedQty()) >= 0);
        po.setStatus(allClosed ? "FULLY_RECEIVED" : "PARTIALLY_RECEIVED");
        poRepository.save(po);

        grn.setStatus("PENDING_INSPECTION");
        grn.setConfirmedBy(SecurityUtils.currentUserId());
        grn.setConfirmedAt(Instant.now());
        GoodsReceipt confirmed = grnRepository.save(grn);

        notificationService.notifyRole("QUALITY_INSPECTOR", "INSPECTION_REQUIRED", "INFO",
                "Goods Awaiting Inspection: " + grn.getGrnNumber(),
                "GRN " + grn.getGrnNumber() + " received and generated fabric rolls pending QA inspection.",
                "GOODS_RECEIPT", grn.getId());
        auditService.log(SecurityUtils.currentUserId(), SecurityUtils.currentUsername(),
                "GRN_CONFIRMED", "GOODS_RECEIPT", String.valueOf(grn.getId()), "DRAFT", "PENDING_INSPECTION");
        return confirmed;
    }

    public byte[] generateBarcodeLabelsPdf(Long grnId) {
        GoodsReceipt grn = get(grnId);
        List<PdfExportService.RollLabelData> labels = new ArrayList<>();
        for (GoodsReceiptLine line : grn.getLines()) {
            Material mat = materialRepository.findById(line.getMaterialId()).orElse(null);
            for (FabricRoll r : rollRepository.findByGrnLineId(line.getId())) {
                labels.add(new PdfExportService.RollLabelData(
                        r.getRollCode(), r.getBarcodeValue(),
                        mat != null ? mat.getMaterialCode() : "",
                        mat != null ? mat.getMaterialName() : "",
                        r.getShadeCode(), r.getCurrentLength() + " " + r.getUom()
                ));
            }
        }
        return pdfExportService.generateRollBarcodeSheetPdf(grn.getGrnNumber(), labels);
    }
}
