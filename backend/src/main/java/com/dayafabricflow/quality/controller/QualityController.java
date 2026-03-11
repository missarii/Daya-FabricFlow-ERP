package com.dayafabricflow.quality.controller;

import com.dayafabricflow.common.api.ApiResponse;
import com.dayafabricflow.quality.entity.NonConformanceReport;
import com.dayafabricflow.quality.entity.QualityInspection;
import com.dayafabricflow.quality.service.QualityService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/quality")
@RequiredArgsConstructor
public class QualityController {

    private final QualityService qualityService;

    public record CompleteInspectionRequest(String result, BigDecimal measuredWidth, BigDecimal measuredGsm,
                                            BigDecimal measuredLength, String shadeConsistency, int holesCount,
                                            int stainsCount, int weavingDefects, String remarks,
                                            List<Map<String, Object>> defects) {}

    public record CreateNcrRequest(Long inspectionId, Long supplierId, Long materialId, Long rollId,
                                   String defectSummary, BigDecimal rejectedQty, String severity, String disposition) {}

    public record CorrectiveActionRequest(String actionDescription, String assignedTo, LocalDate dueDate) {}

    @GetMapping("/inspections")
    public ApiResponse<List<QualityInspection>> listInspections() {
        return ApiResponse.ok(qualityService.listInspections());
    }

    @PostMapping("/inspections")
    @PreAuthorize("hasAuthority('QUALITY_INSPECT')")
    public ApiResponse<QualityInspection> createInspection(@RequestBody QualityInspection qi) {
        return ApiResponse.ok("Inspection created", qualityService.createInspection(qi));
    }

    @PostMapping("/inspections/{id}/complete")
    @PreAuthorize("hasAuthority('QUALITY_INSPECT')")
    public ApiResponse<QualityInspection> completeInspection(@PathVariable Long id,
                                                             @RequestBody CompleteInspectionRequest req) {
        return ApiResponse.ok("Inspection completed: " + req.result(), qualityService.completeInspection(
                id, req.result(), req.measuredWidth(), req.measuredGsm(), req.measuredLength(),
                req.shadeConsistency(), req.holesCount(), req.stainsCount(), req.weavingDefects(),
                req.remarks(), req.defects()));
    }

    @GetMapping("/ncr")
    public ApiResponse<List<NonConformanceReport>> listNcrs() {
        return ApiResponse.ok(qualityService.listNcrs());
    }

    @PostMapping("/ncr")
    @PreAuthorize("hasAuthority('QUALITY_INSPECT')")
    public ApiResponse<NonConformanceReport> createNcr(@RequestBody CreateNcrRequest req) {
        return ApiResponse.ok("NCR created", qualityService.createNcr(
                req.inspectionId(), req.supplierId(), req.materialId(), req.rollId(),
                req.defectSummary(), req.rejectedQty(), req.severity(), req.disposition()));
    }

    @PostMapping("/ncr/{id}/actions")
    @PreAuthorize("hasAuthority('QUALITY_INSPECT')")
    public ApiResponse<NonConformanceReport> addAction(@PathVariable Long id, @RequestBody CorrectiveActionRequest req) {
        return ApiResponse.ok("Corrective action assigned",
                qualityService.addCorrectiveAction(id, req.actionDescription(), req.assignedTo(), req.dueDate()));
    }

    @PostMapping("/ncr/{id}/close")
    @PreAuthorize("hasAuthority('QUALITY_INSPECT')")
    public ApiResponse<NonConformanceReport> closeNcr(@PathVariable Long id, @RequestParam(required = false) String rootCause) {
        return ApiResponse.ok("NCR closed", qualityService.closeNcr(id, rootCause));
    }
}
