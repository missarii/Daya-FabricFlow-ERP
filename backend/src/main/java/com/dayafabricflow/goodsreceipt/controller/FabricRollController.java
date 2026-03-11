package com.dayafabricflow.goodsreceipt.controller;

import com.dayafabricflow.common.api.ApiResponse;
import com.dayafabricflow.common.exception.ResourceNotFoundException;
import com.dayafabricflow.common.util.BarcodeService;
import com.dayafabricflow.goodsreceipt.entity.FabricRoll;
import com.dayafabricflow.goodsreceipt.repository.FabricRollRepository;
import com.dayafabricflow.inventory.repository.InventoryTransactionRepository;
import com.dayafabricflow.material.repository.MaterialRepository;
import com.dayafabricflow.quality.repository.QualityInspectionRepository;
import com.dayafabricflow.supplier.repository.SupplierRepository;
import com.dayafabricflow.warehouse.repository.WarehouseLocationRepository;
import com.dayafabricflow.warehouse.repository.WarehouseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/v1/fabric-rolls")
@RequiredArgsConstructor
public class FabricRollController {

    private final FabricRollRepository rollRepository;
    private final MaterialRepository materialRepository;
    private final SupplierRepository supplierRepository;
    private final WarehouseRepository warehouseRepository;
    private final WarehouseLocationRepository locationRepository;
    private final QualityInspectionRepository inspectionRepository;
    private final InventoryTransactionRepository transactionRepository;
    private final BarcodeService barcodeService;

    @GetMapping
    public ApiResponse<List<FabricRoll>> list() {
        return ApiResponse.ok(rollRepository.findAll());
    }

    @GetMapping("/{id}")
    public ApiResponse<FabricRoll> get(@PathVariable Long id) {
        return ApiResponse.ok(rollRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("FabricRoll", id)));
    }

    @GetMapping("/barcode/{code}")
    public ApiResponse<Map<String, Object>> scanBarcode(@PathVariable String code) {
        FabricRoll roll = rollRepository.findByBarcodeValueIgnoreCase(code)
                .or(() -> rollRepository.findByRollCodeIgnoreCase(code))
                .orElseThrow(() -> new ResourceNotFoundException("FabricRoll barcode", code));
        return ApiResponse.ok(buildTraceability(roll));
    }

    @GetMapping("/{id}/history")
    public ApiResponse<Map<String, Object>> history(@PathVariable Long id) {
        FabricRoll roll = rollRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("FabricRoll", id));
        return ApiResponse.ok(buildTraceability(roll));
    }

    @GetMapping(value = "/{id}/barcode", produces = MediaType.IMAGE_PNG_VALUE)
    public ResponseEntity<byte[]> barcodePng(@PathVariable Long id) {
        FabricRoll roll = rollRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("FabricRoll", id));
        return ResponseEntity.ok(barcodeService.generateCode128Png(roll.getBarcodeValue(), 320, 80));
    }

    @GetMapping(value = "/{id}/qrcode", produces = MediaType.IMAGE_PNG_VALUE)
    public ResponseEntity<byte[]> qrPng(@PathVariable Long id) {
        FabricRoll roll = rollRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("FabricRoll", id));
        return ResponseEntity.ok(barcodeService.generateQrCodePng(roll.getBarcodeValue(), 200));
    }

    private Map<String, Object> buildTraceability(FabricRoll roll) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("roll", roll);
        materialRepository.findById(roll.getMaterialId()).ifPresent(m -> map.put("material", m));
        if (roll.getSupplierId() != null) {
            supplierRepository.findById(roll.getSupplierId()).ifPresent(s -> map.put("supplier", s));
        }
        warehouseRepository.findById(roll.getWarehouseId()).ifPresent(w -> map.put("warehouse", w));
        if (roll.getWarehouseLocationId() != null) {
            locationRepository.findById(roll.getWarehouseLocationId()).ifPresent(l -> map.put("location", l));
        }
        map.put("inspections", inspectionRepository.findByRollIdOrderByCreatedAtDesc(roll.getId()));
        map.put("transactions", transactionRepository.findByRollIdOrderByCreatedAtDesc(roll.getId()));
        return map;
    }
}
