package com.dayafabricflow.supplier.controller;

import com.dayafabricflow.common.api.ApiResponse;
import com.dayafabricflow.supplier.entity.Supplier;
import com.dayafabricflow.supplier.entity.SupplierContact;
import com.dayafabricflow.supplier.service.SupplierService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/suppliers")
@RequiredArgsConstructor
public class SupplierController {

    private final SupplierService supplierService;

    @GetMapping
    public ApiResponse<List<Supplier>> list(@RequestParam(required = false) String q) {
        return ApiResponse.ok(supplierService.list(q));
    }

    @GetMapping("/{id}")
    public ApiResponse<SupplierService.SupplierDetail> get(@PathVariable Long id) {
        return ApiResponse.ok(supplierService.get(id));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('SUPPLIER_WRITE')")
    public ApiResponse<Supplier> create(@RequestBody Supplier supplier) {
        return ApiResponse.ok("Supplier created", supplierService.create(supplier));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('SUPPLIER_WRITE')")
    public ApiResponse<Supplier> update(@PathVariable Long id, @RequestBody Supplier supplier) {
        return ApiResponse.ok("Supplier updated", supplierService.update(id, supplier));
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAuthority('SUPPLIER_APPROVE')")
    public ApiResponse<Supplier> updateStatus(@PathVariable Long id,
                                              @RequestParam(required = false) String status,
                                              @RequestParam(required = false) String approvalStatus) {
        return ApiResponse.ok("Supplier status updated", supplierService.updateStatus(id, status, approvalStatus));
    }

    @PostMapping("/{id}/contacts")
    @PreAuthorize("hasAuthority('SUPPLIER_WRITE')")
    public ApiResponse<SupplierContact> addContact(@PathVariable Long id, @RequestBody SupplierContact contact) {
        return ApiResponse.ok("Contact added", supplierService.addContact(id, contact));
    }
}
