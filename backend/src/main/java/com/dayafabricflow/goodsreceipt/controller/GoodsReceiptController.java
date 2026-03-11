package com.dayafabricflow.goodsreceipt.controller;

import com.dayafabricflow.common.api.ApiResponse;
import com.dayafabricflow.goodsreceipt.entity.GoodsReceipt;
import com.dayafabricflow.goodsreceipt.service.GoodsReceiptService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/goods-receipts")
@RequiredArgsConstructor
public class GoodsReceiptController {

    private final GoodsReceiptService goodsReceiptService;

    public record CreateGrnRequest(Long poId, Long warehouseId, String deliveryNoteNo, String invoiceNo,
                                   String vehicleNo, String remarks, List<Map<String, Object>> lines,
                                   Boolean autoConfirm) {}

    @GetMapping
    public ApiResponse<List<GoodsReceipt>> list() {
        return ApiResponse.ok(goodsReceiptService.list());
    }

    @GetMapping("/{id}")
    public ApiResponse<GoodsReceipt> get(@PathVariable Long id) {
        return ApiResponse.ok(goodsReceiptService.get(id));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('GRN_RECEIVE')")
    public ApiResponse<GoodsReceipt> create(@RequestBody CreateGrnRequest req) {
        boolean confirm = req.autoConfirm() == null || req.autoConfirm();
        return ApiResponse.ok(confirm ? "GRN received and rolls sent for QA inspection" : "GRN draft created",
                goodsReceiptService.createAndOptionalConfirm(req.poId(), req.warehouseId(), req.deliveryNoteNo(),
                        req.invoiceNo(), req.vehicleNo(), req.remarks(), req.lines(), confirm));
    }

    @PostMapping("/{id}/confirm")
    @PreAuthorize("hasAuthority('GRN_RECEIVE')")
    public ApiResponse<GoodsReceipt> confirm(@PathVariable Long id) {
        return ApiResponse.ok("GRN confirmed and rolls queued for inspection", goodsReceiptService.confirmGrn(id));
    }

    @GetMapping("/{id}/labels-pdf")
    public ResponseEntity<byte[]> labelsPdf(@PathVariable Long id) {
        byte[] pdf = goodsReceiptService.generateBarcodeLabelsPdf(id);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=GRN-" + id + "-labels.pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdf);
    }
}
