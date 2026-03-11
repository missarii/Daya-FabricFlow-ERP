package com.dayafabricflow.procurement.repository;

import com.dayafabricflow.procurement.entity.PurchaseRequisition;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PurchaseRequisitionRepository extends JpaRepository<PurchaseRequisition, Long> {
    List<PurchaseRequisition> findAllByOrderByCreatedAtDesc();
}
