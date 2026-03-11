package com.dayafabricflow.material.controller;

import com.dayafabricflow.common.api.ApiResponse;
import com.dayafabricflow.material.entity.Material;
import com.dayafabricflow.material.entity.MaterialCategory;
import com.dayafabricflow.material.entity.UnitConversion;
import com.dayafabricflow.material.entity.UnitOfMeasure;
import com.dayafabricflow.material.service.MaterialService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/materials")
@RequiredArgsConstructor
public class MaterialController {

    private final MaterialService materialService;

    @GetMapping
    public ApiResponse<List<Material>> list(@RequestParam(required = false) String q) {
        return ApiResponse.ok(materialService.list(q));
    }

    @GetMapping("/{id}")
    public ApiResponse<Material> get(@PathVariable Long id) {
        return ApiResponse.ok(materialService.get(id));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('MATERIAL_WRITE')")
    public ApiResponse<Material> create(@RequestBody Material material) {
        return ApiResponse.ok("Material created", materialService.create(material));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('MATERIAL_WRITE')")
    public ApiResponse<Material> update(@PathVariable Long id, @RequestBody Material material) {
        return ApiResponse.ok("Material updated", materialService.update(id, material));
    }

    @GetMapping("/categories")
    public ApiResponse<List<MaterialCategory>> categories() {
        return ApiResponse.ok(materialService.categories());
    }

    @GetMapping("/uoms")
    public ApiResponse<List<UnitOfMeasure>> uoms() {
        return ApiResponse.ok(materialService.uoms());
    }

    @GetMapping("/conversions")
    public ApiResponse<List<UnitConversion>> conversions() {
        return ApiResponse.ok(materialService.conversions());
    }

    @GetMapping("/convert")
    public ApiResponse<Map<String, Object>> convert(@RequestParam BigDecimal qty, @RequestParam String from, @RequestParam String to) {
        return ApiResponse.ok(Map.of("qty", qty, "from", from, "to", to, "result", materialService.convertUom(qty, from, to)));
    }
}
