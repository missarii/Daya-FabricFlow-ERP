package com.dayafabricflow.reservation.controller;

import com.dayafabricflow.common.api.ApiResponse;
import com.dayafabricflow.goodsreceipt.entity.FabricRoll;
import com.dayafabricflow.reservation.entity.StockReservation;
import com.dayafabricflow.reservation.service.ReservationService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/v1/reservations")
@RequiredArgsConstructor
public class ReservationController {

    private final ReservationService reservationService;

    public record ReserveRequest(Long productionOrderId, Long materialId, Long warehouseId,
                                 BigDecimal requiredQty, String preferredShade, String priority,
                                 List<Long> explicitRollIds) {}

    @GetMapping
    public ApiResponse<List<StockReservation>> list() {
        return ApiResponse.ok(reservationService.list());
    }

    @GetMapping("/recommend")
    public ApiResponse<List<FabricRoll>> recommend(@RequestParam Long materialId,
                                                   @RequestParam Long warehouseId,
                                                   @RequestParam BigDecimal requiredQty,
                                                   @RequestParam(required = false) String preferredShade) {
        return ApiResponse.ok(reservationService.recommendRolls(materialId, warehouseId, requiredQty, preferredShade));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('PRODUCTION_RESERVE')")
    public ApiResponse<List<StockReservation>> reserve(@RequestBody ReserveRequest req) {
        return ApiResponse.ok("Materials reserved", reservationService.reserveAuto(
                req.productionOrderId(), req.materialId(), req.warehouseId(),
                req.requiredQty(), req.preferredShade(), req.priority(), req.explicitRollIds()));
    }

    @PostMapping("/{id}/release")
    @PreAuthorize("hasAuthority('PRODUCTION_RESERVE')")
    public ApiResponse<StockReservation> release(@PathVariable Long id) {
        return ApiResponse.ok("Reservation released", reservationService.releaseReservation(id));
    }
}
