package com.dayafabricflow.production.repository;

import com.dayafabricflow.production.entity.MaterialConsumption;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MaterialConsumptionRepository extends JpaRepository<MaterialConsumption, Long> {
    List<MaterialConsumption> findAllByOrderByRecordedAtDesc();
}
