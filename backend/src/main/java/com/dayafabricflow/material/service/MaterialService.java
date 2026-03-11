package com.dayafabricflow.material.service;

import com.dayafabricflow.audit.service.AuditService;
import com.dayafabricflow.auth.security.SecurityUtils;
import com.dayafabricflow.common.exception.BusinessException;
import com.dayafabricflow.common.exception.ResourceNotFoundException;
import com.dayafabricflow.material.entity.Material;
import com.dayafabricflow.material.entity.MaterialCategory;
import com.dayafabricflow.material.entity.UnitConversion;
import com.dayafabricflow.material.entity.UnitOfMeasure;
import com.dayafabricflow.material.repository.MaterialCategoryRepository;
import com.dayafabricflow.material.repository.MaterialRepository;
import com.dayafabricflow.material.repository.UnitConversionRepository;
import com.dayafabricflow.material.repository.UnitOfMeasureRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class MaterialService {

    private final MaterialRepository materialRepository;
    private final MaterialCategoryRepository categoryRepository;
    private final UnitOfMeasureRepository uomRepository;
    private final UnitConversionRepository conversionRepository;
    private final AuditService auditService;

    public List<Material> list(String q) {
        if (q == null || q.isBlank()) {
            return materialRepository.findAll();
        }
        return materialRepository.findByMaterialNameContainingIgnoreCaseOrMaterialCodeContainingIgnoreCase(q, q);
    }

    public Material get(Long id) {
        return materialRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Material", id));
    }

    @Transactional
    public Material create(Material m) {
        if (materialRepository.findByMaterialCode(m.getMaterialCode()).isPresent()) {
            throw new BusinessException("Material code already exists: " + m.getMaterialCode());
        }
        if ((m.getReorderLevel() == null || m.getReorderLevel().compareTo(BigDecimal.ZERO) == 0)
                && m.getAvgDailyUsage() != null && m.getSafetyStock() != null) {
            m.setReorderLevel(calculateReorderPoint(m.getAvgDailyUsage(), 10, m.getSafetyStock()));
        }
        Material saved = materialRepository.save(m);
        auditService.log(SecurityUtils.currentUserId(), SecurityUtils.currentUsername(),
                "MATERIAL_CREATED", "MATERIAL", String.valueOf(saved.getId()), null, saved.getMaterialCode());
        return saved;
    }

    @Transactional
    public Material update(Long id, Material input) {
        Material m = get(id);
        m.setMaterialName(input.getMaterialName());
        m.setCategoryId(input.getCategoryId());
        m.setDescription(input.getDescription());
        m.setComposition(input.getComposition());
        m.setConstruction(input.getConstruction());
        m.setGsm(input.getGsm());
        m.setFabricWidth(input.getFabricWidth());
        m.setColor(input.getColor());
        m.setPattern(input.getPattern());
        m.setUnitOfMeasure(input.getUnitOfMeasure());
        m.setStandardPrice(input.getStandardPrice());
        m.setMinStockQty(input.getMinStockQty());
        m.setReorderLevel(input.getReorderLevel());
        m.setSafetyStock(input.getSafetyStock());
        m.setAvgDailyUsage(input.getAvgDailyUsage());
        m.setRollTracked(input.isRollTracked());
        m.setStatus(input.getStatus());
        m.setUpdatedAt(Instant.now());
        Material saved = materialRepository.save(m);
        auditService.log(SecurityUtils.currentUserId(), SecurityUtils.currentUsername(),
                "MATERIAL_UPDATED", "MATERIAL", String.valueOf(id), null, saved.getMaterialCode());
        return saved;
    }

    public BigDecimal calculateReorderPoint(BigDecimal avgDailyUsage, int leadTimeDays, BigDecimal safetyStock) {
        BigDecimal daily = avgDailyUsage != null ? avgDailyUsage : BigDecimal.ZERO;
        BigDecimal safety = safetyStock != null ? safetyStock : BigDecimal.ZERO;
        return daily.multiply(BigDecimal.valueOf(leadTimeDays)).add(safety).setScale(3, RoundingMode.HALF_UP);
    }

    public BigDecimal convertUom(BigDecimal qty, String fromUom, String toUom) {
        if (fromUom.equalsIgnoreCase(toUom)) return qty;
        UnitConversion conv = conversionRepository.findByFromUomIgnoreCaseAndToUomIgnoreCase(fromUom, toUom)
                .orElseThrow(() -> new BusinessException("No UOM conversion defined from " + fromUom + " to " + toUom));
        return qty.multiply(conv.getFactor()).setScale(4, RoundingMode.HALF_UP);
    }

    public List<MaterialCategory> categories() {
        return categoryRepository.findAll();
    }

    public List<UnitOfMeasure> uoms() {
        return uomRepository.findAll();
    }

    public List<UnitConversion> conversions() {
        return conversionRepository.findAll();
    }
}
