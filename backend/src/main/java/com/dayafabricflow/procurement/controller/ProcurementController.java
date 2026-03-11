package com.dayafabricflow.procurement.controller;

import com.dayafabricflow.common.api.ApiResponse;
import com.dayafabricflow.procurement.entity.PurchaseOrder;
import com.dayafabricflow.procurement.entity.PurchaseRequisition;
import com.dayafabricflow.procurement.entity.SupplierQuotation;
import com.dayafabricflow.procurement.service.ProcurementService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class ProcurementController {

    private final ProcurementService procurementService;

    public record CreatePrRequest(String requestingDepartment, String productionRef, LocalDate requiredDate,
                                  String priority, String notes, List<Map<String, Object>> lines) {}

    public record CreatePoRequest(Long supplierId, Long requisitionId, Long deliveryWarehouseId,
                                  LocalDate expectedDeliveryDate, String currency, BigDecimal taxRate,
                                  BigDecimal discountAmount, BigDecimal deliveryCharge,
                                  BigDecimal overDeliveryTolerancePct, String notes, List<Map<String, Object>> lines) {}

    @GetMapping("/purchase-requisitions")
    public ApiResponse<List<PurchaseRequisition>> listRequisitions() {
        return ApiResponse.ok(procurementService.listRequisitions());
    }

    @PostMapping("/purchase-requisitions")
    @PreAuthorize("hasAuthority('PR_CREATE')")
    public ApiResponse<PurchaseRequisition> createPr(@RequestBody CreatePrRequest req) {
        return ApiResponse.ok("Requisition created", procurementService.createRequisition(
                req.requestingDepartment(), req.productionRef(), req.requiredDate(), req.priority(), req.notes(), req.lines()));
    }

    @PostMapping("/purchase-requisitions/{id}/submit")
    @PreAuthorize("hasAuthority('PR_CREATE')")
    public ApiResponse<PurchaseRequisition> submitPr(@PathVariable Long id) {
        return ApiResponse.ok("Requisition submitted", procurementService.submitRequisition(id));
    }

    @PostMapping("/purchase-requisitions/{id}/approve")
    @PreAuthorize("hasAuthority('PR_APPROVE')")
    public ApiResponse<PurchaseRequisition> approvePr(@PathVariable Long id,
                                                      @RequestParam(defaultValue = "true") boolean approve,
                                                      @RequestParam(required = false) String reason) {
        return ApiResponse.ok(approve ? "Requisition approved" : "Requisition rejected",
                procurementService.approveRequisition(id, approve, reason));
    }

    @GetMapping("/purchase-orders")
    public ApiResponse<List<PurchaseOrder>> listOrders() {
        return ApiResponse.ok(procurementService.listOrders());
    }

    @PostMapping("/purchase-orders")
    @PreAuthorize("hasAuthority('PO_CREATE')")
    public ApiResponse<PurchaseOrder> createPo(@RequestBody CreatePoRequest req) {
        return ApiResponse.ok("Purchase Order created", procurementService.createPurchaseOrder(
                req.supplierId(), req.requisitionId(), req.deliveryWarehouseId(), req.expectedDeliveryDate(),
                req.currency(), req.taxRate(), req.discountAmount(), req.deliveryCharge(),
                req.overDeliveryTolerancePct(), req.notes(), req.lines()));
    }

    @PostMapping("/purchase-orders/{id}/approve")
    @PreAuthorize("hasAuthority('PO_APPROVE')")
    public ApiResponse<PurchaseOrder> approvePo(@PathVariable Long id) {
        return ApiResponse.ok("Purchase Order approved", procurementService.approvePurchaseOrder(id));
    }

    @PostMapping("/purchase-orders/{id}/confirm")
    @PreAuthorize("hasAuthority('PO_CREATE')")
    public ApiResponse<PurchaseOrder> confirmPo(@PathVariable Long id) {
        return ApiResponse.ok("Supplier confirmation recorded", procurementService.confirmBySupplier(id));
    }

    @PostMapping("/purchase-orders/{id}/cancel")
    @PreAuthorize("hasAuthority('PO_APPROVE')")
    public ApiResponse<PurchaseOrder> cancelPo(@PathVariable Long id) {
        return ApiResponse.ok("Purchase Order cancelled", procurementService.cancelPurchaseOrder(id));
    }

    @GetMapping("/purchase-orders/{id}/pdf")
    public ResponseEntity<byte[]> poPdf(@PathVariable Long id) {
        byte[] pdf = procurementService.exportPurchaseOrderPdf(id);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=PO-" + id + ".pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdf);
    }

    @GetMapping("/quotations")
    public ApiResponse<List<SupplierQuotation>> listQuotations() {
        return ApiResponse.ok(procurementService.listQuotations());
    }

    @PostMapping("/quotations")
    @PreAuthorize("hasAuthority('PO_CREATE')")
    public ApiResponse<SupplierQuotation> createQuotation(@RequestBody SupplierQuotation q) {
        return ApiResponse.ok("Quotation recorded", procurementService.createQuotation(q));
    }
}
