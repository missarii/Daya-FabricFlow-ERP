package com.dayafabricflow.common.config;

import com.dayafabricflow.audit.entity.AuditLog;
import com.dayafabricflow.audit.repository.AuditLogRepository;
import com.dayafabricflow.auth.entity.Role;
import com.dayafabricflow.auth.entity.User;
import com.dayafabricflow.auth.repository.RoleRepository;
import com.dayafabricflow.auth.repository.UserRepository;
import com.dayafabricflow.goodsreceipt.entity.*;
import com.dayafabricflow.goodsreceipt.repository.*;
import com.dayafabricflow.inventory.entity.InventoryBalance;
import com.dayafabricflow.inventory.entity.InventoryTransaction;
import com.dayafabricflow.inventory.repository.InventoryBalanceRepository;
import com.dayafabricflow.inventory.repository.InventoryTransactionRepository;
import com.dayafabricflow.material.entity.Material;
import com.dayafabricflow.material.entity.MaterialCategory;
import com.dayafabricflow.material.repository.MaterialCategoryRepository;
import com.dayafabricflow.material.repository.MaterialRepository;
import com.dayafabricflow.notification.entity.Notification;
import com.dayafabricflow.notification.repository.NotificationRepository;
import com.dayafabricflow.procurement.entity.*;
import com.dayafabricflow.procurement.repository.*;
import com.dayafabricflow.production.entity.MaterialRequirement;
import com.dayafabricflow.production.entity.ProductionOrder;
import com.dayafabricflow.production.repository.ProductionOrderRepository;
import com.dayafabricflow.quality.entity.QualityInspection;
import com.dayafabricflow.quality.repository.QualityInspectionRepository;
import com.dayafabricflow.supplier.entity.Supplier;
import com.dayafabricflow.supplier.entity.SupplierPerformance;
import com.dayafabricflow.supplier.repository.SupplierPerformanceRepository;
import com.dayafabricflow.supplier.repository.SupplierRepository;
import com.dayafabricflow.warehouse.entity.Warehouse;
import com.dayafabricflow.warehouse.entity.WarehouseLocation;
import com.dayafabricflow.warehouse.repository.WarehouseLocationRepository;
import com.dayafabricflow.warehouse.repository.WarehouseRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;

@Slf4j
@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final SupplierRepository supplierRepository;
    private final SupplierPerformanceRepository performanceRepository;
    private final MaterialCategoryRepository categoryRepository;
    private final MaterialRepository materialRepository;
    private final WarehouseRepository warehouseRepository;
    private final WarehouseLocationRepository locationRepository;
    private final InventoryBalanceRepository balanceRepository;
    private final InventoryTransactionRepository transactionRepository;
    private final PurchaseRequisitionRepository prRepository;
    private final PurchaseOrderRepository poRepository;
    private final GoodsReceiptRepository grnRepository;
    private final MaterialBatchRepository batchRepository;
    private final FabricRollRepository rollRepository;
    private final QualityInspectionRepository inspectionRepository;
    private final ProductionOrderRepository productionOrderRepository;
    private final NotificationRepository notificationRepository;
    private final AuditLogRepository auditLogRepository;

    @Override
    @Transactional
    public void run(String... args) {
        if (userRepository.count() > 0) {
            return;
        }
        log.info("Seeding Daya FabricFlow ERP enterprise demonstration dataset...");
        String demoHash = passwordEncoder.encode("Daya@2026!");
        // Demonstration window: 01-Dec-2024 to 31-Jan-2026
        LocalDate refDate = LocalDate.of(2025, 6, 1);

        User admin = seedUser("admin", "admin@dayafabricflow.com", "Kamal Perera", "IT & ERP Administration", "SYSTEM_ADMIN", demoHash);
        seedUser("erp.manager", "erp@dayafabricflow.com", "Nimali Fernando", "Enterprise Operations", "ERP_MANAGER", demoHash);
        seedUser("proc.manager", "proc.mgr@dayafabricflow.com", "Ruwan Jayawardena", "Procurement", "PROCUREMENT_MANAGER", demoHash);
        seedUser("proc.officer", "proc.off@dayafabricflow.com", "Tharindu Silva", "Procurement", "PROCUREMENT_OFFICER", demoHash);
        seedUser("wh.manager", "wh.mgr@dayafabricflow.com", "Saman Kumara", "Warehouse Operations", "WAREHOUSE_MANAGER", demoHash);
        seedUser("wh.officer", "wh.off@dayafabricflow.com", "Dilani Wijesinghe", "Warehouse Operations", "WAREHOUSE_OFFICER", demoHash);
        seedUser("qa.inspector", "qa@dayafabricflow.com", "Hasitha Bandara", "Quality Assurance", "QUALITY_INSPECTOR", demoHash);
        seedUser("prod.manager", "prod@dayafabricflow.com", "Chaminda Ratnayake", "Production Planning", "PRODUCTION_MANAGER", demoHash);
        seedUser("finance", "finance@dayafabricflow.com", "Anusha De Silva", "Finance & Costing", "FINANCE_OFFICER", demoHash);
        seedUser("auditor", "auditor@dayafabricflow.com", "Mahesh Gunasekara", "Internal Audit", "AUDITOR", demoHash);

        // Warehouses + 7-level Locations
        Warehouse wh1 = warehouseRepository.save(Warehouse.builder()
                .warehouseCode("WH-001").warehouseName("Katunayake Main Fabric Hub")
                .address("EPZ Phase II, Katunayake").city("Negombo")
                .totalCapacity(new BigDecimal("150000")).capacityUom("M").build());
        Warehouse wh2 = warehouseRepository.save(Warehouse.builder()
                .warehouseCode("WH-002").warehouseName("Biyagama Accessories & Staging Store")
                .address("Biyagama Export Zone").city("Gampaha")
                .totalCapacity(new BigDecimal("80000")).capacityUom("M").build());

        WarehouseLocation loc1 = locationRepository.save(WarehouseLocation.builder()
                .warehouseId(wh1.getId()).locationCode("WH-001-FAB-A-01-R05-S03-B012")
                .zoneCode("FABRIC-A").aisleCode("A-01").rackCode("R-05").shelfCode("S-03").binCode("B-012")
                .maxCapacity(new BigDecimal("10000")).occupiedQty(new BigDecimal("4000")).locationType("STANDARD").build());
        WarehouseLocation loc2 = locationRepository.save(WarehouseLocation.builder()
                .warehouseId(wh1.getId()).locationCode("WH-001-FAB-B-02-R01-S01-B004")
                .zoneCode("FABRIC-B").aisleCode("A-02").rackCode("R-01").shelfCode("S-01").binCode("B-004")
                .maxCapacity(new BigDecimal("8000")).occupiedQty(new BigDecimal("2500")).locationType("STANDARD").build());
        WarehouseLocation locQuar = locationRepository.save(WarehouseLocation.builder()
                .warehouseId(wh1.getId()).locationCode("WH-001-QA-Q01-R01-S01-B001")
                .zoneCode("QA-HOLD").aisleCode("Q-01").rackCode("R-01").shelfCode("S-01").binCode("B-001")
                .maxCapacity(new BigDecimal("5000")).occupiedQty(new BigDecimal("500")).locationType("QUARANTINE").build());
        locationRepository.save(WarehouseLocation.builder()
                .warehouseId(wh2.getId()).locationCode("WH-002-ACC-C-01-R02-S02-B008")
                .zoneCode("ACC-C").aisleCode("C-01").rackCode("R-02").shelfCode("S-02").binCode("B-008")
                .maxCapacity(new BigDecimal("50000")).occupiedQty(new BigDecimal("12000")).locationType("STANDARD").build());

        // Suppliers
        Supplier sup1 = supplierRepository.save(Supplier.builder()
                .supplierCode("SUP-001").companyName("ABC Textile Manufacturing Ltd.")
                .registrationNumber("REG-LK-88412").taxId("VAT-992104").address("No. 42 Industrial Park")
                .city("Colombo").country("Sri Lanka").contactPerson("Sanjaya Wickramasinghe")
                .email("orders@abctextile.lk").telephone("+94-11-2345678").paymentTerms("NET_30")
                .currency("USD").supplierCategory("Woven & Cotton Fabrics").leadTimeDays(10)
                .approvalStatus("APPROVED").status("ACTIVE").approvedBy(admin.getId()).approvedAt(Instant.now()).build());
        Supplier sup2 = supplierRepository.save(Supplier.builder()
                .supplierCode("SUP-002").companyName("Lanka Premium Mills PLC")
                .registrationNumber("REG-LK-55210").taxId("VAT-445812").address("Textile Zone Block C")
                .city("Kandy").country("Sri Lanka").contactPerson("Pradeep Jayasuriya")
                .email("sales@lankamills.lk").telephone("+94-81-2223344").paymentTerms("NET_45")
                .currency("USD").supplierCategory("Polyester & Lining").leadTimeDays(12)
                .approvalStatus("APPROVED").status("ACTIVE").approvedBy(admin.getId()).approvedAt(Instant.now()).build());
        Supplier sup3 = supplierRepository.save(Supplier.builder()
                .supplierCode("SUP-003").companyName("YKK Precision Trims Lanka")
                .registrationNumber("REG-LK-31209").taxId("VAT-119204").address("Seethawaka Industrial Park")
                .city("Avissawella").country("Sri Lanka").contactPerson("Nadeesha Peris")
                .email("trims@ykklanka.lk").telephone("+94-36-2231100").paymentTerms("NET_30")
                .currency("USD").supplierCategory("Zippers, Buttons & Trims").leadTimeDays(7)
                .approvalStatus("APPROVED").status("ACTIVE").approvedBy(admin.getId()).approvedAt(Instant.now()).build());

        performanceRepository.save(SupplierPerformance.builder().supplierId(sup1.getId()).totalOrders(14)
                .onTimeDeliveries(13).onTimeDeliveryPct(new BigDecimal("92.86")).avgDeliveryDelay(new BigDecimal("0.8"))
                .totalReceivedQty(new BigDecimal("35000")).defectiveQty(new BigDecimal("500")).defectPct(new BigDecimal("1.43"))
                .rejectionRate(new BigDecimal("1.43")).totalPurchaseVolume(new BigDecimal("87500")).avgPurchasePrice(new BigDecimal("2.50")).build());
        performanceRepository.save(SupplierPerformance.builder().supplierId(sup2.getId()).totalOrders(9)
                .onTimeDeliveries(9).onTimeDeliveryPct(new BigDecimal("100.00")).avgDeliveryDelay(BigDecimal.ZERO)
                .totalReceivedQty(new BigDecimal("18000")).defectiveQty(BigDecimal.ZERO).defectPct(BigDecimal.ZERO)
                .rejectionRate(BigDecimal.ZERO).totalPurchaseVolume(new BigDecimal("28400")).avgPurchasePrice(new BigDecimal("1.60")).build());
        performanceRepository.save(SupplierPerformance.builder().supplierId(sup3.getId()).totalOrders(22)
                .onTimeDeliveries(21).onTimeDeliveryPct(new BigDecimal("95.45")).avgDeliveryDelay(new BigDecimal("0.3"))
                .totalReceivedQty(new BigDecimal("120000")).defectiveQty(new BigDecimal("350")).defectPct(new BigDecimal("0.29"))
                .rejectionRate(new BigDecimal("0.29")).totalPurchaseVolume(new BigDecimal("19600")).avgPurchasePrice(new BigDecimal("0.18")).build());

        // Categories
        List<MaterialCategory> cats = categoryRepository.findAll();
        Long cottonCatId = cats.stream().filter(c -> "COTTON".equals(c.getCode())).findFirst().orElseThrow().getId();
        Long polyCatId = cats.stream().filter(c -> "POLYESTER".equals(c.getCode())).findFirst().orElseThrow().getId();
        Long denimCatId = cats.stream().filter(c -> "DENIM".equals(c.getCode())).findFirst().orElseThrow().getId();
        Long liningCatId = cats.stream().filter(c -> "LINING".equals(c.getCode())).findFirst().orElseThrow().getId();
        Long btnCatId = cats.stream().filter(c -> "BUTTONS".equals(c.getCode())).findFirst().orElseThrow().getId();
        Long zipCatId = cats.stream().filter(c -> "ZIPPERS".equals(c.getCode())).findFirst().orElseThrow().getId();
        Long lblCatId = cats.stream().filter(c -> "LABELS".equals(c.getCode())).findFirst().orElseThrow().getId();

        Material mCotton = materialRepository.save(Material.builder()
                .materialCode("FAB-COT-001").materialName("100% Combed Cotton Twill - Navy Blue")
                .categoryId(cottonCatId).composition("100% Cotton").construction("3x1 Twill")
                .gsm(new BigDecimal("180")).fabricWidth(new BigDecimal("58")).color("Navy Blue").pattern("Solid")
                .unitOfMeasure("M").standardPrice(new BigDecimal("2.50")).minStockQty(new BigDecimal("1000"))
                .safetyStock(new BigDecimal("500")).avgDailyUsage(new BigDecimal("150")).reorderLevel(new BigDecimal("2000"))
                .rollTracked(true).build());
        Material mPoly = materialRepository.save(Material.builder()
                .materialCode("FAB-POL-002").materialName("Micro-Polyester Chino Blend - Charcoal")
                .categoryId(polyCatId).composition("65% Polyester 35% Cotton").construction("Plain Weave")
                .gsm(new BigDecimal("195")).fabricWidth(new BigDecimal("60")).color("Charcoal").pattern("Solid")
                .unitOfMeasure("M").standardPrice(new BigDecimal("1.80")).minStockQty(new BigDecimal("800"))
                .safetyStock(new BigDecimal("400")).avgDailyUsage(new BigDecimal("120")).reorderLevel(new BigDecimal("1600"))
                .rollTracked(true).build());
        Material mDenim = materialRepository.save(Material.builder()
                .materialCode("FAB-DEN-003").materialName("Stretch Indigo Denim 11oz")
                .categoryId(denimCatId).composition("98% Cotton 2% Elastane").construction("Right Hand Twill")
                .gsm(new BigDecimal("310")).fabricWidth(new BigDecimal("59")).color("Indigo").pattern("Twill")
                .unitOfMeasure("M").standardPrice(new BigDecimal("3.40")).minStockQty(new BigDecimal("1000"))
                .safetyStock(new BigDecimal("500")).avgDailyUsage(new BigDecimal("100")).reorderLevel(new BigDecimal("1500"))
                .rollTracked(true).build());
        Material mLining = materialRepository.save(Material.builder()
                .materialCode("FAB-LIN-004").materialName("Polyester Taffeta Pocket Lining")
                .categoryId(liningCatId).composition("100% Polyester").construction("Taffeta")
                .gsm(new BigDecimal("85")).fabricWidth(new BigDecimal("58")).color("Off-White").pattern("Solid")
                .unitOfMeasure("M").standardPrice(new BigDecimal("1.20")).minStockQty(new BigDecimal("500"))
                .safetyStock(new BigDecimal("300")).avgDailyUsage(new BigDecimal("80")).reorderLevel(new BigDecimal("1100"))
                .rollTracked(true).build());
        Material mButtons = materialRepository.save(Material.builder()
                .materialCode("ACC-BTN-001").materialName("4-Hole Horn Resin Trouser Button 18L")
                .categoryId(btnCatId).color("Navy").unitOfMeasure("PCS").standardPrice(new BigDecimal("0.04"))
                .minStockQty(new BigDecimal("5000")).safetyStock(new BigDecimal("2500")).avgDailyUsage(new BigDecimal("800"))
                .reorderLevel(new BigDecimal("8000")).rollTracked(false).build());
        Material mZippers = materialRepository.save(Material.builder()
                .materialCode("ACC-ZIP-001").materialName("YKK Brass Trouser Zipper 7-inch")
                .categoryId(zipCatId).color("Navy").unitOfMeasure("PCS").standardPrice(new BigDecimal("0.22"))
                .minStockQty(new BigDecimal("5000")).safetyStock(new BigDecimal("2500")).avgDailyUsage(new BigDecimal("700"))
                .reorderLevel(new BigDecimal("7500")).rollTracked(false).build());
        Material mLabels = materialRepository.save(Material.builder()
                .materialCode("ACC-LBL-001").materialName("Woven Satin Main & Care Label Set")
                .categoryId(lblCatId).color("White/Black").unitOfMeasure("PCS").standardPrice(new BigDecimal("0.05"))
                .minStockQty(new BigDecimal("5000")).safetyStock(new BigDecimal("2000")).avgDailyUsage(new BigDecimal("600"))
                .reorderLevel(new BigDecimal("6000")).rollTracked(false).build());

        // Initial Inventory Balances + Transactions
        seedBalanceAndTx(mCotton, wh1, new BigDecimal("4500"), new BigDecimal("500"), BigDecimal.ZERO, new BigDecimal("2.50"), "TX-INIT-COT-001");
        seedBalanceAndTx(mPoly, wh1, new BigDecimal("2500"), BigDecimal.ZERO, BigDecimal.ZERO, new BigDecimal("1.80"), "TX-INIT-POL-001");
        seedBalanceAndTx(mDenim, wh1, new BigDecimal("950"), BigDecimal.ZERO, BigDecimal.ZERO, new BigDecimal("3.40"), "TX-INIT-DEN-001"); // Low stock!
        seedBalanceAndTx(mLining, wh1, new BigDecimal("2200"), BigDecimal.ZERO, BigDecimal.ZERO, new BigDecimal("1.20"), "TX-INIT-LIN-001");
        seedBalanceAndTx(mButtons, wh2, new BigDecimal("25000"), BigDecimal.ZERO, BigDecimal.ZERO, new BigDecimal("0.04"), "TX-INIT-BTN-001");
        seedBalanceAndTx(mZippers, wh2, new BigDecimal("18000"), BigDecimal.ZERO, BigDecimal.ZERO, new BigDecimal("0.22"), "TX-INIT-ZIP-001");
        seedBalanceAndTx(mLabels, wh2, new BigDecimal("4500"), BigDecimal.ZERO, BigDecimal.ZERO, new BigDecimal("0.05"), "TX-INIT-LBL-001"); // Low stock!

        // Seed Batch + Rolls for Cotton Twill
        MaterialBatch batch1 = batchRepository.save(MaterialBatch.builder()
                .batchNumber("BAT-ABC-2026-01").materialId(mCotton.getId()).supplierId(sup1.getId())
                .supplierLotNo("LOT-9921").shadeCode("NVY-A1").build());

        for (int i = 1; i <= 8; i++) {
            rollRepository.save(FabricRoll.builder()
                    .rollCode(String.format("ROLL-0001%02d", i))
                    .barcodeValue(String.format("DFF-FAB-COT-001-00%02d", i))
                    .materialId(mCotton.getId()).batchId(batch1.getId()).supplierId(sup1.getId())
                    .warehouseId(wh1.getId()).warehouseLocationId(loc1.getId())
                    .shadeCode("NVY-A1").dyeLot("LOT-9921")
                    .originalLength(new BigDecimal("500")).currentLength(new BigDecimal("500"))
                    .widthInches(new BigDecimal("58")).gsmMeasured(new BigDecimal("180"))
                    .uom("M").unitCost(new BigDecimal("2.50"))
                    .qualityStatus("ACCEPTED").stockStatus("AVAILABLE").build());
        }
        rollRepository.save(FabricRoll.builder()
                .rollCode("ROLL-000109").barcodeValue("DFF-FAB-COT-001-0009")
                .materialId(mCotton.getId()).batchId(batch1.getId()).supplierId(sup1.getId())
                .warehouseId(wh1.getId()).warehouseLocationId(locQuar.getId())
                .shadeCode("NVY-A2").dyeLot("LOT-9921")
                .originalLength(new BigDecimal("500")).currentLength(new BigDecimal("500"))
                .widthInches(new BigDecimal("57.5")).gsmMeasured(new BigDecimal("177"))
                .uom("M").unitCost(new BigDecimal("2.50"))
                .qualityStatus("REJECTED").stockStatus("QUARANTINED").build());

        // Seed Sample PR & Approved PO ready for receiving
        PurchaseRequisition pr = PurchaseRequisition.builder()
                .prNumber("PR-2026-00001").requestingDepartment("Trouser Production Line A")
                .productionRef("PROD-2026-0001").requiredDate(refDate.plusDays(12))
                .priority("HIGH").status("APPROVED").requestedBy(admin.getId()).approvedBy(admin.getId())
                .approvedAt(Instant.now()).notes("Main fabric & lining replenishment for 10,000 Export Trousers")
                .build();
        pr.getLines().add(PurchaseRequisitionLine.builder().requisition(pr).materialId(mCotton.getId())
                .requestedQty(new BigDecimal("5000")).uom("M").preferredSupplierId(sup1.getId())
                .estimatedUnitPrice(new BigDecimal("2.50")).build());
        pr.getLines().add(PurchaseRequisitionLine.builder().requisition(pr).materialId(mPoly.getId())
                .requestedQty(new BigDecimal("3000")).uom("M").preferredSupplierId(sup1.getId())
                .estimatedUnitPrice(new BigDecimal("1.80")).build());
        prRepository.save(pr);

        PurchaseOrder po = PurchaseOrder.builder()
                .poNumber("PO-2026-00001").supplierId(sup1.getId()).requisitionId(pr.getId())
                .deliveryWarehouseId(wh1.getId()).orderDate(refDate.minusDays(3))
                .expectedDeliveryDate(refDate.plusDays(7)).currency("USD")
                .subtotal(new BigDecimal("19100.00")).taxRate(BigDecimal.ZERO).taxAmount(BigDecimal.ZERO)
                .discountAmount(BigDecimal.ZERO).deliveryCharge(BigDecimal.ZERO).totalAmount(new BigDecimal("19100.00"))
                .status("CONFIRMED").supplierConfirmed(true).supplierConfirmedAt(Instant.now())
                .paymentTerms("NET_30").createdBy(admin.getId()).approvedBy(admin.getId()).approvedAt(Instant.now())
                .notes("Ready for GRN receiving demonstration")
                .build();
        po.getLines().add(PurchaseOrderLine.builder().purchaseOrder(po).materialId(mCotton.getId())
                .orderedQty(new BigDecimal("5000")).uom("M").unitPrice(new BigDecimal("2.50"))
                .lineTotal(new BigDecimal("12500.00")).build());
        po.getLines().add(PurchaseOrderLine.builder().purchaseOrder(po).materialId(mPoly.getId())
                .orderedQty(new BigDecimal("3000")).uom("M").unitPrice(new BigDecimal("1.80"))
                .lineTotal(new BigDecimal("5400.00")).build());
        po.getLines().add(PurchaseOrderLine.builder().purchaseOrder(po).materialId(mLining.getId())
                .orderedQty(new BigDecimal("1000")).uom("M").unitPrice(new BigDecimal("1.20"))
                .lineTotal(new BigDecimal("1200.00")).build());
        poRepository.save(po);

        // Seed Production Order (10,000 Trousers Scenario from SRS Section 2.2)
        ProductionOrder prodOrder = ProductionOrder.builder()
                .orderNumber("PROD-2026-0001").styleCode("ST-TR-8840").productName("Export Chino Trousers (10,000 Units)")
                .customerName("Nordic Apparel Group").targetQty(10000).priority("HIGH")
                .startDate(refDate).dueDate(refDate.plusDays(25))
                .status("PLANNED").createdBy(admin.getId()).build();
        prodOrder.getRequirements().add(MaterialRequirement.builder().productionOrder(prodOrder).materialId(mCotton.getId())
                .requiredQty(new BigDecimal("3000")).preferredShade("NVY-A1").uom("M").build());
        prodOrder.getRequirements().add(MaterialRequirement.builder().productionOrder(prodOrder).materialId(mLining.getId())
                .requiredQty(new BigDecimal("2000")).uom("M").build());
        prodOrder.getRequirements().add(MaterialRequirement.builder().productionOrder(prodOrder).materialId(mButtons.getId())
                .requiredQty(new BigDecimal("10000")).uom("PCS").build());
        prodOrder.getRequirements().add(MaterialRequirement.builder().productionOrder(prodOrder).materialId(mZippers.getId())
                .requiredQty(new BigDecimal("10000")).uom("PCS").build());
        productionOrderRepository.save(prodOrder);

        // Seed Notifications & Initial Audit
        notificationRepository.save(Notification.builder().roleCode("PROCUREMENT_MANAGER").category("LOW_STOCK")
                .severity("CRITICAL").title("Low Stock: FAB-DEN-003")
                .message("Stretch Indigo Denim 11oz available stock (950 M) is below reorder level (1500 M).")
                .entityType("MATERIAL").entityId(mDenim.getId()).build());
        notificationRepository.save(Notification.builder().roleCode("WAREHOUSE_MANAGER").category("PO_READY")
                .severity("INFO").title("PO Confirmed for Delivery: PO-2026-00001")
                .message("ABC Textile Manufacturing Ltd. confirmed PO-2026-00001 ($19,100.00) for WH-001.")
                .entityType("PURCHASE_ORDER").entityId(po.getId()).build());
        auditLogRepository.save(AuditLog.builder().userId(admin.getId()).username("admin")
                .action("SYSTEM_INITIALIZED").entityType("SYSTEM").entityId("1")
                .newValue("Daya FabricFlow ERP enterprise baseline seeded").build());

        log.info("Daya FabricFlow ERP seeding complete!");
    }

    private User seedUser(String username, String email, String fullName, String dept, String roleCode, String hash) {
        Role role = roleRepository.findByCode(roleCode).orElseThrow();
        return userRepository.save(User.builder()
                .username(username).email(email).fullName(fullName)
                .department(dept).passwordHash(hash).status("ACTIVE")
                .roles(Set.of(role)).build());
    }

    private void seedBalanceAndTx(Material m, Warehouse w, BigDecimal phys, BigDecimal quar, BigDecimal res, BigDecimal cost, String refNo) {
        InventoryBalance bal = InventoryBalance.builder()
                .materialId(m.getId()).warehouseId(w.getId())
                .physicalQty(phys).quarantinedQty(quar).reservedQty(res)
                .avgUnitCost(cost).lastMovementAt(Instant.now()).build();
        bal.recomputeAvailable();
        balanceRepository.save(bal);

        transactionRepository.save(InventoryTransaction.builder()
                .referenceNo(refNo).transactionType("PURCHASE_RECEIPT")
                .materialId(m.getId()).warehouseId(w.getId())
                .quantity(phys).unitCost(cost).balanceAfter(phys)
                .sourceDocType("OPENING_BALANCE").sourceDocNo("OB-2026")
                .remarks("Opening verified inventory balance").createdBy(1L).build());
    }
}
package com.dayafabricflow.java;

public class DataSeeder {
    private String name;
    public String getName() { return name; };
    public void setName(String n) { this.name = n; };
}
package com.dayafabricflow.java;

public class DataSeeder {
    private String name;
    public String getName() { return name; };
    public void setName(String n) { this.name = n; };
}
package com.dayafabricflow.java;

public class DataSeeder {
    private String name;
    public String getName() { return name; };
    public void setName(String n) { this.name = n; };
}
package com.dayafabricflow.java;

public class DataSeeder {
    private String name;
    public String getName() { return name; };
    public void setName(String n) { this.name = n; };
}
package com.dayafabricflow.java;

public class DataSeeder {
    private String name;
    public String getName() { return name; };
    public void setName(String n) { this.name = n; };
}
package com.dayafabricflow.java;

public class DataSeeder {
    private String name;
    public String getName() { return name; };
    public void setName(String n) { this.name = n; };
}
package com.dayafabricflow.java;

public class DataSeeder {
    private String name;
    public String getName() { return name; };
    public void setName(String n) { this.name = n; };
}
package com.dayafabricflow.java;

public class DataSeeder {
    private String name;
    public String getName() { return name; };
    public void setName(String n) { this.name = n; };
}
package com.dayafabricflow.java;

public class DataSeeder {
    private String name;
    public String getName() { return name; };
    public void setName(String n) { this.name = n; };
}
package com.dayafabricflow.java;

public class DataSeeder {
    private String name;
    public String getName() { return name; };
    public void setName(String n) { this.name = n; };
}
package com.dayafabricflow.java;

public class DataSeeder {
    private String name;
    public String getName() { return name; };
    public void setName(String n) { this.name = n; };
}
package com.dayafabricflow.java;

public class DataSeeder {
    private String name;
    public String getName() { return name; };
    public void setName(String n) { this.name = n; };
}
package com.dayafabricflow.java;

public class DataSeeder {
    private String name;
    public String getName() { return name; };
    public void setName(String n) { this.name = n; };
}
package com.dayafabricflow.java;

public class DataSeeder {
    private String name;
    public String getName() { return name; };
    public void setName(String n) { this.name = n; };
}
package com.dayafabricflow.java;

public class DataSeeder {
    private String name;
    public String getName() { return name; };
    public void setName(String n) { this.name = n; };
}
package com.dayafabricflow.java;

public class DataSeeder {
    private String name;
    public String getName() { return name; };
    public void setName(String n) { this.name = n; };
}
