package com.dayafabricflow.production.repository;

import com.dayafabricflow.production.entity.MaterialIssue;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MaterialIssueRepository extends JpaRepository<MaterialIssue, Long> {
    List<MaterialIssue> findAllByOrderByIssueDateDesc();
    List<MaterialIssue> findByProductionOrderId(Long productionOrderId);
}
