package com.dayafabricflow.warehouse.controller;

import com.dayafabricflow.audit.service.AuditService;
import com.dayafabricflow.auth.security.SecurityUtils;
import com.dayafabricflow.common.api.ApiResponse;
import com.dayafabricflow.common.exception.ResourceNotFoundException;
import com.dayafabricflow.goodsreceipt.entity.FabricRoll;
import com.dayafabricflow.goodsreceipt.repository.FabricRollRepository;
import com.dayafabricflow.warehouse.entity.Warehouse;
import com.dayafabricflow.warehouse.entity.WarehouseLocation;
import com.dayafabricflow.warehouse.repository.WarehouseLocationRepository;
import com.dayafabricflow.warehouse.repository.WarehouseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@RestController
@RequestMapping("/api/v1/warehouses")
@RequiredArgsConstructor
public class WarehouseController {

    private final WarehouseRepository warehouseRepository;
    private final WarehouseLocationRepository locationRepository;
    private final FabricRollRepository rollRepository;
    private final AuditService auditService;

    @GetMapping
    public ApiResponse<List<Warehouse>> list() {
        return ApiResponse.ok(warehouseRepository.findAll());
    }

    @PostMapping
    @PreAuthorize("hasAuthority('WAREHOUSE_MANAGE')")
    public ApiResponse<Warehouse> create(@RequestBody Warehouse wh) {
        return ApiResponse.ok("Warehouse created", warehouseRepository.save(wh));
    }

    @GetMapping("/{id}/locations")
    public ApiResponse<List<WarehouseLocation>> locations(@PathVariable Long id) {
        return ApiResponse.ok(locationRepository.findByWarehouseId(id));
    }

    @GetMapping("/locations")
    public ApiResponse<List<WarehouseLocation>> allLocations() {
        return ApiResponse.ok(locationRepository.findAll());
    }

    @PostMapping("/{id}/locations")
    @PreAuthorize("hasAuthority('WAREHOUSE_MANAGE')")
    public ApiResponse<WarehouseLocation> addLocation(@PathVariable Long id, @RequestBody WarehouseLocation loc) {
        Warehouse wh = warehouseRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Warehouse", id));
        loc.setWarehouseId(id);
        if (loc.getLocationCode() == null || loc.getLocationCode().isBlank()) {
            loc.setLocationCode(String.format("%s-%s-%s-%s-%s-%s",
                    wh.getWarehouseCode(), loc.getZoneCode(), loc.getAisleCode(),
                    loc.getRackCode(), loc.getShelfCode(), loc.getBinCode()));
        }
        return ApiResponse.ok("Location created", locationRepository.save(loc));
    }

    @PostMapping("/put-away")
    @PreAuthorize("hasAuthority('WAREHOUSE_MANAGE')")
    public ApiResponse<FabricRoll> putAway(@RequestParam Long rollId, @RequestParam Long locationId) {
        FabricRoll roll = rollRepository.findById(rollId).orElseThrow(() -> new ResourceNotFoundException("FabricRoll", rollId));
        WarehouseLocation loc = locationRepository.findById(locationId).orElseThrow(() -> new ResourceNotFoundException("WarehouseLocation", locationId));

        if (roll.getWarehouseLocationId() != null) {
            locationRepository.findById(roll.getWarehouseLocationId()).ifPresent(old -> {
                old.setOccupiedQty(old.getOccupiedQty().subtract(roll.getCurrentLength()).max(BigDecimal.ZERO));
                locationRepository.save(old);
            });
        }

        loc.setOccupiedQty(loc.getOccupiedQty().add(roll.getCurrentLength()));
        locationRepository.save(loc);

        roll.setWarehouseId(loc.getWarehouseId());
        roll.setWarehouseLocationId(loc.getId());
        roll.setUpdatedAt(Instant.now());
        FabricRoll saved = rollRepository.save(roll);

        auditService.log(SecurityUtils.currentUserId(), SecurityUtils.currentUsername(),
                "ROLL_PUT_AWAY", "FABRIC_ROLL", String.valueOf(rollId), null, loc.getLocationCode());
        return ApiResponse.ok("Roll placed in " + loc.getLocationCode(), saved);
    }
}
