package com.dayafabricflow.supplier.service;

import com.dayafabricflow.audit.service.AuditService;
import com.dayafabricflow.auth.security.SecurityUtils;
import com.dayafabricflow.common.exception.BusinessException;
import com.dayafabricflow.common.exception.ResourceNotFoundException;
import com.dayafabricflow.supplier.entity.Supplier;
import com.dayafabricflow.supplier.entity.SupplierContact;
import com.dayafabricflow.supplier.entity.SupplierPerformance;
import com.dayafabricflow.supplier.repository.SupplierContactRepository;
import com.dayafabricflow.supplier.repository.SupplierPerformanceRepository;
import com.dayafabricflow.supplier.repository.SupplierRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SupplierService {

    private final SupplierRepository supplierRepository;
    private final SupplierContactRepository contactRepository;
    private final SupplierPerformanceRepository performanceRepository;
    private final AuditService auditService;

    public record SupplierDetail(Supplier supplier, List<SupplierContact> contacts, SupplierPerformance performance) {}

    public List<Supplier> list(String q) {
        if (q == null || q.isBlank()) {
            return supplierRepository.findAll();
        }
        return supplierRepository.findByCompanyNameContainingIgnoreCaseOrSupplierCodeContainingIgnoreCase(q, q);
    }

    public SupplierDetail get(Long id) {
        Supplier s = supplierRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Supplier", id));
        List<SupplierContact> contacts = contactRepository.findBySupplierId(id);
        SupplierPerformance perf = performanceRepository.findBySupplierId(id)
                .orElse(SupplierPerformance.builder().supplierId(id).build());
        return new SupplierDetail(s, contacts, perf);
    }

    @Transactional
    public Supplier create(Supplier input) {
        if (input.getSupplierCode() == null || input.getSupplierCode().isBlank()) {
            input.setSupplierCode("SUP-" + System.currentTimeMillis() % 100000);
        }
        if (supplierRepository.findBySupplierCode(input.getSupplierCode()).isPresent()) {
            throw new BusinessException("Supplier code already exists: " + input.getSupplierCode());
        }
        Supplier saved = supplierRepository.save(input);
        performanceRepository.save(SupplierPerformance.builder().supplierId(saved.getId()).build());
        auditService.log(SecurityUtils.currentUserId(), SecurityUtils.currentUsername(),
                "SUPPLIER_CREATED", "SUPPLIER", String.valueOf(saved.getId()), null, saved.getSupplierCode());
        return saved;
    }

    @Transactional
    public Supplier update(Long id, Supplier input) {
        Supplier existing = supplierRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Supplier", id));
        existing.setCompanyName(input.getCompanyName());
        existing.setRegistrationNumber(input.getRegistrationNumber());
        existing.setTaxId(input.getTaxId());
        existing.setAddress(input.getAddress());
        existing.setCity(input.getCity());
        existing.setCountry(input.getCountry());
        existing.setContactPerson(input.getContactPerson());
        existing.setEmail(input.getEmail());
        existing.setTelephone(input.getTelephone());
        existing.setPaymentTerms(input.getPaymentTerms());
        existing.setCurrency(input.getCurrency());
        existing.setSupplierCategory(input.getSupplierCategory());
        existing.setBankName(input.getBankName());
        existing.setBankAccountNo(input.getBankAccountNo());
        existing.setLeadTimeDays(input.getLeadTimeDays());
        existing.setUpdatedAt(Instant.now());
        Supplier saved = supplierRepository.save(existing);
        auditService.log(SecurityUtils.currentUserId(), SecurityUtils.currentUsername(),
                "SUPPLIER_UPDATED", "SUPPLIER", String.valueOf(id), null, saved.getCompanyName());
        return saved;
    }

    @Transactional
    public Supplier updateStatus(Long id, String status, String approvalStatus) {
        Supplier s = supplierRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Supplier", id));
        String prev = s.getStatus() + "/" + s.getApprovalStatus();
        if (status != null && !status.isBlank()) {
            s.setStatus(status.toUpperCase());
        }
        if (approvalStatus != null && !approvalStatus.isBlank()) {
            s.setApprovalStatus(approvalStatus.toUpperCase());
            s.setApprovedBy(SecurityUtils.currentUserId());
            s.setApprovedAt(Instant.now());
        }
        s.setUpdatedAt(Instant.now());
        Supplier saved = supplierRepository.save(s);
        auditService.log(SecurityUtils.currentUserId(), SecurityUtils.currentUsername(),
                "SUPPLIER_STATUS_CHANGE", "SUPPLIER", String.valueOf(id), prev, saved.getStatus() + "/" + saved.getApprovalStatus());
        return saved;
    }

    @Transactional
    public SupplierContact addContact(Long supplierId, SupplierContact contact) {
        supplierRepository.findById(supplierId).orElseThrow(() -> new ResourceNotFoundException("Supplier", supplierId));
        contact.setSupplierId(supplierId);
        return contactRepository.save(contact);
    }
}
