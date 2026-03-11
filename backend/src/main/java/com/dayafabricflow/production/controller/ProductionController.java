package com.dayafabricflow.production.controller;

import com.dayafabricflow.common.api.ApiResponse;
import com.dayafabricflow.production.entity.*;
import com.dayafabricflow.production.service.ProductionService;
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
public class ProductionController {

    private final ProductionService productionService;

    public record CreateProdOrderRequest(String styleCode, String productName, String customerName,
                                         int targetQty, String priority, LocalDate dueDate,
                                         List<Map<String, Object>> requirements) {}

    public record IssueMaterialRequest(Long productionOrderId, Long warehouseId, String receivedByProd,
                                       String notes, List<Map<String, Object>> lines) {}

    public record ReturnMaterialRequest(Long issueId, Long productionOrderId, Long materialId, Long rollId,
                                        Long warehouseId, BigDecimal returnedQty, String returnReason) {}

    public record ConsumptionRequest(Long productionOrderId, Long materialId, Long rollId,
                                     BigDecimal issuedQty, BigDecimal actualConsumedQty,
                                     BigDecimal returnedQty, BigDecimal wastageQty, String wastageReason) {}

    @GetMapping("/production-orders")
    public ApiResponse<List<ProductionOrder>> listOrders() {
        return ApiResponse.ok(productionService.listOrders());
    }

    @PostMapping("/production-orders")
    @PreAuthorize("hasAuthority('PRODUCTION_RESERVE')")
    public ApiResponse<ProductionOrder> createOrder(@RequestBody CreateProdOrderRequest req) {
        return ApiResponse.ok("Production order created", productionService.createOrder(
                req.styleCode(), req.productName(), req.customerName(), req.targetQty(),
                req.priority(), req.dueDate(), req.requirements()));
    }

    @GetMapping("/production-orders/{id}/materials")
    public ApiResponse<ProductionOrder> orderMaterials(@PathVariable Long id) {
        return ApiResponse.ok(productionService.getOrder(id));
    }

    @GetMapping("/material-issues")
    public ApiResponse<List<MaterialIssue>> listIssues() {
        return ApiResponse.ok(productionService.listIssues());
    }

    @PostMapping("/material-issues")
    @PreAuthorize("hasAuthority('PRODUCTION_ISSUE')")
    public ApiResponse<MaterialIssue> issue(@RequestBody IssueMaterialRequest req) {
        return ApiResponse.ok("Materials issued to production", productionService.issueMaterials(
                req.productionOrderId(), req.warehouseId(), req.receivedByProd(), req.notes(), req.lines()));
    }

    @GetMapping("/material-issues/{id}/pdf")
    public ResponseEntity<byte[]> issuePdf(@PathVariable Long id) {
        byte[] pdf = productionService.exportIssueNotePdf(id);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=IssueNote-" + id + ".pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdf);
    }

    @GetMapping("/material-returns")
    public ApiResponse<List<MaterialReturn>> listReturns() {
        return ApiResponse.ok(productionService.listReturns());
    }

    @PostMapping("/material-returns")
    @PreAuthorize("hasAuthority('PRODUCTION_ISSUE')")
    public ApiResponse<MaterialReturn> returnMat(@RequestBody ReturnMaterialRequest req) {
        return ApiResponse.ok("Material return recorded", productionService.returnMaterial(
                req.issueId(), req.productionOrderId(), req.materialId(), req.rollId(),
                req.warehouseId(), req.returnedQty(), req.returnReason()));
    }

    @GetMapping("/material-consumption")
    public ApiResponse<List<MaterialConsumption>> listConsumption() {
        return ApiResponse.ok(productionService.listConsumptions());
    }

    @PostMapping("/material-consumption")
    @PreAuthorize("hasAuthority('PRODUCTION_ISSUE')")
    public ApiResponse<MaterialConsumption> recordConsumption(@RequestBody ConsumptionRequest req) {
        return ApiResponse.ok("Consumption & wastage reconciled", productionService.recordConsumption(
                req.productionOrderId(), req.materialId(), req.rollId(), req.issuedQty(),
                req.actualConsumedQty(), req.returnedQty(), req.wastageQty(), req.wastageReason()));
    }
}
