package com.dayafabricflow.audit.service;

import com.dayafabricflow.audit.entity.AuditLog;
import com.dayafabricflow.audit.repository.AuditLogRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.MDC;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuditService {

    private final AuditLogRepository auditLogRepository;

    @Transactional(propagation = Propagation.REQUIRED)
    public void log(Long userId, String username, String action, String entityType, String entityId,
                    String previousValue, String newValue) {
        AuditLog entry = AuditLog.builder()
                .userId(userId)
                .username(username)
                .action(action)
                .entityType(entityType)
                .entityId(entityId)
                .previousValue(previousValue)
                .newValue(newValue)
                .correlationId(MDC.get("correlationId"))
                .build();
        auditLogRepository.save(entry);
    }

    public Page<AuditLog> search(String entityType, String action, Pageable pageable) {
        return auditLogRepository.findByEntityTypeContainingIgnoreCaseAndActionContainingIgnoreCaseOrderByCreatedAtDesc(
                entityType == null ? "" : entityType,
                action == null ? "" : action,
                pageable
        );
    }
}
