package com.dayafabricflow;

import com.dayafabricflow.audit.service.AuditService;
import com.dayafabricflow.common.exception.BusinessException;
import com.dayafabricflow.goodsreceipt.entity.FabricRoll;
import com.dayafabricflow.goodsreceipt.repository.FabricRollRepository;
import com.dayafabricflow.inventory.entity.InventoryBalance;
import com.dayafabricflow.inventory.service.InventoryService;
import com.dayafabricflow.material.entity.UnitConversion;
import com.dayafabricflow.material.repository.MaterialCategoryRepository;
import com.dayafabricflow.material.repository.MaterialRepository;
import com.dayafabricflow.material.repository.UnitConversionRepository;
import com.dayafabricflow.material.repository.UnitOfMeasureRepository;
import com.dayafabricflow.material.service.MaterialService;
import com.dayafabricflow.production.entity.ProductionOrder;
import com.dayafabricflow.production.repository.*;
import com.dayafabricflow.production.service.ProductionService;
import com.dayafabricflow.reservation.repository.StockReservationRepository;
import com.dayafabricflow.reservation.service.ReservationService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class InventoryBusinessRulesTest {

    @Mock private MaterialRepository materialRepository;
    @Mock private MaterialCategoryRepository categoryRepository;
    @Mock private UnitOfMeasureRepository uomRepository;
    @Mock private UnitConversionRepository conversionRepository;
    @Mock private AuditService auditService;

    @InjectMocks private MaterialService materialService;

    @Mock private StockReservationRepository reservationRepository;
    @Mock private FabricRollRepository rollRepository;
    @Mock private ProductionOrderRepository productionOrderRepository;
    @Mock private InventoryService inventoryService;

    @InjectMocks private ReservationService reservationService;

    @Mock private MaterialIssueRepository issueRepository;
    @Mock private MaterialReturnRepository returnRepository;
    @Mock private MaterialConsumptionRepository consumptionRepository;

    @InjectMocks private ProductionService productionService;

    @Test
    void availableStockEquationSubtractsReservedQuarantinedAndDamaged() {
        InventoryBalance bal = InventoryBalance.builder()
                .physicalQty(new BigDecimal("10000"))
                .reservedQty(new BigDecimal("2000"))
                .quarantinedQty(new BigDecimal("500"))
                .damagedQty(new BigDecimal("100"))
                .build();

        bal.recomputeAvailable();

        assertThat(bal.getAvailableQty()).isEqualByComparingTo("7400");
    }

    @Test
    void reorderPointMatchesDailyUsageTimesLeadTimePlusSafetyStock() {
        BigDecimal rop = materialService.calculateReorderPoint(
                new BigDecimal("100"), 10, new BigDecimal("500"));
        assertThat(rop).isEqualByComparingTo("1500.000");
    }

    @Test
    void uomConversionConvertsMetresToYards() {
        when(conversionRepository.findByFromUomIgnoreCaseAndToUomIgnoreCase("M", "YD"))
                .thenReturn(Optional.of(UnitConversion.builder()
                        .fromUom("M").toUom("YD").factor(new BigDecimal("1.093613")).build()));

        BigDecimal yards = materialService.convertUom(new BigDecimal("100"), "M", "YD");
        assertThat(yards).isEqualByComparingTo("109.3613");
    }

    @Test
    void reservationRejectsIncompatibleMixedFabricShades() {
        ProductionOrder po = ProductionOrder.builder().id(1L).orderNumber("PROD-1").priority("HIGH").build();
        when(productionOrderRepository.findById(1L)).thenReturn(Optional.of(po));

        FabricRoll rollA = FabricRoll.builder().id(10L).rollCode("R1").shadeCode("NVY-A1")
                .qualityStatus("ACCEPTED").currentLength(new BigDecimal("500")).build();
        FabricRoll rollB = FabricRoll.builder().id(11L).rollCode("R2").shadeCode("NVY-B9")
                .qualityStatus("ACCEPTED").currentLength(new BigDecimal("500")).build();

        when(rollRepository.findAllById(List.of(10L, 11L))).thenReturn(List.of(rollA, rollB));

        assertThatThrownBy(() -> reservationService.reserveAuto(
                1L, 1L, 1L, new BigDecimal("1000"), null, "HIGH", List.of(10L, 11L)))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("mix incompatible fabric shades");
    }

    @Test
    void productionConsumptionRequiresExactReconciliationWithIssuedQty() {
        assertThatThrownBy(() -> productionService.recordConsumption(
                1L, 1L, 1L,
                new BigDecimal("3050"),
                new BigDecimal("2950"),
                new BigDecimal("50"),
                new BigDecimal("20"),
                "Trimming"))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("Reconciliation error");
    }
}
