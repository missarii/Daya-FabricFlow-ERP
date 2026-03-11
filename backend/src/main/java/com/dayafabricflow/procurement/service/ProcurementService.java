package com.dayafabricflow.procurement.service;

import com.dayafabricflow.audit.service.AuditService;
import com.dayafabricflow.auth.security.SecurityUtils;
import com.dayafabricflow.common.exception.BusinessException;
import com.dayafabricflow.common.exception.ResourceNotFoundException;
import com.dayafabricflow.common.util.PdfExportService;
import com.dayafabricflow.material.entity.Material;
import com.dayafabricflow.material.repository.MaterialRepository;
import com.dayafabricflow.notification.service.NotificationService;
import com.dayafabricflow.procurement.entity.*;
import com.dayafabricflow.procurement.repository.PurchaseOrderRepository;
import com.dayafabricflow.procurement.repository.PurchaseRequisitionRepository;
import com.dayafabricflow.procurement.repository.SupplierQuotationRepository;
import com.dayafabricflow.supplier.entity.Supplier;
import com.dayafabricflow.supplier.repository.SupplierRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class ProcurementService {

    private final PurchaseRequisitionRepository prRepository;
    private final PurchaseOrderRepository poRepository;
    private final SupplierQuotationRepository quotationRepository;
    private final MaterialRepository materialRepository;
    private final SupplierRepository supplierRepository;
    private final NotificationService notificationService;
    private final AuditService auditService;
    private final PdfExportService pdfExportService;

    public List<PurchaseRequisition> listRequisitions() {
        return prRepository.findAllByOrderByCreatedAtDesc();
    }

    @Transactional
    public PurchaseRequisition createRequisition(String department, String productionRef, LocalDate requiredDate,
                                                   String priority, String notes, List<Map<String, Object>> lines) {
        PurchaseRequisition pr = PurchaseRequisition.builder()
                .prNumber("PR-2026-" + String.format("%05d", (System.currentTimeMillis() % 90000) + 10000))
                .requestingDepartment(department)
                .productionRef(productionRef)
                .requiredDate(requiredDate != null ? requiredDate : LocalDate.now().plusDays(14))
                .priority(priority != null ? priority : "NORMAL")
                .notes(notes)
                .requestedBy(SecurityUtils.currentUserId())
                .build();

        for (Map<String, Object> l : lines) {
            BigDecimal qty = new BigDecimal(l.get("requestedQty").toString());
            if (qty.compareTo(BigDecimal.ZERO) <= 0) {
                throw new BusinessException("Requisition quantity must be positive");
            }
            Long matId = Long.valueOf(l.get("materialId").toString());
            Material m = materialRepository.findById(matId).orElseThrow(() -> new ResourceNotFoundException("Material", matId));
            pr.getLines().add(PurchaseRequisitionLine.builder()
                    .requisition(pr)
                    .materialId(matId)
                    .requestedQty(qty)
                    .uom(l.getOrDefault("uom", m.getUnitOfMeasure()).toString())
                    .preferredSupplierId(l.get("preferredSupplierId") != null ? Long.valueOf(l.get("preferredSupplierId").toString()) : null)
                    .estimatedUnitPrice(l.get("estimatedUnitPrice") != null ? new BigDecimal(l.get("estimatedUnitPrice").toString()) : m.getStandardPrice())
                    .remarks(l.get("remarks") != null ? l.get("remarks").toString() : null)
                    .build());
        }
        PurchaseRequisition saved = prRepository.save(pr);
        auditService.log(SecurityUtils.currentUserId(), SecurityUtils.currentUsername(),
                "PR_CREATED", "PURCHASE_REQUISITION", String.valueOf(saved.getId()), null, saved.getPrNumber());
        return saved;
    }

    @Transactional
    public PurchaseRequisition submitRequisition(Long id) {
        PurchaseRequisition pr = prRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("PurchaseRequisition", id));
        if (!"DRAFT".equals(pr.getStatus())) {
            throw new BusinessException("Only DRAFT requisitions can be submitted");
        }
        pr.setStatus("SUBMITTED");
        pr.setUpdatedAt(Instant.now());
        notificationService.notifyRole("PROCUREMENT_MANAGER", "PR_APPROVAL", "INFO",
                "PR Awaiting Approval: " + pr.getPrNumber(),
                "Department " + pr.getRequestingDepartment() + " submitted requisition " + pr.getPrNumber(),
                "PURCHASE_REQUISITION", pr.getId());
        return prRepository.save(pr);
    }

    @Transactional
    public PurchaseRequisition approveRequisition(Long id, boolean approve, String reason) {
        PurchaseRequisition pr = prRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("PurchaseRequisition", id));
        if (!"SUBMITTED".equals(pr.getStatus()) && !"UNDER_REVIEW".equals(pr.getStatus()) && !"DRAFT".equals(pr.getStatus())) {
            throw new BusinessException("Requisition cannot be reviewed from status: " + pr.getStatus());
        }
        String prev = pr.getStatus();
        pr.setStatus(approve ? "APPROVED" : "REJECTED");
        pr.setApprovedBy(SecurityUtils.currentUserId());
        pr.setApprovedAt(Instant.now());
        pr.setRejectionReason(approve ? null : reason);
        pr.setUpdatedAt(Instant.now());
        PurchaseRequisition saved = prRepository.save(pr);
        auditService.log(SecurityUtils.currentUserId(), SecurityUtils.currentUsername(),
                approve ? "PR_APPROVED" : "PR_REJECTED", "PURCHASE_REQUISITION", String.valueOf(id), prev, saved.getStatus());
        return saved;
    }

    public List<PurchaseOrder> listOrders() {
        return poRepository.findAllByOrderByCreatedAtDesc();
    }

    @Transactional
    public PurchaseOrder createPurchaseOrder(Long supplierId, Long requisitionId, Long deliveryWarehouseId,
                                             LocalDate expectedDeliveryDate, String currency,
                                             BigDecimal taxRate, BigDecimal discountAmount, BigDecimal deliveryCharge,
                                             BigDecimal tolerancePct, String notes, List<Map<String, Object>> lines) {
        Supplier sup = supplierRepository.findById(supplierId).orElseThrow(() -> new ResourceNotFoundException("Supplier", supplierId));
        if (!"APPROVED".equalsIgnoreCase(sup.getApprovalStatus())) {
            throw new BusinessException("Purchase orders can only be issued to APPROVED suppliers");
        }

        PurchaseOrder po = PurchaseOrder.builder()
                .poNumber("PO-2026-" + String.format("%05d", (System.currentTimeMillis() % 90000) + 10000))
                .supplierId(supplierId)
                .requisitionId(requisitionId)
                .deliveryWarehouseId(deliveryWarehouseId)
                .expectedDeliveryDate(expectedDeliveryDate != null ? expectedDeliveryDate : LocalDate.now().plusDays(sup.getLeadTimeDays()))
                .currency(currency != null ? currency : sup.getCurrency())
                .taxRate(taxRate != null ? taxRate : BigDecimal.ZERO)
                .discountAmount(discountAmount != null ? discountAmount : BigDecimal.ZERO)
                .deliveryCharge(deliveryCharge != null ? deliveryCharge : BigDecimal.ZERO)
                .overDeliveryTolerancePct(tolerancePct != null ? tolerancePct : new BigDecimal("5.00"))
                .paymentTerms(sup.getPaymentTerms())
                .notes(notes)
                .status("PENDING_APPROVAL")
                .createdBy(SecurityUtils.currentUserId())
                .build();

        BigDecimal subtotal = BigDecimal.ZERO;
        for (Map<String, Object> l : lines) {
            Long matId = Long.valueOf(l.get("materialId").toString());
            Material m = materialRepository.findById(matId).orElseThrow(() -> new ResourceNotFoundException("Material", matId));
            BigDecimal qty = new BigDecimal(l.get("orderedQty").toString());
            BigDecimal price = new BigDecimal(l.get("unitPrice").toString());
            if (qty.compareTo(BigDecimal.ZERO) <= 0 || price.compareTo(BigDecimal.ZERO) < 0) {
                throw new BusinessException("Ordered quantity must be positive and unit price cannot be negative");
            }
            BigDecimal lineDiscount = l.get("lineDiscount") != null ? new BigDecimal(l.get("lineDiscount").toString()) : BigDecimal.ZERO;
            BigDecimal lineTotal = qty.multiply(price).subtract(lineDiscount).max(BigDecimal.ZERO).setScale(2, RoundingMode.HALF_UP);
            subtotal = subtotal.add(lineTotal);

            po.getLines().add(PurchaseOrderLine.builder()
                    .purchaseOrder(po)
                    .materialId(matId)
                    .prLineId(l.get("prLineId") != null ? Long.valueOf(l.get("prLineId").toString()) : null)
                    .orderedQty(qty)
                    .uom(l.getOrDefault("uom", m.getUnitOfMeasure()).toString())
                    .unitPrice(price)
                    .lineDiscount(lineDiscount)
                    .lineTotal(lineTotal)
                    .expectedDate(po.getExpectedDeliveryDate())
                    .build());
        }

        po.setSubtotal(subtotal.setScale(2, RoundingMode.HALF_UP));
        BigDecimal taxable = subtotal.subtract(po.getDiscountAmount()).max(BigDecimal.ZERO);
        BigDecimal taxAmt = taxable.multiply(po.getTaxRate()).divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP);
        po.setTaxAmount(taxAmt);
        po.setTotalAmount(taxable.add(taxAmt).add(po.getDeliveryCharge()).setScale(2, RoundingMode.HALF_UP));

        if (requisitionId != null) {
            prRepository.findById(requisitionId).ifPresent(pr -> {
                pr.setStatus("FULLY_ORDERED");
                prRepository.save(pr);
            });
        }

        PurchaseOrder saved = poRepository.save(po);
        notificationService.notifyRole("PROCUREMENT_MANAGER", "PO_APPROVAL", "INFO",
                "PO Pending Approval: " + saved.getPoNumber(),
                "Purchase Order " + saved.getPoNumber() + " (" + saved.getCurrency() + " " + saved.getTotalAmount() + ") requires approval.",
                "PURCHASE_ORDER", saved.getId());
        auditService.log(SecurityUtils.currentUserId(), SecurityUtils.currentUsername(),
                "PO_CREATED", "PURCHASE_ORDER", String.valueOf(saved.getId()), null, saved.getPoNumber());
        return saved;
    }

    @Transactional
    public PurchaseOrder approvePurchaseOrder(Long id) {
        PurchaseOrder po = poRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("PurchaseOrder", id));
        if (!"DRAFT".equals(po.getStatus()) && !"PENDING_APPROVAL".equals(po.getStatus())) {
            throw new BusinessException("PO cannot be approved from status: " + po.getStatus());
        }
        String prev = po.getStatus();
        po.setStatus("APPROVED");
        po.setApprovedBy(SecurityUtils.currentUserId());
        po.setApprovedAt(Instant.now());
        po.setUpdatedAt(Instant.now());
        PurchaseOrder saved = poRepository.save(po);
        auditService.log(SecurityUtils.currentUserId(), SecurityUtils.currentUsername(),
                "PO_APPROVED", "PURCHASE_ORDER", String.valueOf(id), prev, "APPROVED");
        return saved;
    }

    @Transactional
    public PurchaseOrder confirmBySupplier(Long id) {
        PurchaseOrder po = poRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("PurchaseOrder", id));
        if ("CANCELLED".equals(po.getStatus()) || "DRAFT".equals(po.getStatus()) || "PENDING_APPROVAL".equals(po.getStatus())) {
            throw new BusinessException("PO must be APPROVED before supplier confirmation");
        }
        po.setSupplierConfirmed(true);
        po.setSupplierConfirmedAt(Instant.now());
        if ("APPROVED".equals(po.getStatus()) || "SENT".equals(po.getStatus())) {
            po.setStatus("CONFIRMED");
        }
        return poRepository.save(po);
    }

    @Transactional
    public PurchaseOrder cancelPurchaseOrder(Long id) {
        PurchaseOrder po = poRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("PurchaseOrder", id));
        if ("FULLY_RECEIVED".equals(po.getStatus()) || "PARTIALLY_RECEIVED".equals(po.getStatus())) {
            throw new BusinessException("Cannot cancel a Purchase Order that already has goods received");
        }
        String prev = po.getStatus();
        po.setStatus("CANCELLED");
        po.setUpdatedAt(Instant.now());
        auditService.log(SecurityUtils.currentUserId(), SecurityUtils.currentUsername(),
                "PO_CANCELLED", "PURCHASE_ORDER", String.valueOf(id), prev, "CANCELLED");
        return poRepository.save(po);
    }

    public byte[] exportPurchaseOrderPdf(Long id) {
        PurchaseOrder po = poRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("PurchaseOrder", id));
        Supplier sup = supplierRepository.findById(po.getSupplierId()).orElse(null);
        List<List<String>> rows = new ArrayList<>();
        for (PurchaseOrderLine l : po.getLines()) {
            Material m = materialRepository.findById(l.getMaterialId()).orElse(null);
            rows.add(List.of(
                    m != null ? m.getMaterialCode() : String.valueOf(l.getMaterialId()),
                    m != null ? m.getMaterialName() : "Material",
                    l.getOrderedQty() + " " + l.getUom(),
                    l.getReceivedQty() + " " + l.getUom(),
                    po.getCurrency() + " " + l.getUnitPrice(),
                    po.getCurrency() + " " + l.getLineTotal()
            ));
        }
        String sub = String.format("Supplier: %s | Status: %s | Expected: %s | Total: %s %s",
                sup != null ? sup.getCompanyName() : po.getSupplierId(),
                po.getStatus(), po.getExpectedDeliveryDate(), po.getCurrency(), po.getTotalAmount());
        return pdfExportService.generateTableReportPdf(
                "PURCHASE ORDER: " + po.getPoNumber(), sub,
                List.of("Material Code", "Description", "Ordered Qty", "Received Qty", "Unit Price", "Line Total"),
                rows
        );
    }

    public List<SupplierQuotation> listQuotations() {
        return quotationRepository.findAllByOrderByCreatedAtDesc();
    }

    @Transactional
    public SupplierQuotation createQuotation(SupplierQuotation q) {
        if (q.getQuotationNo() == null || q.getQuotationNo().isBlank()) {
            q.setQuotationNo("QT-" + System.currentTimeMillis() % 1000000);
        }
        return quotationRepository.save(q);
    }
}
