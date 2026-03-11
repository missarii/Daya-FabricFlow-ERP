package com.dayafabricflow.reservation.service;

import com.dayafabricflow.audit.service.AuditService;
import com.dayafabricflow.auth.security.SecurityUtils;
import com.dayafabricflow.common.exception.BusinessException;
import com.dayafabricflow.common.exception.ResourceNotFoundException;
import com.dayafabricflow.goodsreceipt.entity.FabricRoll;
import com.dayafabricflow.goodsreceipt.repository.FabricRollRepository;
import com.dayafabricflow.inventory.service.InventoryService;
import com.dayafabricflow.production.entity.ProductionOrder;
import com.dayafabricflow.production.repository.ProductionOrderRepository;
import com.dayafabricflow.reservation.entity.StockReservation;
import com.dayafabricflow.reservation.repository.StockReservationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.*;

@Service
@RequiredArgsConstructor
public class ReservationService {

    private final StockReservationRepository reservationRepository;
    private final FabricRollRepository rollRepository;
    private final ProductionOrderRepository productionOrderRepository;
    private final InventoryService inventoryService;
    private final AuditService auditService;

    public List<StockReservation> list() {
        return reservationRepository.findAllByOrderByReservedAtDesc();
    }

    /**
     * Recommends compatible fabric rolls grouped by single shade to prevent shade mixing.
     */
    @Transactional(readOnly = true)
    public List<FabricRoll> recommendRolls(Long materialId, Long warehouseId, BigDecimal requiredQty, String preferredShade) {
        return selectRollsForShade(rollRepository.findAllocatableRolls(materialId, warehouseId), requiredQty, preferredShade);
    }

    private List<FabricRoll> selectRollsForShade(List<FabricRoll> candidates, BigDecimal requiredQty, String preferredShade) {
        if (candidates.isEmpty()) return List.of();

        String chosenShade = preferredShade;
        if (chosenShade == null || chosenShade.isBlank()) {
            Map<String, BigDecimal> byShade = new LinkedHashMap<>();
            for (FabricRoll r : candidates) {
                String sh = r.getShadeCode() != null ? r.getShadeCode() : "DEFAULT";
                byShade.merge(sh, r.getFreeLength(), BigDecimal::add);
            }
            chosenShade = byShade.entrySet().stream()
                    .filter(e -> e.getValue().compareTo(requiredQty) >= 0)
                    .min(Map.Entry.comparingByValue())
                    .map(Map.Entry::getKey)
                    .orElse(null);
        }

        List<FabricRoll> selected = new ArrayList<>();
        BigDecimal rem = requiredQty;
        for (FabricRoll r : candidates) {
            if (chosenShade != null && !chosenShade.equals(r.getShadeCode() != null ? r.getShadeCode() : "DEFAULT")) {
                continue;
            }
            selected.add(r);
            rem = rem.subtract(r.getFreeLength());
            if (rem.compareTo(BigDecimal.ZERO) <= 0) break;
        }
        return selected;
    }

    @Transactional
    public List<StockReservation> reserveAuto(Long productionOrderId, Long materialId, Long warehouseId,
                                              BigDecimal requiredQty, String preferredShade, String priority,
                                              List<Long> explicitRollIds) {
        if (requiredQty.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException("Reservation quantity must be positive");
        }
        ProductionOrder po = productionOrderRepository.findById(productionOrderId)
                .orElseThrow(() -> new ResourceNotFoundException("ProductionOrder", productionOrderId));

        inventoryService.reserveStock(materialId, warehouseId, requiredQty);

        List<FabricRoll> rolls;
        if (explicitRollIds != null && !explicitRollIds.isEmpty()) {
            rolls = rollRepository.findAllById(explicitRollIds);
            Set<String> shades = new HashSet<>();
            for (FabricRoll r : rolls) {
                if (!"ACCEPTED".equals(r.getQualityStatus()) && !"CONDITIONAL_ACCEPTANCE".equals(r.getQualityStatus())) {
                    throw new BusinessException("Roll " + r.getRollCode() + " is not QA-accepted and cannot be reserved");
                }
                if (r.getShadeCode() != null) shades.add(r.getShadeCode());
            }
            if (shades.size() > 1) {
                throw new BusinessException("Cannot mix incompatible fabric shades in one allocation: " + shades);
            }
        } else {
            rolls = selectRollsForShade(rollRepository.findAllocatableRollsForUpdate(materialId, warehouseId),
                    requiredQty, preferredShade);
        }

        List<StockReservation> created = new ArrayList<>();
        BigDecimal remaining = requiredQty;
        long seq = System.currentTimeMillis() % 100000;

        if (rolls.isEmpty()) {
            // Non-roll-tracked or bulk material reservation
            created.add(reservationRepository.save(StockReservation.builder()
                    .reservationNo("RES-" + po.getId() + "-" + (++seq))
                    .productionOrderId(productionOrderId)
                    .materialId(materialId)
                    .warehouseId(warehouseId)
                    .shadeCode(preferredShade)
                    .reservedQty(requiredQty)
                    .priority(priority != null ? priority : po.getPriority())
                    .reservedBy(SecurityUtils.currentUserId())
                    .build()));
        } else {
            for (FabricRoll r : rolls) {
                if (remaining.compareTo(BigDecimal.ZERO) <= 0) break;
                BigDecimal free = r.getFreeLength();
                if (free.compareTo(BigDecimal.ZERO) <= 0) continue;
                BigDecimal alloc = remaining.min(free);

                r.setReservedLength(r.getReservedLength().add(alloc));
                r.setStockStatus(r.getReservedLength().compareTo(r.getCurrentLength()) >= 0 ? "RESERVED" : "PARTIALLY_RESERVED");
                r.setUpdatedAt(Instant.now());
                rollRepository.save(r);

                created.add(reservationRepository.save(StockReservation.builder()
                        .reservationNo("RES-" + po.getId() + "-" + r.getId() + "-" + (++seq))
                        .productionOrderId(productionOrderId)
                        .materialId(materialId)
                        .warehouseId(warehouseId)
                        .rollId(r.getId())
                        .shadeCode(r.getShadeCode())
                        .reservedQty(alloc)
                        .priority(priority != null ? priority : po.getPriority())
                        .reservedBy(SecurityUtils.currentUserId())
                        .build()));
                remaining = remaining.subtract(alloc);
            }
            if (remaining.compareTo(BigDecimal.ZERO) > 0) {
                throw new BusinessException("Insufficient compatible same-shade rolls to satisfy " + requiredQty + ". Shortfall: " + remaining);
            }
        }

        po.getRequirements().stream()
                .filter(req -> req.getMaterialId().equals(materialId))
                .findFirst()
                .ifPresent(req -> req.setReservedQty(req.getReservedQty().add(requiredQty)));
        if ("PLANNED".equals(po.getStatus())) {
            po.setStatus("MATERIALS_RESERVED");
        }
        productionOrderRepository.save(po);

        auditService.log(SecurityUtils.currentUserId(), SecurityUtils.currentUsername(),
                "STOCK_RESERVED", "PRODUCTION_ORDER", String.valueOf(productionOrderId), null,
                "Material=" + materialId + " Qty=" + requiredQty);
        return created;
    }

    @Transactional
    public StockReservation releaseReservation(Long id) {
        StockReservation res = reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("StockReservation", id));
        if (!"ACTIVE".equals(res.getStatus()) && !"PARTIALLY_ISSUED".equals(res.getStatus())) {
            throw new BusinessException("Reservation is already " + res.getStatus());
        }
        BigDecimal unused = res.getReservedQty().subtract(res.getIssuedQty()).max(BigDecimal.ZERO);
        if (unused.compareTo(BigDecimal.ZERO) > 0) {
            inventoryService.unreserveStock(res.getMaterialId(), res.getWarehouseId(), unused);
            if (res.getRollId() != null) {
                rollRepository.findById(res.getRollId()).ifPresent(r -> {
                    r.setReservedLength(r.getReservedLength().subtract(unused).max(BigDecimal.ZERO));
                    r.setStockStatus(r.getReservedLength().compareTo(BigDecimal.ZERO) > 0 ? "PARTIALLY_RESERVED" : "AVAILABLE");
                    rollRepository.save(r);
                });
            }
        }
        res.setStatus("RELEASED");
        res.setReleasedAt(Instant.now());
        return reservationRepository.save(res);
    }
}
