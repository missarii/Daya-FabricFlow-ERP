package com.dayafabricflow.inventory.controller;

import com.dayafabricflow.common.api.ApiResponse;
import com.dayafabricflow.inventory.entity.*;
import com.dayafabricflow.inventory.service.InventoryService;
import com.dayafabricflow.material.entity.Material;
import com.dayafabricflow.material.repository.MaterialRepository;
import com.dayafabricflow.warehouse.entity.Warehouse;
import com.dayafabricflow.warehouse.repository.WarehouseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.*;

@RestController
@RequestMapping("/api/v1/inventory")
@RequiredArgsConstructor
public class InventoryController {

    private final InventoryService inventoryService;
    private final MaterialRepository materialRepository;
    private final WarehouseRepository warehouseRepository;

    @GetMapping("/balances")
    public ApiResponse<List<Map<String, Object>>> balances() {
        Map<Long, Material> mats = new HashMap<>();
        materialRepository.findAll().forEach(m -> mats.put(m.getId(), m));
        Map<Long, Warehouse> whs = new HashMap<>();
        warehouseRepository.findAll().forEach(w -> whs.put(w.getId(), w));

        List<Map<String, Object>> result = new ArrayList<>();
        for (InventoryBalance b : inventoryService.getAllBalances()) {
            Material m = mats.get(b.getMaterialId());
            Warehouse w = whs.get(b.getWarehouseId());
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("balanceId", b.getId());
            row.put("materialId", b.getMaterialId());
            row.put("materialCode", m != null ? m.getMaterialCode() : "");
            row.put("materialName", m != null ? m.getMaterialName() : "");
            row.put("color", m != null ? m.getColor() : "");
            row.put("uom", m != null ? m.getUnitOfMeasure() : "");
            row.put("reorderLevel", m != null ? m.getReorderLevel() : BigDecimal.ZERO);
            row.put("safetyStock", m != null ? m.getSafetyStock() : BigDecimal.ZERO);
            row.put("warehouseId", b.getWarehouseId());
            row.put("warehouseCode", w != null ? w.getWarehouseCode() : "");
            row.put("warehouseName", w != null ? w.getWarehouseName() : "");
            row.put("physicalQty", b.getPhysicalQty());
            row.put("availableQty", b.getAvailableQty());
            row.put("reservedQty", b.getReservedQty());
            row.put("quarantinedQty", b.getQuarantinedQty());
            row.put("damagedQty", b.getDamagedQty());
            row.put("issuedQty", b.getIssuedQty());
            row.put("inTransitQty", b.getInTransitQty());
            row.put("avgUnitCost", b.getAvgUnitCost());
            row.put("inventoryValue", b.getPhysicalQty().multiply(b.getAvgUnitCost()));
            result.add(row);
        }
        return ApiResponse.ok(result);
    }

    @GetMapping("/available")
    public ApiResponse<BigDecimal> available(@RequestParam Long materialId, @RequestParam Long warehouseId) {
        return ApiResponse.ok(inventoryService.getAllBalances().stream()
                .filter(b -> b.getMaterialId().equals(materialId) && b.getWarehouseId().equals(warehouseId))
                .map(InventoryBalance::getAvailableQty)
                .findFirst().orElse(BigDecimal.ZERO));
    }

    @GetMapping("/transactions")
    public ApiResponse<List<InventoryTransaction>> transactions() {
        return ApiResponse.ok(inventoryService.getRecentTransactions());
    }

    @GetMapping("/low-stock")
    public ApiResponse<List<Map<String, Object>>> lowStock() {
        List<Map<String, Object>> all = balances().getData();
        List<Map<String, Object>> low = all.stream()
                .filter(r -> ((BigDecimal) r.get("availableQty")).compareTo((BigDecimal) r.get("reorderLevel")) <= 0)
                .toList();
        return ApiResponse.ok(low);
    }

    @GetMapping("/adjustments")
    public ApiResponse<List<StockAdjustment>> adjustments() {
        return ApiResponse.ok(inventoryService.getAdjustments());
    }

    public record AdjustmentRequest(Long warehouseId, Long materialId, Long rollId, String adjustmentType,
                                    BigDecimal quantityDelta, String reason) {}

    @PostMapping("/adjustments")
    @PreAuthorize("hasAuthority('INVENTORY_ADJUST')")
    public ApiResponse<StockAdjustment> requestAdjustment(@RequestBody AdjustmentRequest req) {
        return ApiResponse.ok("Adjustment requested", inventoryService.requestAdjustment(
                req.warehouseId(), req.materialId(), req.rollId(), req.adjustmentType(), req.quantityDelta(), req.reason()));
    }

    @PostMapping("/adjustments/{id}/approve")
    @PreAuthorize("hasAuthority('INVENTORY_ADJUST')")
    public ApiResponse<StockAdjustment> approveAdjustment(@PathVariable Long id) {
        return ApiResponse.ok("Adjustment approved", inventoryService.approveAdjustment(id));
    }

    @GetMapping("/transfers")
    public ApiResponse<List<StockTransfer>> transfers() {
        return ApiResponse.ok(inventoryService.getTransfers());
    }

    public record TransferRequest(Long fromWarehouseId, Long toWarehouseId, String notes, List<Map<String, Object>> lines) {}

    @PostMapping("/transfers")
    @PreAuthorize("hasAuthority('INVENTORY_TRANSFER')")
    public ApiResponse<StockTransfer> createTransfer(@RequestBody TransferRequest req) {
        return ApiResponse.ok("Transfer created", inventoryService.createTransfer(
                req.fromWarehouseId(), req.toWarehouseId(), req.notes(), req.lines()));
    }

    @PostMapping("/transfers/{id}/approve")
    @PreAuthorize("hasAuthority('INVENTORY_TRANSFER')")
    public ApiResponse<StockTransfer> approveTransfer(@PathVariable Long id) {
        return ApiResponse.ok("Transfer approved", inventoryService.approveTransfer(id));
    }

    @PostMapping("/transfers/{id}/dispatch")
    @PreAuthorize("hasAuthority('INVENTORY_TRANSFER')")
    public ApiResponse<StockTransfer> dispatchTransfer(@PathVariable Long id) {
        return ApiResponse.ok("Transfer dispatched (IN_TRANSIT)", inventoryService.dispatchTransfer(id));
    }

    @PostMapping("/transfers/{id}/receive")
    @PreAuthorize("hasAuthority('INVENTORY_TRANSFER')")
    public ApiResponse<StockTransfer> receiveTransfer(@PathVariable Long id) {
        return ApiResponse.ok("Transfer received", inventoryService.receiveTransfer(id));
    }

    @GetMapping("/cycle-counts")
    public ApiResponse<List<StockCount>> cycleCounts() {
        return ApiResponse.ok(inventoryService.getCycleCounts());
    }

    public record CycleCountRequest(Long warehouseId, String notes, List<Map<String, Object>> lines) {}

    @PostMapping("/cycle-counts")
    @PreAuthorize("hasAuthority('WAREHOUSE_MANAGE')")
    public ApiResponse<StockCount> recordCycleCount(@RequestBody CycleCountRequest req) {
        return ApiResponse.ok("Cycle count recorded", inventoryService.recordCycleCount(req.warehouseId(), req.notes(), req.lines()));
    }
}
